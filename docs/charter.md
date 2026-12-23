# PlausiblyVanilla Design Charter

Keywords MUST, MUST NOT, SHOULD, MAY per RFC 2119.

## Ethos

If Mojang shipped it in a snapshot, it must not look out of place. Seed gaps: ore doubling, item processing, autocrafting, mob farming. Gaps are a seed, not a boundary; the inclusion test decides.

## Inclusion test

An idea enters this mod only if it passes 1 and 3 plus either 2 or 4.

1. **Vanilla-plausible.** Mojang could ship it without it feeling alien. No energy system, no new mobs, no worldgen change.
2. **Fills a gap.** Automates or smooths something vanilla players already do by hand.
3. **Coherent with Blaze Power.** If it needs power, it uses Blaze Power only.
4. **Completion.** Finishes something vanilla clearly started (an effect with no brew path, an item with no source). Uses only existing vanilla mechanics and effects, adds at most one item, adds no new system.

Fails 1 or 3: out. Passes 1 and 3 but neither 2 nor 4: separate mod.

### Completions (one line each, listing the vanilla thing finished)

1. Silverfish scale (player drop from silverfish): brews Haste; fermented spider eye inverts it to Mining Fatigue. Finishes: both effects exist, neither is brewable.

## Rules

### World
- MUST NOT modify world generation (no ores, structures, biomes, terrain features).
- MUST NOT add mobs.
- MAY add or modify mob drops and loot tables.

### Power
- MUST use Blaze Power only: per-machine fuel reserve of Blaze Powder, brewing-stand model.
- MUST NOT add an energy network, cables, power transfer between machines, or energy bars.
- Automation MUST work through hoppers, droppers and comparators.
- Machine recipes MUST use the **Blaze Power Core** (a crafted item made from vanilla blaze materials) as an ingredient. Its recipe MUST stay configurable. Purpose: one namespacing/gating point for modpacks.

### Look and feel
- Default textures MUST use the vanilla palette and 16x16 grid, no new art style. Machine blocks derive from the furnace shape. Resource packs MAY restyle freely.
- Recipes MUST use the crafting table or an existing vanilla station (smithing table, anvil), and MUST use ingredients obtainable in vanilla survival. Multi-step chains are allowed where needed (e.g. through the Blaze Power Core). Chain length is judged per recipe.
- Machine recipes MUST be data-driven and tier-gated per recipe where a tool item exists.
- Machine recipes MUST NOT form a net-positive loop (no recipe outputs its own input, directly or via other recipes). Multiplication MUST happen at a single step.

### Assets
- Placeholders MUST reuse or recolor vanilla textures. Final texture filenames MUST be used from the start so swapping art needs no model or code change.
- Every placeholder texture MUST be listed in `docs/assets/placeholders.md` (path, source, status). Alpha and beta MAY ship placeholders; 1.0 MUST ship none.
- Machines MUST share the furnace-derived base (sides, top) plus one common Blaze Power accent, and differ by front-face icon showing the function.
- Machines MUST have lit/unlit blockstate variants (furnace-style). Animated `.mcmeta` textures MAY be used, never required.
- Tool items MUST use one head shape per tool with per-tier recolor from the vanilla tier palettes.
- Enchanted items MUST use the vanilla glint only. MUST NOT add custom enchant overlays.
- Spawner Heart SHOULD tint one base texture per mob type via a data-driven item-model selector, with fallback to the base icon for unknown or modded mobs.
- Machine GUIs MUST reuse vanilla GUI textures and widgets (furnace/brewing stand layouts, brewing-stand fuel gauge look). MUST NOT add a new GUI art style.
- All assets MUST sit in vanilla-shaped paths (`assets/plausiblyvanilla/textures/{block,item,gui}/`, blockstate and item-model JSON). MUST NOT bake textures or hard-coded colors into code; tints go through item-model JSON.
- Mod icon: pixel icon derived from the Blaze Power Core texture, listed in the manifest. Not required for alpha or beta; final art required for 1.0.

### Progression
- Every crafting recipe MUST have a recipe-book unlock, triggered by obtaining its direct ingredient unless a mod's progression gates it (e.g. Blaze Power Core).
- A mod with progression MUST guide it with visible advancements. A mod without progression ships recipe-book unlocks only.
- MUST NOT create an advancement tab; advancements hang off vanilla tabs.
- MUST NOT ship a guidebook. Tooltips stay minimal (vanilla-style lore only).

### Configurability
- Blocks, items and mechanics MUST keep modpack configurability in mind.
- SHOULD be data-driven (datapack recipes, loot tables, tags) over hardcoded values.

### Compatibility
- MUST work standalone. No hard dependency except Fabric API.
- MAY be aware of other mods through data only: convention tags (`c:` tags for ores, ingots, dusts) and optional datapack recipes. No code integration in v1.

## Platform
- Fabric, latest Minecraft release (exact version pinned by research ticket Pin Fabric platform facts).
