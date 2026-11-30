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
- 2 rounds per variant, with the variant order reversed on the second round. The Vanilla, Linen, Moonrise and Moonrise + Linen rows average 4, 4, 7 and 4 runs, the two Paper's default toggles rows average 4 and 6 runs, and the Lithium and FerriteCore row comes from an earlier Linen build. "Paper's default toggles" turns on the behaviour features Paper enables out of the box (`tools/bench/profiles/linen-paper.yml`).

| Setup | TPS | Server thread CPU (cores) | MSPT avg |
|---|---|---|---|
| Vanilla Fabric | 12.8 | 0.96 | 39.7 |
| Linen | 18.4 | 0.96 | 44.4 |
| Linen with Paper's default toggles | 19.3 | 0.91 | 39.9 |
| Moonrise | 20.0 | 0.69 | 35.7 |
| Moonrise + Linen | 20.0 | 0.69 | 35.6 |
| Moonrise + Linen with Paper's default toggles | 20.0 | 0.67 | 34.2 |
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

### Network

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `network.skip-closed-channel-decode` | on | Paper 0389 | |
| `network.clear-pending-actions` | on | Spigot 0068 | |
| `network.fast-varints` | on | Paper 0896 | |
| `network.authenticator-pool` | on | Paper 0110 | Virtual threads instead of one thread per login |
| `network.non-blocking-disconnect` | on | Paper 1067 | |
| `network.queued-connection-add` | on | Paper 0102 | Netty threads never wait on the tick lock |
| `network.map-decoration-dirty-check` | on | Paper 0985 | Framed maps stop rewriting themselves |

### Ticks, IO, memory and misc

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `ticks.profile-lookup-executor` | on | Paper 0135 | |
| `ticks.batched-block-entity-removal` | on | Paper 0158 | |
| `ticks.farmland-water-lookup` | on | Paper 0608 | |
| `ticks.redstone-torch-ring-list` | on | Paper 0099 | |
| `io.compact-advancements` | on | Paper 1057 | |
| `io.async-usercache-save` | on | Paper 0097 | |
| `io.incremental-player-autosave` | off | Paper 1030 | Saves players a few per tick instead of all at once |
| `io.incremental-chunk-autosave` | off | Paper 1030 | Needs Moonrise. Drops the full chunk sweep from the 5-minute autosave |
| `memory.release-crash-reserve` | on | Paper 0940 | About 16 MB less idle heap |
| `memory.map-holder-cleanup` | on | Spigot 0060 | |
| `memory.bell-entity-release` | on | Paper 0422 | |
| `misc.lazy-criterion-context` | on | Paper 0906 | |

### World generation and data fixing

| Feature | Default | Ported from | Notes |
|---|---|---|---|
| `worldgen.end-island-noise-cache` | on | Paper 0436 | |
| `worldgen.border-structure-search` | on | Paper 0871 | |
| `worldgen.far-write-warn-once` | on | Paper 0681 | |
| `worldgen.structure-block-entity-deadlock` | on | Paper 0688 | Fix for MC-246262 |
| `datafix.data-converter` | off | Paper 0982 | Uses Spottedleaf's DataConverter instead of DFU for chunk, entity, POI, player and structure data. Stays on DFU if a mod changes data fixers |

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
- `safe-mode: true` turns every feature off, so the server runs vanilla code paths.
- Player-facing texts live in `config/linen-messages.yml`, with `&` color codes.

Admin command (permission level 4):

- `/perf status` lists every feature, whether it is applied, and why.
- `/perf reload` re-reads both files. Messages update at once. Feature changes take effect after a restart, and the command reports how many would change.

Startup diagnostics:

- At start Linen logs advice about JVM and server settings, such as the GC, `max.bg.threads` and `sync-chunk-writes`.
- `-Dlinen.debug=true` force-loads every Mixin target to prove all injections apply. It also checks the player index against vanilla while the server runs.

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
linen-common            feature registry, config, YAML, messages, executors, /perf
linen-entities          AI, tracking, raytracing and explosion features
linen-network           Netty and packet features
linen-ticks             block, block entity and lookup features
linen-io                saving features
linen-memory            leak fixes and memory features
linen-misc              everything else
linen-worldgen          world generation features
linen-datafix           DataConverter integration (vendored DataConverter, GPLv3)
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
