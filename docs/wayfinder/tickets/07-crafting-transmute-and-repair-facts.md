---
title: Crafting-transmute and repair facts
label: wayfinder:research
status: closed
blocked-by: []
assignee:
---
## Question

Minecraft 26.4, Fabric. Facts needed by the gear set design (see ticket Ore Grinder and gear tiers):

1. Does `crafting_transmute` copy all components (enchantments, damage) from input to result? Does it support a material count above 1? If not, what is the smallest data-driven or custom-serializer fallback for a ring upgrade that keeps enchants?
2. Does the crafting-grid "repair" recipe (two damaged items) keep enchantments in 26.4? Does it avoid anvil repair cost?
3. Does Mending apply to a custom item held in main or off hand when tagged `enchantable`? What data setup (enchantable tag, supported slots) does it need?
4. Can a custom item set `max_damage`, `repairable`, `enchantable` purely via item data components?
5. Can a custom recipe type load a loot table as its result and pass the machine's enchantment level (Fortune) in the loot context?

Capture findings in `docs/research/`.

## Resolution

1. `crafting_transmute` copies the input's whole component patch (enchants, damage), supports `material_count` 1-8: vanilla JSON suffices for ring upgrades.
2. Grid repair drops all non-curse enchantments, fresh stack (no anvil cost, not enchant-preserving).
3. Mending works in any equipment slot incl. hands; `enchantable/durability` tag only gates application, so add custom items to it.
4. `max_damage`, `repairable`, `enchantable` are components set via `Item.Properties`; no item subclass.
5. Loot-table result recipe works: `LootTable.getRandomItems` with synthetic `TOOL` carrying Fortune.

Findings (26.2 bytecode, 26.4 unverified): [crafting-transmute-and-repair-facts](../../research/crafting-transmute-and-repair-facts.md).
