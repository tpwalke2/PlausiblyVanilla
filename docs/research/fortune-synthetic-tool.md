# Fortune via synthetic `TOOL` in a loot-table recipe (researched 2026-12-14)

Answers the research gate for wayfinder ticket 07 (Ore Grinder) and, by extension, Block Breaker (ticket 11, `docs/wayfinder/tickets/09-block-placer-and-breaker.md`). Target: Minecraft 26.4, Fabric API `0.169.4+26.4`, Java 25.

Method: three layers, labelled per claim.
- **source-read**: decompiled real 26.4 classes with Vineflower 1.11.1 (downloaded to a scratch dir, run on `~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-merged-deobf/26.4/minecraft-merged-deobf-26.4.jar`; names are real, 26.x unobfuscated). Vanilla data from `~/.gradle/caches/fabric-loom/26.4/minecraft-extracted_server.jar` and `data/**` inside the merged jar. Fabric API source from the official `maven.fabricmc.net` sources jar of `fabric-loot-api-v3`.
- **bytecode-read**: `javap -p -c` for signatures and call targets.
- **runtime-proven**: throwaway Fabric server game tests run on a copy of this repo in a scratch dir (`./gradlew runGameTest --offline`, all green). Source tree untouched (`git status` unchanged: only the two pre-existing changes). Probe tests rolled loot tables 4000 times per cell and logged averages.
- **inference**: marked.

Built on `docs/research/copy-components-spawners.md` section 4 and `docs/research/crafting-transmute-and-repair-facts.md` section 5. Corrections to both are in section 8.

## 1. Does `apply_bonus` read Fortune from `TOOL`? Yes.
- `ApplyBonusCount.run(ItemStack, LootContext)` (source-read): `ItemInstance tool = context.getOptional(LootContextParams.TOOL); if (tool != null) { int level = EnchantmentHelper.getItemEnchantmentLevel(this.enchantment, tool); itemStack.setCount(formula.calculateNewCount(context.getRandom(), itemStack.getCount(), level)); }`. `TOOL` null: function is a silent no-op (count unchanged). Source: `net/minecraft/world/level/storage/loot/functions/ApplyBonusCount.class`.
- Helper: `EnchantmentHelper.getItemEnchantmentLevel(Holder<Enchantment>, ItemInstance)` = `piece.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(holder)` (source-read). Reads only the `minecraft:enchantments` component. No slot check, no `supported_items` check, no item-type check. Source: `net/minecraft/world/item/enchantment/EnchantmentHelper.class`.
- Formulas (source-read, `ApplyBonusCount$OreDrops`, `$UniformBonusCount`, `$BinomialWithBonusCount`), all take `(RandomSource, count, level)`:
  - `ore_drops`: level 0 returns count; else `bonus = max(0, nextInt(level + 2) - 1); count * (bonus + 1)`. Fortune III average = 2.2 (1,1,2,3,4).
  - `uniform_bonus_count` (JSON param `bonusMultiplier`): `count + nextInt(bonusMultiplier * level + 1)`.
  - `binomial_with_bonus_count` (params `extra`, `probability`): `level + extra` Bernoulli rounds, each adds 1.
- Needs an enchantment `Holder`? The loot JSON holds `Holder<Enchantment>` (`Enchantment.CODEC`). Your synthetic stack must contain the **same `Holder` instance**: `ItemEnchantments` stores `Object2IntOpenHashMap<Holder<Enchantment>>` and `Holder$Reference` does not override `equals` (bytecode-read: javap shows no `equals`/`hashCode`), so identity decides. Get it from live registry access, same as vanilla does for every enchanted tool:
  `level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE)` (`HolderGetter.getOrThrow(ResourceKey)` returns `Holder$Reference`).
  Runtime-proven: `level.registryAccess()` and `server.registryAccess()` lookups return the identical instance, and a stack enchanted that way drives vanilla `iron_ore` to avg 2.20 (F3) vs 1.00 (F0). Survives `/reload` (stack built before reload still works after; fresh stack works too; enchantment registry is not reloadable).
