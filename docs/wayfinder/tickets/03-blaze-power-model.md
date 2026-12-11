---
title: Blaze Power model
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Also: Blaze Power Core recipe (crafted item, vanilla blaze materials, configurable; machine recipes MUST use it, see `docs/charter.md`).

Rules of Blaze Power shared by every machine: units per Blaze Powder, when fuel burns (start of operation), reserve behavior on break, hopper/side automation convention, comparator convention, Fuel Efficiency enchantment (where it applies, how it obtains), Haste beacon speed-up. What is common to all machines vs per-machine? Does the model still read as brewing-stand-plausible?

## Resolution

Common rules for every machine (per-machine numbers stay in machine tickets):

- **Fuel unit model**: brewing-stand clone. 1 Blaze Powder = 20 units. Reserve caps at 20. Reserve at 0 with powder in fuel slot: consume 1 powder, refill to 20. Base cost 1 unit per operation; machines MAY add a surcharge. Units-per-item in a datapack data map (default: Blaze Powder = 20, only vanilla entry). Fuel slot accepts only items in the map.
- **Burn timing**: units deducted at operation start. Abort (input or tool removed) = units lost, no refund. Input consumed on completion only.
- **Break**: block, fuel slot and all contents drop. Loaded reserve lost. No reserve kept on pickup.
- **Hoppers/droppers**: furnace convention. Top = work input, sides = fuel, bottom = output. Tool slots (gear set, platen) not hopper-fed at the common level; machine tickets may override. No facing-dependent sides. Pipe/conduit-mod side distinction rejected as speculative future-proofing.
- **Comparator**: vanilla container-fullness over all slots, 0-15, no custom signal.
- **Fuel Efficiency**: datapack enchantment, max level III, on the **tool item only** (grinding gear set, platen, any future tool). Machine blocks are not enchantable. Each level cuts the machine's **surcharge** by 25%; baseline 1 unit never reduced. Machines without a tool item get no Fuel Efficiency. Sources (enchanting table, loot tables, librarian trades, levels) deferred; see map fog.
- **Haste beacon speed-up**: dropped. Machine speed comes from tool-item enchantments (Efficiency), set in machine tickets. Potion Haste does not affect machines.
- **Blaze Power Core**: crafting-table recipe, datapack-configurable, vanilla ingredients only. Starting default: Blaze Rod center, 4 Blaze Powder cardinal, 4 Iron Nuggets corners, yields 1 Core. Hard ingredient in every machine recipe. Retune when machine recipes are built.

Brewing-stand plausibility: holds. Every rule mirrors brewing stand or furnace behavior except Fuel Efficiency (new enchantment, tool-item scoped).
