import { copyFileSync, existsSync, mkdirSync, readFileSync, writeFileSync } from "node:fs";
import { join } from "node:path";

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
