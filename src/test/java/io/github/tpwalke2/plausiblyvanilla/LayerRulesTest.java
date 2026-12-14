package io.github.tpwalke2.plausiblyvanilla;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

/** Enforces one-way layering: fabric -> content -> core (ADR 0001, Architecture Charter). */
@AnalyzeClasses(
        packages = LayerRulesTest.ROOT,
        importOptions = ImportOption.DoNotIncludeTests.class)
class LayerRulesTest {
    static final String ROOT = "io.github.tpwalke2.plausiblyvanilla";

    @ArchTest
    static final ArchRule coreDoesNotTouchMinecraftOrFabric = noClasses()
            .that().resideInAPackage(ROOT + ".core..")
            .should().dependOnClassesThat().resideInAnyPackage("net.minecraft..", "net.fabricmc..", ROOT + ".content..", ROOT + ".fabric..")
            .because("core is plain Java; a port reuses it unchanged");

    @ArchTest
    static final ArchRule contentDoesNotTouchFabric = noClasses()
            .that().resideInAPackage(ROOT + ".content..")
            .should().dependOnClassesThat().resideInAnyPackage("net.fabricmc..", ROOT + ".fabric..")
            .because("content uses Minecraft types but no loader API");
}
