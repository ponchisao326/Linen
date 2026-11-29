import { copyFileSync, cpSync, existsSync, mkdirSync, readdirSync, readFileSync, rmSync, statSync, writeFileSync } from "node:fs";
import { join, relative, sep } from "node:path";

const COPY_MARKER = ".linen-bench-copy";
const PLAYER_STATE = new Set(["playerdata", "advancements", "stats", "session.lock"]);

export function copyTemplateWorld(runDir, template, target) {
    const source = join(runDir, template);
    const destination = join(runDir, target);
    if (!existsSync(join(source, "level.dat"))) {
        throw new Error(`template world ${source} has no level.dat`);
    }
    if (existsSync(destination)) {
        if (!existsSync(join(destination, COPY_MARKER))) {
            throw new Error(`${destination} exists and was not created by the bench`);
        }
        rmSync(destination, { recursive: true });
    }
    cpSync(source, destination, { recursive: true, filter: path => !PLAYER_STATE.has(relative(source, path).split(sep)[0]) });
    writeFileSync(join(destination, COPY_MARKER), template);
}

export function regionBytes(worldDir) {
    const directory = join(worldDir, "region");
    if (!existsSync(directory)) {
        return 0;
    }
    return readdirSync(directory).reduce((sum, name) => sum + statSync(join(directory, name)).size, 0);
}

export function applyProfile(runDir, profileFile) {
    mkdirSync(join(runDir, "config"), { recursive: true });
    copyFileSync(profileFile, join(runDir, "config", "linen.yml"));
}

export function setServerProperties(runDir, overrides) {
    const file = join(runDir, "server.properties");
    const lines = existsSync(file) ? readFileSync(file, "utf8").split("\n") : [];
    const pending = new Map(Object.entries(overrides));
    const updated = lines.map(line => {
        const key = line.split("=")[0];
        if (!pending.has(key)) {
            return line;
        }
        const value = pending.get(key);
        pending.delete(key);
        return `${key}=${value}`;
    });
    for (const [key, value] of pending) {
        updated.push(`${key}=${value}`);
    }
    writeFileSync(file, updated.join("\n"));
}

export function requireEula(runDir) {
    const file = join(runDir, "eula.txt");
    if (!existsSync(file) || !readFileSync(file, "utf8").includes("eula=true")) {
        throw new Error(`accept the Minecraft EULA in ${file} before benchmarking`);
    }
}
