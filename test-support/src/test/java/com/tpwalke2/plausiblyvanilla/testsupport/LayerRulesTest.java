package com.tpwalke2.plausiblyvanilla.testsupport;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import org.junit.jupiter.api.Test;

/** The rules pass on real code either way; these prove each one still catches a stray import. */
class LayerRulesTest {
    private static final String ROOT = LayerRulesTest.class.getPackageName() + ".fixture.layered";
    private static final JavaClasses LEAKY = new ClassFileImporter().importPackages(ROOT);

    @Test
    void coreUsingMinecraftIsAViolation() {
        assertTrue(LayerRules.coreDoesNotTouchMinecraftOrFabric(ROOT).evaluate(LEAKY).hasViolation());
    }

    @Test
    void contentUsingTheAdapterIsAViolation() {
        assertTrue(LayerRules.contentDoesNotTouchFabric(ROOT).evaluate(LEAKY).hasViolation());
    }
}
