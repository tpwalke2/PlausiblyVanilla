## Agent skills

### Issue tracker

Issues and specs live as local markdown under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five-role vocabulary (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`), recorded as `Status:` line in issue files. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: root `GLOSSARY.md` + `docs/adr/`. See `docs/agents/domain.md`.

## Layout

- One Gradle subproject per mod (ADR 0002): `machines/`, `brewing/`, `blocks/`. Each has own `src/main`, `src/test` (JUnit) and `src/gametest` (server game tests).
- `family-test/`: boots every mod in root `mods` in one server; checks loading, loot injection and recipe loops across mods. Never shipped, not in publish runs.
- `test-support/`: checks shared by mods' test source sets, never shipped. Package `com.tpwalke2.plausiblyvanilla.testsupport`, no mod id.
- Shared build logic in root `build.gradle`; only per-mod differences in `<mod>/build.gradle`. Minecraft, loader and Fabric API versions in root `gradle.properties`; mod's id, name, `mod_version` and `modrinth_project_id` in `<mod>/gradle.properties`.
- `blocks/`: `src/datagen` writes glass JSON (from `GlassTable`) and the language file (from `ContentCatalog`, so every block) into `src/main/generated`. Never edit that folder; change table, catalog or generator, then run `:blocks:runDatagen`. Stale output fails the build.
- No `common` module: shipped code used by two mods is copied. A fix to one copy goes to every copy in same PR (`docs/architecture-charter.md`).
- New mod: include in `settings.gradle`, add to `mods` in root `build.gradle` and to `mod` options in `.github/workflows/publish.yml`, add `<mod>/gradle.properties` and `<mod>/CHANGELOG.md`, then add thin test classes extending `ModChecks`, using `LayerRules`, calling `LoadCheck` and `CreativeTabs.unlisted` (see `machines/src/test`, `ShippedDataGameTest`, `CreativeTabGameTest`).
- New game-test class: list in `src/gametest/resources/fabric.mod.json`, or build fails.
- Player-visible change: add line under "Unreleased" in `<mod>/CHANGELOG.md`.

## Commands

- `./gradlew build`: everything, as CI runs it, except publish rules.
- `bash .github/scripts/publish-plan-test.sh`: publish rules (ref guard, version, changelog). CI runs it too.
- `./gradlew :machines:test`: one mod's JUnit. `./gradlew :machines:runGameTest`: one mod's game tests.
- `./gradlew :family-test:runGameTest`: cross-mod tests.
- `./gradlew :blocks:runDatagen`: rewrite Blocks' generated JSON.
