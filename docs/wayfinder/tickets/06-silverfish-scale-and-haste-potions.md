---
title: Silverfish scale and Haste potions
label: wayfinder:grilling
status: resolved
blocked-by: []
assignee: Tom
---
## Question

Details of Completion #1 (see `docs/charter.md`): silverfish scale drop rate and conditions, Haste potion brew recipe and tiers (duration, amplifier, splash/lingering), Mining Fatigue inversion, whether vanilla potion effect conventions are met, and whether any of it breaks the "one new item" cap. Haste potions do not interact with machines (no beacon speed-up; see Blaze Power model).

## Answer

- **Drop**: Silverfish drops 0-1 Silverfish Scale, player kill only, 15% base, +5% per Looting level. Loot table change only; no new mob.
- **Brew path**: Awkward Potion + Silverfish Scale = Potion of Haste. Scale has no other use (one-new-item cap holds).
- **Haste tiers**: I = 3:00; redstone = 8:00; glowstone = Haste II 1:30; no extended+amplified. Splash (gunpowder, 0.75x), lingering (dragon's breath, 0.25x) and tipped arrows follow vanilla scaling.
- **Mining Fatigue**: fermented spider eye on any Haste potion. 1:30 base, 4:00 extended, no amplified tier; corrupting Haste II gives plain version.
- **Surface**: one advancement for obtaining a scale unlocks the brew path (advancement-guided progression). Haste is a pure player effect; no machine interaction, no tier-gate bypass.
