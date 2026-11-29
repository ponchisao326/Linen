import { execFileSync } from "node:child_process";
import { existsSync, readdirSync, readFileSync, statSync } from "node:fs";
import { availableParallelism, loadavg } from "node:os";
import { join } from "node:path";

const AVERAGE_PATTERN = /Average time per tick: ([\d.,]+)ms/;
const PERCENTILE_PATTERN = /Percentiles: P50: ([\d.,]+)ms P95: ([\d.,]+)ms P99: ([\d.,]+)ms/;
const HEAP_USED_PATTERN = /used (\d+)K/;
const ONLINE_PATTERN = /There are (\d+) of a max of \d+ players online/;
const GAME_TIME_PATTERN = /The time is (\d+)/;

export async function sampleTickQuery(server) {
    const average = server.waitFor(AVERAGE_PATTERN, 10000);
    const percentiles = server.waitFor(PERCENTILE_PATTERN, 10000);
    const online = server.waitFor(ONLINE_PATTERN, 10000);
    server.command("tick query");
    server.command("list");
    const [averageMatch, percentileMatch, onlineMatch] = await Promise.all([average, percentiles, online]);
    return {
        averageMs: toNumber(averageMatch[1]),
        p50Ms: toNumber(percentileMatch[1]),
        p95Ms: toNumber(percentileMatch[2]),
        p99Ms: toNumber(percentileMatch[3]),
        online: Number.parseInt(onlineMatch[1], 10)
    };
}

export async function sampleGameTime(server) {
    const gameTime = server.waitFor(GAME_TIME_PATTERN, 10000);
    server.command("time query gametime");
    const [, ticks] = await gameTime;
    return { at: Date.now(), ticks: Number.parseInt(ticks, 10) };
}

export function ticksPerSecond(first, last) {
    const seconds = (last.at - first.at) / 1000;
    return seconds > 0 ? round((last.ticks - first.ticks) / seconds) : null;
}

export function samplingProblems(samples, sampleTimes, expectedOnline, intervalMs) {
    const problems = samples
        .map((sample, index) => sample.online < expectedOnline ? `sample ${index} saw ${sample.online} of ${expectedOnline} players online` : null)
        .filter(Boolean);
    for (let index = 1; index < sampleTimes.length; index++) {
        const gap = sampleTimes[index] - sampleTimes[index - 1];
        if (gap > intervalMs * 2 + 10000) {
            problems.push(`samples ${index - 1} and ${index} are ${Math.round(gap / 1000)} s apart`);
        }
    }
    return problems;
}

export function heapUsedAfterFullGcMb(jcmd, pid) {
    execFileSync(jcmd, [String(pid), "GC.run"], { encoding: "utf8", timeout: 60000 });
    const info = execFileSync(jcmd, [String(pid), "GC.heap_info"], { encoding: "utf8", timeout: 30000 });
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

export function hostState() {
    return { at: new Date().toISOString(), loadAverage: loadavg().map(round), power: pmset("batt"), thermal: pmset("therm") };
}

function pmset(topic) {
    if (process.platform !== "darwin") {
        return null;
    }
    try {
        return execFileSync("pmset", ["-g", topic], { encoding: "utf8" }).trim().split("\n").filter(line => line.trim()).join(" | ");
    } catch {
        return null;
    }
}

export function startRecording(jcmd, pid, file, seconds) {
    execFileSync(jcmd, [String(pid), "JFR.start", "name=linen-bench", `duration=${seconds}s`, "settings=default", `filename=${file}`], { encoding: "utf8", timeout: 30000 });
}

export function threadCoresUsed(jfr, file, threadName) {
    if (!existsSync(file)) {
        return null;
    }
    const output = execFileSync(jfr, ["print", "--json", "--events", "jdk.ThreadCPULoad", file], { encoding: "utf8", maxBuffer: 256 * 1024 * 1024 });
    const loads = JSON.parse(output).recording.events
        .filter(event => event.values.eventThread?.javaName === threadName)
        .map(event => event.values.user + event.values.system);
    return loads.length ? round((loads.reduce((sum, load) => sum + load, 0) / loads.length) * availableParallelism()) : null;
}
