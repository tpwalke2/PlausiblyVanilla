---
title: Architecture Charter: mod organization paradigm
label: wayfinder:grilling
status: closed
blocked-by: []
assignee: Tom Walker
---
## Question

What architecture rules govern how this mod is organized, written as a reusable **Architecture Charter** (`docs/architecture-charter.md`) separate from the content Design Charter? Author reuses the same architecture across other mods, so rules MUST be content-agnostic: no PlausiblyVanilla-specific terms (Blaze Power, machines) inside the rules; mod-specific applications live in examples or in the feature map.

Scope to settle:
- Code vs datapack split: what Fabric code events own, what ships as datapack (recipes, loot, tags, enchantments, tuning).
- Where loot injection (Fuel Efficiency books, silverfish scale) and loot weights live.
- Module/package layout, registration pattern, naming/namespacing, config approach.
- Testing, build, versioning conventions shared across mods.
- Which rules are portable (charter) vs per-mod (feature map).

## Resolution

Charter locked in `docs/architecture-charter.md`; layering recorded in `docs/adr/0001-three-layer-code-split.md`.

- **Form**: rules only, portable, no mod-specific terms. Fabric only, Java, Mojang names.
- **Layers**: `core` (plain Java) / `content` (net.minecraft, no loader API, feature-grouped) / `fabric` adapter (entrypoints, mixins, events). ArchUnit-enforced.
- **Content**: vanilla containers, no Transfer API; content declares registrations, adapter registers.
- **Events/mixins**: prefer events; mixins thin delegates; each listed in feature map; catch-log-continue; never crash server.
- **Data**: datapack-first; reloadable JSON tuning listener; generic `inject/<ns>/<path>` loot convention; config only for what data can't carry (versioned JSON, safe fallback).
- **Testing**: JUnit for core logic, server game tests (run in CI via `build`), JSON-load CI step; no client tests.
- **Process**: versions in `gradle.properties`, `<mc>-<semver>`, per-module Fabric API, no hard mod deps, `AGENTS.md` + `GLOSSARY.md` + `docs/adr/`.
