# Forky

> **Created by Tezerouil (HeavyBlock Studio), based on Leaf.**
> Forky is a high-performance, multithreaded Minecraft server software engineered for extreme scale, low latency, and modern server hardware.

- **Author / Creator:** Tezerouil (HeavyBlock Studio)
- **Upstream Base:** Based on Leaf (Winds Studio)
- **Discord:** https://discord.gg/cZ92tUYyFp
- **Releases:** https://github.com/Tezerouil/Forky/releases
- **Repository:** https://github.com/Tezerouil/Forky

---

## Overview and Development

Forky was created by **Tezerouil (HeavyBlock Studio)** on the foundation of **Leaf** (Winds Studio).

Development Note:
Forky is developed by Tezerouil with AI assistance for codebase modernization, performance profiling, documentation, and refactoring. While AI provided algorithmic guidance and tooling automation, all architectural decisions, code verification, and deployments are directed and tested by the project maintainer.

Upstream lineage:
Minecraft (Mojang) -> Paper (PaperMC) -> Purpur (PurpurMC) -> Gale (GaleMC) -> Leaf (Winds Studio) -> Forky (Created by Tezerouil / HeavyBlock Studio, assisted by AI)

By building on top of this foundation, Forky maintains 100% full compatibility with Paper and Spigot plugins while introducing advanced multithreading, algorithmic optimizations, and hardware vector acceleration.

---

## Architecture and Structure

Forky is structured as a multi-module Gradle project powered by Paperweight:

- **forky-api**: The public API module extending Paper-API and Purpur-API. It provides custom event hooks, TPS metrics APIs, Raytrace Anti-Xray integration interfaces, and Replay Mod support.
- **forky-server**: The core server engine containing the remapped Minecraft vanilla server, Paper patches, and Forky custom multithreaded systems.
- **paper-patches**: Modular patch sets applied onto the upstream Paper source base.
- **minecraft-patches**: Patches applied directly onto Mojang vanilla server classes during the decompilation and remapping pipeline.

---

## Core Optimizations and Systems

### 1. Parallel World Ticking (PWT)
Vanilla Minecraft and standard Paper servers execute the tick loop of all worlds (Overworld, Nether, The End, and custom dimensions) sequentially on a single thread.
Forky implements Parallel World Ticking:
- Each active world ticks concurrently on its own worker thread via dedicated thread factories.
- Cross-world operations and event dispatching are coordinated by the PWTEventScheduler to prevent race conditions and deadlocks.
- Utilizes modern multi-core CPUs efficiently, resulting in significantly lower overall MSPT (Milliseconds Per Tick) on multi-world servers.

### 2. Asynchronous Player Data Saving
- In vanilla Minecraft, writing player NBT files (player.dat) to disk happens on the main thread, causing severe lag spikes during mass disconnects or scheduled autosaves.
- Forky routes player file serialization and disk I/O through a dedicated low-priority background pool (Forky IO Thread).
- Server tick time remains stable regardless of the number of players saving data concurrently.

### 3. Asynchronous Chunk Packet Sending
- Compressing and serializing chunk data for network transmission consumes substantial CPU time when players fly, teleport, or generate new terrain.
- Forky offloads chunk packet compilation and network dispatch to worker threads (Forky Async Chunk Sender Thread).
- Utilizes backpressure mechanisms to prevent memory buildup under heavy network loads.

### 4. Multithreaded Entity Tracking
- Entity tracking in vanilla scales quadratically O(players * entities), which rapidly degrades performance in areas with mob farms or dense player gatherings.
- Forky splits world entities into configurable chunk slices and computes visibility and motion packets across a thread pool (Forky Async Tracker Thread).

### 5. Asynchronous Mob Pathfinding
- Mob navigation algorithms (A* pathfinding) are executed asynchronously on a dedicated thread pool (Forky Async Pathfinding).
- Integrates node evaluator caching to avoid redundant block lookups and collision checks across similar paths.

### 6. Hardware Acceleration and Vectorization (SIMD / FMA)
- Utilizes Java Vector API and SIMD (Single Instruction, Multiple Data) instructions where supported by the CPU.
- Supports hardware Fused Multiply-Add (FMA) via -DForky.enableFMA=true for accelerated trigonometric and matrix computations.

