---
label: wayfinder:map
---
# PlausiblyVanilla Map

> Pre-split history (Machines). Current rules: `docs/charter.md`, ADR 0002.

## Destination

Three artifacts, then stop (no implementation):
1. **Design Charter**: mod ethos + design guidelines as testable rules (MUST/MUST NOT), incl. inclusion test for candidate ideas (this mod / separate mod / out).
2. **Feature map**: each feature scoped, dependencies named, build order set. Ready for build sessions.
3. **Architecture Charter** (`docs/architecture-charter.md`): mod organization rules (code vs datapack, layout, registration, config, testing). Content-agnostic, reusable across the author's other mods. Separate from the content Design Charter.

## Notes

- Domain: Minecraft mod, **Fabric**, latest Minecraft drop (exact version pinned by research ticket).
- Seed idea source: `Inspiration.md` (partly unthought; treat as input, not spec).
- Ethos test: "If Mojang shipped this in a snapshot, would it look out of place?"
- Seed gaps: ore doubling, item processing, autocrafting, mob farming. Not the boundary; other ideas exist.
- Power = Blaze Power (brewing-stand model, per-machine fuel reserve). No RF/energy analog. Hard rule.
- World generation MUST NOT change. New mobs MUST NOT be added. Mob drops and loot tables MAY change.
- Config/modpack friendliness drives every design call; prefer data-driven (datapack) tuning.
- Architecture Charter MUST stay portable: no mod-specific content terms in its rules.
- Plan, don't do: decisions only. Vocabulary in `GLOSSARY.md`.
- Tracker: local markdown. Tickets in `docs/wayfinder/tickets/`. Frontmatter holds `type`, `status`, `blocked-by`, `assignee`.

## Decisions so far

- [Texture and asset guidelines](tickets/17-texture-and-asset-guidelines.md): Vanilla-reuse placeholders tracked in a manifest (1.0 ships none); shared machine base + front-face icon, lit/unlit variants; tier-recolored tool heads; vanilla glint only; tinted Spawner Heart; vanilla GUIs; vanilla-shaped asset paths. Rules in `docs/charter.md` "Assets".
- [Advancement tree](tickets/16-advancement-tree.md): No new tab, vanilla-tab hooks; ~10 advancements (one per feature + tool-upgrade for tiered ones); blaze rod unlocks Core recipe, Core unlocks Machine recipes; all visible except hidden Spawner Heart; datapack-only, vanilla criteria.
- [Release slicing and versioning](tickets/15-release-slicing-and-versioning.md): No 0.x slices; 1.0 after F0-F7. Alpha (`main`) / beta (`releases/**`) / release (tag) via manual Modrinth pipeline in F0. Semver + `+26.4` metadata, pinned-drop support, compat promise from first beta. Rules in `docs/architecture-charter.md`.
- [26.x game-test setup facts](tickets/14-game-test-setup-26x.md): `fabric-gametest-api-v1` + Loom 1.19 `configureTests`; `check` runs `runGameTest`, so `build` covers server game tests headless; ArchUnit 1.5.1 OK on Java 25. See `docs/research/game-test-setup-26x.md`.
- [Feature map core](tickets/13-feature-map-core.md): `docs/feature-map.md`: F0-F7 build order, locked 9-ingredient machine recipes, Breaker Head / Placer Arm, zero-mixin target, per-feature code-over-data exceptions.

- [Architecture Charter: mod organization paradigm](tickets/12-architecture-charter.md): Portable rules in `docs/architecture-charter.md`: core/content/fabric layers (ArchUnit-enforced), thin mixins, datapack-first, reloadable tuning, generic loot injection, three test tiers (server game tests in CI).

