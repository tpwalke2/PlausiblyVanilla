# Plausibly Vanilla

A family of Minecraft mods for Fabric with one ethos: if Mojang shipped it in a snapshot, it must not look out of place.

## Mods

Each mod is standalone once split out, and needs only Fabric API. No mod is published yet.

| Mod | Adds | Status | Links |
|-----|------|--------|-------|
| **Plausibly Vanilla: Machines** | Machines run by Blaze Powder: Ore Grinder, Item Press, Block Breaker, Block Placer, Mob Farm | In development, playable from source | [About](machines/README.md), [charter](docs/charters/machines.md), [feature map](docs/features/machines.md) |
| **Plausibly Vanilla: Brewing** | Brew paths for vanilla effects that have none: Haste, Mining Fatigue | Built, still inside Machines; [move planned](https://github.com/tpwalke2/PlausiblyVanilla/issues/49) | [Charter](docs/charters/brewing.md) |
| **Plausibly Vanilla: Blocks** | Block variants vanilla skipped: quartz door and trapdoor, glass family | [Planned](https://github.com/tpwalke2/PlausiblyVanilla/issues/50) | [Charter](docs/charters/blocks.md) |

## Build

Needs JDK 25. Minecraft and Fabric versions are in [`gradle.properties`](gradle.properties). On Windows use `gradlew.bat`.

| Command | Does |
|---------|------|
| `./gradlew build` | Builds every mod's jar into `<mod>/build/libs/`, runs every test of the mods |
| `bash .github/scripts/publish-plan-test.sh` | Tests the publish rules: which ref publishes what, version, changelog |
| `./gradlew test` | Unit tests only |
| `./gradlew runGameTest` | Server game tests only, one server per mod |
| `./gradlew :machines:build` | Builds and tests one mod |
| `./gradlew :machines:runClient` | Starts Minecraft with that mod loaded |

## Layout

One Gradle project per mod.

| Folder | Holds |
|--------|-------|
| [`machines/`](machines) | Plausibly Vanilla: Machines (and Brewing's content until its move) |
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
