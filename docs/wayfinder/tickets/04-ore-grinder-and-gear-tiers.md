---
title: Ore Grinder and gear tiers
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Is ore doubling plausible vanilla, and under what constraints? Gear-set tier model (wood..diamond), what tiers gate, Fortune/Efficiency/Unbreaking carry-over via crafting, durability, recipe config surface (data-driven, loot-table randomness). Keep-vs-trim the Inspiration recipe list (wheat flour, ground metals, nitrate/sulfur gunpowder chain) per Charter.

## Resolution

**Doubling plausible, one step only.** Multiplication happens once: Silk Touch ore block → raw ore chunks. Double cost (Silk Touch trip + Blaze Power + gear wear) buys the bonus; gives Silk Touch ore blocks a real use. Grinder applies the gear set's own Fortune (automated Fortune; no Fortune pick needed while mining).
- Ceiling: Fortune III yield plus small top-tier bonus (about +1 average). Floor: 1x.
- **No-loop rule**: no grinding recipe may output its own input or anything that crafts/grinds back to it (raw chunk → chunks rejected: hopper loop = infinite ore). Added to Charter.

**Tiers.** Mirror vanilla tools: wood, stone, gold, iron, diamond, netherite. Gold: wood mining level, fast, low durability. Each recipe declares a minimum tier (hard gate, default from vanilla `needs_*_tool` tags). Higher tier = more yield or speed, never new recipes.

**Recipe type.** Custom data-driven `plausiblyvanilla:grinding` recipe: ingredient, minimum tier, result loot table. Randomness via loot tables (`apply_bonus` etc.); gear Fortune feeds loot context. Datapack override, no code.

**Trimmed items.** Cut: ground iron/gold/netherrack, wheat flour, nitrate, sulfur, gunpowder chain, ground → ingot/bread furnace recipes. Raw ore chunks (raw ore items) replace ground metals. Kept: ore multiplication plus obvious vanilla dust recipes (bone → bone meal, wool → string, cobblestone → gravel → sand, sugar cane etc.; exact default list belongs to build sessions).

**Blaze rods.** Grinds to Blaze Powder. Not a power loop (powder never turns back into rods); rod supply is the real power gate. Default by tier: stone 2 (vanilla), iron 2–3, diamond 3 guaranteed, netherite 3–4. Wood minimum-tier excluded (flavor: the tool would burn; no burning mechanic). Fortune shifts roll inside tier range, never above tier cap. Breeze rods: no recipe (vanilla crafts wind charges).

**Gear set crafting.**
- Wood set: crafting table.
- Stone, gold, iron, diamond: crafting-table ring upgrade (previous set center, about 8 tier material, config) via `crafting_transmute` so enchants carry over. Feasibility pending research ticket Crafting-transmute and repair facts.
- Netherite: smithing table, standard upgrade template + netherite ingot + diamond set (template consumed = cost; enchants carry natively).
- 4-pickaxe recipe rejected (not data-driven, chain too long).

**Enchants valid on set**: Fortune, Efficiency, Unbreaking, Mending, Fuel Efficiency. Silk Touch excluded. Mending works as vanilla: set held in hand while collecting XP. Controlled by `enchantable` tag.

**Durability and repair.** 1 durability per operation, vanilla Unbreaking. Max durability = tier pickaxe durability × config (default 3.5), `max_damage` component. Repair: `repairable` component (tier material), same-tier combine, grindstone. Vanilla "Too Expensive!" cap accepted; no anvil mixin.

**Speed.** Operation time = vanilla pick time per tier × config (default 0.8, slight automation advantage); Efficiency scales on top; no Haste. Netherite matches diamond speed base.

**Fuel.** Per Blaze Power model: 1 unit baseline; surcharge per Fortune/Efficiency level, reducible by Fuel Efficiency (25% per level). Exact surcharge numbers = build/balance.
