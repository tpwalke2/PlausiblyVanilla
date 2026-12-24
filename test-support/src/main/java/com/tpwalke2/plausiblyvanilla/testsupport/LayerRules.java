package com.tpwalke2.plausiblyvanilla.testsupport;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

import com.tngtech.archunit.lang.ArchRule;

/** One-way layering under a mod's root package: fabric -> content -> core (ADR 0001, Architecture Charter). */
public final class LayerRules {
    private static final String MINECRAFT = "net.minecraft..";
    private static final String FABRIC = "net.fabricmc..";

    private LayerRules() {}

    public static ArchRule coreDoesNotTouchMinecraftOrFabric(String rootPackage) {
        return noClasses()
                .that().resideInAPackage(core(rootPackage))
                .should().dependOnClassesThat().resideInAnyPackage(MINECRAFT, FABRIC, content(rootPackage), adapter(rootPackage))
                .because("core is plain Java; a port reuses it unchanged");
    }

    public static ArchRule contentDoesNotTouchFabric(String rootPackage) {
        return noClasses()
                .that().resideInAPackage(content(rootPackage))
                .should().dependOnClassesThat().resideInAnyPackage(FABRIC, adapter(rootPackage))
                .because("content uses Minecraft types but no loader API");
    }

    private static String core(String rootPackage) {
        return rootPackage + ".core..";
    }

    private static String content(String rootPackage) {
        return rootPackage + ".content..";
    }

    private static String adapter(String rootPackage) {
        return rootPackage + ".fabric..";
    }
}
