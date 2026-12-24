# Mod family split (Machines, Brewing, Blocks)

PlausiblyVanilla becomes a family of three standalone Fabric mods in one monorepo: Machines (today's mod), Brewing (Silverfish Scale, Haste, Mining Fatigue) and Blocks (quartz doors, glass family). Each has own id, package, semver and 1.0 gate; shared ethos, Minecraft pin, publish pipeline and architecture charter.

**Why:** quartz doors and glass variants fail the Charter's one-item Completion rule and fill no automation gap, so they belong in a separate mod. The Silverfish Scale has no link to Machines. A family keeps each mod's scope sharp without loosening the Machines Charter.

**Alternatives rejected:** loosening Completion in one mod (scope creep, Blaze Power Core gating no longer a clean modpack switch); one repo per mod (charters drift); one tiny mod per idea (too many artifacts); a shared `common` module, shaded (needs per-mod package relocation, or independently versioned mods clash on one classpath) or nested via Jar-in-Jar (Fabric loads one version for all mods, so it needs its own semver and backward compatibility).

**Consequences:**
- Machines 1.0 gate is F0-F6; former F7 (Silverfish Scale) is Brewing 1.0 content. F numbers not renumbered.
- Each mod has a living feature map, `docs/features/<mod>.md`. Pre-split planning docs (`docs/wayfinder/`, 1.0 plan) are frozen as Machines history.
- No hard dependency between mods; data-only awareness. Fabric API only.
- Shipped infrastructure code (registration, `Guard`, loot injection) is duplicated per mod on purpose; each mod copies only what it uses. Only test code is shared, through an unpublished subproject. Revisit when a third mod needs loot injection, a second mod needs tuning, or two mods need a config file.
- Each mod runs its own game-test server with only that mod loaded, proving it standalone. An unpublished `family-test` subproject boots all mods together and checks loading, loot injection and recipe loops across mods.
- No mod ships a config file. Machines balance lives in datapack tuning; Brewing and Blocks have neither config nor tuning, only datapack JSON (recipes, loot, tags). Brewing potion durations stay hardcoded, as vanilla's are.
- One Modrinth project per mod: `plausibly-vanilla-machines`, `plausibly-vanilla-brewing`, `plausibly-vanilla-blocks`; bare `plausibly-vanilla` is the umbrella project, holding no mod and linking to each member mod. One shared publish workflow, one mod per run; tags and release branches name the mod. Umbrella is not a modpack (a fourth artifact, new version on every mod update).
- Repo stays `PlausiblyVanilla`, as family name. Root `README.md` is family index; each mod has `<mod>/README.md`, pasted by hand as its Modrinth description (auto-sync would need a wider token).
- No mod creates an advancement tab. Brewing's one advancement (scale obtained) hangs off `minecraft:nether/brew_potion`. Blocks ships recipe-book unlocks only, as vanilla building blocks do.
- Asset rules (vanilla-derived placeholders, final filenames, vanilla glint and GUI, no baked textures or colors in code) are family-wide; furnace look, tool recolor and Spawner Heart tint are Machines. Each mod's icon comes from its own signature texture. Stained glass uses per-color texture files, as vanilla does.
- Old id `plausiblyvanilla` retired; no build was published, so no migration shim.
- `docs/charter.md` becomes the family charter; per-mod charters in `docs/charters/`. A per-mod charter may add or tighten rules, never loosen or restate family ones; an exception for one mod is made in the family charter. Rules carry no numbers; cite file plus heading. Old rule numbers survive only in frozen docs.
- An idea passes the family gate (vanilla-plausible, no new mobs, worldgen or energy system) or is out. Then it routes to the mod whose scope test it matches, or is parked in `docs/future-ideas.md` as a possible sibling needing its own ADR.
- Anything powered belongs in Machines. The Completion rule moves to Brewing, covers brew paths only, and its limit changes from one item to at most one new item per effect.
- Blocks rule: copy a pattern Mojang already uses for a comparable block family; recombine existing behaviors, invent no new system. Hand-only quartz door and trapdoor are the one deliberate recombination: redstone and wind charges do not move them, and zombies and vindicators cannot break or open the door (mixin).
- Glass faces cull against same color in any shape, vanilla glass included.
- Brewery and Nitrate/Sulfur (wayfinder ticket 11) stay unscheduled possible siblings.

Tracking: GitHub issue #40. Local spec (gitignored): `.scratch/plausibly-vanilla-family/spec.md`.