- [Fuel Efficiency sources](tickets/10-fuel-efficiency-sources.md): Enchanting table (weight 2, all tool items via `#plausiblyvanilla:enchantable/fuel_efficiency`), loot (II max) in mineshaft/nether fortress/fishing treasure only, librarian I-III vanilla pricing, no exclusivity, datapack-only tuning.
- [Block Placer and Block Breaker](tickets/09-block-placer-and-breaker.md): Two Machines, Blaze Power, config cycle paused by redstone; Breaker has own tier-gated tool item (Fortune/Silk Touch/Efficiency/Unbreaking/Mending/Fuel Efficiency, fuel 1 + surcharge, spawner 20), Placer has own tool item (tier = speed only), no output buffer, loop-exempt.
- [Mob Farm behavior](tickets/08-mob-farm-behavior.md): Placeable Blaze-Powered spawner spawning real mobs (vanilla defaults, config, active within 128 blocks, non-persistent); mob type set by enchantable Spawner Heart (Efficiency, Fuel Efficiency) obtained when Block Breaker (diamond+, fixed 20 units) destroys a spawner; cycle cost 1 + extras.
- [Silverfish scale and Haste potions](tickets/06-silverfish-scale-and-haste-potions.md): Player-kill-only 15% scale drop (+5%/Looting); Awkward + scale = Haste (3:00/8:00/II 1:30, vanilla splash/lingering scaling); fermented spider eye gives Mining Fatigue (1:30/4:00, no tier II); one advancement hook, no machine interaction.
- [Autocrafting: Recipe Imprinter and Item Press](tickets/05-autocrafting-imprinter-and-press.md): Slimmed to one Item Press, no imprinter/cards; 3x3 ghost grid stored in block (recipe-book fill), exact-item matching, platen tool item with tag-derived tier gate, 1 + 1/3-ingredients fuel cost.
- [Crafting-transmute and repair facts](tickets/07-crafting-transmute-and-repair-facts.md): `crafting_transmute` keeps all components, 1-8 materials; grid repair drops non-curse enchants; Mending works in any slot via `enchantable/durability` tag; item stats are data components; loot-table recipe passes Fortune via synthetic `TOOL`. See `docs/research/crafting-transmute-and-repair-facts.md`.
- [Ore Grinder and gear tiers](tickets/04-ore-grinder-and-gear-tiers.md): One-step doubling (Silk Touch ore block → raw chunks, gear Fortune applied), no-loop rule, vanilla tier ladder incl. netherite as hard recipe gate, loot-table recipe type, trimmed item list, blaze rod 2–4 by tier, crafting-table ring upgrades + smithing netherite, Mending allowed, ×0.8 speed.
- [Blaze Power model](tickets/03-blaze-power-model.md): Brewing-stand clone (20 units/powder, spend at start, lost on break), furnace hopper sides, vanilla comparator, Fuel Efficiency on tool items only, no Haste beacon, default Blaze Power Core recipe.
- [Design Charter: ethos and inclusion test](tickets/02-design-charter-ethos-and-inclusion-test.md): Charter locked in `docs/charter.md`; 4-part inclusion test, completions cap, Blaze Power Core, data-only mod awareness.
- [Pin Fabric platform facts](tickets/01-pin-fabric-platform-facts.md): Target Minecraft 26.4 "Deep Freeze" on Fabric Loader 0.20.1; Crafter block already ships in vanilla; recipes, loot, enchantments, brewing all data-driven. See `docs/research/fabric-platform-facts.md`.

## Not yet specified


## Out of scope

- Implementation, final balance numbers, texture creation.
- Larger-scale mod awareness beyond data-only (convention tags, optional datapack recipes; see [Design Charter](tickets/02-design-charter-ethos-and-inclusion-test.md)): not needed now. Grill in depth if requested.
- [Smeltery / Crucible](tickets/11-smeltery-brewery-silicon-inclusion.md): out. Fluid/molten metal alien to vanilla (fails 1); furnace already covers ground ore → ingot.
- [Brewery / Brewer / Kettle](tickets/11-smeltery-brewery-silicon-inclusion.md): separate mod. Brewing stand already hopper-automatable (fails 2, 4).
- [Silicon](tickets/11-smeltery-brewery-silicon-inclusion.md): out. Implies circuits/electronics (fails 1); no consumer.
- [Nitrate / Sulfur chain](tickets/11-smeltery-brewery-silicon-inclusion.md): separate mod. Gunpowder already sourced (fails 2, 4); stays vanilla-sourced.
