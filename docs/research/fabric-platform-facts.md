# Fabric platform facts (researched 2026-12-09, inline)

## Versions
- Minecraft Java 26.3 "Wilderness Bound" released 2026-09-15. 26.4 "Deep Freeze": Fabric post dated 2026-12-08 says it releases that day. One aggregator still showed RC1; no Mojang page confirmed. **Verify release before locking target.**
- Fabric Loader 0.20.1 (current stable per Fabric 26.4 post). Fabric API tied per Minecraft version (26.3: 0.166.2+26.3). Mojang versioning is now year-based (26.x), not 1.x.
- Fabric docs on docs.fabricmc.net are labelled for 26.2; older wiki pages are pre-1.20, ignore.

## Data-driven surface (relevant to Charter configurability rule)
- Recipes: custom recipe types via serializer; JSON `type` key. Fits datapack tuning of grinding/imprinting.
- Loot tables: datagen providers (block, chest, entity). Mob-drop and chest-loot changes (silverfish scale, Fuel Efficiency in loot) fit.
- Enchantments: data-driven; datagen supported; needs tag entry (e.g. non_treasure) for table/villager availability. Fuel Efficiency feasible as datapack enchantment. Not found: how to edit existing vanilla enchantments by datagen (follow-up if needed).
- Item data components replace NBT; components ingredient exists for recipes that read enchantments (relevant to gear-set recipes keeping enchantments). Copy-modify-set pattern.
- 26.3 notes: datagen covers brewing recipes (relevant to Haste potion completion).
- Advancements: datagen supported.

## Vanilla overlap
- **Crafter** (added 1.20.3 experimental, in 1.21): iron ingot x5 + crafting table + redstone x2 + dropper. Hopper-fed, disabled slots, redstone pulse, ejects result. Already autocrafts any recipe. Directly challenges the Recipe Imprinter / Item Press design; ticket Autocrafting must justify the gap (e.g. fuel-gated, card-configured, no redstone).

## Open / not verified
- Config libraries (not searched). Copper tools/golems overlap (not searched). Exact 26.4 release confirmation.

Sources: fabricmc.net/2026/12/08/264.html, fabricmc.net/2026/09/15/263.html, docs.fabricmc.net (loot tables, custom recipe types, enchantment generation), minecraft.wiki/w/Crafter.
