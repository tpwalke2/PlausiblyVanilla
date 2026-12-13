---
title: Release slicing and versioning
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

How is the mod cut into releases, and how is it versioned? Which features (F0-F7 in `docs/feature-map.md`) ship in which release, what version scheme and Minecraft-version support policy applies, and does slicing change the F0-F7 build order? Graduated from fog "Release slicing / versioning of the mod".

## Resolution

- 1.0 waits for all of F0-F7 plus playtesting. No named 0.x slices; build order unchanged. Pre-1.0 builds ship as alpha/beta channels.
- Channels (mirrors BlueMapSignMarkers): `main` → alpha, `releases/**` → beta, tag → release. Manual `workflow_dispatch`, `modrinth-publish` environment, Minotaur. Modrinth only.
- Versions: `mod_version` plain semver; published `1.0.0+26.4`, `1.0.0-beta.<run>+26.4`, `1.0.0-alpha.<run>+26.4`. Chosen over Minecraft-first prefix (BlueMapSignMarkers) for community consistency; that mod may realign later.
- Support pinned Minecraft drop only; port forward, never backport.
- Compatibility promise from first beta (frozen registry IDs, config migration, stable datapack paths); beta breaks in changelog; major bump after 1.0.
- Publish pipeline added to F0 in `docs/feature-map.md`. Rules in `docs/architecture-charter.md` "Releases and versioning".
