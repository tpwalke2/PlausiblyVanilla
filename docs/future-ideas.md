# Future ideas

Unscheduled. Each needs the inclusion test (`docs/charter.md` "Inclusion test") before it becomes a ticket. Ideas that pass the family gate but match no mod are parked here.

- ~~Quartz doors and trapdoors.~~ Grilled: Plausibly Vanilla: Blocks. See `.scratch/plausibly-vanilla-family/`.
- ~~Glass block variants.~~ Grilled: Blocks glass family, same folder.
- Possible sibling mods, unscheduled (ADR 0002): Brewery / Brewer / Kettle and Nitrate / Sulfur chain (wayfinder ticket 11 "separate mod" verdicts).
- Further brewless vanilla effects for Plausibly Vanilla: Brewing (Absorption, Blindness, Darkness, Hunger and others). Each needs `docs/charters/brewing.md` "Scope test" and "Completion".
- Documentation per audience: players, server admins, datapack authors, modpack editors, potential contributors. List is non-exhaustive; needs a grilling session to settle the right set of audiences first.
- Regrill mob selection on Spawner Hearts and the Mob Farm, including variants (armor, equipment, other entity data). Today the Heart copies the spawner's `SpawnData` and `SpawnPotentials` verbatim (ticket 13 loot table), so it can carry a weighted list; ticket 14 refuses any Heart or spawner naming more than one mob type. Open: copy only `SpawnData` (one mob by construction, drops the list handling), and whether variants of one mob type should survive.
