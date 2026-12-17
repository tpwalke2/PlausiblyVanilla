# Mod family split (Machines, Brewing, Blocks)

PlausiblyVanilla becomes a family of three standalone Fabric mods in one monorepo: Machines (today's mod), Brewing (Silverfish Scale, Haste, Mining Fatigue) and Blocks (quartz doors, glass family). Each has own id, package, semver and 1.0 gate; shared ethos, Minecraft pin, publish pipeline and architecture charter.

**Why:** quartz doors and glass variants fail the Charter's one-item Completion rule and fill no automation gap, so they belong in a separate mod. The Silverfish Scale has no link to Machines. A family keeps each mod's scope sharp without loosening the Machines Charter.

**Alternatives rejected:** loosening Completion in one mod (scope creep, Blaze Power Core gating no longer a clean modpack switch); one repo per mod (charters drift); one tiny mod per idea (too many artifacts).

**Consequences:**
- No hard dependency between mods; data-only awareness. Fabric API only.
- Old id `plausiblyvanilla` retired; no build was published, so no migration shim.
- `docs/charter.md` becomes the family charter; per-mod charters in `docs/charters/`.
- Blocks rule: copy a pattern Mojang already uses for a comparable block family; recombine existing behaviors, invent no new system. Hand-only quartz door is the one deliberate recombination.
- Brewery and Nitrate/Sulfur (wayfinder ticket 11) stay unscheduled possible siblings.

See `.scratch/plausibly-vanilla-family/spec.md`.
