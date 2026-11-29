import { execFileSync, spawnSync } from "node:child_process";
import { readFileSync, writeFileSync } from "node:fs";
import { dirname, join } from "node:path";
import { fileURLToPath } from "node:url";
import { parseArgs } from "node:util";

const BENCH_DIR = dirname(fileURLToPath(import.meta.url));
const METRICS = ["averageMs", "p95Ms", "p99Ms"];

const { values, positionals } = parseArgs({
    allowPositionals: true,
    options: {
        rounds: { type: "string", default: "2" },
        run: { type: "string", multiple: true }
    }
});

const variants = (values.run ?? []).map(parseVariant);
const rounds = Number.parseInt(values.rounds, 10);
if (variants.length === 0 || !(rounds > 0)) {
    console.log("usage: node series.mjs --rounds 2 --run <label>:<runtime>:<profile>[:<template world>] [--run ...] -- <bench options>");
    process.exit(1);
}

const results = new Map(variants.map(variant => [variant.label, []]));
for (let round = 1; round <= rounds; round++) {
    for (const variant of round % 2 === 0 ? [...variants].reverse() : variants) {
        const result = runBench(variant, `${variant.label}-r${round}`);
        if (result) {
            results.get(variant.label).push(result);
        }
    }
}

const table = [
    "| Variant | Runtime | Profile | Runs | Server thread cores | TPS | MSPT avg | MSPT p95 | MSPT p99 | Heap after GC (MB) |",
    "|---|---|---|---|---|---|---|---|---|---|",
    ...variants.map(variant => summaryRow(variant, results.get(variant.label)))
].join("\n");
const summaryFile = join(BENCH_DIR, "results", `series-${new Date().toISOString().replace(/[:.]/g, "-")}.md`);
writeFileSync(summaryFile, `bench options ${positionals.join(" ")}\n\n${table}\n`);
console.log(`${table}\n\nwritten to ${summaryFile}`);

function parseVariant(spec) {
    const [label, runtime, profile, template] = spec.split(":");
    if (!label || !runtime || !profile) {
        throw new Error(`variant ${spec} must look like label:runtime:profile or label:runtime:profile:template`);
    }
    return { label, runtime, profile, template };
}

function runBench(variant, label) {
    waitForMainsPower();
    const args = ["--max-old-space-size=12288", join(BENCH_DIR, "bench.mjs"), "--label", label, "--runtime", variant.runtime, "--profile", variant.profile, ...(variant.template ? ["--template", variant.template] : []), ...positionals];
    const outcome = spawnSync(process.execPath, args, { cwd: BENCH_DIR, encoding: "utf8", stdio: ["ignore", "pipe", "inherit"], maxBuffer: 64 * 1024 * 1024 });
    const resultsDir = outcome.stdout?.match(/"resultsDir": "([^"]+)"/)?.[1];
    if (outcome.status !== 0 || !resultsDir) {
        console.log(`${label} failed with status ${outcome.status}`);
        return null;
    }
    const result = JSON.parse(readFileSync(join(resultsDir, "result.json"), "utf8"));
    const mean = result.tick.mean;
    if (!result.valid) {
        console.log(`${label} discarded ${result.problems.join(", ")}`);
        return null;
    }
    console.log(`${label} ${variant.runtime} ${result.linen.applied}/${result.linen.total} joined ${result.bots.joined} cores ${result.tick.serverThreadCores} tps ${result.tick.tps} avg ${mean.averageMs} p95 ${mean.p95Ms} p99 ${mean.p99Ms} heap ${Math.round(result.heapUsedAfterFullGcMb)}${result.stoppedCleanly === false ? " stop hung" : ""}`);
    return result;
}

function waitForMainsPower() {
    if (process.platform !== "darwin") {
        return;
    }
    let announced = false;
    while (!execFileSync("pmset", ["-g", "batt"], { encoding: "utf8" }).includes("AC Power")) {
        if (!announced) {
            console.log("waiting for AC power before the next run");
            announced = true;
        }
        execFileSync("sleep", ["60"]);
    }
}

function summaryRow(variant, runs) {
    const cells = [spread(runs.map(run => run.tick.serverThreadCores)), spread(runs.map(run => run.tick.tps)), ...METRICS.map(key => spread(runs.map(run => run.tick.mean[key]))), spread(runs.map(run => run.heapUsedAfterFullGcMb))];
    return `| ${variant.label} | ${variant.runtime} | ${variant.profile} | ${runs.length} | ${cells.join(" | ")} |`;
}

function spread(numbers) {
    if (numbers.length === 0) {
        return "";
    }
    const mean = numbers.reduce((sum, value) => sum + value, 0) / numbers.length;
    return `${mean.toFixed(1)} (${Math.min(...numbers).toFixed(1)}..${Math.max(...numbers).toFixed(1)})`;
}
