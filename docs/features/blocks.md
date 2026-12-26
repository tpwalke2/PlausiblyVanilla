# Blocks Feature Map

Built behavior per feature. Vocabulary in `GLOSSARY.md`; rules in `docs/charter.md` and `docs/charters/blocks.md` (design), `docs/architecture-charter.md` (code). No config file, no tuning, no switch for hand-only: recipes, drops and tags are datapack JSON. Glass JSON is generated, see "Glass". Modpacks remove a block by overriding its recipe.

## Foundation

- Registration loop: `ContentCatalog` (blocks, items) declared in `content`, registered by `fabric/ContentRegistrar`.
- Copied from siblings (ADR 0002): `ModInfo`, `IdPath`, `Declaration`, `ContentRegistrar`, `Guard`, `TabPlacement`, `CreativeTabRegistrar`. A fix to one copy goes to every mod that has it; deliberate differences carry a comment.
- Hooks: two, see "Creative menu" and, client only, "Glass". Mixins: one, see "Quartz door and trapdoor".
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

## Glass

- Scope: plain glass and all 16 stained colors, each as slab, stairs, bricks, brick slab, brick stairs, chiseled (102 blocks). Research: `docs/research/glass-rendering.md`.
- Code: `content/glass`. `GlassTable` lists every `GlassType` in every `GlassShape`; registration, items, client hook and data generator loop over it. New glass type = one row in `GlassTable.TYPES`, two textures (listed in `docs/assets/placeholders.md`), `./gradlew :blocks:runDatagen`, one row in the game tests' own list `GlassBlocks.VANILLA`.
- Properties: full copy of the vanilla glass (hardness, sound, map color, note block instrument, no spawning, no suffocation, no redstone conduction).
- Hidden faces: `GlassShapeBlock.isCoveredBySameGlass`, called from `skipRendering`. A face is hidden when the neighbor is the same glass (any shape, vanilla block included) and covers all of it. Partly covered faces are drawn whole.
- Light: slabs and stairs repeat the overrides of vanilla's `TransparentBlock`, which they cannot extend. Without them a double slab dims skylight. Water inside a waterlogged shape dims light as water does.
- Beacon: `StainedGlassShapeBlock` implements vanilla's `BeaconBeamBlock` with vanilla's tint for the color. Plain shapes leave the beam alone.
- Hook: `FluidRenderingRegistry.setBlockTransparency` (`fabric-rendering-fluids-v1`) for slabs and stairs, in client entrypoint `PlausiblyVanillaClient`. Reason: water against glass shows a still overlay, picked by class (`HalfTransparentBlock`); slabs and stairs extend other classes. Bricks and chiseled glass extend `TransparentBlock` and need no hook.
- Mixins: none.
- Known limit: vanilla glass draws its own face toward our shapes, because its `skipRendering` accepts only its own block. No mixin for that, so the ADR 0002 rule "cull against same color in any shape, vanilla glass included" holds for faces of our shapes only.
- Code over data: block classes and the client hook (data cannot express culling, light, beam tint or overlay).
- Data: generated by `src/datagen` into `src/main/generated`, committed and shipped, never edited by hand. Covers blockstates, models, item models, loot tables, recipes, unlocks, tags, and the mod's one language file (quartz names included). `checkGenerated`, part of `check`, runs the generator again and fails on a difference. The generator starts the client's data mode, which opens no window.
- Recipes, crafting table only: 6 → 4 stairs, 3 → 6 slabs, 4 → 4 bricks, 2 stacked slabs → 1 chiseled. Brick slab and stairs at the same ratios from bricks. Book category `building`.
- Drops: nothing without Silk Touch; a double slab drops 2.
- Tags: block and item `minecraft:slabs`, `minecraft:stairs`; block only `minecraft:impermeable` (all), `minecraft:blocks_motion_no_leaves` (bricks, chiseled).
- Progression: recipe-book unlock on the direct ingredient, no toast, no advancement tab.
- Placeholder art: `docs/assets/placeholders.md`, drawn by `blocks/scripts/PlaceholderGlassTextures.java`. Colors are texture files, no tints.
- Game tests: `GlassDataGameTest` (table, recipes, unlocks, drops, tags), `GlassParityGameTest` (light, properties and beam color of every state against vanilla glass), `GlassInWorldGameTest` (hidden faces, spawning with stone as control, one real beacon beam per block). Water overlay has no automated test.

## Creative menu

- Scope: door and trapdoor in Building Blocks after Smooth Quartz Slab; all 102 glass blocks in Colored Blocks after Pink Stained Glass Pane, by shape (stairs, slab, bricks, brick stairs, brick slab, chiseled), then vanilla menu color order, plain first. Creative search follows.
- Code: `content/CreativePlacements` declares the rows (`TabPlacement`: tab, anchor, stacks); `fabric/CreativeTabRegistrar` loops over them.
- Hook: `CreativeModeTabEvents.modifyOutputEvent` (`fabric-creative-tab-api-v1`; inserts after the anchor, runs through `Guard`). Reason: vanilla builds its tabs in code, and the event avoids a mixin of ours.
- Code over data: the placement rows (vanilla has no data-driven tabs).
- Game tests: `CreativeTabGameTest` (every item in a tab and in search, each row right after its anchor, in order).

## Recipe loops

Reviewed by hand (family charter "Recipes"): no recipe, vanilla or sibling, takes a quartz door or trapdoor, by id or through `#minecraft:doors` and `#minecraft:trapdoors`, and no villager buys one. Quartz spent on them never comes back. No loop possible.

Glass, same review: no recipe gives glass back from a shape, and no vanilla or sibling recipe takes a glass shape, by id or through `#minecraft:slabs` and `#minecraft:stairs`. No villager buys one. No loop possible.

`family-test` checks every Blocks recipe against sibling mods' recipes.
