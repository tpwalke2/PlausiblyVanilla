# Game-test setup on 26.4 (researched 2026-12-12)

Answers wayfinder ticket 14. Blocks F0 Foundation in `docs/feature-map.md`.

## Versions (verified)
- Fabric API `0.169.3+26.4` (also `0.169.3+26.4.1` tag, 2026-12-10); repo `gradle.properties` on branch `26.4`: `minecraft_version=26.4`. Loom 1.19 (released 2026-10-23, latest), Gradle 9.8.x, Loader 0.20.1.
- Java 25: Fabric API CI and `fabric-example-mod` branch `26.3` both use Java 25 (`options.release = 25`, Microsoft distribution). Fabric 26.4 post does not state a Java version.
- Minecraft 26.4 release: Fabric post dated 2026-12-08 says scheduled; Fabric API `+26.4` published 2026-12-09. Mojang confirmation not checked.
- Official Mojang mappings are implicit now: 26.x is unobfuscated. Plugin id `net.fabricmc.fabric-loom` (no `-remap`), dependencies via plain `implementation`, not `modImplementation` (from `fabric-example-mod` branch `26.3`). Example-mod branch for `26.4` does not exist; `26.3` is newest.

## Which module
- `fabric-gametest-api-v1` (server). Part of the Fabric API jar, no extra dependency. Client tests are a separate module, `fabric-client-gametest-api-v1`; out of scope (Charter: not required).
- It wraps the vanilla game-test framework (`net.minecraft.gametest.framework`). Public API is two types in `net.fabricmc.fabric.api.gametest.v1`: `@GameTest` and `CustomTestMethodInvoker`.

## Loom setup
```gradle
fabricApi {
    configureTests {
        createSourceSet = true
        modId = "plausiblyvanilla-test"   // test mod id, NOT the main mod id
        enableGameTests = true            // default true
        enableClientGameTests = false     // default true; set false (Charter)
        eula = true                       // accepts Minecraft EULA
    }
}
```
Defaults (Loom 1.19 `FabricApiTesting.java`): `createSourceSet=false`, `enableGameTests=true`, `enableClientGameTests=true`, `eula=false`, `clearRunDirectory=true`, `username=Player0`.

What `configureTests` creates (read from Loom source):
- Run config `gameTest`: inherits `server`, sets system property `fabric-api.gametest`, run dir `build/run/gameTest`, source set `gametest` when `createSourceSet`.
- Gradle task `runGameTest` (naming rule: `"run" + capitalised(configName)`).
- **`check` dependsOn `runGameTest`.** `build` depends on `check` (standard Gradle lifecycle), so `./gradlew build` runs server game tests. Matches Charter text and docs.fabricmc.net ("server game tests run with `build`").
- Client: `clientGameTest` config + `runClientGameTest`; NOT wired into `check`. Disable it to avoid dead config.
- `createSourceSet=true` creates source set `gametest` with its own `src/gametest/java` and `src/gametest/resources`, and its own `fabric.mod.json`. Keeps tests out of the shipped jar. Fabric docs recommend it.
- IDE run configs: Loom generates `gameTest` run config for IDEA like other run configs (not verified in this session; derived from `extension.getRunConfigs()`).

Headless: the server run is headless by nature (vanilla `GameTestServer`, no window, no GPU). The system property `fabric-api.gametest` triggers `FabricGameTestRunner.runHeadlessServer`, spins the server, runs all tests, exits.
Optional system properties (`GameTestSystemProperties`): `fabric-api.gametest.report-file` (JUnit XML path), `fabric-api.gametest.filter` (test name filter), `fabric-api.gametest.verify` (100 runs per 90-degree rotation).
Exit code semantics (minecraft.wiki, vanilla `net.minecraft.gametest.Main`): 0 pass, N failures count, -1 shutdown before start, 1 crash. Fabric's runner path not separately verified; non-zero fails the Gradle task.

## Test mod layout
`src/gametest/resources/fabric.mod.json`:
```json
{
  "schemaVersion": 1,
  "id": "plausiblyvanilla-test",
  "version": "1.0.0",
  "name": "PlausiblyVanilla game tests",
  "environment": "*",
  "entrypoints": {
    "fabric-gametest": ["com.example.pv.gametest.OreGrinderGameTest"]
  }
}
```
- Entrypoint key `fabric-gametest`; each listed class is instantiated once (needs public no-arg constructor) and scanned for methods.
- Test mod must depend on the main mod; Loom `mods` mapping so the main mod classes are on the gametest classpath (Fabric docs example shows no extra config; whether `loom.mods` needs a `gametest` source set entry is **unverified**, test in F0).
- Without `createSourceSet`, tests live in main and the main `fabric.mod.json` lists the entrypoint; classes only register when `fabric-api.gametest` is set or in a dev environment, so harmless in production but ship in the jar.

