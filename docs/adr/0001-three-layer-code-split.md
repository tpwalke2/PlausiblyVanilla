# Three-layer code split (core / content / adapter)

Code is split into `core` (plain Java), `content` (Minecraft types, no loader API) and `fabric` (adapter: entrypoints, mixins, events), with an ArchUnit test enforcing one-way dependencies.

**Why:** the author reuses this architecture across mods, and a community member may want to hook the content into another loader (e.g. NeoForge). A port should replace only the adapter.

**Alternatives rejected:** a loader-abstraction layer (Architectury-style), too heavy for small mods; a single undivided package tree, simple but makes any port a rewrite; core-only isolation (no Minecraft types), unworkable because blocks and block entities need them.

**Consequence:** content uses vanilla containers, not Fabric Transfer API; mixins are thin delegates to hook interfaces. See `docs/architecture-charter.md`.
