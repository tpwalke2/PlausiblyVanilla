---
title: Advancement tree
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

How do advancements and recipe-book unlocks guide progression (charter: "MUST be guided by advancements and recipe-book unlocks")? Tab placement, granularity, recipe unlock triggers, hidden vs visible, custom criteria. Graduated from fog "Advancement tree".

## Resolution

- **Placement**: no new root tab. Each advancement hangs off a vanilla tab at the vanilla step where the feature naturally begins (parents chosen at build).
- **Granularity**: about 10 total. One obtain/place advancement per feature (F1-F7), plus one first-tool-upgrade advancement for tiered features (Ore Grinder, Block Breaker, Block Placer).
- **Entry point**: obtaining a blaze rod unlocks the Blaze Power Core recipe and grants the "Blaze Power" advancement; its text states the goal, the mod's only hint outside the recipe book.
- **Recipe unlocks**: obtaining a Blaze Power Core unlocks all Machine recipes (every recipe contains one). Obtaining a Machine unlocks its tool item recipes.
- **Visibility**: all visible with vanilla-style descriptions. One hidden advancement: Spawner Heart, revealed after a Block Breaker first destroys a spawner.
- **Data-only**: all advancements and recipe unlocks are datapack JSON. Vanilla criteria only (`inventory_changed`, `placed_block`, `item_used_on_block`, ...). Custom criterion allowed only as a named, justified code exception in the feature map (e.g. "first cycle completed"); none planned.
- F7's existing silverfish-scale advancement is one of the per-feature advancements, not an extra.