- Datapack-defined enchantments: all 26.x enchantments are datapack JSON (`data/minecraft/enchantment/fortune.json` is a plain file; no `effects`, only `slots`/`supported_items`/costs). `apply_bonus` accepts any enchantment id in the `"enchantment"` field, so mod/datapack enchantments (e.g. Fuel Efficiency) go through the same path. Fortune is not a "special" effect: it is hard-wired by the loot functions that name `minecraft:fortune`. A datapack that deletes `fortune.json` makes `getOrThrow(Enchantments.FORTUNE)` throw; guard it.
- Synthetic stack of a different item than real gear: works. Runtime-proven: `WOODEN_SHOVEL` and `NETHERITE_PICKAXE` with Fortune III give identical averages (2.206 / 2.202 on `iron_ore`). Item type is only visible to `match_tool` predicates that test `items` (e.g. `minecraft:tool/can_shear` = `items: minecraft:shears`). Ore tables do not.
- Build the stack: `ItemStack.enchant(Holder, int)` calls `EnchantmentHelper.updateEnchantments`, which returns without change when the stack has no `ENCHANTMENTS` component (source-read). Default-initialized items have it (`DataComponents.COMMON_ITEM_COMPONENTS` sets `ENCHANTMENTS = EMPTY`, bytecode-read; runtime-proven on shovel/pickaxe). Safer: set the component directly:
  ```java
  ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
  m.set(fortuneHolder, fortuneLevel);                 // set(...) <=0 removes
  tool.set(DataComponents.ENCHANTMENTS, m.toImmutable());
  ```
  (`ItemEnchantments` constructor is private; use `Mutable`. Level range 1..255.)
- `table_bonus` (`BonusLevelTableCondition`, used by leaves/crops) also reads only `TOOL` via the same helper; `TOOL` null means level 0 (source-read). `random_chance_with_enchanted_bonus` reads `ATTACKING_ENTITY` instead (Looting): not a Fortune route.

## 2. Param set for a recipe
Registered sets in 26.4 (source-read, `LootContextParamSets`; `ContextKeySet` = `required` + `optional`, `allowed()` = union). Names are `minecraft:`-prefixed registry keys in `BuiltInRegistries.CONTEXT_KEY_SET`:

| Set | required | optional |
|---|---|---|
| `block` | `BLOCK_STATE`, `ORIGIN`, **`TOOL`** | `THIS_ENTITY`, `BLOCK_ENTITY`, `EXPLOSION_RADIUS` |
| `fishing` | `ORIGIN`, `TOOL` | `THIS_ENTITY` |
| `vault` | `ORIGIN` | `THIS_ENTITY`, `TOOL` |
| `chest` | `ORIGIN` | `THIS_ENTITY` |
| `gift` | `ORIGIN`, `THIS_ENTITY` | none |
| `empty` | none | none |
| `generic` (default for a table with no `type`) | all 16 keys required | none |

