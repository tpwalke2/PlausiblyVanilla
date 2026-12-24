# Hand-only door and trapdoor on 26.4 (researched 2026-12-23)

Answers family ticket 04a. Gates 04.

Source: decompiled 26.4 sources (`minecraft-merged-*-sources.jar` in `.gradle/loom-cache`) and vanilla data in `minecraft-merged.jar`. Read, not run.

## Block set type does not control redstone

- `BlockSetType.canOpenByHand` gates `useWithoutItem` only.
- `DoorBlock.neighborChanged` and `TrapDoorBlock.neighborChanged` react to redstone for every type. `getStateForPlacement` also opens a block placed into a signal.
- No set type gives "hand only". Need subclasses (`protected` constructors force them anyway) that:
  - override `neighborChanged` to skip redstone. Door: keep `super` behavior for survival, which lives in `updateShape`, so empty override is enough.
  - override `getStateForPlacement` to force `OPEN=false`, `POWERED=false`. Keep `null` return (door with no room).
- Buttons, pressure plates, levers all go through `neighborChanged`, so one override covers them.

## Set type to use

- `BlockSetType.STONE`: `canOpenByHand=true`, block sound set `STONE` (quartz block sets no sound, so stone). Open and close sounds are iron door sounds: vanilla has no quartz or stone door sound.
- `canOpenByWindCharge=true` on `STONE` and wood types. `onExplosionHit` toggles the block on wind charge. Not redstone.
- Own `BlockSetType` record instance is possible (public constructor) if any flag must differ.

## Villagers

- Two parts, both needed:
  - Pathfinding: `WalkNodeEvaluator` reads any `DoorBlock` with `canOpenByHand` as `DOOR_WOOD_CLOSED`, walkable when mob can open doors.
  - Opening: `InteractWithDoor` acts only on blocks in `#minecraft:mob_interactable_doors` that are `DoorBlock`. Vanilla contents: `#wooden_doors` and copper doors.
- Without the tag, villager paths to door and cannot open it. Add `quartz_door` to the tag.
- Same behavior serves piglins, piglin brutes, copper golems.
- No vanilla mob operates trapdoors. "Villager openable" applies to the door only.

## Hostile mobs

`DoorBlock.isWoodenDoor` means `canOpenByHand`, not wood. So, for quartz door as for copper doors:

- Zombies with door-breaking break it on Hard, `mobGriefing` on.
- Vindicators break or open it in raids.

Blocking this needs a mixin on `isWoodenDoor`, or `canOpenByHand=false` with own `useWithoutItem` override (also loses villager pathing). Not recommended.

## Data needed

- Tags `minecraft:doors`, `minecraft:trapdoors` (block and item). `#doors` and `#trapdoors` feed `blocks_motion_no_leaves` (heightmaps, fluid flow, suffocation), `MoveControl` jump check, `pathfinding_drop_down`.
- Not `wooden_doors` or `wooden_trapdoors` (fuel, wood recipes).
- `minecraft:mineable/pickaxe`, plus `requiresCorrectToolForDrops`, `strength(0.8F)` as quartz block. Also `noOcclusion()`, `pushReaction(PushReaction.POPPED)` as iron door.
- Door loot table drops on `half=lower` only, copy `blocks/oak_door.json`.
- Recipe yields match vanilla: 6 planks give 3 doors, or 2 trapdoors.
