## Agent skills

### Issue tracker

Issues and specs live as local markdown under `.scratch/<feature>/`. See `docs/agents/issue-tracker.md`.

### Triage labels

Default five-role vocabulary (`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`), recorded as `Status:` line in issue files. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: root `GLOSSARY.md` + `docs/adr/`. See `docs/agents/domain.md`.

## Layout

- One Gradle subproject per mod (ADR 0002): `machines/` today. Each has own `src/main`, `src/test` (JUnit) and `src/gametest` (server game tests).
- `test-support/`: checks shared by mods' test source sets, never shipped. Package `com.tpwalke2.plausiblyvanilla.testsupport`, no mod id.
- Shared build logic in root `build.gradle`; only per-mod differences in `<mod>/build.gradle`. Versions in root `gradle.properties`.
- No `common` module: shipped code used by two mods is copied. A fix to one copy goes to every copy in same PR (`docs/architecture-charter.md`).
- New mod: include in `settings.gradle`, add to `mods` in root `build.gradle`, then add thin test classes extending `ModChecks`, using `LayerRules`, calling `LoadCheck` (see `machines/src/test`, `ShippedDataGameTest`).
- New game-test class: list in `src/gametest/resources/fabric.mod.json`, or build fails.

## Commands

- `./gradlew build`: everything, as CI runs it.
- `./gradlew :machines:test`: one mod's JUnit. `./gradlew :machines:runGameTest`: one mod's game tests.
