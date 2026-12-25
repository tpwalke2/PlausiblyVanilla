# Plausibly Vanilla

A family of Minecraft mods for Fabric with one ethos: if Mojang shipped it in a snapshot, it must not look out of place.

## Mods

Each mod is standalone and needs only Fabric API. No mod is published yet.

| Mod | Adds | Status | Links |
|-----|------|--------|-------|
| **Plausibly Vanilla: Machines** | Machines run by Blaze Powder: Ore Grinder, Item Press, Block Breaker, Block Placer, Mob Farm | In development, playable from source | [About](machines/README.md), [charter](docs/charters/machines.md), [feature map](docs/features/machines.md) |
| **Plausibly Vanilla: Brewing** | Brew paths for vanilla effects that have none: Haste, Mining Fatigue | In development, playable from source | [About](brewing/README.md), [charter](docs/charters/brewing.md), [feature map](docs/features/brewing.md) |
| **Plausibly Vanilla: Blocks** | Block variants vanilla skipped: quartz door and trapdoor. Glass family planned | In development, playable from source | [About](blocks/README.md), [charter](docs/charters/blocks.md), [feature map](docs/features/blocks.md) |

## Build

Needs JDK 25. Minecraft and Fabric versions are in [`gradle.properties`](gradle.properties). On Windows use `gradlew.bat`.

| Command | Does |
|---------|------|
| `./gradlew build` | Builds every mod's jar into `<mod>/build/libs/`, runs every test of the mods |
| `bash .github/scripts/publish-plan-test.sh` | Tests the publish rules: which ref publishes what, version, changelog |
| `./gradlew test` | Unit tests only |
| `./gradlew runGameTest` | Server game tests only: one server per mod, plus one with all mods |
| `./gradlew :machines:build` | Builds and tests one mod |
| `./gradlew :machines:runClient` | Starts Minecraft with that mod loaded |

## Layout

One Gradle project per mod.

| Folder | Holds |
|--------|-------|
| [`machines/`](machines) | Plausibly Vanilla: Machines |
| [`brewing/`](brewing) | Plausibly Vanilla: Brewing |
| [`blocks/`](blocks) | Plausibly Vanilla: Blocks |
| [`family-test/`](family-test) | Tests that load every mod in one server. Never published |
| [`test-support/`](test-support) | Checks shared by every mod's tests. Never published |
| [`build.gradle`](build.gradle) | Build logic shared by all mods; a mod's own `build.gradle` holds only what differs |
| [`docs/`](docs) | Design rules, decisions, feature maps, research |

## Rules and docs

- [Family charter](docs/charter.md): design rules every mod follows, and the inclusion test for new ideas
- [Architecture charter](docs/architecture-charter.md): code rules
- [Glossary](GLOSSARY.md)
- [Decision records](docs/adr/)
- [Future ideas](docs/future-ideas.md)

## License

[MIT](LICENSE)
