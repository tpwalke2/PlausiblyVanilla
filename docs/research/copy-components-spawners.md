# copy_components and spawner mob type (researched 2026-12-13, inline)

Answers wayfinder ticket 13. Target: Minecraft 26.4, Fabric API `0.169.4+26.4`, Java 25.

Method: read real 26.4 jars from the Loom cache (`~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged-deobf/26.4/minecraft-merged-deobf-26.4.jar`, vanilla data from `~/.gradle/caches/fabric-loom/26.4/minecraft-extracted_server.jar`). 26.x is unobfuscated, so class and member names are real. No decompiler ran; findings come from `javap -p -c` bytecode (strings, call targets, field types). Logic claims below are "bytecode-read", not source-read.

## 1. copy_components: sources and what it can copy
- `CopyComponentsFunction` fields: `source`, optional `include`, optional `exclude`. Source codec accepts any entity, any block entity, any item stack (`anyEntity`, `anyBlockEntity`, `anyItemStack`). Wiki lists `block_entity`, `this`, `attacker`, `direct_attacker`, `attacking_player`, `target_entity`, `interacting_entity`, `tool`. Source: `net/minecraft/world/level/storage/loot/functions/CopyComponentsFunction.class`; minecraft.wiki/w/Item_modifier (community, corroboration only).
- `block_entity` source (`CopyComponentsFunction$BlockEntitySource.get`) calls `BlockEntity.collectComponents()`. Nothing else: no NBT, no `saveWithFullMetadata`.
- `run()` copies each component present in that map (filtered by include/exclude) onto the stack via `ItemStack.set(TypedDataComponent)`. Any item, any registered component type works as destination; no check that the item "wants" the component.
- `BlockEntity.collectComponents()` = `components` field (components that came in from the placing item stack and were not consumed) + `collectImplicitComponents(Builder)`. Base `collectImplicitComponents` is an empty method (bytecode: `return` only). Source: `net/minecraft/world/level/block/entity/BlockEntity.class`.
- `BlockEntity.applyComponents` stores leftover item components in `components`, after removing `minecraft:block_entity_data`, `minecraft:block_state`, and every component the BE read through `applyImplicitComponents`. So a spawner placed from an item carrying e.g. `custom_data` would keep that `custom_data`. Mob type does not travel that way.

## 1b. Spawner exposes mob type as a component? No
- `SpawnerBlockEntity` declares: `loadAdditional`, `saveAdditional`, ticks, update packet, `triggerEvent`, `setEntityId`, `setEntityData(TypedEntityData<EntityType<?>>, RandomSource)`, `getSpawner`. No `collectImplicitComponents`, no `applyImplicitComponents`. Source: `net/minecraft/world/level/block/entity/SpawnerBlockEntity.class` (javap member list).
- Spawner state lives in `BaseSpawner` fields (`spawnPotentials`, `nextSpawnData`, delays, ranges), serialized only in `saveAdditional` as NBT keys `Delay`, `MinSpawnDelay`, `MaxSpawnDelay`, `SpawnCount`, `MaxNearbyEntities`, `RequiredPlayerRange`, `SpawnRange`, `SpawnData` (nullable), `SpawnPotentials`. Source: `net/minecraft/world/level/BaseSpawner.class` (`save` ldc strings).
- `DataComponents` in 26.4 has no spawner-specific type (no name containing "spawn"). Relevant generic ones: `CUSTOM_DATA`, `ENTITY_DATA` (`TypedEntityData<EntityType<?>>`), `BLOCK_ENTITY_DATA` (`TypedEntityData<BlockEntityType<?>>`), `BUCKET_ENTITY_DATA`. Source: `net/minecraft/core/component/DataComponents.class`.
- Result: `copy_components` from a spawner BE yields an empty (or leftover-only) map. Mob type is NOT copyable via `copy_components`. Vanilla-confirmed pattern for contrast: `shulker_box.json` copies `custom_name`, `container`, `lock`, `container_loot`; `decorated_pot.json` copies `pot_decorations`; those BEs override `collectImplicitComponents`. Source: `data/minecraft/loot_table/blocks/{shulker_box,decorated_pot}.json`.
- `ENTITY_DATA` on an item is consumed in the other direction (spawn egg applied to a spawner calls `SpawnerBlockEntity.setEntityData`). Not a drop path.
- Version history: components and `copy_components` added 1.20.5 (24w09a); `components` field replaced by `include`/`exclude` in 24w13a; 1.21.9 pre-1 widened `source` (wiki, corroboration). No evidence found of spawner implicit components in any 26.x. 26.2/26.3 jars are cached but were not diffed (unverified for those versions; 26.4 is the target).

