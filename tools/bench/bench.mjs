import { execFileSync } from "node:child_process";
import { mkdirSync, writeFileSync } from "node:fs";
import { dirname, join, resolve } from "node:path";
import { fileURLToPath } from "node:url";
import { parseArgs } from "node:util";
import { BotSwarm, delay } from "./lib/bot-swarm.mjs";
import { DevServer, listeningPid } from "./lib/dev-server.mjs";
import { advancementFileStats, heapUsedAfterFullGcMb, hostState, sampleGameTime, sampleTickQuery, samplingProblems, startRecording, summarize, threadCoresUsed, ticksPerSecond } from "./lib/metrics.mjs";
import { offlineUuid } from "./lib/offline-uuid.mjs";
import { applyProfile, copyTemplateWorld, regionBytes, requireEula, setServerProperties } from "./lib/run-files.mjs";

const BENCH_DIR = dirname(fileURLToPath(import.meta.url));
const REPO_ROOT = resolve(BENCH_DIR, "..", "..");
const RUN_DIR = join(REPO_ROOT, "run");
const SERVER_PORT = 25565;
const MINECRAFT_VERSION = "1.21.1";
const ACTIVE_WORLD = "bench-active";
const SETTLE_BEFORE_STOP_MS = 15000;

const { values } = parseArgs({
    options: {
        label: { type: "string" },
        profile: { type: "string", default: "linen" },
        runtime: { type: "string", default: "none" },
        world: { type: "string", default: "world" },
        template: { type: "string" },
        seed: { type: "string" },
        mode: { type: "string", default: "roam" },
        "view-distance": { type: "string", default: "8" },
        "roam-radius": { type: "string", default: "96" },
        bots: { type: "string", default: "15" },
        groups: { type: "string", default: "1" },
        "group-distance": { type: "string", default: "1024" },
        prefix: { type: "string" },
        warmup: { type: "string", default: "40" },
        samples: { type: "string", default: "5" },
        interval: { type: "string", default: "10" },
        duration: { type: "string", default: "150" }
    }
});

if (!values.label) {
    console.log("usage: node bench.mjs --label <name> [--profile vanilla|linen|<file>] [--runtime none|stack|moonrise+lithium+ferritecore] [--world world | --template <world>] [--seed <seed>] [--mode roam|explore] [--view-distance 8] [--roam-radius 96] [--bots 15] [--groups 1] [--group-distance 1024] [--prefix A] [--warmup 40] [--samples 5] [--interval 10] [--duration 150]");
    process.exit(1);
}

const options = {
    label: values.label,
    runtime: values.runtime,
    world: values.template ? ACTIVE_WORLD : worldName(values.world),
    template: values.template ? worldName(values.template) : null,
    seed: values.seed ?? "",
    mode: values.mode === "explore" ? "explore" : "roam",
    viewDistance: Number.parseInt(values["view-distance"], 10),
    roamRadius: Number.parseInt(values["roam-radius"], 10),
    profileFile: values.profile.endsWith(".yml") ? resolve(values.profile) : join(BENCH_DIR, "profiles", `${values.profile}.yml`),
    bots: Number.parseInt(values.bots, 10),
    groups: Math.max(1, Number.parseInt(values.groups, 10)),
    groupDistance: Number.parseInt(values["group-distance"], 10),
    prefix: (values.prefix ?? values.label).replace(/[^A-Za-z0-9_]/g, "").slice(0, 10),
    warmupSeconds: Number.parseInt(values.warmup, 10),
    samples: Number.parseInt(values.samples, 10),
    intervalSeconds: Number.parseInt(values.interval, 10),
    durationSeconds: Number.parseInt(values.duration, 10)
};

const resultsDir = join(BENCH_DIR, "results", `${new Date().toISOString().replace(/[:.]/g, "-")}-${options.label}`);
mkdirSync(resultsDir, { recursive: true });

requireEula(RUN_DIR);
if (options.template) {
    copyTemplateWorld(RUN_DIR, options.template, options.world);
}
setServerProperties(RUN_DIR, { "level-name": options.world, "level-seed": options.seed, "view-distance": String(options.viewDistance), "online-mode": "false", "max-players": String(Math.max(20, options.bots + 5)), "server-port": String(SERVER_PORT) });
applyProfile(RUN_DIR, options.profileFile);

