---
title: 26.x game-test setup facts
label: wayfinder:research
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

How do Fabric server game tests work on Minecraft 26.4 (Fabric Loader 0.20.1): Fabric API module, Loom setup, running in CI via `build`, test class/registration conventions. Platform research only covers 1.21.11 docs. Also confirm ArchUnit's current release and compatibility as a test dependency. Blocks F0 Foundation in `docs/feature-map.md`.

## Resolution

Findings in `docs/research/game-test-setup-26x.md`. Module `fabric-gametest-api-v1` (Fabric API 0.169.3+26.4), Loom 1.19, Java 25. `fabricApi { configureTests {...} }` creates `runGameTest`; `check` depends on it, so `./gradlew build` runs server game tests headless in CI. `@GameTest` API unchanged in shape; vanilla registries data-driven, auto-registered. ArchUnit 1.5.1 (`archunit-junit5`) supports Java 25. Open (unverified, settle during F0): `eula.txt` need, `loom.mods` entry for gametest source set, Gradle 9 `junit-platform-launcher`.
