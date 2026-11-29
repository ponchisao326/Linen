import mineflayer from "mineflayer";

const JOIN_INTERVAL_MS = 250;
const JUMP_INTERVAL_MS = 2500;
const ROAM_TURN_INTERVAL_MS = 3000;

export class BotSwarm {
    constructor(options) {
        this.options = options;
        this.bots = [];
        this.joined = 0;
        this.errors = [];
    }

    async connect() {
        for (let index = 0; index < this.options.count; index++) {
            this.bots.push(this.createBot(index));
            await delay(JOIN_INTERVAL_MS);
        }
    }

    createBot(index) {
        const bot = mineflayer.createBot({
            host: this.options.host,
            port: this.options.port,
            username: `${this.options.prefix}${index}`,
            auth: "offline",
            version: this.options.version,
            viewDistance: this.options.viewDistance,
            hideErrors: true
        });
        bot.once("spawn", () => {
            this.joined++;
            this.startMoving(bot, index);
        });
        bot.on("error", error => this.errors.push(`${bot.username} ${error.message}`));
        bot.on("kicked", reason => this.errors.push(`${bot.username} kicked ${JSON.stringify(reason)}`));
        return bot;
    }

    startMoving(bot, index) {
        const random = seededRandom(index + 1);
        const heading = (2 * Math.PI * index) / this.options.count;
        bot.look(heading, 0, true);
        bot.setControlState("forward", true);
        bot.setControlState("sprint", this.options.mode === "explore");
        bot.timers = [setInterval(() => jump(bot), JUMP_INTERVAL_MS)];
        if (this.options.mode === "roam") {
            bot.home = bot.entity.position.clone();
            bot.timers.push(setInterval(() => roam(bot, bot.home, random, this.options.roamRadius), ROAM_TURN_INTERVAL_MS));
        }
    }

    rehome() {
        for (const bot of this.bots) {
            if (bot.entity) {
                bot.home = bot.entity.position.clone();
            }
        }
    }

    async waitUntilJoined(timeoutMs) {
        const deadline = Date.now() + timeoutMs;
        while (this.joined < this.options.count && Date.now() < deadline) {
            await delay(500);
        }
        return this.joined;
    }

    async disconnect() {
        for (const bot of this.bots) {
            (bot.timers ?? []).forEach(timer => clearInterval(timer));
            bot.quit();
        }
        await delay(3000);
    }
}

function jump(bot) {
    bot.setControlState("jump", true);
    setTimeout(() => bot.setControlState("jump", false), 300);
}

function roam(bot, home, random, radius) {
    if (!bot.entity) {
        return;
    }
    const position = bot.entity.position;
    const towardHome = Math.atan2(-(home.x - position.x), -(home.z - position.z));
    const tooFar = position.distanceTo(home) > radius;
    bot.look(tooFar ? towardHome : random() * 2 * Math.PI, 0, true);
}

function seededRandom(seed) {
    let state = seed >>> 0;
    return () => {
        state = (state * 1664525 + 1013904223) >>> 0;
        return state / 4294967296;
    };
}

export function delay(milliseconds) {
    return new Promise(resolve => setTimeout(resolve, milliseconds));
}