## Test class conventions (source: `fabric-gametest-api-v1`, branch `26.4`)
```java
public class OreGrinderGameTest {
    @GameTest(structure = "plausiblyvanilla-test:ore_grinder_basic", maxTicks = 100)
    public void grindsOre(GameTestHelper helper) {
        helper.succeedWhen(() -> helper.assertBlock(...));
    }
}
```
- Method rule (`TestAnnotationLocator`): annotated `@GameTest`, exactly one parameter of type `GameTestHelper`. Superclass methods are scanned too.
- Test id: namespace = test mod id, path = `camelToSnake(SimpleClassName + "_" + methodName)`. Filter with that.
- `@GameTest` fields (all with defaults): `environment="minecraft:default"`, `dimension="minecraft:overworld"`, `structure="fabric-gametest-api-v1:empty"` (8x8 empty), `maxTicks=20`, `setupTicks=0`, `required=true`, `rotation=NONE`, `manualOnly=false`, `maxAttempts=1`, `requiredSuccesses=1`, `skyAccess=false` (barrier box when false), `padding=1`.
- Default `maxTicks=20` is short; machine tests that wait on processing time must raise it.
- Pass/fail API via `GameTestHelper`: `succeed()`, `succeedWhen(Runnable)` (polled each tick until assertions stop throwing), `fail(...)`, `assertBlock`, `assertBlockPresent`, `setBlock`, `getLevel()`. Method names from Fabric docs and testmod; full helper API is Mojang's, check against the 26.4 jar when writing tests.
- `CustomTestMethodInvoker` (optional): override `invokeTestMethod(GameTestHelper, Method)` for per-test setup.
- Coordinates are relative to the structure origin.

## Structure templates
- Location: `data/<namespace>/gametest/structure/<name>.snbt`; referenced as `<namespace>:<name>`. `FabricGameTestRunner` `FileToIdConverter("gametest/structure", ".snbt")`. Testmod example: `exampletestsuite.diamond.snbt` (SNBT: `DataVersion`, `size`, `data: [{pos, state}]`).
- Fabric adds `.snbt` loading via a `StructureTemplateManagerMixin`. Tests without `structure` get the empty 8x8 and can build everything with `helper.setBlock(...)` in code (testmod `noStructure`). That avoids hand-written SNBT; recommended for machine tests.
- `DataVersion` in the testmod example is 2730 (old). Whether 26.4 accepts or upgrades old values is unverified; write fresh structures via the in-game structure block and export, or avoid SNBT.
- Fabric Loom: `gametest` source set resources hold the structures.

## Did 26.x change game tests vs 1.21.x?
- Vanilla: yes, data-driven since 1.21.5 (25w03a, per minecraft.wiki). Tests are `test_instance` registry entries (JSON, datapack) with `environment` (`test_environment` registry), `structure`, and either block-based test blocks or a `function` pointing to the `test_function` registry. Environment JSON schema churned in 26.x: 26.1 `time_of_day` replaced by `clock_time` + required `clock`; 26.2 added `minecraft:difficulty`; 1.21.11 merged `bool_rule`/`int_rule` into `rules`. Matters only if we ship custom environment JSON; the default `minecraft:default` environment (empty preconditions) avoids it.
- Fabric `@GameTest` annotation API: still annotation-driven, bridging into the vanilla data-driven model. On `26.4`, `FabricGameTestModInitializer` registers each method as a `test_function` (`BuiltInRegistries.TEST_FUNCTION`) and injects a `GameTestInstance` into the `test_instance` dynamic registry (`RegistryDataLoaderMixin`). So registration is automatic from the entrypoint scan; no JSON needed per test.
- Observed 26.x-visible type renames in source: `ResourceLocation` is now `Identifier` (`TestAnnotationLocator`). Comparing exact annotation fields against 1.21.11 not done (no 1.21.11 source read). The docs page on automatic testing is dated 26.3; its `@GameTest` / `CustomTestMethodInvoker` usage matches 26.4 source.
- Gradle DSL: `fabricApi.configureTests` exists in Loom 1.19 (shown above). Older 1.21.x docs used `loom { runs { gametest {...} } }` style or `configureTests` without `createSourceSet`; not re-verified.
- Fabric API gametest module commits on 26.4: last substantive 2026-05-14 "Improve gametest logging/error messages"; 26.1-snapshot-6 (2026-02-03) is the most recent MC-port commit before 26.3.

