import { readFileSync } from "node:fs";

const [baselineFile, candidateFile] = process.argv.slice(2);
if (!baselineFile || !candidateFile) {
    console.log("usage: node compare.mjs <baseline result.json> <candidate result.json>");
    process.exit(1);
}

const baseline = JSON.parse(readFileSync(baselineFile, "utf8"));
const candidate = JSON.parse(readFileSync(candidateFile, "utf8"));

const rows = [
    ["Linen features applied", `${baseline.linen.applied}/${baseline.linen.total}`, `${candidate.linen.applied}/${candidate.linen.total}`, ""],
    ["Bots joined", baseline.bots.joined, candidate.bots.joined, ""],
    ...["averageMs", "p50Ms", "p95Ms", "p99Ms"].map(key => metricRow(`MSPT ${key.replace("Ms", "")}`, baseline.tick.mean[key], candidate.tick.mean[key])),
    metricRow("Heap used after full GC (MB)", baseline.heapUsedAfterFullGcMb, candidate.heapUsedAfterFullGcMb),
    ["Advancement files compact", `${baseline.advancements.compact}/${baseline.advancements.files}`, `${candidate.advancements.compact}/${candidate.advancements.files}`, ""],
    metricRow("Advancement file size (bytes)", baseline.advancements.averageBytes, candidate.advancements.averageBytes)
];

console.log(`| Metric | ${baseline.label} | ${candidate.label} | Change |`);
console.log("|---|---|---|---|");
for (const row of rows) {
    console.log(`| ${row.join(" | ")} |`);
}

function metricRow(name, before, after) {
    const change = before ? `${(((after - before) / before) * 100).toFixed(1)}%` : "";
    return [name, round(before), round(after), change];
}

function round(value) {
    return typeof value === "number" ? Math.round(value * 100) / 100 : value;
}
