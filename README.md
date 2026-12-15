# Linen

A 1.21.1 Fabric mod that ports Paper's server-side optimizations as modular Mixins, cutting RAM and MSPT while keeping fabric-api and mod compatibility intact. Vanilla-changing tweaks ship as opt-in toggles.

> [!IMPORTANT]
> **Disclaimer: AI-assisted project.** I developed Linen with the help of **Claude Opus 5.5** (Anthropic). I set the architecture, the design patterns, the optimization vectors to pursue, the compatibility rules and the code conventions. Claude Opus 5.5 helped me analyse the Paper, Spigot, Folia and Moonrise sources, implement the ports, write the tests and build the benchmark tooling.

## What Linen is

Fabric has no server code of its own to fork, so the "Paper for Fabric" idea becomes a regular server-side mod:

- Each Paper optimization is ported as a small, self-contained **feature**: a Mixin adapter plus a plain logic class.
- **Parity features** do not change vanilla behaviour and are on by default.
- **Behaviour features** change gameplay and are off until you switch them on.
- A feature turns itself off when a mod that already does the same job is loaded, such as Moonrise or Lithium, and features that need a mod stay off without it.
- fabric-api events, attachments and APIs keep working. Where Moonrise replaces vanilla systems, Linen re-adds the fabric-api hooks Moonrise would otherwise skip.

Linen is **server only**. It does nothing on a client.

## Requirements

- Minecraft **1.21.1**, dedicated server
- Fabric Loader **0.16** or newer (developed on 0.20.1)
- fabric-api for 1.21.1 (developed on 0.116.18)
- Java **21** or newer

## Installation

Drop `linen-<version>.jar` into the server's `mods` folder. That single jar contains every Linen module as a nested jar.

