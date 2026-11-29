import mineflayer from "mineflayer";

const JOIN_INTERVAL_MS = 400;
const JUMP_INTERVAL_MS = 2500;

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
            hideErrors: true
        });
        bot.once("spawn", () => {
            this.joined++;
            this.walk(bot, index);
        });
        bot.on("error", error => this.errors.push(`${bot.username} ${error.message}`));
        bot.on("kicked", reason => this.errors.push(`${bot.username} kicked ${JSON.stringify(reason)}`));
        return bot;
    }

    walk(bot, index) {
        const yaw = (2 * Math.PI * index) / this.options.count;
        bot.look(yaw, 0, true);
        bot.setControlState("forward", true);
        bot.setControlState("sprint", true);
        bot.jumpTimer = setInterval(() => {
            bot.setControlState("jump", true);
            setTimeout(() => bot.setControlState("jump", false), 300);
        }, JUMP_INTERVAL_MS);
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
            clearInterval(bot.jumpTimer);
            bot.quit();
        }
        await delay(3000);
    }
}

export function delay(milliseconds) {
    return new Promise(resolve => setTimeout(resolve, milliseconds));
}
