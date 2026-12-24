package com.tpwalke2.plausiblyvanilla.machines;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import com.tpwalke2.plausiblyvanilla.testsupport.LayerRules;

/** Runs the shared layer rules on this mod. */
@AnalyzeClasses(
        packages = LayerRulesTest.ROOT,
        importOptions = ImportOption.DoNotIncludeTests.class)
class LayerRulesTest {
    static final String ROOT = "com.tpwalke2.plausiblyvanilla.machines";

    @ArchTest
    static final ArchRule coreDoesNotTouchMinecraftOrFabric = LayerRules.coreDoesNotTouchMinecraftOrFabric(ROOT);

    @ArchTest
    static final ArchRule contentDoesNotTouchFabric = LayerRules.contentDoesNotTouchFabric(ROOT);
}
