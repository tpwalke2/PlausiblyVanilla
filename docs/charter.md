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

### Progression
- Progression MUST be guided by advancements and recipe-book unlocks.
- MUST NOT ship a guidebook. Tooltips stay minimal (vanilla-style lore only).

### Configurability
- Blocks, items and mechanics MUST keep modpack configurability in mind.
- SHOULD be data-driven (datapack recipes, loot tables, tags) over hardcoded values.

### Compatibility
- MUST work standalone. No hard dependency except Fabric API.
- MAY be aware of other mods through data only: convention tags (`c:` tags for ores, ingots, dusts) and optional datapack recipes. No code integration in v1.

## Platform
- Fabric, latest Minecraft release (exact version pinned by research ticket Pin Fabric platform facts).