- **`TOOL` is required in `block`**, not optional (see section 8). Runtime-proven: `create(BLOCK)` without TOOL throws `IllegalArgumentException: Missing required parameters: [<parameter minecraft:tool>]`.
- Enforcement point: `LootParams.Builder.create(ContextKeySet)` -> `ContextMap.Builder.buildAndValidate` throws on (a) any supplied key not in `allowed()`, (b) any `required()` key missing (source-read). Runtime-proven: `TOOL` with `chest` throws `Parameters not allowed in this parameter set: [tool]`; `TOOL`+`ORIGIN` with `empty` throws likewise. So the set you pass to `create` must allow every key you supply.
- What a recipe can supply: `ORIGIN` (machine block center, `Vec3.atCenterOf(pos)`), `TOOL` (synthetic stack), `BLOCK_STATE` (inference: default state of the ingredient's `BlockItem` block; for non-block ingredients use `Blocks.AIR.defaultBlockState()` or skip by using `vault`/`fishing`). No entity needed.
- **Recommendation: evaluate with `LootContextParamSets.BLOCK`** and supply `ORIGIN`, `BLOCK_STATE`, `TOOL`. Reason: it allows a superset of what `vault`/`fishing`-declared tables use, and it lets a recipe point straight at vanilla block tables. Runtime-proven: vanilla `minecraft:blocks/iron_ore` evaluated this way with Fortune III gives raw iron avg 2.20; with Silk Touch gives `iron_ore`.
- Declared table `type` vs evaluation set: **not checked at evaluation.** `LootTable.getRandomItems*` never compares `paramSet` to the `LootParams` (source-read). The declared `type` is used only at load-time validation (`LootDataType.TABLE` context getter = `LootTable::getParamSet`). Runtime-proven: a table declared `minecraft:vault` evaluated with a `BLOCK` params object works (avg 2.217). A mod author can therefore declare `minecraft:block`, `minecraft:vault` or `minecraft:fishing` for grinding tables. Type must `allow` every key its functions require (next bullets).
- Load-time validation (source-read + runtime-proven):
  - `ApplyBonusCount.getRequiredParams() = {TOOL}`; `LootItemConditionalFunction$ContextUser.validateCustom` -> `LootContextUser.validateContextUsage` reports `ParametersNotProvidedProblem` as an **Error** when `TOOL` is not in the table type's `allowed()`.
  - Errors are fatal: `VanillaRegistries.validateLootData` throws `IllegalStateException("Failed to validate loot data, see logs")` from `ReloadableServerRegistries.createAndValidateFullContext` (server start and `/reload` both fail). Runtime-proven with a table `type: minecraft:chest` + `apply_bonus`: server aborts at boot.
  - `match_tool` (`MatchTool implements LootItemCondition.ContextUser`, `requiredContextParams() = {TOOL}`) in a type that does not allow `TOOL`: only a **Warning** "Condition is always false in context [...]", table loads, branch is dead. Runtime-proven (`chest` + `tool/can_silk_touch`).
  - Parse errors are also fatal (`Failed to load registries due to errors`). 26.4 JSON shape reminders: function and condition objects use key `"type"` (not `"function"`; `"function"` failed with `No key type in MapLike`), entries use `"modifier"` (list) and `"condition"` (single).
  - Table without `type` loads (defaults leniently to `generic`, whose `allowed` contains everything). Runtime-proven (table with `apply_bonus`, no `type`, loads). Warning: you cannot build `LootParams` for `generic` (16 required keys); evaluate with `BLOCK` anyway.
- Missing-param behaviour at evaluation (source-read, plus runtime where noted):
  - `survives_explosion` (`ExplosionCondition`): no `EXPLOSION_RADIUS` -> `true`. `explosion_decay` (`ApplyExplosionDecay`): no radius -> stack unchanged. Runtime-proven: every probe table contains `explosion_decay`; averages match pure Fortune math.
  - `match_tool`: `tool == null` -> false. `table_bonus`: tool null -> level 0. `apply_bonus`: tool null -> no-op.
  - `match_block` (`MatchBlock`): `blockState == null` -> false; `requiredContextParams` = `BLOCK_STATE` (+`BLOCK_ENTITY` if the predicate inspects NBT). **`block_state_property` no longer exists in 26.4**; the registered condition ids are `inverted, any_of, all_of, random_chance, random_chance_with_enchanted_bonus, entity_properties, killed_by_player, entity_scores, match_block, match_tool, table_bonus, survives_explosion, damage_source_properties, location_check, weather_check, time_check, int_value_check, float_value_check, enchantment_active_check, environment_attribute_check` (`LootItemConditionTypes`). 195 vanilla tables use `match_block`; 0 use `block_state_property`.
  - Net: a table needing missing params does not throw at runtime; conditions go false, functions no-op. Silent failure, so author tables to the declared type and add a game test per shipped grinding table.
- Can a mod register its own `LootContextParamSet`? Yes in principle (inference from API): `ContextKeySet.Builder` is public (`required(...)`, `optional(...)`, `build()`); `LootContextParamSets.register` is private, but its body is `Registry.register(BuiltInRegistries.CONTEXT_KEY_SET, ResourceKey<ContextKeySet>, set)`, and the `type` codec is `BuiltInRegistries.CONTEXT_KEY_SET.byNameCodec()` so a mod id resolves in JSON. Not tested. **Not recommended**: no need (`block` fits), extra registry entry, possible Fabric registry-sync side effects (unverified). `LootContextParams` keys: `ContextKey.vanilla(...)` is the vanilla factory; mod keys would need a different factory (not checked).

## 3. Exact 26.4 API shape (bytecode-read, javap; source-read where noted)
All in `net.minecraft.world.level.storage.loot`.
```java
// LootParams.Builder
LootParams.Builder(ServerLevel level)
<T> LootParams.Builder withParameter(ContextKey<T> key, T value)           // null value removes the key
<T> LootParams.Builder withOptionalParameter(ContextKey<T> key, T value)   // identical body to withParameter in 26.4
LootParams.Builder withLuck(float luck)                                    // default 0
LootParams.Builder withDynamicDrop(Identifier id, LootParams.DynamicDrop dd)
LootParams create(ContextKeySet paramSet)                                  // validates, see section 2

// LootContextParams (net.minecraft.world.level.storage.loot.parameters)
ContextKey<ItemInstance>  TOOL            // ItemInstance, not ItemStack
ContextKey<Vec3>          ORIGIN
ContextKey<BlockState>    BLOCK_STATE
ContextKey<BlockEntity>   BLOCK_ENTITY
ContextKey<Entity>        THIS_ENTITY
ContextKey<Float>         EXPLOSION_RADIUS
ContextKey<Integer>       ENCHANTMENT_LEVEL     // enchantment-effect context only, see section 6

// LootTable
public void getRandomItems(LootParams, Consumer<ItemStack>)
public void getRandomItems(LootParams, long seed, Consumer<ItemStack>)     // seed 0 is ignored (means "no seed")
public void getRandomItems(LootContext, Consumer<ItemStack>)
public ObjectArrayList<ItemStack> getRandomItems(LootParams)
public ObjectArrayList<ItemStack> getRandomItems(LootParams, RandomSource)
public ObjectArrayList<ItemStack> getRandomItems(LootParams, long seed)
public void getRandomItemsRaw(LootParams, Consumer<ItemStack>)             // no stack-splitting, no feature-flag filter
public void getRandomItemsRaw(LootContext, Consumer<ItemStack>)
public ContextKeySet getParamSet()
public static final Codec<ResourceKey<LootTable>> KEY_CODEC
public static final LootTable EMPTY
// NOTE: getRandomItems(LootContext) returning a list is PRIVATE in 26.4; use the Consumer overload.

// LootContext.Builder
LootContext.Builder(LootParams)
withOptionalRandomSeed(long)  withOptionalRandomSource(RandomSource)
LootContext create(Optional<Identifier> randomSequenceKey)
```
- `ItemStack implements ItemInstance` (so pass an `ItemStack` for `TOOL`); `ItemStackTemplate` (record) also implements `ItemInstance`. `ItemInstance extends TypedInstance<Item>, DataComponentGetter` with `count()`. Source-read, `net/minecraft/world/item/ItemInstance.class`.
- Stack splitting / filtering: all `getRandomItems(..)` overloads wrap output in `LootTable.createStackSplitter(level, consumer)`: stacks above `getMaxStackSize()` are split, and items not enabled by `level.enabledFeatures()` are dropped. `getRandomItemsRaw` skips both (source-read).
- Resolve a table: `server.reloadableRegistries().getLootTable(ResourceKey<LootTable>)` (`ReloadableServerRegistries$Holder`). **Returns `LootTable.EMPTY` silently when the key is missing** (source-read; runtime-proven: missing id gives 0 stacks). For a loud miss: `server.reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE).flatMap(l -> l.get(key))`. Recipe field codec: `LootTable.KEY_CODEC` (a `ResourceKey`, resolved lazily at craft time; avoids reload-order coupling with the registry).
- Random: `LootContext.Builder.create(randomSequence)` picks, in order: explicit `RandomSource`/seed, else `server.getRandomSequence(tableSequenceId)` if the table declares `random_sequence`, else `level.getRandom()` (source-read). Vanilla ore tables declare `random_sequence` (e.g. `minecraft:blocks/iron_ore`), a world-persisted sequence shared with player mining. Mod tables: omit `random_sequence`, or pass an explicit `RandomSource` (`table.getRandomItems(params, level.getRandom())`). Vanilla `Block.getDrops` path uses the table's own sequence.
- Luck: `withLuck(float)` default 0; used only by `LootPool` roll bonus (`bonus_rolls * luck`) and entry `quality` weights (`LootPool` source). Not Fortune. Leave 0.
- `LootContext`/`LootParams` need a `ServerLevel` (`LootParams.Builder(ServerLevel)`); context resolver is `server.reloadableRegistries().lookup()`. A machine block entity ticking server-side has one.
- Recipe sketch (not compiled; the pieces were individually exercised in the probe):
  ```java
  Holder<Enchantment> fortune = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE);
  ItemStack tool = new ItemStack(gearItem);                      // any item; Fortune only, never Silk Touch
  ItemEnchantments.Mutable m = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
  m.set(fortune, fortuneLevel);
  tool.set(DataComponents.ENCHANTMENTS, m.toImmutable());
  LootParams params = new LootParams.Builder(level)
      .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machinePos))
      .withParameter(LootContextParams.BLOCK_STATE, ingredientBlockState)
      .withParameter(LootContextParams.TOOL, tool)
      .create(LootContextParamSets.BLOCK);
  List<ItemStack> out = level.getServer().reloadableRegistries().getLootTable(recipe.lootTable())
      .getRandomItems(params, level.getRandom());
  ```

## 4. Fabric API
- 0.169.4+26.4 BOM (`~/.gradle/caches/fabric-loom/fabric-api/fabric-api-0.169.4+26.4.pom`) lists `fabric-loot-api-v3` version `4.0.19+766e951b72` (source-read from the downloaded official sources jar). This repo's `build.gradle` pulls only `fabric-resource-loader-v1` and `fabric-gametest-api-v1`; **evaluating a loot table needs no Fabric module** (vanilla API only).
- `fabric-loot-api-v3` offers `LootTableEvents` (`REPLACE`, `MODIFY`, `ALL_LOADED`, `MODIFY_DROPS`), `LootTableSource`, `FabricLootTableBuilder`, `FabricLootPoolBuilder`. No param-set registration, no param-set accessors, nothing about `TOOL`/Fortune. `LootTableAccessor` exposes `pools`, `modifier`, `randomSequence` only (`getParamSet()` is already public vanilla).
- Interop caveat: `LootTableMixin` `@WrapMethod`s `LootTable.getRandomItemsRaw(LootContext, Consumer)` and fires `LootTableEvents.MODIFY_DROPS` for every evaluation, including recipe-driven ones. Other mods' `MODIFY_DROPS` handlers will see grinder results with a context that lacks `THIS_ENTITY`. Nothing to do in this mod; expect third-party handlers to alter grinder output on modded servers (inference).
- Ticket 03 (generic loot injection) hooks (`MODIFY`) would touch grinding tables only if keyed to them; no action.

## 5. Silk Touch interplay (confirmed against vanilla data)
- 18 vanilla `*_ore.json` tables (`coal`, `copper`, `diamond`, `emerald`, `gold`, `iron`, `lapis`, `redstone` plus deepslate variants, `nether_gold`, `nether_quartz`) are structurally identical (source-read, grep of `data/minecraft/loot_table/blocks/`): `type: minecraft:block`; one pool; `alternatives`: child 1 = item (ore block) with `"condition": "minecraft:tool/can_silk_touch"`; child 2 = item (drop) with `modifier` list containing `apply_bonus` (`minecraft:fortune`, formula `ore_drops`, or `uniform_bonus_count` with `bonusMultiplier: 1` for redstone) and `explosion_decay`; `set_count` uniform on copper/lapis/redstone/nether_gold. Distinct types in all 18 tables: `block`, `alternatives`, `item`, `apply_bonus`, `explosion_decay`, `set_count`/`uniform`. No `survives_explosion`, `match_block`, `table_bonus`, or entity condition.
- 26.4 change: Silk Touch gate is a **predicate registry reference**, not an inline `match_tool`. `data/minecraft/predicate/tool/can_silk_touch.json` = `{"type":"minecraft:match_tool","predicate":{"predicates":{"minecraft:enchantments":[{"enchantments":"minecraft:silk_touch","levels":{"min":1}}]}}}` (read from the merged jar). So it reads only `TOOL`'s `minecraft:enchantments`.
- Therefore a `TOOL` stack without Silk Touch always takes the Fortune branch. Runtime-proven: Fortune-only tool -> `raw_iron` / `redstone`; Silk-Touch-only tool -> `iron_ore` / `redstone_ore` (avg count 1.0). Redstone: F0 avg 4.51, F3 avg 5.99-6.00 (`uniform_bonus_count`, +1.5 expected).
- Design consequence (ticket 04 no-loop rule): if the synthetic stack is built from the Fortune level only, the Silk Touch branch is unreachable by construction. Even a copied real gear stack would need Silk Touch stripped (`ItemEnchantments.Mutable.removeIf`); building a fresh stack avoids it.
- Silk Touch also has `block_experience` effect `set 0.0` (`data/minecraft/enchantment/silk_touch.json`); irrelevant to loot evaluation.

## 6. Other things that could break
- `ENCHANTMENT_LEVEL`: **not the route.** It is set only inside `Enchantment.damageContext/itemContext/locationContext/entityContext/blockHitContext` (source-read, `Enchantment.java` lines 464-512), which build contexts for enchantment *effects* (`ENCHANTED_DAMAGE`, `ENCHANTED_ITEM`, `ENCHANTED_LOCATION`, `ENCHANTED_ENTITY`, `HIT_BLOCK` sets). Consumers are `LevelBasedValue`/`enchantment_level` float providers inside enchantment effect JSON. `apply_bonus` and `table_bonus` never read it.
- `Entity` params: no ore/raw-ore block table reads `THIS_ENTITY`. Leave unset. Tables for other grinding inputs (bone meal, string) are mod-owned and under our control.
- `ServerLevel`: mandatory. Run recipe evaluation only server-side.
- Luck: irrelevant (section 3).
- Empty `TOOL`: `ItemStack.EMPTY` is a valid `ItemInstance`; with it `apply_bonus` sees level 0 (runtime-proven: `Block.getDrops` with `ItemStack.EMPTY` on `diamond_ore` gives avg 1.0). Passing Java `null` as `TOOL` makes `BLOCK` creation throw (required key missing).
- Stack identity: `getRandomItems` returns new stacks; loot functions read `TOOL` but do not mutate it (`copy_components` with `source: tool` copies). Reusing one synthetic stack across recipe runs is safe (inference; no function in the checked ore tables writes to it). Build per-run anyway; it is cheap.
- `Holder` identity (section 1) is the only real trap. Never build the enchantment holder from `Holder.direct(...)` or another registry copy.

## 7. Block Breaker (ticket 11): same approach, simpler
- `Block.getDrops(BlockState, ServerLevel, BlockPos, @Nullable BlockEntity, @Nullable Entity, ItemInstance tool)` (source-read): builds `LootParams.Builder(level)` with `ORIGIN = Vec3.atCenterOf(pos)`, `TOOL = tool`, `THIS_ENTITY = breaker`, `BLOCK_ENTITY = blockEntity` (null values removed), then `state.getDrops(builder)` -> `BlockBehaviour.getDrops(state, builder)`: adds `BLOCK_STATE`, `create(LootContextParamSets.BLOCK)`, resolves `this.drops` via `server.reloadableRegistries().getLootTable(...)`, `table.getRandomItems(lootParams)`. Blocks with no loot table return an empty list. Params object uses `BLOCK` set, so `tool` must be non-null (`ItemStack.EMPTY` for "no tool").
- Runtime-proven: `Block.getDrops(Blocks.DIAMOND_ORE.defaultBlockState(), level, BlockPos.ZERO, null, null, fortuneIIIWoodenShovel)` avg 2.23; with `ItemStack.EMPTY` avg 1.00.
- Since the Breaker Head carries its own real Fortune/Silk Touch (ticket 09 resolution), **pass the real Head `ItemStack` as `tool`**; no synthetic stack needed. A synthetic stack is only useful when the machine must fake a different item (e.g. force Silk Touch off, or add a tool the head is not). Note vanilla `can_shear` is an item-type test (`items: minecraft:shears`): a Head item is never "shears", so leaves without Silk Touch use the sapling/stick/apple path (Fortune boosts `table_bonus` there); cobweb drops string without Silk Touch (`any_of can_shear, can_silk_touch`). Decide whether `breaker_mineable` leaves/cobweb are intended that way.
- `getDrops` does not check harvest tier, does not call `spawnAfterBreak`, does not give XP; caller gates by tier and handles XP (unchanged from `docs/research/copy-components-spawners.md`).
- Read `BlockEntity` before removing the block (unchanged).

## 8. Corrections to earlier notes
- `docs/research/copy-components-spawners.md` section 4 says `TOOL` is optional in `minecraft:block`. **Wrong for 26.4.** Source-read `LootContextParamSets.BLOCK`: required `BLOCK_STATE`, `ORIGIN`, `TOOL`; optional `THIS_ENTITY`, `BLOCK_ENTITY`, `EXPLOSION_RADIUS`. Runtime-proven (`Missing required parameters: [minecraft:tool]`). The "moderate confidence" caveat there is resolved. (Not edited; out of this task's file scope.)
- Same note: `Block.getDrops` uses `withParameter(TOOL, ...)` (identical to optional in 26.4); `ItemInstance tool` parameter confirmed.
- `docs/research/crafting-transmute-and-repair-facts.md` section 5: `BLOCK` needs `ORIGIN, BLOCK_STATE, TOOL`: correct. "ore tables use `match_tool` Silk Touch alternatives": in 26.4 it is the predicate reference `minecraft:tool/can_silk_touch` (a `match_tool` file under `data/minecraft/predicate/tool/`). That doc's 26.2 jar findings otherwise hold for this question.
- Task brief mentioned `block_state_property`: replaced by `match_block` in 26.4. Function/condition JSON key is `type`.

## Verdict
**Confirmed with constraints.** A synthetic `TOOL` stack carrying `minecraft:enchantments` with Fortune drives `apply_bonus` (`ore_drops`, `uniform_bonus_count`, `binomial_with_bonus_count`) and `table_bonus`, in a recipe-built `LootParams` with `LootContextParamSets.BLOCK` (`ORIGIN`, `BLOCK_STATE`, `TOOL`). Constraints:
1. Enchantment `Holder` must be the registry instance (`level.registryAccess()...getOrThrow(Enchantments.FORTUNE)`); identity-compared.
2. `BLOCK` set requires `TOOL`; supplied keys must be allowed by the set passed to `create`.
3. Mod tables need a declared `type` that allows `TOOL` (`minecraft:block`, `vault`, `fishing`) or `apply_bonus` kills server start/`/reload`; `match_tool` in a wrong type only warns and goes dead.
4. Missing table id silently yields empty drops; missing params silently neutralise conditions/functions.
5. Synthetic stack: Fortune only, never Silk Touch; set the component directly rather than relying on `enchant()`.

## Recommendation for ticket 07
Sonnet 5.5 `high` can build it, per `.scratch/plausiblyvanilla-1-0/model-recommendations.md` ("if confirmed, Sonnet 5.5 `high` is enough"). Unknown resolved; remaining work is ordinary: recipe type + serializer (`MapCodec` with `Ingredient`, tier, `LootTable.KEY_CODEC` result), the sketch in section 3, no-loop check, JSON tables. Hand the build session this file plus these asks:
- Mod grinding tables declare `type: minecraft:block`; ship a JUnit/ArchUnit-style JSON check that each grinding table's `getParamSet().allowed()` contains `TOOL` and `ORIGIN` (server start fatals anyway, so a game-test load is the real guard).
- One game test: Fortune III vs 0 on a grinding table (mean over ~2000 rolls, assert mean ratio) plus Silk-Touch-free branch assert; one test for missing loot-table id logging loudly.
- Resolve table via `reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE)` for a loud miss, not `getLootTable`.
- Do not register a custom `ContextKeySet`.
- Option worth a grill: recipe results may point at vanilla `minecraft:blocks/<ore>` tables (Fortune branch yields raw ore with vanilla formulas). Benefit: zero authored tables; cost: coupled to vanilla table internals and other mods' edits. Default recommendation: mod-owned tables.
Ticket 11 (Block Breaker) stays `medium`: pass the real Head as `tool` to `Block.getDrops`; synthetic stack only if needed.

## Unverified / open
- Custom `ContextKeySet` registration and Fabric registry-sync side effects: not tried (inference only).
- Datapack-defined enchantment other than vanilla Fortune: argued by identical mechanism (all 26.x enchantments are datapack JSON and Fortune is one); not run with a custom enchantment id.
- `BlockEntity`-dependent tables (`match_block` with NBT predicates, `copy_components` from `block_entity`): not exercised; recipe has no `BLOCK_ENTITY`.
- Multiplayer/third-party `MODIFY_DROPS` interaction: read from source only.
- `ItemStackTemplate` as `TOOL`: implements `ItemInstance` (bytecode) but not run.
- Fabric `fabric-loot-api-v3` not on the game-test classpath of this repo; nothing in the probe loaded it.
- Probe covered 26.4 only. 26.2/26.3 jars not diffed.
- Reuse-of-one-stack-across-runs mutation safety: inferred from the checked ore tables, not audited across all loot functions.