**Recommended setup:** Linen together with [Moonrise](https://github.com/Tuinity/Moonrise), Paper's chunk system for Fabric. Lithium and FerriteCore can be added on top. Where Lithium already covers an optimization, Linen turns its own version off.

## Benchmark summary

These numbers come from Linen's own bench (`tools/bench`), on one machine:

- 100 headless bots, connected from the same machine as the server.
- Bots split into 10 groups about 630 blocks apart, roaming around their group's home.
- View distance 8.
- Every run starts from a copy of the same pregenerated, seeded world.
- 2 rounds per variant, with the variant order reversed on the second round. The Vanilla, Linen, Moonrise and Moonrise + Linen rows average 4, 4, 7 and 4 runs, the two Paper's default toggles rows average 5 and 2 runs, and the Lithium and FerriteCore row comes from an earlier Linen build. "Paper's default toggles" turns on the behaviour features Paper enables out of the box (`tools/bench/profiles/linen-paper.yml`).

| Setup | TPS | Server thread CPU (cores) | MSPT avg |
|---|---|---|---|
| Vanilla Fabric | 12.8 | 0.96 | 39.7 |
| Linen | 18.4 | 0.96 | 44.4 |
| Linen with Paper's default toggles | 19.0 | 0.95 | 41.9 |
| Moonrise | 20.0 | 0.69 | 35.7 |
| Moonrise + Linen | 20.0 | 0.69 | 35.6 |
| Moonrise + Linen with Paper's default toggles | 20.0 | 0.71 | 35.6 |
| Moonrise + Lithium + FerriteCore + Linen | 20.0 | 0.70 | 34.5 |

Tested on:

- MacBook Pro (Mac17,9), Apple M5 Pro with 15 cores (5 Super and 10 Performance), 48 GB memory, macOS 27.0 (26A428), on AC power.
- Server JVM: Eclipse Adoptium Temurin 25.0.4.1, G1 GC, 12 GB maximum heap.

How to read this:

- **Vanilla saturates.** With 100 spread-out players its server thread maxes out and the server falls to about 13 TPS.
- **Linen alone recovers about 45 % throughput.** It runs at 18 TPS on the same CPU. Its MSPT looks higher only because it runs more ticks and loads more terrain.
- **Linen with Moonrise holds 20 TPS with roughly 30 % of the server thread to spare.**
- **MSPT is not a fair comparison here.** `tick query` leaves out the packet handling done between ticks, so TPS and server-thread CPU are the reliable metrics. With all bots crowded in one spot every setup measures the same, because every player tracks every entity.

## Features

Parity features (default **on**) keep vanilla results. Behaviour features (default **off**) change gameplay or data handling and are opt-in.

### Entities

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `entities.villager-bed-distance` | on | Paper 0298 | No sync chunk loads when villagers look for beds |
| `entities.passenger-shortcuts` | on | Paper 0575 | Off with Moonrise |
| `entities.indexed-player-lookup` | on | Paper 0304 | `getPlayerByUUID` through an exact index |
| `entities.wanted-item-sensor` | on | Paper 1003 | Item sensor filters before sorting |
| `entities.streamless-gate-behavior` | on | Paper 1003 | Off with Lithium |
| `entities.direct-line-of-sight` | on | Paper 0986 | Off with Moonrise |
| `entities.nearest-entity-distance-first` | on | Paper unapplied 1036 | Same winner, fewer target tests |
| `entities.explosion-exposure-once` | on | Paper 0981 | One exposure raycast per entity and explosion. Off with Moonrise |
| `entities.explosion-exposure-cache` | off | Paper 0043 | Reuses exposure across explosions in a tick. Off with Moonrise |
| `entities.nearby-player-index` | on | Paper unapplied 1036 | Nearest player lookups and player sensors read a chunk keyed player index |
| `entities.poi-search` | on | Paper 1011 | POI searches without streams, in vanilla order. Off with Moonrise or Lithium |
| `entities.poi-search-skip-unread-columns` | off | Paper 1011 | With the POI search above, searches skip chunk columns whose POI data was never read from disk. Off with Moonrise or Lithium |
| `entities.poi-search-portal-no-full-load` | off | Paper 1011 | With the POI search above, portal searches check blocks without fully loading their chunks and ignore chunks that are not fully generated. Off with Moonrise or Lithium |
| `entities.activation-range` | off | Spigot 0011 | Entities outside per-category ranges such as `animals-range` tick only partly, with periodic wake-ups. Mod entities are exempt by default. Off with ServerCore |
| `entities.async-pathfinding` | off | Leaf 0040 | Computes simple ground mob paths on worker threads. The server thread computes a path itself if it is not ready within `max-wait-millis` |
| `entities.goal-flag-mask` | on | Paper 0998 | Goal selector flag checks through bit masks |
| `entities.streamless-gossips` | on | Paper 1003 | Villager gossip without streams, in vanilla order |

### Network

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `network.skip-closed-channel-decode` | on | Paper 0389 | |
| `network.clear-pending-actions` | on | Spigot 0068 | |
| `network.fast-varints` | on | Paper 0896 | Off with Krypton, which already rewrites the same VarInt methods |
| `network.authenticator-pool` | on | Paper 0110 | Virtual threads instead of one thread per login |
| `network.non-blocking-disconnect` | on | Paper 1067 | |
| `network.queued-connection-add` | on | Paper 0102 | Netty threads never wait on the tick lock |
| `network.map-decoration-dirty-check` | on | Paper 0985 | Framed maps stop rewriting themselves |
| `network.entity-tracking-range` | off | Spigot 0013, Paper 0309 | Per-category distance in blocks at which entities are sent to players, such as `players` (128) and `animals` (96). Also applies under Moonrise |
| `network.tracked-item-frame-maps` | off | Paper 0827 | Maps in item frames update only for players tracking the frame |
| `network.packet-limiter` | off | Paper 0612 | Kicks players above `all-max-packet-rate` packets per second over `all-interval` seconds (500 and 7) and drops recipe placement spam |
| `network.lag-compensation` | off | Paper 1026 | Block breaking and eating keep real-time speed when the server lags, switchable with `block-breaking` and `eating` |

### Ticks, IO, memory and misc

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `ticks.profile-lookup-executor` | on | Paper 0135 | |
| `ticks.batched-block-entity-removal` | on | Paper 0158 | |
| `ticks.farmland-water-lookup` | on | Paper 0608 | |
| `ticks.redstone-torch-ring-list` | on | Paper 0099 | |
| `ticks.hopper-transfer-prediction` | on | Paper 0999 | Skips hopper transfers vanilla would reject, without copying the stack. Off with Lithium |
| `ticks.scheduled-tick-limits` | off | Paper 0938 | `max-block-ticks` and `max-fluid-ticks` cap scheduled ticks per level tick (vanilla 65536) |
| `ticks.random-tick-rates` | off | Paper 0084 | Grass spread and farmland act on one in `grass-spread`, `wet-farmland` or `dry-farmland` random ticks (vanilla 1, 0 stops them) |
| `ticks.mob-spawner-tick-rate` | off | Paper 0047 | Spawners run every `rate` ticks while their delay counts down (vanilla 1). Below 1 stops them |
| `ticks.hopper-customisations` | off | Spigot 0014 | `ticks-per-transfer` (vanilla 8) and `ticks-per-check` (vanilla 1) set hopper cooldowns. Off with Lithium |
| `ticks.hopper-cooldown-when-full` | off | Paper 0999 | Hoppers cool down after a push or pull fails on a full container instead of retrying every tick. Off with Lithium |
| `ticks.hopper-ignore-occluding-blocks` | off | Paper 0999 | Hoppers skip the search for container entities such as chest minecarts inside solid blocks. Off with Lithium |
| `ticks.hopper-amount` | off | Spigot 0014 | Hoppers move `items-per-transfer` items per transfer (vanilla 1). Off with Lithium |
| `ticks.hopper-sleep` | off | Linen | An empty hopper whose last check moved nothing sleeps until a block, block entity or item change at its own or its source position, or an item or container entity near its intake, wakes it; while asleep it keeps its cooldown bookkeeping but skips the transfer check. Sleeps only under empty chests, trapped chests, barrels, shulker boxes, dispensers, droppers and hoppers, or under a block with no block entity. Off with Lithium |
| `io.compact-advancements` | on | Paper 1057 | |
| `io.async-usercache-save` | on | Paper 0097 | |
| `io.incremental-player-autosave` | off | Paper 1030 | Saves players a few per tick instead of all at once |
| `io.incremental-chunk-autosave` | off | Paper 1030 | Needs Moonrise. Drops the full chunk sweep from the 5-minute autosave |
| `io.disable-stats-saving` | off | Spigot 0029 | Player statistics are never written to disk |
| `io.usercache-size` | off | Spigot 0047 | `entries` caps how many profiles `usercache.json` keeps (vanilla 1000) |
| `io.usercache-save-on-stop` | off | Spigot 0049 | `usercache.json` is written only when the server stops |
| `io.disable-advancement-saving` | off | Spigot 0069 | Player advancement progress is never written to disk |
| `io.disable-advancements` | off | Spigot 0069 | `recipes`, `vanilla` or `all` stop recipe, vanilla or all advancements from loading |
| `io.disable-player-saving` | off | Spigot 0073 | Player data such as inventories and positions is never written and is lost on quit or restart |
| `io.async-saved-data` | off | Paper 1028 | Autosaves write world data files such as maps and raids on one background queue. Flushing and stop saves wait for it |
| `io.region-file-cache-size` | on | Paper 0081 | `max-open-region-files` sets how many region files stay open (vanilla 256). Also applies under Moonrise |
| `memory.release-crash-reserve` | on | Paper 0940 | About 16 MB less idle heap |
| `memory.map-holder-cleanup` | on | Spigot 0060 | |
| `memory.bell-entity-release` | on | Paper 0422 | |
| `memory.compact-compound-tag` | on | Paper 0337 | NBT compounds use smaller, right-sized maps. Off with Lithium or ModernFix |
| `memory.advancement-listener-storage` | on | Paper 0388 | Advancement triggers hold no player references, so players who quit early are not leaked |
| `memory.login-failure-cleanup` | on | Linen | Frees a player's advancement and stats entries when joining fails during login |
| `misc.lazy-criterion-context` | on | Paper 0906 | |
| `misc.data-storage-lock` | on | Folia 0003 | Locks the world data cache and saves it from a snapshot, so off-thread chunk upgrades cannot corrupt it |

### World generation and data fixing

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `worldgen.end-island-noise-cache` | on | Paper 0436 | |
| `worldgen.border-structure-search` | on | Paper 0871 | |
| `worldgen.far-write-warn-once` | on | Paper 0681 | |
| `worldgen.structure-block-entity-deadlock` | on | Paper 0688 | Fix for MC-246262 |
| `worldgen.swamp-hut-cat-deadlock` | on | Paper 0675 | Fix for a deadlock when swamp hut cats spawn during generation |
| `worldgen.treasure-map-seed-biomes` | off | Paper 0363 | Treasure maps draw their water outline from the seed instead of loading chunks. Coastline pixels can differ from vanilla, which smooths biome borders |
| `datafix.data-converter` | off | Paper 0982 | Uses Spottedleaf's DataConverter instead of DFU for chunk, entity, POI, player and structure data. Stays on DFU if a mod changes data fixers |

### Chunk loading

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `chunkload.strict-has-chunk` | off | Paper 0559 | Chunk presence checks count only chunks that are already fully loaded. Does nothing under Moonrise |
| `chunkload.dynamic-listener-no-sync-load` | off | Paper 0717 | Entity game event listeners, such as a warden's, register only in loaded chunks |
| `chunkload.remove-block-goal-no-load` | off | Paper 0245 | Mob goals that seek a block, such as zombies going for turtle eggs, skip unloaded chunks |
| `chunkload.enderman-no-load` | off | Paper 0245 | Endermen do not pick up or place blocks in unloaded chunks |
| `chunkload.lodestone-assume-loaded` | off | Paper 0245 | Lodestone compasses keep their target while its chunk is unloaded |
| `chunkload.clip-miss-unloaded` | off | Paper 0245 | Raycasts stop with a miss at the first block in an unloaded chunk |
| `chunkload.spawn-require-loaded-in-border` | off | Paper 0246 | Natural spawning skips positions outside the world border or in unloaded chunks |
| `chunkload.fluid-no-load` | off | Paper 0250 | Flowing fluids neither read nor spread into neighbours in unloaded chunks |
| `chunkload.prevent-moving-into-unloaded-chunks` | off | Paper 0258 | Player and vehicle moves that reach into unloaded chunks are sent back |
| `chunkload.no-dig-unloaded` | off | Paper 0265 | Digging in unloaded chunks is ignored |
| `chunkload.double-chest-no-load` | off | Paper 0303 | Hoppers and comparators treat a double chest as single when its other half is unloaded |
| `chunkload.bee-hive-no-load` | off | Paper 0330 | Bees ignore hives in unloaded chunks |
| `chunkload.vex-no-load` | off | Paper 0330 | Vexes do not pick move targets in unloaded chunks |
| `chunkload.skip-spawn-adjust-on-login` | on | Paper 0334 | Returning and respawning players skip a redundant spawn search. New players still get one |
| `chunkload.maps-no-load` | off | Paper 0362 | Maps only draw columns from chunks that are already loaded |
| `chunkload.drop-game-events-from-unloaded` | off | Paper 0807 | Game events emitted from unloaded chunks are dropped |
| `chunkload.supporting-block-no-load` | off | Paper 0831 | Entities ignore a supporting block whose chunk is not loaded |

### Spawning

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `spawning.per-dimension-distances` | off | Spigot 0007 | View and simulation distance per dimension, such as `nether-view-distance`. 0 keeps the server.properties value |
| `spawning.mob-spawn-range` | off | Spigot 0009 | Mobs spawn only in chunks within `chunks` of a player (vanilla 8), never beyond the view distance |
| `spawning.per-player-mob-caps` | off | Paper 0991 | Each player's nearby mob count decides spawning, replacing the world-wide cap |
| `spawning.async-mob-spawning` | off | Pufferfish via Leaf 0007 | Counts mobs for the spawn caps on a worker from a snapshot of the previous tick. Off with C2ME |

### Limits

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `limits.chunk-entity-limit` | off | Paper 1000 | Caps how many experience orbs, snowballs, ender pearls, arrows and fireballs a chunk saves and loads. Unlimited until set |
| `limits.entity-collision-cap` | off | Paper 0126 | Each living entity pushes at most `max-entity-collisions` entities per tick (default 8) |
| `limits.tnt-tick-limit` | off | Spigot 0063 | At most `max-tnt-per-tick` primed TNT tick per level tick (default 100) |
| `limits.armor-stand-no-tick` | off | Paper 0217 | Armor stands stop ticking, apart from equipment updates |
| `limits.item-despawn` | off | Spigot 0010, Paper 0308 | `item-despawn-rate` sets how long dropped items last in ticks (vanilla 6000). `per-item-rates` adds rates per item, such as cobblestone |
| `limits.arrow-despawn` | off | Spigot 0022 | `arrow-despawn-rate` sets how long stuck arrows last in ticks (vanilla 1200), with an optional `trident-despawn-rate` |
| `limits.pickup-arrow-despawn` | off | Paper 0071 | Separate despawn times for arrows players cannot pick up and arrows shot in creative |

### Threading

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `threading.thread-checks` | off | Folia 0003, Paper 0597 | Logs world access off the server thread, such as block changes, chunk loads and entity adds, once per call site every `report-interval-seconds` |
| `threading.tick-watchdog` | on | Folia 0019, Paper 0226 | Logs a server thread dump when no tick finishes for `early-warning-delay` ms (10000), then every `early-warning-every` ms. Never stops the server |
| `threading.tick-statistics` | on | Folia 0003 | `/perf tps` shows TPS, MSPT and load over windows from 5 seconds to 15 minutes |

### Natives

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `natives.velocity-compression` | on | Paper 0996 | Packet compression through Velocity's native libdeflate. Vanilla when no native loads. Off with Krypton |
| `natives.velocity-cipher` | on | Paper 0996 | Packet encryption through Velocity's native cipher. Vanilla when no native loads. Off with Krypton |

### Common

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `common.startup-advisor` | on | Linen, Paper 0014 | Logs JVM, garbage collector, thread pool and `sync-chunk-writes` advice at start. `servers-per-host` splits the cores between servers on one machine. When the server sets no log4j config, it writes `config/linen-log4j2.xml` and recommends it for asynchronous logging |

### Moonrise compatibility (only when Moonrise is loaded)

| Feature | Default | Purpose |
|---|---|---|
| `moonrise.chunk-level-events` | on | Fires fabric-api `CHUNK_LEVEL_TYPE_CHANGE` under Moonrise's chunk system |
| `moonrise.attachment-initial-sync` | on | Keeps fabric-api chunk attachment syncing when Moonrise sends chunks |
| `moonrise.vanilla-unload-delay` | on | Uses the vanilla player chunk unload delay by default |

## Configuration

Linen writes `config/linen.yml` on first start:

```yaml
safe-mode: false
features:
  entities:
    direct-line-of-sight:
      apply: auto
  io:
    incremental-player-autosave:
      apply: on
```

- `apply` takes three values:
  - `auto`: parity features on, behaviour features off, and off when a mod that conflicts is loaded.
  - `on`: forces the feature on.
  - `off`: forces it off.
- Some features take settings next to `apply`, for example the activation ranges under `entities.activation-range` or `servers-per-host` under `common.startup-advisor`. Linen writes every setting with its default value on first start.
- `safe-mode: true` turns every feature off, so the server runs vanilla code paths.
- Player-facing texts live in `config/linen-messages.yml`, with `&` color codes.

Admin command (permission level 4):

- `/perf status` lists every feature, whether it is applied, and why.
- `/perf tps` shows TPS and MSPT (average, median, p95, p99 and max) of the server thread over windows from 5 seconds to 15 minutes, with how busy the thread was and its CPU time per tick.
- `/perf reload` re-reads both files. Messages and feature settings update at once, and the command reports how many settings changed. Turning a feature on or off takes effect after a restart, and the command reports how many would change.

Startup diagnostics:

- At start Linen logs advice about JVM and server settings, such as the GC, `max.bg.threads`, Netty threads and `sync-chunk-writes`.
- When several servers share one machine, set `servers-per-host` under `common.startup-advisor`. The thread pool advice then sizes each server for its share of the cores and adds GC thread counts.
- When the server sets no log4j config, Linen writes `config/linen-log4j2.xml`, vanilla's logging behind an async appender as in Paper patch 0014, and recommends starting with `-Dlog4j.configurationFile=config/linen-log4j2.xml`.
- `-Dlinen.debug=true` force-loads every class Linen's mixins target, to prove all of Linen's injections apply. It logs each class that fails to load and keeps the server running. It also checks the player index against vanilla while the server runs.

## Scheduler API for mods

`linen-scheduler` gives other mods a Folia style scheduler through `com.victorgponce.linen.api.scheduler.LinenSchedulers`. Mods that use it depend on the `linen-scheduler` mod id.

- `global()` runs tasks on the server thread at the end of a server tick.
- `region()` runs tasks for a level and a chunk or block position. Linen ticks every level on the server thread, so these run there too. Tasks for a level that unloads are cancelled.
- `entity(entity)` runs tasks that receive the entity. Tasks follow the entity across dimension changes and respawns, pause while it is unloaded, and call the optional `retired` callback when it is removed.
- `async()` runs tasks on virtual threads, with delays and periods given as `Duration`.

Delays and periods for the first three are in ticks. Tasks can be scheduled from any thread, and every call returns a `ScheduledTask` that can be cancelled. Tasks due in the same tick run global first, then region, then entity, each in scheduling order. Pending tasks are dropped without callbacks when the server stops.

## Building from source

```bash
./gradlew build
```

- Gradle runs on a JDK 25 toolchain (`gradle/gradle-daemon-jvm.properties`). The mod itself targets Java 21 bytecode.
- The release jar is `build/libs/linen-<version>.jar`.
- `./gradlew runServer` starts a dev server. `-PlinenDevRuntime=` picks extra mods for it: `none`, `moonrise` (the default), `stack`, or a `+` list such as `moonrise+lithium`.
- Moonrise comes from `mavenLocal`. `tools/moonrise/publish-local.sh <moonrise checkout>` publishes it.
- `python3 -I tools/new_module.py <name> <description>` scaffolds a new feature module.

## Benchmark tooling

`tools/bench` drives a dev server with [mineflayer](https://github.com/PrismarineJS/mineflayer) bots:

```bash
cd tools/bench && npm ci
node series.mjs --rounds 2 \
  --run vanilla:none:vanilla:bench-tpl-spread-vanilla \
  --run linen:none:linen:bench-tpl-spread-vanilla \
  -- --bots 100 --groups 10 --samples 10 --duration 200
```

Each run produces:

- TPS from game time, MSPT percentiles, and server-thread CPU from a JFR recording.
- Heap after a full GC.
- The JFR recording itself, so every run doubles as a profile.

Runs are discarded when bots drop, sampling stalls or the machine runs on battery. Every run starts from a copy of a seeded template world. Moonrise and vanilla save light data differently, so each chunk system gets its own template.

## Project layout

```
linen-common            feature registry, config, YAML, messages, executors, /perf, startup advisor
linen-entities          AI, tracking, raytracing and explosion features
linen-network           Netty and packet features
linen-ticks             block, block entity and lookup features
linen-io                saving features
linen-memory            leak fixes and memory features
linen-misc              everything else
linen-worldgen          world generation features
linen-datafix           DataConverter integration (vendored DataConverter, GPLv3)
linen-chunkload         opt-in guards against synchronous chunk loads
linen-limits            entity, item, arrow and TNT limits
linen-spawning          mob spawning features
linen-threading         thread checks, tick watchdog and /perf tps
linen-scheduler         scheduler API for other mods
linen-natives           Velocity native compression and encryption
linen-moonrise-compat   fabric-api glue for Moonrise
tools/                  benchmark, Moonrise publishing and scaffolding helpers
```

**Design: the "Feature module" pattern.**

- **Feature:** each feature is a `Feature` descriptor (id, Paper origin, kind, conflicting mods, required mods) in a module's catalog.
- **Gate:** a Mixin config plugin asks the `FeatureRegistry` whether to apply each Mixin. The answer follows from the package convention `com.victorgponce.linen.<module>.mixin.<feature>.*`.
- **Thin Mixins:** Mixins only adapt; the logic sits in plain, unit-tested classes.

## Known issues

- **Shutdown hang without Moonrise.** When chunk generation is still in flight as the server stops, vanilla's chunk unload loop can spin forever during "Saving worlds". The bench hit this in some runs with Linen but never with Moonrise, and it is still under investigation. Moonrise replaces that code path.
- **Verification so far.** Parity is checked with unit tests, mixin audits and bot load tests. It has not yet been verified with in-game gameplay tests for every feature.

## License and credits

Linen is licensed under **GPL-3.0-only**.

- **Paper and Spigot.** Linen contains code derived from [Paper](https://github.com/PaperMC/Paper) and Spigot patches, used under GPLv3. Some patch authors also license their work under MIT. Each ported class names its source patch in a one-line header.
- **Moonrise.** [Moonrise](https://github.com/Tuinity/Moonrise) by Spottedleaf is the recommended companion mod. Linen's compatibility module targets it.
- **DataConverter.** [DataConverter](https://github.com/PaperMC/DataConverter) by Spottedleaf is vendored unchanged in `linen-datafix` under GPLv3; see `LICENSE-DataConverter.txt`.
