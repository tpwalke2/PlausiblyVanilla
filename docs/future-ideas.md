# Future ideas

Unscheduled. Not in the 1.0 spec; each needs the Charter inclusion test before it becomes a ticket.

- Rename package namespace `io.github.tpwalke2` to `com.tpwalke2`.
- Quartz doors and trapdoors.
- Glass block variants (slabs, stairs, etc.).
- Documentation per audience: players, server admins, datapack authors, modpack editors, potential contributors. List is non-exhaustive; needs a grilling session to settle the right set of audiences first.
- Regrill mob selection on Spawner Hearts and the Mob Farm, including variants (armor, equipment, other entity data). Today the Heart copies the spawner's `SpawnData` and `SpawnPotentials` verbatim (ticket 13 loot table), so it can carry a weighted list; ticket 14 refuses any Heart or spawner naming more than one mob type. Open: copy only `SpawnData` (one mob by construction, drops the list handling), and whether variants of one mob type should survive.
