---
title: Block Placer and Block Breaker
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Spawner-break rules settled in Mob Farm behavior ticket (diamond+, fixed 20 units, yields Spawner Heart, no Silk Touch).

Do Block Placer / Block Breaker earn a place vs vanilla dispenser, dropper, crafter? Gear use (tool item, tier, enchantments), spawner Silk Touch, Blaze Power cost. Seed in `Inspiration.md`; it says to settle Mob Farm behavior first.

## Resolution

Inclusion test: both pass (vanilla-plausible, fill gap: vanilla dispenser places few blocks, nothing breaks tool-gated blocks, Blaze Power only). Two separate Machines.

**Shared rules.** Blaze Power model (20-unit Reserve, fuel slot, furnace-style hopper sides, comparator). Run on a config-driven cycle while Reserve and valid work exist; redstone signal pauses (hopper-lock style); no pulse, no clock. Empty tool slot = idle. Tool items follow the same progression ladder as other machine tool items (wood to netherite; crafting-table ring upgrades, netherite via smithing). Fuel Efficiency cuts surcharge at 25%/level, never the 1-unit baseline. Durability: 1 point per operation, vanilla chance-based Unbreaking, Mending allowed.

**Block Breaker.**
- Own tool item (name TBD, working "Breaker Head"), not the Grinding gear set, not a player tool. One head covers all block classes; mineable set is a datapack-editable tag (`plausiblyvanilla:breaker_mineable`) seeded from pickaxe/axe/shovel/hoe tags plus leaves/wool/cobweb.
- Gated breaking on tier by vanilla `incorrect_for_*_tool` logic (obsidian needs diamond; diamond ore needs iron). Block the tier can't harvest is refused, never destroyed without drops.
- Enchants: Fortune, Silk Touch (mutually exclusive as vanilla), Efficiency, Unbreaking, Mending, Fuel Efficiency. Silk Touch allowed here (melon, mushroom blocks, leaves); Grinding gear set exclusion and ore-doubling cost unchanged, since Breaker is stationary.
- Break time = vanilla destroy time at head tier speed, Efficiency, × config factor (default 0.8); harder blocks slower.
- Fuel: 1 baseline + surcharge per Efficiency and Fortune level (Silk Touch counts as one level). Spawners: fixed 20, no Fuel Efficiency, diamond-tier head or better, Spawner Heart + vanilla XP, trial spawners unbreakable, no Silk Touch spawner move (Mob Farm ticket).
- Stops with 1 durability left; head never lost.
- Drops spawn as item entities in front of the face; no output buffer; hoppers collect.

**Block Placer.**
- Own tool item (name TBD, working "Mason's Trowel"), same ladder, enchants Efficiency, Unbreaking, Mending, Fuel Efficiency. Tier sets speed only; no placement gating.
- 9-slot hopper-fed input inventory; places one block per cycle into air or a replaceable block at its face. Any block item (incl. Mob Farm); no fluids, buckets, or spawn eggs.
- Cycle: config default 1 s × tier ratio × Efficiency. Fuel 1 baseline + Efficiency surcharge; 1 durability per placement.

**Loops.** Charter no-loop rule covers recipes; Placer and Breaker have none, exempt. Fortune on crafted blocks is a balance check at build.

**Deferred.** Tool item names; machine recipes; exact surcharge numbers; seed contents of `breaker_mineable`.
