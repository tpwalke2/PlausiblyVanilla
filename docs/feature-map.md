# Feature Map

Build-ready scope per feature. Vocabulary in `GLOSSARY.md`; rules in `docs/charter.md` (design) and `docs/architecture-charter.md` (code). Balance numbers deferred to build; all tuning data-driven.

## Build order

F0 → F1 → F2 → F3 → F4 → F5 → F6 → F7

| Feature | Depends on |
|---------|-----------|
| F0 Foundation | research: 26.x game-test setup |
| F1 Blaze Power | F0 |
| F2 Ore Grinder | F1 |
| F3 Fuel Efficiency | F1, at least one tool item (F2) |
| F4 Item Press | F1 |
| F5 Block Breaker + Block Placer | F1 |
| F6 Mob Farm + Spawner Heart | F1, F5 |
| F7 Silverfish Scale + Haste | F0 only; order free |

F3's tag (`#plausiblyvanilla:enchantable/fuel_efficiency`) grows as F4, F5 tool items land.

## Machine recipes (draft)

All 9 ingredients, all include one Blaze Power Core. Ingredient sets locked; layouts chosen at build. Shipped as datapack JSON, tunable.

| Machine | Ingredients |
|---------|-------------|
| Ore Grinder | Core, grindstone, 3 iron ingots, 4 cobblestone |
| Item Press | Core, crafter, piston, 2 iron ingots, 4 cobblestone |
| Block Breaker | Core, piston, 3 iron ingots, 4 cobblestone |
| Block Placer | Core, dropper, piston, 2 iron ingots, 4 cobblestone |
| Mob Farm | Core, 4 iron bars, 2 blaze rods, 2 nether bricks |

Tool item recipes follow closed tickets (tier ladder, ring upgrades). Blaze Power Core recipe: default per Blaze Power model ticket.

## Mixin policy

Target: zero mixins. Reasons:
- **Version churn**: Minecraft ships often; mixins break when internals move, events and registries stay stable.
- **Modpack friendliness**: mixins are the main cross-mod conflict source.
- **Portability**: `core`/`content` stay loader-neutral; each mixin is extra port work.

Any mixin MUST be listed under its feature as a justified exception. Currently none.

## Features

### F0 Foundation

- Scope: Gradle scaffold, `gradle.properties` versions, three layers, ArchUnit layer test, reloadable tuning listener, catch-log-continue wrapper, generic loot injection (`<modid>:inject/<ns>/<path>`), config with schema version, all CI (GitHub Actions `build`: JUnit, ArchUnit, JSON-load check, server game tests). Plus manual Modrinth publish workflow (`publish.yml`, `modrinth-publish` environment, Minotaur, channels by ref) per Architecture Charter "Releases and versioning".
- Hooks: reload listener (`fabric-resource-loader-v1`; applies tuning on `/reload`, datapack registries load only with the world), `LootTableEvents.MODIFY` (`fabric-loot-api-v3`; appends the inject pool, runs through `Guard`). Inject tables are indexed from loaded mods at startup because the loot-table registry lookup cannot test existence mid-load (a missing reference aborts the reload), so inject tables in world datapacks are not picked up. Mixins: none.
- Code over data: tuning listener and codec, loot-injection loop (data cannot express either).
- Prerequisite: research ticket on 26.x game-test setup.

### F1 Blaze Power

- Scope: Blaze Power Core item, shared machine base (20 units per powder, Reserve cap 20, spend at start, lost on break), fuel slot, furnace-style hopper sides, vanilla comparator.
- Built (ticket 05): `content/machine` `MachineBlock` + `MachineBlockEntity` (vanilla `WorldlyContainer`), `core/blazepower` `Reserve` + `MachineSlots`. Slot order: inputs, fuel, outputs, tools; top → inputs, sides → fuel, bottom → outputs then stale fuel (never inserts), no face reaches tools. Reserve refills one fuel item only when empty (brewing stand, even idle); an Operation's cost (min 1) may span fuel items and starts only when Reserve plus fuel slot cover it; the cap limits storage, never cost; crafting remainders drop. An Operation re-plans each tick; a changed or missing plan aborts it without refund (swap exploit closed). Rules: `docs/wayfinder/tickets/03-blaze-power-model.md` "Build refinement". `lit` = operation running. Machine tickets supply `plan` (cost, duration) and `complete`.
- Tuning: `data/plausiblyvanilla/plausiblyvanilla/tuning/blaze_power.json`: `reserve_cap`, `fuel_units.<item id>` (fuel-slot items are those with units > 0; default Blaze Powder = 20 only). Core recipe: `data/plausiblyvanilla/recipe/blaze_power_core.json`.
- Hooks: registration loop, block entity ticker (runs through `Guard`). Mixins: none.
- Code over data: machine base block entity, Reserve logic, `WorldlyContainer` sides.

