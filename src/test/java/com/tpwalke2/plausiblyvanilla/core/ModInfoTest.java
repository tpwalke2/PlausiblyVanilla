package com.tpwalke2.plausiblyvanilla.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void loggersAreNamedFromModId() {
        assertEquals("plausiblyvanilla", ModInfo.logger().getName());
        assertEquals("plausiblyvanilla/tuning", ModInfo.logger(ModInfo.LOG_TUNING).getName());
    }
}