## CI (GitHub Actions)
- Server game tests need no display, GPU, or Xvfb. Plain `./gradlew build` on `ubuntu-24.04` with Java 25 runs them (Fabric API and example mod workflows do exactly this; example uses `actions/setup-java@v5` distribution `microsoft`, `gradle/actions/wrapper-validation`, `actions/checkout@v6`).
- Client game tests (not needed): require `mesa-vulkan-drivers`, XVFB via `useXVFB` (default true on Linux when `CI` set), custom `ClientProductionRunTask`. Fabric docs warn: "game test may fail on GitHub Actions due to an error in the network synchronizer"; workaround `-Dfabric.client.gametest.disableNetworkSynchronizer=true`. Supports the Charter's decision to skip client tests.
- Server-side flakiness: none documented by Fabric. Generic risks: timing-based tests under `maxTicks` (fail by timeout, not wall-clock; tick-based so deterministic mostly); `maxAttempts`/`requiredSuccesses` exist as flakiness knobs.
- EULA: `eula=true` writes `eula.txt` for the **client** run dir only (Loom `acceptGameTestEula`). Whether the server `gameTest` run needs `eula.txt` in `build/run/gameTest` is **unverified**; vanilla `GameTestServer` is a separate startup path and likely skips it. Test first CI run; if it blocks, add a task writing `eula=true`.
- Gradle `test` task (JUnit) fails when test sources exist but no tests are discovered (Gradle 9 upgrade notes), relevant only if a test source set is empty.
- `runGameTest` is separate from the Gradle `test` task: JUnit (core, ArchUnit) and game tests run in different JVMs/tasks, both under `check`.

## ArchUnit
- Latest: 1.5.1 (Maven Central `maven-metadata.xml`, lastUpdated 2026-09-25; GitHub release "25 Sep"). Prior: 1.4.1, 1.4.2, 1.5.0.
- Java class-file support (GitHub release notes): 1.4.1 Java 25 (class major 69), 1.4.2 Java 26 (70), 1.5.0 Java 27 (71). Minecraft 26.x compiles to Java 25, so >= 1.4.1; 1.5.1 fine. 1.5.0 builds with JDK 25.
- JUnit: `archunit-junit5:1.5.1` (userguide shows `testImplementation 'com.tngtech.archunit:archunit-junit5:1.5.1'`). 1.5.0 added `archunit-junit6` (current userguide example uses it). Pom of `archunit-junit5-engine:1.5.1` deps: `archunit`, `archunit-junit5-api`, `archunit-junit5-engine-api`, all 1.5.1 compile. Charter says JUnit 5; JUnit 6 is a valid alternative, but then all tests must pick one platform version.
- Minimum Java runtime for ArchUnit itself: not stated on pages read; unverified (historically Java 8). Not a constraint on Java 25.
- Gradle 9 note: explicit `testRuntimeOnly 'org.junit.platform:junit-platform-launcher'` is commonly required; **not confirmed from Gradle docs in this session** (the 9.x upgrade page read did not mention it). Add `test { useJUnitPlatform() }`.
- ArchUnit scans classes on the test classpath. Because 26.x is unobfuscated, scanning `core`/`content` packages for forbidden `net.minecraft.*`/`net.fabricmc.*` imports works against plain class names (no remapping concerns).
- Gradle `test` task in a Loom project runs against main source set; ArchUnit rule should import with `@AnalyzeClasses(packages = "...", importOptions = ImportOption.DoNotIncludeTests.class)`.

## Recommended F0 shape (planning)
- Loom 1.19, plugin `net.fabricmc.fabric-loom`, Java 25 toolchain, `fabricApi.configureTests { createSourceSet = true; modId = ...; enableClientGameTests = false; eula = true }`.
- `src/gametest` with own `fabric.mod.json`, `fabric-gametest` entrypoints; tests build their structure in code via `GameTestHelper.setBlock` to avoid SNBT.
- CI: one job, `./gradlew build` on `ubuntu-24.04`, Java 25. Covers JUnit, ArchUnit, JSON-load check (a JUnit test), server game tests.
- Keep game-test classes in the adapter-side test mod only (they call vanilla `GameTestHelper`), consistent with Charter layer rule.

## Open / not verified
- Whether `gameTest` server run needs `eula.txt`.
- Whether the gametest source set needs a `loom { mods { ... } }` entry; first F0 build will show.
- Full `GameTestHelper` API surface on 26.4 jar.
- JUnit platform launcher requirement under Gradle 9.
- Mojang-side confirmation of 26.4 release; exact Java version Mojang ships (25 inferred from Fabric toolchain).
- 1.21.x vs 26.x diff of Fabric annotation fields (no 1.21.11 source read).

Sources: docs.fabricmc.net/develop/automatic-testing (26.3 version), docs.fabricmc.net/develop/loom/fabric-api, fabricmc.net/2026/12/08/264.html, github.com/FabricMC/fabric-api (branch `26.4`: `fabric-gametest-api-v1/src/main/**`, `src/testmod/**`, `gradle.properties`, `.github/workflows/build.yml`), github.com/FabricMC/fabric-loom (branch `dev/1.19`: `FabricApiTesting.java`, `LoomTasks.java`), github.com/FabricMC/fabric-example-mod (branch `26.3`), minecraft.wiki/w/Game_Test, repo1.maven.org (archunit-junit5 metadata, archunit-junit5-engine 1.5.1 pom), github.com/TNG/ArchUnit/releases, archunit.org/userguide, docs.gradle.org upgrading_major_version_9.
