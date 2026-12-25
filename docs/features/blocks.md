# Blocks Feature Map

Built behavior per feature. Vocabulary in `GLOSSARY.md`; rules in `docs/charter.md` and `docs/charters/blocks.md` (design), `docs/architecture-charter.md` (code). No config file, no tuning, no switch for hand-only: recipes, drops and tags are datapack JSON. Modpacks remove a block by overriding its recipe.

## Foundation

- Registration loop: `ContentCatalog` (blocks, items) declared in `content`, registered by `fabric/ContentRegistrar`.
- Copied from siblings (ADR 0002): `ModInfo`, `IdPath`, `Declaration`, `ContentRegistrar`, `Guard`. A fix to one copy goes to every mod that has it; deliberate differences carry a comment.
- Hooks: none. Mixins: one, see "Quartz door and trapdoor".
- Fabric API modules without a hook: `fabric-resource-loader-v1` (loads the mod's assets and data), `fabric-registry-sync-v0` (lets blocks and items register on the client).

## Quartz door and trapdoor

- Scope: `quartz_door`, `quartz_trapdoor`. Vanilla shape, hitbox, models and ratios; hand-only. Research: `docs/research/hand-only-door.md`.
- Code: `content/quartz` `QuartzDoors` (declarations), `QuartzDoorBlock`, `QuartzTrapdoorBlock`, `MobProofDoor`.
- Redstone: both blocks override `neighborChanged` (empty; vanilla only reads redstone there) and `getStateForPlacement` (always closed and unpowered). Covers dust, levers, buttons, pressure plates. `powered` stays in the block state, always false.
- Wind charge: own `BlockSetType`, copy of `STONE` with `canOpenByWindCharge=false`. Open and close sounds are iron door sounds; vanilla has no stone or quartz ones.
- Properties: full copy of quartz block (hardness 0.8, pickaxe needed for drops, stone sounds, map color, note block instrument), plus `noOcclusion`. Door pops off when pushed by a piston, nothing spawns on trapdoor, both as vanilla.
- Mobs: `#minecraft:mob_interactable_doors` lets villagers open and close the door. Tag serves piglins, piglin brutes and copper golems too. No vanilla mob uses trapdoors.
- Mixin: `fabric.mixin.DoorBlockMixin` on `DoorBlock.isWoodenDoor(BlockState)`, delegates to `MobProofDoor.isWoodenDoor`, runs through `Guard` (falls back to vanilla's answer). Reason: vanilla counts every hand-openable door as wooden, so zombies break it on Hard, vindicators break or open it in raids. No event, tag or `BlockSetType` flag separates the two; `canOpenByHand=false` would also stop villager pathfinding.
- Known limit: door-breaking zombies, and vindicators in a raid, still path to the door and stand there. Pathfinding reads `canOpenByHand`, which villagers need.
- Code over data: block classes, `BlockSetType`, mixin (data cannot express any of them).
- Data: recipes `recipe/quartz_door.json` (6 Nether Quartz → 3), `recipe/quartz_trapdoor.json` (6 → 2), book category `building`. Loot tables: door drops from lower half only. Tags, block and item: `minecraft:doors`, `minecraft:trapdoors`; block only: `minecraft:mob_interactable_doors`, `minecraft:mineable/pickaxe`. Not in `wooden_doors` or `wooden_trapdoors` (fuel, wood recipes).
- Progression: recipe-book unlock on obtaining Nether Quartz (`advancement/recipes/building_blocks/`), no display, so no toast. No advancement tab.
- Placeholder art: `docs/assets/placeholders.md`.
- Game tests, own server with only Blocks loaded: `HandOnlyGameTest` (hand; redstone, placement next to a signal and wind charge, each with an oak control), `MobDoorGameTest` (villager walks through, `isWoodenDoor`), `QuartzDoorDataGameTest` (recipes, unlock, drops, tags, properties).

## Recipe loops

Reviewed by hand (family charter "Recipes"): no recipe, vanilla or sibling, takes a quartz door or trapdoor, by id or through `#minecraft:doors` and `#minecraft:trapdoors`, and no villager buys one. Quartz spent on them never comes back. No loop possible. `family-test` checks both recipes against sibling mods' recipes.
