---
title: Texture and asset guidelines
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Playtest needs some texture for every item/block (missing = purple/black checkerboard). What are the asset rules? Placeholder policy (reuse vs recolor vanilla, naming so placeholders are findable/replaceable, F0 ships what), final-art style targets beyond charter line 38 (vanilla palette, 16x16), enchanted-overlay approach for tool items, animated machine fronts allowed or not, per-machine distinguishing (tint/overlay/face). Graduated from fog "Texture/asset guidelines detail".

## Resolution

Rules locked in `docs/charter.md` under "Assets".

- **Placeholders**: reuse or recolor vanilla textures; final filenames from day one; all listed in `docs/assets/placeholders.md`. Alpha/beta MAY ship placeholders, 1.0 MUST NOT.
- **Machines**: shared furnace-derived base + common Blaze Power accent; front-face icon shows function; lit/unlit variants mandatory; animation optional.
- **Tool items**: one head shape per tool, per-tier recolor from vanilla tier palettes.
- **Enchanted**: vanilla glint only.
- **Spawner Heart**: per-mob tint on one base texture via data-driven item-model selector, fallback to base icon.
- **GUIs**: reuse vanilla GUI textures/widgets.
- **Resource packs**: vanilla-shaped asset paths, no baked textures or hard-coded colors.
- **Mod icon**: from Blaze Power Core texture, final art gated for 1.0 only.
