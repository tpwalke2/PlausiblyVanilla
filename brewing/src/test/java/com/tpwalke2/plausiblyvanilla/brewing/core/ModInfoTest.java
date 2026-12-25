package com.tpwalke2.plausiblyvanilla.brewing.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void loggersAreNamedFromModId() {
        assertEquals("plausiblyvanilla_brewing", ModInfo.logger().getName());
        assertEquals("plausiblyvanilla_brewing/loot", ModInfo.logger(ModInfo.LOG_LOOT).getName());
    }
}
