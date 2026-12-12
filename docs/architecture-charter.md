# Architecture Charter

Portable across the author's Fabric mods. Rules are content-agnostic: no mod-specific terms. Mod-specific applications live in each mod's feature map.

Keywords MUST, MUST NOT, SHOULD, MAY per RFC 2119. Each rule carries its reason where non-obvious.

## Platform

- MUST target Fabric only, in Java, with Mojang names. Reason: a loader-abstraction layer is heavy; portability comes from layering instead (see Layers).
- MUST read all versions from `gradle.properties`; MUST NOT hardcode versions in build scripts or source.
- Mod version MUST be `<minecraft_version>-<mod_semver>`.
- MUST pull Fabric API per module (`fabricApi.module(...)`), never the blanket artifact. Reason: the dependency list shows exactly which hooks the mod touches.
- Required dependencies: Minecraft, Fabric Loader, named Fabric API modules. MUST NOT hard-depend on any other mod; integration MAY exist only as optional adapter-side code. The mod MUST run standalone.
- Loggers MUST be named from one `MOD_ID` constant.

## Layers

Three top-level packages under the mod root, dependencies one-way: `fabric` → `content` → `core`.

| Layer | Package | May import | Holds |
|-------|---------|------------|-------|
| Core | `core` | JDK, libraries only. MUST NOT import `net.minecraft` or `net.fabricmc`. | Tuning models and codecs, config, pure logic, tier/rule tables |
| Content | `content` | `core`, `net.minecraft`. MUST NOT import `net.fabricmc` or any loader API. | Blocks, items, block entities, menus, components, recipe types; hook interfaces |
| Adapter | `fabric` (mixins in `fabric.mixin`) | everything | Entrypoints, registry calls, events, mixins, reload listeners, config directory lookup |

- Layer boundaries MUST be enforced by an ArchUnit test. A stray import fails the build. Reason: a documented boundary decays; an enforced one holds.
- Entrypoints and mixins MUST live only in the adapter, never interspersed with content. Reason: a port to another loader replaces one package.
- Content MUST be grouped by feature (block, block entity, menu, recipe together), not by type.
- Item and block storage MUST use vanilla `Container`/`WorldlyContainer`. Content MUST NOT use Fabric Transfer API. Reason: it is loader-specific, and Fabric already wraps vanilla containers for interop.
- Core and content MUST remain loader-neutral so a community port reuses them unchanged.

## Registration, events, mixins

- Content MUST declare what exists (ids and factories) in one loader-neutral place. Content MUST NOT call `Registry.register`; the adapter loops over the declarations.
- Registration failures at startup MUST fail fast. Reason: a half-loaded mod is worse than a crash at boot.
- Adapter code MUST prefer a Fabric API event over a mixin whenever one exists.
- Every mixin MUST be a thin delegate: one call into a hook interface defined in `core` or `content`, no logic of its own.
- Every mixin and event hook MUST be listed with its reason in the mod's feature map.
- Adapter hooks, mixins and event handlers MUST be wrapped catch-log-continue through one shared wrapper. The mod MUST NOT crash the server at runtime.

## Data and config

- Anything vanilla expresses as data (recipes, loot tables, tags, enchantments, advancements, trades, brewing) MUST ship as datapack JSON in the jar. Code is allowed only for what data cannot express; each exception MUST be named and justified in the feature map.
- Required code MUST read datapack-driven tuning where appropriate, not hardcode values.
- Tuning MUST load through a reloadable JSON listener so `/reload` applies it. `core` owns the model and codec, `content` reads it through a `Tuning` interface, the adapter registers the listener. Datapack registries are not used for tuning (they load only at world load).
- Per-item stats MAY be data components.
- Loot injection MUST use one generic convention: for every vanilla table `<ns>:<path>`, if `<modid>:inject/<ns>/<path>` exists it is appended as an extra pool. Weights, conditions and items stay in JSON; the adapter holds no per-feature loot code.
- A config file MAY exist only for values data cannot carry (global, non-content, or needed before data loads). Each key MUST justify why it is not data.
- The config file MUST be JSON with a schema version. Migration MUST write a backup first. Partial files MUST default field by field. A bad or unreadable file MUST fall back to defaults with a log line, never crash. Parsing and model live in `core`; the adapter supplies only the config directory path.

## Testing

- Every non-trivial logic class in `core` MUST have JUnit 5 tests.
- Block entity and machine behavior MUST have Fabric server game tests (one happy path per machine, one per non-trivial rule). They run in CI via `build`.
- CI MUST load every shipped JSON file and fail on any that does not parse or load.
- Client game tests MUST NOT be required. Reason: extra CI setup and known flakiness.
- No coverage number is mandated.

## Releases and versioning

- `mod_version` MUST be plain semver (`1.0.0`). Published versions MUST carry the Minecraft version as build metadata: release `1.0.0+26.4`, beta `1.0.0-beta.<run>+26.4`, alpha `1.0.0-alpha.<run>+26.4`. `<run>` is the CI run number.
- Channels MUST derive from the ref: `main` → alpha, `releases/**` → beta, tag → release. The ref guard MUST reject any other branch.
- Publishing MUST be a separate, manual (`workflow_dispatch`), environment-gated workflow. It MUST NOT run automatically. `build` CI stays separate.
- Only the pinned Minecraft drop MUST be supported. Port forward; MUST NOT backport.
- Compatibility promise starts at the first beta: registry IDs frozen (rename needs migration), config schema migrates forward, datapack tuning paths stable. Alphas carry no promise. Beta breaking changes MUST be in the changelog. After 1.0, breaking changes MUST bump major.

## Repo

- MUST contain `AGENTS.md`, root `GLOSSARY.md`, and `docs/adr/` (ADRs only for hard-to-reverse, surprising trade-offs).
- MUST NOT be required to follow any further docs layout; each mod adds its own context docs.
