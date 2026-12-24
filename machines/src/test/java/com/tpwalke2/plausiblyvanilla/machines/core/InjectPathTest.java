package com.tpwalke2.plausiblyvanilla.machines.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class InjectPathTest {
    @Test
    void mapsVanillaTableToInjectPath() {
        assertEquals("inject/minecraft/chests/simple_dungeon", InjectPath.of("minecraft", "chests/simple_dungeon"));
    }

    @Test
    void keepsOtherNamespacesApart() {
        assertEquals("inject/other/blocks/x", InjectPath.of("other", "blocks/x"));
    }

    @Test
    void fileUnderInjectDirMapsToInjectPath() {
        assertEquals(InjectPath.of("minecraft", "blocks/dirt"), InjectPath.ofFile("minecraft/blocks/dirt"));
    }

    @Test
    void injectTablesAreNotInjectedInto() {
        assertTrue(InjectPath.isInjectTable(ModInfo.MOD_ID, "inject/minecraft/blocks/dirt"));
        assertFalse(InjectPath.isInjectTable(ModInfo.MOD_ID, "machines/grinder"));
        assertFalse(InjectPath.isInjectTable("minecraft", "inject/minecraft/blocks/dirt"));
    }
}
