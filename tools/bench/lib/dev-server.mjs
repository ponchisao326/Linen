import { spawn, execFileSync } from "node:child_process";
import { createWriteStream } from "node:fs";
import { createInterface } from "node:readline";

const DEV_LAUNCH_MAIN = /devlaunchinjector|KnotServer/i;

export class DevServer {
    constructor(repoRoot, logFile, runtime) {
        this.repoRoot = repoRoot;
        this.logFile = logFile;
        this.runtime = runtime;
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

    async stop(timeoutMs) {
        this.command("stop");
        const timer = setTimeout(() => this.process.kill("SIGTERM"), timeoutMs);
        const code = await this.exited;
        clearTimeout(timer);
        return code;
    }

    killIfRunning(jcmd) {
        if (!this.process || this.process.exitCode !== null) {
            return;
        }
        try {
            process.kill(this.findJvmPid(jcmd), "SIGKILL");
        } catch {
        }
        this.process.kill("SIGKILL");
    }

    findJvmPid(jcmd) {
        const listing = execFileSync(jcmd, ["-l"], { encoding: "utf8" });
        const entry = listing.split("\n").find(line => DEV_LAUNCH_MAIN.test(line));
        if (!entry) {
            throw new Error("dev server JVM not found in jcmd -l");
        }
        return Number.parseInt(entry.trim().split(/\s+/)[0], 10);
    }
}

function stripAnsi(line) {
    return line.replace(/\u001b\[[0-9;]*m/g, "");
}