## 2. Vanilla spawner break behaviour
- Vanilla `data/minecraft/loot_table/blocks/spawner.json` is exactly `{"type":"minecraft:block","random_sequence":"minecraft:blocks/spawner"}`: no pools. Same for `trial_spawner.json` and `vault.json`. So the block drops nothing, Silk Touch or not (no condition reads enchantments). Source: `minecraft-extracted_server.jar`.
- XP: `SpawnerBlock.spawnAfterBreak(..., boolean dropExperience, ...)` does, if `dropExperience`: `popExperience(level, pos, 15 + nextInt(15) + nextInt(15))`, i.e. 15..43. It calls `popExperience` directly, not `tryDropExperience`, so the Silk Touch `minecraft:block_experience` effect (`set 0.0` in `data/minecraft/enchantment/silk_touch.json`) is not consulted (bytecode-read; inference). `Block.popExperience` is gated by gamerule `GameRules.BLOCK_DROPS`. Source: `net/minecraft/world/level/block/SpawnerBlock.class`, `Block.class`.
- `Block.dropResources(state, level, pos, be, entity, tool)` = `Block.getDrops(...)` then pop each stack, then `state.spawnAfterBreak(level, pos, tool, true, entity)`: XP always requested here. Tool gating (pickaxe needed) sits in the caller (`ServerPlayerGameMode.destroyBlock` -> `playerDestroy`); wiki says "pickaxe: 15-43 XP, other tools nothing, Silk Touch no drop" (community, consistent).
- Spawner item in survival has no mob data; Creative/`/give` with `block_entity_data` is the only way. Wiki (community).

## 3. Writing to a custom item / custom component
- `copy_components` can put any component type, including a mod-registered one, on any item, but only if the source BE exposes it in `collectComponents()`. Spawner does not, so there is nothing to carry. A mod could make it carry (see fallbacks).
- `minecraft:copy_custom_data` works. `CopyCustomDataFunction.run` reads `NbtProvider.get(ctx)`, applies each op (`source` NBT path, `target` NBT path, `op` replace/append/merge) and writes via `CustomData.set(DataComponents.CUSTOM_DATA, stack, tag)`. Destination is always `minecraft:custom_data` of whatever item the entry yields; item may be a custom item. Source: `CopyCustomDataFunction.class`, `CopyCustomDataFunction$CopyOperation.class`.
- NbtProvider `{"type":"minecraft:context","target":"block_entity"}` (`ContextNbtProvider$BlockEntitySource.get`) returns `BlockEntity.saveWithFullMetadata(level.registryAccess())`. That runs `saveAdditional`, so the tag contains `SpawnData`, `SpawnPotentials`, delays, ranges, plus `id`, `x`, `y`, `z`, and `components` if any. This is the datapack-only route. Source: `ContextNbtProvider$BlockEntitySource.class`, `BlockEntity.class`.
- Sketch (untested):
```json
{"function":"minecraft:copy_custom_data",
 "source":{"type":"minecraft:context","target":"block_entity"},
 "ops":[{"source":"SpawnData","target":"spawner.SpawnData","op":"replace"},
        {"source":"SpawnPotentials","target":"spawner.SpawnPotentials","op":"replace"}]}
```
  Known quirk to test: `SpawnData` is stored nullable (`storeNullable`), so absent key means op is skipped (`CopyOperation.apply` skips when source path matches nothing). Custom data is arbitrary NBT, not a typed component; reading it back needs mod code that parses `SpawnData` (codec `SpawnData.CODEC`) and applies it on a spawner via `BaseSpawner.setEntityData`/`load`.

## 4. Loot context requirements
- Param set `minecraft:block` (`LootContextParamSets.BLOCK`): `BLOCK_STATE`, `ORIGIN`, `TOOL` required; `THIS_ENTITY`, `BLOCK_ENTITY`, `EXPLOSION_RADIUS` optional. Corrected 2026-12-14: this note first listed `TOOL` as optional, which was wrong; source-read and runtime-proven in `docs/research/fortune-synthetic-tool.md` sections 2 and 8 (`create(BLOCK)` without `TOOL` throws `Missing required parameters`). Any caller building `LootParams` for `block` must supply `TOOL`.
- `copy_components` and `copy_custom_data` with `block_entity` each add `LootContextParams.BLOCK_ENTITY` to `getRequiredParams()`. A table whose `type` set lacks `BLOCK_ENTITY` fails validation; `minecraft:block` has it.
- `Block.getDrops(BlockState, ServerLevel, BlockPos, BlockEntity, Entity, ItemInstance tool)` builds `LootParams.Builder(level)` with `ORIGIN = Vec3.atCenterOf(pos)`, `TOOL`, optional `THIS_ENTITY`, optional `BLOCK_ENTITY`, then `BlockState.getDrops(builder)` adds `BLOCK_STATE` and uses the block's own loot table (empty list if the block has no table). Source: `Block.class`, `BlockBehaviour.class`.
- Block Breaker simulating a break: call `Block.getDrops(state, serverLevel, pos, level.getBlockEntity(pos), null, syntheticTool)` before removing the block. `getBlockEntity` must be read first; it is gone after `removeBlock`. Pass the real Breaker Head as `tool`; a synthetic `ItemStack` (e.g. a netherite pickaxe, optionally with Silk Touch if a table needs it) also works as TOOL. For a mod-owned table, build `LootParams` yourself with `LootContextParamSets.BLOCK` and the same params (`ORIGIN`, `BLOCK_STATE`, `TOOL`, plus optional `BLOCK_ENTITY`), then resolve the table with `server.reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE).flatMap(l -> l.get(key))` and call `getRandomItems(params)`. Do not use `reloadableRegistries().getLootTable(key)`: it returns an empty table silently when the key is missing (`docs/research/fortune-synthetic-tool.md` section 3).
- `getDrops` does NOT award XP. XP only comes from `dropResources` / `spawnAfterBreak`. Decide whether the Block Breaker should pay 15..43 XP (vanilla pickaxe behaviour) or skip it.

