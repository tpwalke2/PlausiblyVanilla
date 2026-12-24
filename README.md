# Plausibly Vanilla

A family of Minecraft mods for Fabric with one ethos: if Mojang shipped it in a snapshot, it must not look out of place.

## Mods

Each mod is standalone once split out, and needs only Fabric API. No mod is published yet.

| Mod | Adds | Status | Links |
|-----|------|--------|-------|
| **Plausibly Vanilla: Machines** | Machines run by Blaze Powder: Ore Grinder, Item Press, Block Breaker, Block Placer, Mob Farm | In development, playable from source | [Charter](docs/charters/machines.md), [feature map](docs/features/machines.md) |
| **Plausibly Vanilla: Brewing** | Brew paths for vanilla effects that have none: Haste, Mining Fatigue | Built, still inside Machines; [move planned](https://github.com/tpwalke2/PlausiblyVanilla/issues/49) | [Charter](docs/charters/brewing.md) |
| **Plausibly Vanilla: Blocks** | Block variants vanilla skipped: quartz door and trapdoor, glass family | [Planned](https://github.com/tpwalke2/PlausiblyVanilla/issues/50) | [Charter](docs/charters/blocks.md) |

## Build

Needs JDK 25. Minecraft and Fabric versions are in [`gradle.properties`](gradle.properties). On Windows use `gradlew.bat`.

| Command | Does |
|---------|------|
| `./gradlew build` | Builds the jar into `build/libs/`, runs every test |
| `./gradlew test` | Unit tests only |
| `./gradlew runGameTest` | Server game tests only |
| `./gradlew runClient` | Starts Minecraft with the mod loaded |

## Rules and docs

- [Family charter](docs/charter.md): design rules every mod follows, and the inclusion test for new ideas
- [Architecture charter](docs/architecture-charter.md): code rules
- [Glossary](GLOSSARY.md)
- [Decision records](docs/adr/)
- [Future ideas](docs/future-ideas.md)

## License

[MIT](LICENSE)