const hostBefore = hostState();
const jcmd = locateJcmd();
const stalePid = listeningPid(SERVER_PORT);
if (stalePid) {
    throw new Error(`port ${SERVER_PORT} is already used by pid ${stalePid}, stop that server before benchmarking`);
}
const server = new DevServer(REPO_ROOT, join(resultsDir, "server.log"), options.runtime, SERVER_PORT);
process.on("exit", () => server.killIfRunning());
server.start();
await server.waitFor(/Done \(/, 600000);
const serverPid = server.resolveJvmPid();

const linenStatus = server.waitFor(/Linen features (\d+) applied of (\d+)/, 10000);
server.command("perf status");
const [, applied, total] = await linenStatus;

const swarm = new BotSwarm({ host: "localhost", port: SERVER_PORT, version: MINECRAFT_VERSION, prefix: options.prefix, count: options.bots, mode: options.mode, viewDistance: options.viewDistance, roamRadius: options.roamRadius });
const swarmStart = Date.now();
await swarm.connect();
const joined = await swarm.waitUntilJoined(Math.max(60000, options.bots * 1000));
if (options.groups > 1) {
    await spreadIntoGroups(server, swarm, options);
}
await delay(options.warmupSeconds * 1000);

const recordingFile = join(resultsDir, "server.jfr");
const recordingSeconds = Math.min(60, options.samples * options.intervalSeconds);
startRecording(jcmd, serverPid, recordingFile, recordingSeconds);
const firstGameTime = await sampleGameTime(server);
const tickSamples = [];
const sampleTimes = [];
for (let sample = 0; sample < options.samples; sample++) {
    sampleTimes.push(Date.now());
    tickSamples.push(await sampleTickQuery(server));
    await delay(options.intervalSeconds * 1000);
}
const lastGameTime = await sampleGameTime(server);
const tps = ticksPerSecond(firstGameTime, lastGameTime);
const heapUsedMb = heapUsedAfterFullGcMb(jcmd, serverPid);

const remaining = options.durationSeconds * 1000 - (Date.now() - swarmStart);
if (remaining > 0) {
    await delay(remaining);
}
await swarm.disconnect();
await delay(SETTLE_BEFORE_STOP_MS);
const { code: exitCode, stoppedCleanly } = await server.stop(120000, jcmd, join(resultsDir, "stop-threads.txt"));
const hostAfter = hostState();
const serverThreadCores = threadCoresUsed(join(dirname(jcmd), "jfr"), recordingFile, "Server thread");

const problems = [...samplingProblems(tickSamples, sampleTimes, options.bots, options.intervalSeconds * 1000), ...[hostBefore, hostAfter].filter(onBattery).map(state => `ran on battery power at ${state.at}`)];
const uuids = new Set(Array.from({ length: options.bots }, (_, index) => offlineUuid(`${options.prefix}${index}`)));
const result = {
    label: options.label,
    profile: options.profileFile,
    runtime: options.runtime,
    world: options.world,
    template: options.template,
    seed: options.seed,
    mode: options.mode,
    groups: options.groups,
    groupDistance: options.groupDistance,
    viewDistance: options.viewDistance,
    finishedAt: new Date().toISOString(),
    valid: problems.length === 0,
    problems,
    linen: { applied: Number(applied), total: Number(total) },
    bots: { requested: options.bots, joined, errors: swarm.errors },
    tick: { mean: summarize(tickSamples), tps, serverThreadCores, samples: tickSamples },
    heapUsedAfterFullGcMb: heapUsedMb,
    advancements: advancementFileStats(join(RUN_DIR, options.world), uuids),
    regionGrowthBytes: options.template ? regionBytes(join(RUN_DIR, options.world)) - regionBytes(join(RUN_DIR, options.template)) : null,
    host: { before: hostBefore, after: hostAfter },
    serverExitCode: exitCode,
    stoppedCleanly
};
writeFileSync(join(resultsDir, "result.json"), `${JSON.stringify(result, null, 2)}\n`);
console.log(JSON.stringify({ resultsDir, valid: result.valid, problems, linen: result.linen, joined, tps, serverThreadCores, tick: result.tick.mean, heapUsedAfterFullGcMb: heapUsedMb, advancements: result.advancements, errors: swarm.errors.length }, null, 2));
process.exit(0);

async function spreadIntoGroups(server, swarm, options) {
    for (let index = 0; index < options.bots; index++) {
        const [x, z] = groupHome(index % options.groups, options);
        await spreadOnLand(server, x, z, `${options.prefix}${index}`);
    }
    await delay(5000);
    swarm.rehome();
}

async function spreadOnLand(server, x, z, name) {
    for (const range of [8, 64, 256, 1024]) {
        const outcome = server.waitFor(/Spread \d+ player|Could not spread/, 120000);
        server.command(`spreadplayers ${x} ${z} 0 ${range} false ${name}`);
        const [line] = await outcome;
        if (line.startsWith("Spread")) {
            return;
        }
    }
    throw new Error(`could not place ${name} near ${x} ${z}`);
}

function groupHome(group, options) {
    const angle = (2 * Math.PI * group) / options.groups;
    return [Math.round(Math.cos(angle) * options.groupDistance), Math.round(Math.sin(angle) * options.groupDistance)];
}

function onBattery(state) {
    return state.power?.includes("Battery Power") ?? false;
}

function worldName(value) {
    return value.replace(/[^A-Za-z0-9_-]/g, "");
}

function locateJcmd() {
    if (process.env.LINEN_BENCH_JCMD) {
        return process.env.LINEN_BENCH_JCMD;
    }
    if (process.platform === "darwin") {
        const javaHome = execFileSync("/usr/libexec/java_home", ["-v", "25"], { encoding: "utf8" }).trim();
        return join(javaHome, "bin", "jcmd");
    }
    return "jcmd";
}