### F2 Ore Grinder

- Scope: block, Grinding gear set (vanilla tier ladder, netherite hard gate, ring upgrades, Mending allowed), one-step doubling (Silk Touch ore block → raw ore chunks, gear Fortune applied), blaze rod 2–4 by tier, ×0.8 speed, no-loop rule.
- Hooks: none beyond F1 (see Built, below). Mixins: none.
- Code over data: loot-table recipe type + serializer (Fortune via synthetic `TOOL`), no-loop enforcement. Tier gates and item list are data.
- Built (ticket 07): `content/grinder` (`OreGrinder` declarations, block, block entity on the F1 base, menu, client screen, `GrindingRecipe` type + serializer `plausiblyvanilla:grinding`, `GrindingRecipes` index, `GrindingLoot`), `core/grinding` (`NoLoop`, `LootOutputs`, `GrindingTiming`, `OreGrinderTuning`). Slots: 1 input, fuel, 1 output, 1 gear (gear slot not hopper-reachable). Recipe JSON: `ingredient` (item, list or tag), `min_tier`, `loot_table`. Gear tier read from the cumulative `#plausiblyvanilla:grinding_gear/tier_<id>` tags; among matching recipes the one with the highest `min_tier` the gear meets wins (this is how blaze rods pay 2 / 2-3 / 3 / 3-4 powder by tier). Shipped: 10 ore recipes (coal, copper, iron, gold, redstone, lapis, diamond, emerald, nether gold, nether quartz; normal + deepslate in one recipe) and 4 blaze rod recipes, each with a mod-owned `type: minecraft:block` table under `loot_table/grinding/`. Fortune is the gear's level on a fresh synthetic tool stack (no Silk Touch, per `docs/research/fortune-synthetic-tool.md`). 1 gear durability per Operation (vanilla Unbreaking).
- Tuning: `.../tuning/ore_grinder.json`: `base_ticks` (300), `time_multiplier` (0.8), `fuel_cost` (1). Duration = `base_ticks x time_multiplier / vanilla tool mining speed of the gear tier`. `fuel_surcharge_per_fortune_level` (1; ticket 08: cost = `fuel_cost` + Fortune level x this, the surcharge scaled by Fuel Efficiency). Not built yet: Efficiency speed-up and its fuel surcharge.
- Recipe validation: built once per data reload. A recipe whose loot table does not exist, or that sits on a loop (output reaches its own input directly or through other recipes; outputs come from the table's authored JSON via `LootOutputs`), is disabled with an error log.
- Hooks: client entrypoint (`PlausiblyVanillaClient`) binds the menu to its screen in `BuiltInClientRegistries.MENU_SCREEN`; class tweaker `plausiblyvanilla.classtweaker` opens `MenuType`'s private constructor (menu types have no public factory in 26.4); `fabric-registry-sync-v0` is a required module because blocks cannot register on the client without it. Mixins: none.

### F3 Fuel Efficiency

- Scope: enchantment (weight 2, all tool items via tag), loot (II max) in mineshaft, nether fortress, fishing treasure; librarian I–III vanilla pricing; no exclusivity.
- Hooks: generic loot injection only. Mixins: none.
- Code over data: custom enchantment-effect component reducing fuel surcharge (never the 1-unit baseline). Enchantment, tag, trades, loot injection are data.
- Built (ticket 08): `content/efficiency/FuelEfficiency` registers the effect component `plausiblyvanilla:fuel_surcharge_factor` (a single `EnchantmentValueEffect`; read with `Enchantment.modifyUnfilteredValue`, no mixin) and reads a tool item's factor; `core/blazepower/FuelCost.total(baseline, surcharge, factor)` does the math (surcharge x factor rounded up, factor clamped to [0, 1], total never below 1). Data: `enchantment/fuel_efficiency.json` (weight 2, max III, `multiply` factor 0.75 / 0.5 / 0.25), appended to `#minecraft:tradeable` and `#minecraft:in_enchanting_table` (so librarians sell I-III at vanilla pricing through the vanilla `enchant_randomly` trade; deliberately not `non_treasure`, which would also feed `#on_random_loot` and every vanilla chest). Loot: inject tables for `chests/abandoned_mineshaft`, `chests/nether_bridge`, `gameplay/fishing/treasure`: 10% chance of a book, level I-II.
- Tool-item tag `#plausiblyvanilla:enchantable/fuel_efficiency` holds `#plausiblyvanilla:grinding_gear` today. Later tool items (Printing Platen, Breaker Head, Placer Arm, Spawner Heart) add themselves to it, as do modpacks for modded tool items. Machines call `FuelEfficiency.surchargeFactor` on their tool stack and `FuelCost.total` when they plan an Operation.

### F4 Item Press

- Scope: block, Printing Platen (tier gates recipes via tag), 3x3 ghost grid stored in block, recipe-book fill, exact-item matching, fuel 1 + 1 per 3 ingredients, hopper-fed, no redstone clock.
- Hooks: none beyond F1. The vanilla recipe book and its place-recipe packet do the work (`docs/research/recipe-book-fill-hook.md`): `ItemPressMenu` is a vanilla `AbstractCraftingMenu` (book type `CRAFTING`), so vanilla calls its `handlePlacement` after its own unlocked-recipe check. Mixins: none (no justified exception needed).
- Code over data: ghost-grid storage, exact matching, fill handling, crafting cycle.
- Built (ticket 09): `content/press` `ItemPressBlockEntity` (9 inputs, fuel, 9 outputs, 1 platen slot; hoppers never reach the platen) over the machine base, `GhostGrid` (3x3 pattern saved with the block, never dropped, never consumed; menu click sets a cell to one of the carried item, empty hand clears), `ExactItem` (item + full component map), `PressCraft` (resolves the grid through the vanilla crafting `RecipeManager` cache on the trimmed grid; `isSpecial()` recipes excluded). Core: `ExactMatching`, `PressCost` (1 + one per 3 ingredients, divisor in tuning), `PlatenTierRule` (highest ingredient tier, at least stone beyond 2x2). Platen tiers reuse `GrindingTier` (items `printing_platen_<tier>`, cumulative tags `#plausiblyvanilla:printing_platen/tier_<id>`); an ingredient asks for the tier of the highest `#plausiblyvanilla:platen_tier/<id>` tag it is in, else wood. Platens join the Fuel Efficiency, durability and mining enchantable tags. Tuning: `tuning/item_press.json`. Platen upgrades mirror the gear (planks + piston ring, transmute rings, netherite smithing). Hopper input accepts only exact ghost items. Platen and press placeholder art are copies of the grinder art. Special recipes are excluded unless their result item is in `#plausiblyvanilla:item_press/allow_special` (shipped empty). Special recipes are excluded from the book fill too, even when `allow_special` lists their result (hand-place those).
- Built (ticket 10): recipe-book fill. `ItemPressMenu extends AbstractCraftingMenu` (ghost cells are the input grid, the first output slot is the result slot, base-class crafting containers unused and empty); `handlePlacement` runs through `Guard` and calls `RecipeFill`, which copies a `CraftingRecipe` pattern into the ghost grid laid out as the crafting table does (`PlaceRecipeHelper`, left-aligned, 1-wide centred), picking for each ingredient an item the player holds (vanilla `StackedItemContents`, so renamed, damaged or enchanted stacks do not count; tag ingredients take the held variant). Nothing is consumed or moved. Missing items leave the grid as it was and return `PLACE_GHOST_RECIPE` so the client shows the vanilla overlay; non-crafting and special recipes are rejected silently. `fillCraftSlotsStackedContents` adds nothing, so the "craftable" filter means "the player holds the items" (machine contents and ghosts never count). Client: `ItemPressScreen extends AbstractRecipeBookScreen` with vanilla `CraftingRecipeBookComponent`; the book button sits by the platen slot; `hasClickedOutside` is widened because the base class fixes the image at 176x166. The book open/filter state is vanilla's shared `CRAFTING` setting (crafting table and inventory share it). Not covered by game tests (client UI): the book itself, see the manual checklist in `docs/research/recipe-book-fill-hook.md`.

### F5 Block Breaker + Block Placer

- Scope: both Machines, config cycle paused by redstone, loop-exempt, no output buffer. Breaker Head (tier-gated; Fortune, Silk Touch, Efficiency, Unbreaking, Mending, Fuel Efficiency; fuel 1 + surcharge, spawner 20). Placer Arm (tier = speed only). Breaker destroying a spawner drops a Spawner Heart.
- Built (ticket 11): `content/breaker` `BlockBreakerBlockEntity` (fuel slot + one head slot, no inputs, no outputs; hoppers never reach the head) over the machine base, which gained an `isPaused` hook (redstone power holds progress, aborts nothing, spends nothing). Each Operation breaks the block at the machine's front. `BreakerHead`: tier from cumulative `#plausiblyvanilla:breaker_head/tier_<id>` tags; a block is breakable when it is in `#plausiblyvanilla:breaker_mineable` (seeded from pickaxe/axe/shovel/hoe, leaves, wool, cobweb), not in `#plausiblyvanilla:breaker_refused` (seeded trial spawner, vault: vanilla drops nothing, so a break would only destroy them; spawners moved to `#plausiblyvanilla:breaker_spawners` in ticket 13), has a hardness, and either needs no tool or is not in the tier's vanilla `#minecraft:incorrect_for_<tier>_tool` tag. A refused block is left alone and spends nothing. Drops: `Block.getDrops(state, level, pos, blockEntity, null, head)` with the real head (block entity read first, so shulker boxes keep contents), popped as item entities at the broken block; no buffer. No XP is paid (consistent with the Ore Grinder; `getDrops` pays none and `spawnAfterBreak` is not called). Leaves and cobweb follow the no-shears path (`can_shear` is an item-type test): saplings/sticks/apples, string. Core: `BreakTiming` (vanilla hardness x 30 ticks at head speed with vanilla Efficiency `level^2 + 1`, x tuning multiplier), `BreakCost` (surcharge levels = Efficiency + Fortune + 1 for Silk Touch). Fuel: 1 + surcharge per level, Fuel Efficiency scales the surcharge. Head stops with 1 durability left (never lost); 1 wear per break with vanilla Unbreaking. Heads reuse `GrindingTier` (items `breaker_head_<tier>`), join the Fuel Efficiency, durability, mining and mining-loot enchantable tags; recipes: wood = planks ring around a wooden pickaxe, transmute rings, netherite smithing. Machine recipe: 3 iron, 4 cobblestone, Core, piston. Tuning: `tuning/block_breaker.json`. Placeholder art is copies of grinder art. Placer Arm is ticket 12, Spawner Heart handling ticket 13 (built below).
- Built (ticket 12): `content/placer` `BlockPlacerBlockEntity` (9 hopper-fed block slots on the top face, fuel, one Placer Arm slot, no outputs; hoppers never reach the arm) over the machine base; `isPoweredExceptFront` moved into the base so both block-facing machines share the redstone pause. Each Operation places one block from the first block slot into the space at the front, through a dispenser-style `DirectionalPlaceContext` (`BlockItem.place`), so replaceable blocks, survival checks and entity collisions follow vanilla. `plan` refuses (no cost, no progress) when the face is occupied or the block cannot go there. Placer Arm: tier from cumulative `#plausiblyvanilla:placer_arm/tier_<id>` tags, sets speed only (`PlaceTiming`: tuned ticks at speed 1 / tier speed x multiplier; default 40, so wood 20 ticks, gold 3). Fuel: flat tuned cost (default 1); no surcharge, so Fuel Efficiency has nothing to cut (arm is in its enchantable tag as specced). Arm joins durability enchantable tag (Unbreaking, Mending); 1 wear per placement, stops with 1 point left. Machine recipe: Core, dropper, piston, 2 iron, 4 cobblestone; arms: wood = planks ring around a wooden shovel, then the breaker-head ladder. Tuning: `tuning/block_placer.json`. Placeholder art.
- Built (ticket 13): Spawner Heart drop. `content/breaker/SpawnerHeart` (item `spawner_heart`: stacks to 1, no durability, enchantable; joins `#minecraft:enchantable/mining` for Efficiency and `#plausiblyvanilla:enchantable/fuel_efficiency`), `SpawnerHeartLoot` (rolls the mod-owned table `loot_table/breaker/spawner_heart.json`, vanilla `blocks/spawner` untouched). The table uses `copy_custom_data` (source `block_entity`; in 26.4 loot JSON the entry key is `modifier` with `type`, not `functions`/`function`) to copy `SpawnData` and `SpawnPotentials` to top-level keys of the Heart's `custom_data`. Datapack-only, no code exception; game-tested for both keys, only one, refusal of none/unknown/husk/two mob types, and a round trip onto a placed spawner. Spawners left `#plausiblyvanilla:breaker_refused` for `#plausiblyvanilla:breaker_spawners`: a head of diamond or better (`BreakerHead.SPAWNER_MIN_TIER`) may break them, lower heads refuse; cost is the fixed tuned `spawner_fuel_cost` (20), no surcharge, Fuel Efficiency does not cut it; no XP. Code beyond data: the Breaker stamps the mob id into `custom_model_data` so `items/spawner_heart.json` can tint per mob (the seven allowed mobs, base icon otherwise); a Heart with no mob id keeps the base icon. Mob Farm (ticket 14) reads `SpawnData`/`SpawnPotentials` back via `SpawnerHeart.soleMobId` and `FarmSpawner.read`. Placeholder art. Only mobs in the entity-type tag `#plausiblyvanilla:spawner_heart_mobs` (zombie, skeleton, spider, cave spider, silverfish, blaze, magma cube: what vanilla spawners naturally hold) make a Heart; a spawner holding any other mob, more than one mob type (a Heart carries one), or none, is refused and left in place (datapacks extend the tag). Trial spawners and vaults stay refused.
- Hooks: none expected. Mixins: none.
- Code over data: breaking and placing logic (loot context with synthetic tool).

### F6 Mob Farm + Spawner Heart

- Scope: placeable Blaze-Powered spawner, real mobs, vanilla defaults, config, active within 128 blocks, non-persistent mobs. Spawner Heart: one item with mob-type, enchantable (Efficiency, Fuel Efficiency), no durability. Cycle cost 1 + extras. Breaker needs diamond+, fixed 20 units.
- Hooks: none; public spawner API only. Mixins: none (no justified exception needed).
- Code over data: spawn logic, Heart-to-block mob-type transfer.
- Built (ticket 14): `content/farm` `MobFarmBlockEntity` (fuel slot + one Spawner Heart slot, no inputs, no outputs; hoppers never reach the Heart) over the machine base. One Operation = one spawner cycle: a delay rolled like a vanilla spawner's (min-max inclusive, kept until the cycle completes, saved as `cycle_delay`), then one vanilla spawn wave. `FarmSpawner` reads the Heart's `custom_data`, checks `SpawnData`/`SpawnPotentials` with `SpawnData.CODEC`/`LIST_CODEC`, loads them with the tuned settings and `Delay` 0 into a fresh vanilla `BaseSpawner` and calls `serverTick` once, so spawn rules, positions, the per-wave cap and `finalizeSpawn` are vanilla's. With non-empty `SpawnPotentials` the `SpawnData` is dropped, so each wave draws a weighted potential (vanilla redraws after every wave). `PersistenceRequired` is stripped from every entity tag, so farm mobs always despawn normally. A Heart is refused (no Operation, nothing spent) when it names no mob, more than one mob type, a mob outside `#plausiblyvanilla:spawner_heart_mobs`, or data that does not parse. The farm pauses (holds progress, spends nothing, aborts nothing) while no player is within `required_player_range` (128, vanilla's `hasNearbyAlivePlayer` check), while its mob cap is full (mobs of the Heart's type within `spawn_range` of the block, as vanilla counts), or while the `spawnerBlocksWork` gamerule is off. Cost: `fuel_cost` + Efficiency level x `fuel_surcharge_per_efficiency_level`, Fuel Efficiency scales the surcharge (`FuelCost`); cycle: `core/farm/MobFarmCycle` (delay / (1 + Efficiency x `efficiency_speedup_per_level`)). The Heart never wears. Unlike the other Machines the farm gives off no light when lit: a vanilla spawner gives none, and light 13 beside it lifts its spawn area past the monster light limit and stops monster spawns. Tuning: `tuning/mob_farm.json` (vanilla spawner defaults: delay 200-800, count 4, cap 6, range 4; player range 128). Machine recipe: Core, 4 iron bars, 2 blaze rods, 2 nether bricks (block). Placeholder art. Game tests needing a player run in their own test environments (`plausiblyvanilla-test:mob_farm`, `:mob_farm_range`, midnight), because players are level-wide and a farm only runs near one; Their environments hold the test-only type `plausiblyvanilla-test:farm_session` (`FarmEnvironment`): setup shortens the cycle via `Tunings.currentSet()`, teardown removes every player and restores the tuning, and the runner tears down passed or failed batches alike.

### F7 Silverfish Scale + Haste potions

- Scope: player-kill-only 15% scale drop (+5% per Looting). Awkward + scale = Haste (3:00 / 8:00 / II 1:30, vanilla splash/lingering scaling). Fermented spider eye on Haste = Mining Fatigue (1:30 / 4:00, no tier II). One advancement hook, no machine interaction.
- Hooks: none. Mixins: none.
- Code over data: Haste and Mining Fatigue potion registration (no vanilla potion exists). Loot, brewing, advancement are data.
- Built (ticket 15): `content/haste` `SilverfishScale` (plain item) and `HastePotions` (5 potions: `haste`, `long_haste`, `strong_haste`, `mining_fatigue`, `long_mining_fatigue`, registered into `BuiltInRegistries.POTION` through `ContentCatalog.potions()`). Tiers share one potion name (as vanilla Swiftness does), prefixed with the mod id, which keys the lang entries (`item.minecraft.potion.effect.plausiblyvanilla.haste`, plus splash, lingering and tipped arrow). Everything else is data: drop = inject table `inject/minecraft/entities/silverfish` (pool gated by `killed_by_player` and `random_chance_with_enchanted_bonus`: 0.15, Looting level 1 = 0.20, +0.05 per further level); brewing = 31 `minecraft:brewing` recipes under `recipe/brewing/` (26.4 brewing is a recipe type, not code). Recipes: awkward + scale = Haste; redstone = extended; glowstone = Haste II; fermented spider eye on Haste, extended Haste or Haste II gives Mining Fatigue, extended Mining Fatigue, plain Mining Fatigue; redstone on Mining Fatigue extends it (as vanilla Slowness does); gunpowder and dragon breath convert all five potions to splash and lingering, and every reagent step also works on splash and lingering forms. No amplified Mining Fatigue, no extended Haste II. Placeholder scale art. Game tests: `SilverfishScaleGameTest` (drop on player kill only, Looting scaling shown with a level that pushes the chance past 100%, every brew path through the real brewing recipes). The advancement hook is ticket 16.

## Advancements

All datapack JSON, vanilla criteria only, no new root tab (hang off vanilla tabs; parents chosen at build). About 10: one obtain/place per feature F1-F7, plus first-tool-upgrade for Ore Grinder, Block Breaker, Block Placer.
- Blaze rod obtained unlocks Core recipe + "Blaze Power" advancement. Core obtained unlocks all Machine recipes. Machine obtained unlocks its tool item recipes.
- All visible; Spawner Heart hidden until a Block Breaker first destroys a spawner.
- Custom criterion only as a named exception (none planned). Detail: `docs/wayfinder/tickets/16-advancement-tree.md`.

## Testing per feature

JUnit 5 for `core` logic. Server game test: one happy path per machine, one per non-trivial rule. Client game tests not required.
