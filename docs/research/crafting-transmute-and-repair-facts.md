# Crafting-transmute and repair facts (researched 2026-12-09)

Ticket: `docs/wayfinder/tickets/07-crafting-transmute-and-repair-facts.md`.

## Source and caveat
- Primary source: Mojang-mapped deobfuscated game jar for **26.2** from local Fabric Loom cache (`minecraft-merged-deobf-26.2.jar`), inspected with `javap -c` (bytecode, not decompiled source) plus bundled `data/minecraft/**` JSON.
- **26.4 jar not available locally; 26.2 vs 26.4 not diffed.** Treat findings as "true in 26.2, verify on 26.4 once the mod's Loom setup pins it". Class names are 26.2 Mojang names.
- Fabric docs/wiki not needed: answers read straight from game code/data.

## 1. `crafting_transmute`
Class `net.minecraft.world.item.crafting.TransmuteRecipe`.
- JSON fields (from `MAP_CODEC`): `input` (Ingredient), `material` (Ingredient), `material_count` (int bounds), `result` (item stack template), `add_material_count_to_result` (bool), plus common recipe/book fields. Constants: min material count 1, max 8.
- **Components: all copied.** `createWithOriginalComponents(result, input, count)` = `result.apply(count, input.getComponentsPatch())`. The input's whole component patch (enchantments, `damage`, `repair_cost`, name, lore, ...) is applied onto the result. Input patch applied last, so it overrides result-template components.
- **Material count above 1: yes**, up to 8 via `material_count` (exact int or `{min,max}`). Match needs exactly one `input` stack plus N `material` stacks, nothing else in the grid.
- `add_material_count_to_result` adds material count to result stack size; not wanted for gear.
- Ring upgrade: vanilla JSON suffices (`input` = ring tier N, `material` = ingot, `material_count` = n, `result` = ring tier N+1). No custom serializer needed.
- Caveat: copied `damage` is raw points, not a percentage. Matters only if tiers differ in `max_damage`.

## 2. Crafting-grid repair (`RepairItemRecipe`)
- Match (`canCombine`): two stacks of same item, count 1 each, both have `max_damage` and `damage` components.
- Result: **fresh `new ItemStack(item)`**, not a copy of either input. Max damage = max of both; durability = sum of both remaining + 5% of max.
- **Enchantments: NOT kept, except curses.** `assemble` runs `EnchantmentHelper.updateEnchantments` with a lambda that sets a level only for enchantments in tag `#minecraft:curse` (max of both levels). All non-curse enchantments are dropped.
- Other components (name, lore, `repair_cost`) also dropped (fresh stack).
- **Anvil repair cost: avoided** (no `repair_cost` on result), but at the price of losing enchantments. Grid repair is not enchant-preserving.
- Enchant-keeping repair must be Mending, anvil, or a custom recipe. Transmute cannot repair (copies the patch, does not alter `damage`).

## 3. Mending on custom items
- `mending.json`: `slots: ["any"]`, `supported_items: #minecraft:enchantable/durability`, effect `minecraft:repair_with_xp` (multiply 2.0), max level 1.
- Runtime (`ExperienceOrb.repairPlayerItems` -> `EnchantmentHelper.getRandomItemWith(REPAIR_WITH_XP, player, predicate)`): iterates `EquipmentSlot.VALUES` (hands, armor, body...), reads each stack's `enchantments`, keeps enchantments having a `repair_with_xp` effect where `Enchantment.matchingSlot(slot)` is true. Predicate: stack damaged. A random valid item is repaired.
- **A custom item in main or off hand is repaired by Mending** if it carries Mending in `enchantments` and is damaged (`max_damage` > 0, `damage` > 0). Mending's `any` slot covers both hands.
- **Tags only gate how Mending gets onto the item** (enchanting table, anvil book, loot `enchant_with_levels`, trades, `/enchant`) via `supported_items`. Runtime repair does not check them.
- Data setup:
  - Add the item id to `data/minecraft/tags/item/enchantable/durability.json` (`values`, append-only) so Mending and Unbreaking apply. Use narrower tags where relevant (`enchantable/mining`, `enchantable/mining_loot` for Fortune, `enchantable/sharp_weapon`, ...).
  - `enchantable` component (`Enchantable(int value)`, table enchantability). Without it the item cannot be enchanted at the table.
  - `max_damage` component.
  - Tags are datapack-overridable: config-friendly.

## 4. Item data components for `max_damage`, `repairable`, `enchantable`
- **Yes, all three are plain data components**, set on `Item.Properties`:
  - `durability(int)` -> `max_damage`.
  - `enchantable(int)` -> `enchantable`.
  - `repairable(Item)` / `repairable(TagKey<Item>)` -> `repairable` (`Repairable(HolderSet<Item>)`), used by anvil repair with material.
  - Generic `component(type, value)` and `delayedComponent(...)` also exist (26.x `DataComponentInitializers` for delayed/registry-dependent components).
- Caveat: set in Java at item registration, not a vanilla JSON item definition. No vanilla datapack file defines item components in 26.2. "Purely via data components" = plain `Item`, no subclass. Fabric API `DefaultItemComponentEvents.MODIFY` can alter defaults post-registration (not verified for 26.4).

## 5. Custom recipe type with loot-table result and Fortune
- `LootTable.getRandomItems(LootParams)` is public; build params with `new LootParams.Builder(ServerLevel).withParameter(key, value).create(ContextKeySet)`. A custom recipe type can hold a `ResourceKey<LootTable>` (codec `LootTable.KEY_CODEC`) and roll it in machine code.
- Fortune: `apply_bonus` function reads `LootContextParams.TOOL` (an `ItemInstance`) enchantment level. Vanilla ore tables also use `match_tool` Silk Touch alternatives on `TOOL` (checked `blocks/diamond_ore.json`).
- **Pass the machine's level via a synthetic `TOOL` stack** carrying `fortune` in `enchantments`. `ENCHANTMENT_LEVEL` key exists but is for enchantment-effect contexts, not general rolls.
- Reusing block loot tables: use `LootContextParamSets.BLOCK` (needs `ORIGIN`, `BLOCK_STATE`, `TOOL`). Grinder (ticket 04) can pass the real gear stack as `TOOL`, so gear Fortune applies; a TOOL without Silk Touch gives the Fortune branch (raw chunks).
- Not verified: exact required keys of `BLOCK` set (read from vanilla registration, not dumped); confirm at implementation.

## Open / follow-up
- Re-run checks against 26.4 jars once Gradle pins 26.4.
- Recipe-type registration details: `docs/research/fabric-platform-facts.md`.
