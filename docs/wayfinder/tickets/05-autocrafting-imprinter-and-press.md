---
title: Autocrafting: Recipe Imprinter and Item Press
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Does the card + imprinter + press design still earn its place given what vanilla already ships for autocrafting (see platform research)? If yes: platen tiers and recipe gating, card model, how recipes get configured to imprint, inventory sizes, automation sides. If no: what replaces it or what is the gap left.

## Resolution

**Autocrafting stays, slimmed to one machine: the Item Press.** Recipe Imprinter, Blank Recipe Cards, Printed Recipe Cards dropped. Gap vs vanilla Crafter: no redstone clock, recipe stored in block (survives chunk unloads; Crafter setups drift).

**Recipe source.** 3x3 ghost grid in the block entity (items not consumed). Recipe-book click fills the grid: recipe must be unlocked, player must hold the items, items copied not consumed. Hand-placing ghosts also allowed. Fallback if Fabric recipe-book integration costs too much: plain ghost grid only.

**Matching.** Input must be the exact ghost item (no tag substitution). Only recipes with result fully fixed by the grid; special/dynamic recipes (firework, map, dye, shield, repair) excluded, allow tag for datapacks. Grid matching no recipe: press idles, consumes nothing, spends no fuel; re-match on reload. Spent fuel for a started operation is lost.

**Operation.** One craft per operation, repeats while inputs last. No redstone. Fuel spent at start, inputs consumed at end. Removing inputs or platen stops the operation. Remainders (buckets) go to output. 9 input slots, 9 output slots. Hopper sides, comparator per Blaze Power model.

**Platen.** Tool item, vanilla tier ladder, same gear model as Ore Grinder (ring upgrades, smithing netherite, Mending, Efficiency, Unbreaking, Fuel Efficiency, ×0.8 speed, 1 durability per operation). Min tier per recipe = highest-tier ingredient via datapack-editable item tags (`#plausiblyvanilla:platen_tier/<tier>`); default wood; 3x3 needs at least stone; netherite ingredients need netherite.

**Fuel cost.** 1 baseline unit + 1 per 3 ingredient items consumed (rounded down), configurable. Fuel Efficiency reduces surcharge only.
