# Plausibly Vanilla Family Charter

Design rules for every mod in the family (ADR 0002). Vocabulary: `GLOSSARY.md`. Code rules: `docs/architecture-charter.md`.

Keywords MUST, MUST NOT, SHOULD, MAY per RFC 2119. Cite rules by file plus heading, e.g. `docs/charter.md` "World".

## Ethos

If Mojang shipped it in a snapshot, it must not look out of place.

## Inclusion test

Two steps, in order.

**Family gate.** An idea MUST pass all four. Fails any: out.
- Vanilla-plausible: Mojang could ship it without it feeling alien.
- No new mobs.
- No worldgen change.
- No energy system.

**Routing.** Match the idea against each mod's scope test:
- `docs/charters/machines.md` "Scope test"
- `docs/charters/brewing.md` "Scope test"
- `docs/charters/blocks.md` "Scope test"

Match: eligible for that mod, not scheduled. No match: parked in `docs/future-ideas.md` as possible sibling mod; needs own ADR to become one.

## Per-mod charters

- A per-mod charter MAY add rules or tighten family rules.
- It MUST NOT loosen or restate them. Reason: each rule lives in one place.
- An exception for one mod MUST be made by editing this file.

## Rules

### World
- MUST NOT modify world generation (no ores, structures, biomes, terrain features).
- MUST NOT add mobs.
- MAY add or modify mob drops and loot tables.

### Power
- MUST NOT add an energy network, cables, power transfer between blocks, or energy bars.
- Anything powered MUST go in Machines.

### Recipes
- Recipes MUST use an existing vanilla station (crafting table, smithing table, anvil, brewing stand). Exception: recipes a Machine runs (Machines).
- Ingredients MUST be obtainable in survival.
- Recipes MUST NOT form a net-positive loop, directly or through other recipes, sibling mods' included.

### Look and feel
- Default textures MUST use the vanilla palette and 16x16 grid, no new art style. Resource packs MAY restyle freely.

### Assets
- Placeholders MUST reuse or recolor vanilla textures. Final texture filenames MUST be used from the start so swapping art needs no model or code change.
- Every placeholder texture MUST be listed in `docs/assets/placeholders.md` (path, source, added), in its mod's section. Alpha and beta MAY ship placeholders; a mod's 1.0 MUST ship none.
- Enchanted items MUST use the vanilla glint only. MUST NOT add custom enchant overlays.
- GUIs MUST reuse vanilla GUI textures and widgets. MUST NOT add a new GUI art style.
- All assets MUST sit in vanilla-shaped paths (`assets/<modid>/textures/{block,item,gui}/`, blockstate and item-model JSON).
- MUST NOT bake textures or hard-coded colors into code; tints go through item-model JSON.
- Every mod MUST have an icon, listed in its manifest and derived from its own signature texture. Not required for alpha or beta; final art required for 1.0.

### Progression
- Every crafting recipe MUST have a recipe-book unlock, triggered by obtaining its direct ingredient unless the mod's charter gates it.
- A mod with progression MUST guide it with advancements. They MUST be visible, except one that marks a secret discovery, which MAY be hidden (e.g. Spawner Heart).
- A mod without progression needs no advancements; recipe-book unlocks are enough. It MAY still ship some (e.g. Brewing: Silverfish Scale obtained).
- MUST NOT create an advancement tab; advancements hang off vanilla tabs.
- MUST NOT ship a guidebook. Tooltips stay minimal (vanilla-style lore only).

### Creative menu
- MUST NOT create a creative tab; items go into vanilla tabs, next to their closest vanilla relative.
- Every item a mod registers MUST be in at least one tab. An item that works only with data on it MUST be listed in working forms only (e.g. one Spawner Heart per mob, no plain one).
- Position MUST be set against vanilla items or the mod's own, never a sibling's. Reason: mods stay standalone.

### Configurability
- Blocks, items and mechanics MUST keep modpack configurability in mind.
- SHOULD be data-driven (datapack recipes, loot tables, tags) over hardcoded values.

### Compatibility
- Each mod MUST work standalone. No hard dependency except Fabric API.
- MAY be aware of other mods, siblings included, through data only: convention tags (`c:` tags for ores, ingots, dusts) and optional datapack recipes. MUST NOT integrate through code.

## Platform

- Fabric, latest Minecraft release. Exact version pinned in root `gradle.properties`, shared by every mod.