## 5. Gotchas / mixins
- Vanilla `blocks/spawner` table is empty. To drop a custom item you override it with a datapack table at `data/minecraft/loot_table/blocks/spawner.json` (affects all breakers, incl. players: they would then also get the item; probably unwanted), or use a mod-owned table (`data/plausiblyvanilla/loot_table/...`) invoked only by the Block Breaker. Recommended: mod-owned table. Do not override the vanilla spawner table.
- Mixins not needed if `copy_custom_data` is acceptable. Mixin needed only to make `copy_components` work: target `SpawnerBlockEntity`, override `collectImplicitComponents(DataComponentMap.Builder)` (inherited protected method; Mixin may add an override) to add a mod-registered component. Stronger option, no mixin: register a custom loot function via `BuiltInRegistries.LOOT_FUNCTION_TYPE` (a `Registry<MapCodec<? extends LootItemFunction>>`) that reads `LootContextParams.BLOCK_ENTITY`, casts to `SpawnerBlockEntity`, and writes a typed component. Not verified in a running game.
- Trial spawners and vaults are separate block entities with different data; not covered.
- Data attachments (Fabric) are not data components, so `copy_components` will not copy them.
- Datagen: `copy_custom_data` builder exists as `CopyCustomDataFunction.copyData(NbtProvider)` (not checked in this pass; unverified).

## Open / not verified
- No game run. All behaviour from bytecode and data files; nothing executed.
- `LootContextParamSets.BLOCK` required/optional split: resolved 2026-12-14 (source-read, see `docs/research/fortune-synthetic-tool.md`).
- 26.2 and 26.3 behaviour not diffed. Earlier versions from wiki only.
- Silk Touch not zeroing spawner XP is inferred from the call (`popExperience` vs `tryDropExperience`).
- Whether `copy_custom_data` skips a missing/null `SpawnData` cleanly, and tag size/shape with default spawner (vanilla spawner via `/setblock` has `SpawnPotentials` only, may lack `SpawnData`).
- Custom loot function registration path, Mixin override on an inherited protected method: not compiled here.
- Fabric docs and Fabric API source not consulted for loot-function registration (no Fabric API loot-function registry found in the cached modules list).

## Verdict for ticket 13
**Needs code exception for `copy_components`; works via `copy_custom_data` as a datapack-only fallback.**
- `copy_components` with `block_entity` does NOT carry the mob type: `SpawnerBlockEntity` exposes no data component (no `collectImplicitComponents` override; no spawner component in `DataComponents`).
- `minecraft:copy_custom_data` with source `{"type":"minecraft:context","target":"block_entity"}` DOES expose `SpawnData` and `SpawnPotentials` (via `saveWithFullMetadata`), and writes them into the item's `custom_data`. Fits a custom item. Needs mod code to read it back.
- Cleanest typed route: mod-registered loot function (or a mixin adding `collectImplicitComponents` to `SpawnerBlockEntity`) producing a mod-owned typed component (e.g. `plausiblyvanilla:spawner_mob`); then plain `copy_components` or the custom function in a mod-owned table works.
- Recommend a `/prototype` game test before committing: (1) `getDrops` on a spawner (`/setblock ... spawner{SpawnData:{entity:{id:"minecraft:zombie"}}}` and one with only `SpawnPotentials`) with a synthetic pickaxe, a mod table using the `copy_custom_data` snippet above; assert `custom_data` contains the zombie id; (2) same for a spawner with no `SpawnData` key; (3) confirm `getBlockEntity` is read before block removal; (4) confirm no XP unless `dropResources` path is used; (5) round-trip: apply stored data back with `SpawnerBlockEntity.setEntityData`/`BaseSpawner.load`.

Sources: 26.4 jars `minecraft-merged-deobf-26.4.jar` (classes `CopyComponentsFunction`, `CopyCustomDataFunction`, `ContextNbtProvider$BlockEntitySource`, `BlockEntity`, `SpawnerBlockEntity`, `BaseSpawner`, `SpawnerBlock`, `Block`, `DataComponents`, `LootContextParamSets`) and `minecraft-extracted_server.jar` (`data/minecraft/loot_table/blocks/{spawner,trial_spawner,vault,shulker_box,decorated_pot}.json`, `data/minecraft/enchantment/silk_touch.json`); minecraft.wiki/w/Item_modifier and minecraft.wiki/w/Monster_Spawner (community, corroboration only).
