# Plausibly Vanilla: Machines

Vanilla-feeling automation Mojang could plausibly ship. Five machines that look like furnaces, run on Blaze Powder and work with hoppers. No cables, no energy bars, no new ores or mobs.

**In development.** No version is published yet.

## Getting started

1. Get a blaze rod. It unlocks the **Blaze Power Core** recipe.
2. Craft the Core from a blaze rod, blaze powder and iron nuggets. It unlocks every machine recipe.
3. Craft a machine. It unlocks the tools that machine uses.
4. Put Blaze Powder in the fuel slot. One powder is 20 units of heat; most operations cost 1 or a few.

## Machines

| Machine | Does | Works with |
|---------|------|------------|
| **Ore Grinder** | Grinds ore blocks (mined with Silk Touch) into their raw drops, with Fortune from the gear. Also grinds blaze rods into powder | Grinding Gear |
| **Item Press** | Crafts one crafting-table recipe over and over. Set the pattern by hand or from the recipe book; no redstone clock needed | Printing Platen |
| **Block Breaker** | Breaks the block in front of it. Fortune, Silk Touch and Efficiency on the head apply | Breaker Head |
| **Block Placer** | Places blocks from its inventory into the space in front of it | Placer Arm |
| **Mob Farm** | Spawns real mobs, as a vanilla spawner does | Spawner Heart |

- Hoppers feed items in from the top and Blaze Powder in from the sides. The Ore Grinder and Item Press give their results out of the bottom.
- The Block Breaker drops what it breaks where the block was.
- A redstone signal pauses the Block Breaker and Block Placer.
- Breaking a machine loses the heat stored inside it.

## Tools

Grinding Gears, Printing Platens, Breaker Heads and Placer Arms come in wood, stone, gold, iron, diamond and netherite. A better tier handles more recipes or blocks, or works faster. Upgrade a tool by surrounding it with the next material; netherite uses the smithing table.

**Fuel Efficiency** (I to III) is an enchantment that cuts the extra fuel a tool costs: for Fortune, Silk Touch or Efficiency, or for big recipes in the Item Press. It never cuts the basic cost of 1, so on a Placer Arm it only matters with Efficiency. Find it at the enchanting table, from librarians, in mineshafts and nether fortresses, or by fishing.

## Spawner Hearts

A Block Breaker with a diamond or netherite head can destroy a monster spawner. The spawner drops its Heart, which remembers its mob. Put the Heart in a Mob Farm to spawn that mob.

This works on spawners holding one of the mobs vanilla spawners naturally hold: zombie, skeleton, spider, cave spider, silverfish, blaze or magma cube. The Breaker leaves any other spawner alone.

## For modpacks

Recipes, loot and balance numbers are datapack files, so a datapack can change them, and `/reload` applies the change. Every machine recipe uses the Blaze Power Core: change that one recipe to move all machines earlier or later.

## Requirements

Fabric Loader and [Fabric API](https://modrinth.com/mod/fabric-api). Nothing else.

## Links

- [Source code](https://github.com/tpwalke2/PlausiblyVanilla)
- [Report a problem](https://github.com/tpwalke2/PlausiblyVanilla/issues)
- [License: MIT](https://github.com/tpwalke2/PlausiblyVanilla/blob/main/LICENSE)

Part of the Plausibly Vanilla family: small standalone mods with one rule. If Mojang shipped it in a snapshot, it must not look out of place.
