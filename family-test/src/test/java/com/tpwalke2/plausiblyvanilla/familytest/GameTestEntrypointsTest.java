package com.tpwalke2.plausiblyvanilla.familytest;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tpwalke2.plausiblyvanilla.testsupport.GameTestEntrypoints;
import com.tpwalke2.plausiblyvanilla.testsupport.ModResources;
import java.util.List;
import org.junit.jupiter.api.Test;

/** The entrypoint check from {@code ModChecks}; its other checks need a shipped mod, and this project has none. */
class GameTestEntrypointsTest {
    @Test
    void everyGameTestClassIsAnEntrypoint() {
        var modJson = ModResources.root("plausiblyvanilla_family-test").resolve(ModResources.MOD_JSON);
        assertEquals(List.of(), GameTestEntrypoints.missing(modJson, "com.tpwalke2.plausiblyvanilla.familytest"));
    }
}
