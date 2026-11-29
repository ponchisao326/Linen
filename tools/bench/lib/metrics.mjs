import { execFileSync } from "node:child_process";
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import { join } from "node:path";

const AVERAGE_PATTERN = /Average time per tick: ([\d.,]+)ms/;
const PERCENTILE_PATTERN = /Percentiles: P50: ([\d.,]+)ms P95: ([\d.,]+)ms P99: ([\d.,]+)ms/;
const HEAP_USED_PATTERN = /used (\d+)K/;

export async function sampleTickQuery(server) {
    const average = server.waitFor(AVERAGE_PATTERN, 10000);
    const percentiles = server.waitFor(PERCENTILE_PATTERN, 10000);
    server.command("tick query");
    const [averageMatch, percentileMatch] = await Promise.all([average, percentiles]);
    return {
        averageMs: toNumber(averageMatch[1]),
        p50Ms: toNumber(percentileMatch[1]),
        p95Ms: toNumber(percentileMatch[2]),
        p99Ms: toNumber(percentileMatch[3])
    };
}

export function heapUsedAfterFullGcMb(jcmd, pid) {
    execFileSync(jcmd, [String(pid), "GC.run"], { encoding: "utf8" });
    const info = execFileSync(jcmd, [String(pid), "GC.heap_info"], { encoding: "utf8" });
    const match = info.match(HEAP_USED_PATTERN);
    return match ? Number.parseInt(match[1], 10) / 1024 : null;
}

export function advancementFileStats(worldDir, uuids) {
    const directory = join(worldDir, "advancements");
    if (!existsSync(directory)) {
        return { files: 0, compact: 0, averageBytes: 0 };
    }
    const files = readdirSync(directory).filter(name => uuids.has(name.replace(".json", "")));
    const contents = files.map(name => readFileSync(join(directory, name), "utf8"));
    const compact = contents.filter(content => content.trim().split("\n").length === 1).length;
    const totalBytes = files.reduce((sum, name) => sum + statSync(join(directory, name)).size, 0);
    return { files: files.length, compact, averageBytes: files.length ? Math.round(totalBytes / files.length) : 0 };
}

export function summarize(samples) {
    const keys = Object.keys(samples[0] ?? {});
    return Object.fromEntries(keys.map(key => [key, round(samples.reduce((sum, sample) => sum + sample[key], 0) / samples.length)]));
}

function toNumber(text) {
    return Number.parseFloat(text.replace(",", "."));
}

function round(value) {
    return Math.round(value * 100) / 100;
}
