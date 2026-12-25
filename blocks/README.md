# Plausibly Vanilla: Blocks

Block variants vanilla skipped, made the way Mojang makes them for other blocks.

**In development.** No version is published yet.

## Quartz

| Block | Recipe | Makes |
|-------|--------|-------|
| **Quartz Door** | 6 Nether Quartz, 2 wide and 3 high | 3 |
| **Quartz Trapdoor** | 6 Nether Quartz, 3 wide and 2 high | 2 |

Both have the shape of any other door or trapdoor. They mine like a Block of Quartz: fast with a pickaxe, and breaking one without a pickaxe drops nothing. Picking up Nether Quartz unlocks the recipes.

**They open by hand only.**

- Redstone, buttons, levers, pressure plates and wind charges do not move them.
- Villagers open the door and close it behind them. So do other mobs that use doors, such as piglins.
- Zombies and vindicators cannot break or open the door. They may still walk up to it and wait there.

## Glass

Glass and all 16 colors of Stained Glass each come in six more shapes.

| Block | Recipe | Makes |
|-------|--------|-------|
| **Slab** | 3 glass in a row | 6 |
| **Stairs** | 6 glass in a stair shape | 4 |
| **Bricks** | 4 glass in a square | 4 |
| **Brick Slab** | 3 glass bricks in a row | 6 |
| **Brick Stairs** | 6 glass bricks in a stair shape | 4 |
| **Chiseled** | 2 matching glass slabs, stacked | 1 |

They behave like the glass they are made of.

- They break without a drop unless the tool has Silk Touch.
- Light passes through, and mobs do not spawn on them.
- A face fully covered by the same glass is hidden, whatever the two shapes. A vanilla glass block still draws its own side toward them.
- Stained shapes tint a beacon beam in their color, plain ones do not.

## For modpacks

Recipes, drops and tags are datapack files. To remove a block from play, override its recipe.

## Requirements

Fabric Loader and [Fabric API](https://modrinth.com/mod/fabric-api). Nothing else.

## Links

- [Source code](https://github.com/tpwalke2/PlausiblyVanilla)
- [Report a problem](https://github.com/tpwalke2/PlausiblyVanilla/issues)
- [License: MIT](https://github.com/tpwalke2/PlausiblyVanilla/blob/main/LICENSE)

Part of the Plausibly Vanilla family: small standalone mods with one rule. If Mojang shipped it in a snapshot, it must not look out of place.
