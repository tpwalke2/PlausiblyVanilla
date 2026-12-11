---
title: Mob Farm behavior
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

What does "mob farming" mean without new mobs or world-gen changes? Mob Farm block behavior, spawner interaction, Blaze Power cost, output (drops via loot tables?), caps/anti-abuse. Seed in `Inspiration.md` (Mob Farm section). Apply the inclusion test in `docs/charter.md`.


## Answer

Inclusion test: passes (vanilla-plausible, fills mob-farming gap, Blaze Power only, no new mob, no worldgen change).

**Mob Farm**: placeable Machine, Blaze Power. Spawns real mobs (no simulated drops). Vanilla spawner defaults (delay 200-800 ticks, count 4, range 4, nearby cap 6), all config. Active while a player is within 128 blocks (vanilla despawn boundary); spawned mobs MUST NOT be persistent. Per-spawner cap only; no extra anti-abuse beyond Blaze Power cost.

**Spawner Heart**: new item, one item with mob-type data component (name + two-tone tint per type, e.g. "Spider Spawner Heart"). Mob Farm's tool item: enchantable, no durability. Not craftable; one per destroyed spawner, so supply is bounded by spawners in world. Carries mob type only; all other spawner data resets to vanilla defaults. Not consumed by Mob Farm; removable by hand/hopper to swap type, keeps enchants. Empty slot = idle.

**Enchantments** (data-driven enchantable tag): Efficiency cuts spawn delay 20%/level (I-V). Fuel Efficiency cuts only the extra per-mob cost. Mending/Unbreaking excluded.

**Cycle cost**: batch size rolled first (1-4); spend 1 baseline unit + 1 per extra mob; extra cut 25%/Fuel Efficiency level, rounded up; baseline never cut. Cap reached = cycle skipped, nothing spent. Insufficient reserve = wait for refill. Per-extra-mob cost is config. Reserve, hopper, comparator rules as Blaze Power model.

**Spawner break** (Block Breaker): diamond-tier gear or better (config/recipe default). Fixed 20 units (config), Fuel Efficiency does NOT apply. Break speed similar to vanilla spawner mining. Spawner destroyed, yields one Spawner Heart; vanilla XP drops so a nearby player can collect it. Trial spawners unbreakable. Silk Touch does NOT move spawners.

**Deferred**: machine recipes (Mob Farm included) not locked.

Follow-ups: Block Breaker/Placer ticket now unblocked; spawner break rules above are settled there.
