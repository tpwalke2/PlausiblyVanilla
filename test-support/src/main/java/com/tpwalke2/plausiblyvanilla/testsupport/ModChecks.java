package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks every mod's build must pass. A mod runs them by extending this with its own root package and id. */
public abstract class ModChecks {
    /** Test mods are named {@code <modid>-test} by the shared Gradle logic. */
    private static final String TEST_MOD_SUFFIX = "-test";

    private final String rootPackage;
    private final String modId;

    protected ModChecks(String rootPackage, String modId) {
        this.rootPackage = rootPackage;
        this.modId = modId;
    }

    @Test
    void everyShippedJsonParses() {
        assertNone("Unparseable JSON", ShippedJson.unparseable(ModResources.root(modId)));
    }

    @Test
    void modJsonIsFullyExpanded() {
        Path modJson = ModResources.root(modId).resolve(ModResources.MOD_JSON);
        assertFalse(JsonFiles.read(modJson).toString().contains("${"), "unexpanded placeholder in " + ModResources.MOD_JSON);
    }

    @Test
    void everyAssetReferenceResolves() {
        assertNone("Unresolved asset references",
                AssetReferences.unresolved(ModResources.root(modId), modId, TranslationKeys.inCode(rootPackage, modId)));
    }

    @Test
    void everyGameTestClassIsAnEntrypoint() {
        Path testModJson = ModResources.root(modId + TEST_MOD_SUFFIX).resolve(ModResources.MOD_JSON);
        assertNone("Game-test classes missing from the test mod's entrypoints", GameTestEntrypoints.missing(testModJson, rootPackage));
    }

    private static void assertNone(String what, List<String> problems) {
        assertEquals(List.of(), problems, () -> what + ":\n" + String.join("\n", problems) + "\n");
    }
}
