# Brewing Feature Map

Build-ready scope per feature. Vocabulary in `GLOSSARY.md`; rules in `docs/charter.md` and `docs/charters/brewing.md` (design), `docs/architecture-charter.md` (code). No config file and no tuning: balance is datapack JSON (drop, recipes) or, for potion durations, code as in vanilla.

## Foundation

- Registration loop: `ContentCatalog` (items, potions) declared in `content`, registered by `fabric/ContentRegistrar`.
- Loot injection: Machines' convention under Brewing's own namespace, `plausiblyvanilla_brewing:inject/<ns>/<path>`. Same limit: inject tables are indexed from loaded mods at startup, so those in world datapacks are not picked up.
- Copied from Machines (ADR 0002): `ModInfo`, `IdPath`, `Declaration`, `ContentRegistrar`, `Guard`, `InjectPath`, `LootInjection`, `TabPlacement`, `CreativeTabRegistrar`. A fix to one copy goes to every mod that has it; deliberate differences carry a comment.
- Hooks: `LootTableEvents.MODIFY` (`fabric-loot-api-v3`; appends the inject pool, runs through `Guard`), and one under "Creative menu". Mixins: none.
- Fabric API modules without a hook: `fabric-resource-loader-v1` (loads the mod's assets and data), `fabric-registry-sync-v0` (lets items and potions register on the client).
- Code over data: loot-injection loop (data cannot express it).

## Silverfish Scale + Haste potions

- Scope: player-kill-only 15% scale drop (+5% per Looting). Awkward + scale = Haste (3:00 / 8:00 / II 1:30, vanilla splash/lingering scaling). Fermented spider eye on Haste = Mining Fatigue (1:30 / 4:00, no tier II). One advancement.
- Hooks: none beyond Foundation. Mixins: none.
- Code over data: Haste and Mining Fatigue potion registration with their durations (no vanilla potion exists). Loot, brewing, advancement are data.
- Code: `content/haste` `SilverfishScale` (plain item) and `HastePotions` (5 potions: `haste`, `long_haste`, `strong_haste`, `mining_fatigue`, `long_mining_fatigue`, registered into `BuiltInRegistries.POTION` through `ContentCatalog.potions()`). Tiers share one potion name (as vanilla Swiftness does), prefixed with the mod id, which keys the lang entries (`item.minecraft.potion.effect.plausiblyvanilla_brewing.haste`, plus splash, lingering and tipped arrow).
- Drop: inject table `data/plausiblyvanilla_brewing/loot_table/inject/minecraft/entities/silverfish.json`, pool gated by `killed_by_player` and `random_chance_with_enchanted_bonus`: 0.15, Looting level 1 = 0.20, +0.05 per further level.
- Brewing: 31 `minecraft:brewing` recipes under `data/plausiblyvanilla_brewing/recipe/brewing/` (26.4 brewing is a recipe type, not code). Awkward + scale = Haste; redstone = extended; glowstone = Haste II; fermented spider eye on Haste, extended Haste or Haste II gives Mining Fatigue, extended Mining Fatigue, plain Mining Fatigue; redstone on Mining Fatigue extends it (as vanilla Slowness does); gunpowder and dragon breath convert all five potions to splash and lingering, and every reagent step also works on splash and lingering forms. No amplified Mining Fatigue, no extended Haste II.
- Advancement: `silverfish_scale` (`inventory_changed` on the scale), child of `minecraft:nether/brew_potion`. No own tab, no other Brewing advancement.
- Placeholder scale art: `docs/assets/placeholders.md`.
- Game tests: `SilverfishScaleGameTest` (drop on player kill only, Looting scaling shown with a level that pushes the chance past 100%, every brew path through the real brewing recipes, translated names), `AdvancementGameTest` (parent, only advancement, trigger).

## Creative menu

- Scope: Silverfish Scale in Ingredients after Phantom Membrane. Potions and tipped arrows are already listed: vanilla fills them from the potion registry.
- Code: `content/CreativePlacements` declares the rows (`TabPlacement`: tab, anchor, stacks); `fabric/CreativeTabRegistrar` loops over them.
- Hook: `CreativeModeTabEvents.modifyOutputEvent` (`fabric-creative-tab-api-v1`; inserts after the anchor, runs through `Guard`). Reason: vanilla builds its tabs in code, and the event avoids a mixin of ours.
- Code over data: the placement rows (vanilla has no data-driven tabs).
- Game tests: `CreativeTabGameTest` (every item in a tab and in search, the Scale right after its anchor).

## Recipe loops

Reviewed by hand (family charter "Recipes"): no recipe, vanilla ones included, outputs a Silverfish Scale, and brewing outputs only potions, which no recipe turns back into a scale. No loop possible.
