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

## Build refinement (ticket 05, 2026-12-15)

Brewing stand costs 1 per brew, so a part-full reserve always pays. Machines cost more than 1, so ticket 05 grilling settled the gap. Rules above stand; these extend them:

- **Cost spans fuel items**: pay what the reserve holds; when it empties, refill from one fuel item (still only at 0, never past the cap) and keep paying. Nothing wasted. E.g. reserve 2, cost 6: pay 2, refill 20, pay 4, reserve 16.
- **Affordability**: an operation starts only if reserve + fuel-slot items × units per item (capped) covers the whole cost. Otherwise it waits; nothing spent, no fuel taken. Only the fuel slot counts.
- **Cap limits storage only**: never what an operation costs. Lowered by `/reload`, a reserve above it drains through use; load floors at 0, never clamps.
- **Minimum cost**: the machine base raises any cost below 1 to 1.
- **Abort**: also when the operation's cost or duration changes mid-way (swap exploit). Same-price swaps continue.
- **Stale fuel**: bottom face may pull fuel-slot items no longer fuel (tuning changed), like furnace buckets. Bottom never inserts.
- **Remainders**: each fuel item consumed drops its crafting remainder on top of the machine.
- **Idle refill kept**: an empty reserve takes one fuel item at once, working or not. No decay.
- **Creative pick-block** copies the reserve, as vanilla does for furnace burn time. Accepted.