### 7. Region File Storage (Linear Format)
- Supports the modern Linear region file format in addition to standard Anvil MCA files.
- Linear utilizes Zstandard (zstd) compression to reduce world disk footprints by up to 50% while speeding up chunk load and save times.

### 8. Raytrace Anti-Xray Engine
- Integrated raytracing engine preventing common xray and freecam cheats by computing line-of-sight occlusion on the server before sending block data to clients.

### 9. Modular Configuration Engine
- Forky splits settings into clean, modular configuration files:
  * config/forky-global.yml: Global server settings, thread pool sizes, networking, and experimental flags.
  * config/forky-world-defaults.yml: World-specific mechanics, mob AI limits, and despawn rules.
- Fully automated migration from legacy leaf-global.yml configs without administrative overhead.

---

## Building from Source

### Prerequisites
- JDK 21 or higher installed and set on your PATH.
- Git configured.

### Compilation Steps
1. Clone the repository:
```bash
git clone https://github.com/Tezerouil/Forky.git
cd Forky
```

2. Apply all upstream patches:
```bash
./gradlew applyAllPatches
```

3. Build the distributable Paperclip server JAR:
```bash
./gradlew createMojmapPaperclipJar
```

The resulting distribution JAR will be generated at:
forky-server/build/libs/forky-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar

---

## Running the Server

Start the compiled JAR with modern JVM flags:
```bash
java -Xms4G -Xmx4G -XX:+UseG1GC -jar forky-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar --nogui
```

Recommended optimization flags:
```bash
java -Xms8G -Xmx8G -XX:+UseG1GC -XX:+ParallelRefProcEnabled -XX:MaxGCPauseMillis=200 -XX:+UnlockExperimentalVMOptions -XX:+AlwaysPreTouch -XX:G1NewSizePercent=30 -XX:G1MaxNewSizePercent=40 -XX:G1ReservePercent=15 -XX:G1HeapWastePercent=5 -XX:G1MixedGCCountTarget=4 -XX:InitiatingHeapOccupancyPercent=15 -XX:G1MixedGCLiveThresholdPercent=90 -XX:G1RSetUpdatingPauseTimePercent=5 -XX:SurvivorRatio=32 -XX:+PerfDisableSharedMem -XX:MaxTenuringThreshold=1 -DForky.enableFMA=true -jar forky-paperclip-1.21.11-R0.1-SNAPSHOT-mojmap.jar --nogui
```

---

## Commands and Permissions

- /forky reload - Reloads Forky configuration files. (Permission: forky.command.forky.reload)
- /forky version - Displays current Forky version and build information. (Permission: forky.command.forky.version)
- /forky mspt - Displays detailed Milliseconds Per Tick and TPS diagnostics. (Permission: forky.command.forky.mspt)

---

## License and Open-Source Rights

Forky is open-source software licensed under the GNU General Public License v3.0 (GPL-3.0).

- **Authorship:** Created by Tezerouil (HeavyBlock Studio).
- **Usage Rights:** Free and open for everyone to use, run, modify, and redistribute on public or private servers in accordance with the terms of the GPL-3.0 license.
- **License Details:** See the [LICENSE](LICENSE) and [LICENSE.md](LICENSE.md) files.

Upstream projects and acknowledgments:
- PaperMC (Paper): https://github.com/PaperMC/Paper
- PurpurMC (Purpur): https://github.com/PurpurMC/Purpur
- GaleMC (Gale): https://github.com/GaleMC/Gale
- Winds Studio (Leaf): https://github.com/Winds-Studio/Leaf
- SparklyPower (SparklyPaper): https://github.com/SparklyPower/SparklyPaper
- Pufferfish: https://github.com/pufferfish-gg/Pufferfish
- Petal: https://github.com/Bloom-host/Petal
- Slice: https://github.com/Cryptite/Slice
- Leaves: https://github.com/LeavesMC/Leaves
- Carpet-Fixes: https://github.com/fxmorin/carpet-fixes
