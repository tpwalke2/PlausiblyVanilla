---
title: Feature map core
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

Produce the **Feature map** (destination artifact 2): each feature scoped, dependencies named, build order set, ready for build sessions. Settle:

1. Feature list and scope per feature (Blaze Power Core, Ore Grinder + gear tiers, Item Press, Mob Farm + Spawner Heart, Block Placer/Breaker + tool items, Fuel Efficiency, Silverfish scale + Haste potions), reconciled with the closed Decisions so far.
2. Dependencies between features and the build order.
3. Machine recipes (Mob Farm, Item Press, Ore Grinder, Block Placer/Breaker): lock or explicitly defer with reason. Recipes MUST use the Blaze Power Core.
4. Names for Breaker and Placer tool items (working: Breaker Head, Mason's Trowel).
5. Per `docs/architecture-charter.md`: list each adapter hook/mixin and each code-over-data exception with reason, per feature.
6. Where to write it: path of the Feature map artifact (e.g. `docs/feature-map.md`).

Note: 26.x game-test setup facts are not yet researched (platform research covers 1.21.11 docs only). If the testing-tier detail blocks item 5, raise a research ticket rather than guess.

## Resolution

Feature map written to `docs/feature-map.md`.

- 8 features F0-F7, build order F0, F1, F2, F3, F4, F5, F6, F7 (F7 order-free).
- F0 Foundation holds all CI (workflow, ArchUnit, JUnit, JSON-load check, game tests); prerequisite is research ticket on 26.x game-test setup.
- Machine recipes locked as 9-ingredient sets, each with Blaze Power Core; layouts at build.
- Tool item names: Breaker Head, Placer Arm.
- Zero-mixin target (version churn, modpack conflicts, portability); no mixins currently listed.
- Spawner Heart drop via loot table `copy_components` gated on Breaker Head; code exception only if that fails.
- Code-over-data exceptions listed per feature.
