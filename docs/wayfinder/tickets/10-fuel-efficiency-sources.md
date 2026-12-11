---
title: Fuel Efficiency sources
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

How do players obtain Fuel Efficiency I-III? Enchanting-table tag, loot tables (fishing, dungeon, stronghold, mineshaft, temple, fortress), librarian trade levels and costs. Must respect: datapack enchantment, tool-item-only scope, 25% surcharge cut per level (see Blaze Power model ticket). Seed in `Inspiration.md`.

## Resolution

- **Enchanting table**: yes, all tool items (via item tag below), non-treasure books too. Weight 2 (rarer than Unbreaking), per-level min cost scales like Unbreaking.
- **Loot**: Fuel Efficiency books (up to II, never III) added to **mineshaft chests, nether fortress chests, fishing treasure** only. Dungeon, stronghold, temples, bastion, end city, ancient city excluded. Exact injection mechanics (Fabric loot event vs datapack, where weights live) deferred to fog: mod organization paradigm.
- **Librarian**: via `#minecraft:tradeable`, I-III, vanilla price formula, no custom trade logic.
- **Exclusivity**: none. Not curse, no `exclusive_set`; stacks with Efficiency, Fortune, Unbreaking, Mending.
- **Tool-item scope**: one item tag `#plausiblyvanilla:enchantable/fuel_efficiency` drives table, anvil, trade validity. Seed's crucible/kettle targets deferred to Smeltery/Brewery/Silicon inclusion ticket, which extends the tag if it lands.
- **Tuning**: datapack-only (tag removal disables table/trades; loot weights in datapack JSON). No separate config file for sources.
