package com.tpwalke2.plausiblyvanilla.machines.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void loggersAreNamedFromModId() {
        assertEquals("plausiblyvanilla_machines", ModInfo.logger().getName());
        assertEquals("plausiblyvanilla_machines/tuning", ModInfo.logger(ModInfo.LOG_TUNING).getName());
    }
}
