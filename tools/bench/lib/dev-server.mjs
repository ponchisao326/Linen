import { spawn, execFileSync } from "node:child_process";
import { appendFileSync, createWriteStream } from "node:fs";
import { createInterface } from "node:readline";

const STOP_DUMP_DELAY_MS = 30000;
const JCMD_TIMEOUT_MS = 30000;

export class DevServer {
    constructor(repoRoot, logFile, runtime, port) {
        this.repoRoot = repoRoot;
        this.logFile = logFile;
        this.runtime = runtime;
        this.port = port;
        this.lines = [];
        this.waiters = [];
    }

    start() {
        this.process = spawn("./gradlew", ["--no-daemon", "-q", "runServer", `-PlinenDevRuntime=${this.runtime}`], { cwd: this.repoRoot, stdio: ["pipe", "pipe", "pipe"] });
        const log = createWriteStream(this.logFile);
        for (const stream of [this.process.stdout, this.process.stderr]) {
            stream.pipe(log, { end: false });
            createInterface({ input: stream }).on("line", line => this.onLine(stripAnsi(line)));
        }
        this.exited = new Promise(resolve => this.process.on("exit", code => resolve(code)));
    }

    onLine(line) {
        this.lines.push(line);
        this.waiters = this.waiters.filter(waiter => !waiter.tryResolve(line));
    }

    waitFor(pattern, timeoutMs) {
        return new Promise((resolve, reject) => {
            const timer = setTimeout(() => reject(new Error(`timed out waiting for ${pattern}`)), timeoutMs);
            const waiter = {
                tryResolve: line => {
                    const match = line.match(pattern);
                    if (!match) {
                        return false;
                    }
                    clearTimeout(timer);
                    resolve(match);
                    return true;
                }
            };
            this.waiters.push(waiter);
        });
    }

    command(text) {
        this.process.stdin.write(`${text}\n`);
    }

    resolveJvmPid() {
        this.jvmPid = listeningPid(this.port);
        if (!this.jvmPid) {
            throw new Error(`no process listens on port ${this.port} after the server started`);
        }
        return this.jvmPid;
    }

    async stop(timeoutMs, jcmd, threadDumpFile) {
        this.command("stop");
        const dumpTimer = setTimeout(() => this.dumpThreads(jcmd, threadDumpFile), STOP_DUMP_DELAY_MS);
        const killTimer = setTimeout(() => {
            this.killedAfterTimeout = true;
            this.dumpThreads(jcmd, threadDumpFile);
            this.killIfRunning();
        }, timeoutMs);
        const code = await this.exited;
        clearTimeout(dumpTimer);
        clearTimeout(killTimer);
        const hung = this.killedAfterTimeout || isAlive(this.jvmPid);
        if (isAlive(this.jvmPid)) {
            this.dumpThreads(jcmd, threadDumpFile);
            signal(this.jvmPid, "SIGKILL");
        }
        return { code, stoppedCleanly: !hung && code === 0 };
    }

    dumpThreads(jcmd, file) {
        if (!isAlive(this.jvmPid)) {
            return;
        }
        try {
            appendFileSync(file, execFileSync(jcmd, [String(this.jvmPid), "Thread.print"], { encoding: "utf8", timeout: JCMD_TIMEOUT_MS }));
        } catch (error) {
            appendFileSync(file, `thread dump failed ${error.message}\n`);
        }
    }

    killIfRunning() {
        signal(this.jvmPid, "SIGKILL");
        if (this.process && this.process.exitCode === null) {
            this.process.kill("SIGKILL");
        }
    }
}

export function listeningPid(port) {
    try {
        const output = execFileSync("lsof", ["-nP", `-iTCP:${port}`, "-sTCP:LISTEN", "-t"], { encoding: "utf8", timeout: JCMD_TIMEOUT_MS });
        const pid = Number.parseInt(output.trim().split("\n")[0], 10);
        return Number.isNaN(pid) ? null : pid;
    } catch {
        return null;
    }
}

function signal(pid, name) {
    if (!pid) {
        return;
    }
    try {
        process.kill(pid, name);
    } catch {
    }
}

function isAlive(pid) {
    if (!pid) {
        return false;
    }
    try {
        process.kill(pid, 0);
        return true;
    } catch {
        return false;
    }
}

function stripAnsi(line) {
    return line.replace(/\u001b\[[0-9;]*m/g, "");
}
