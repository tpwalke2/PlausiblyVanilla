package io.github.tpwalke2.plausiblyvanilla.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void loggersAreNamedFromModId() {
        assertEquals("plausiblyvanilla", ModInfo.logger().getName());
        assertEquals("plausiblyvanilla/config", ModInfo.logger(ModInfo.LOG_CONFIG).getName());
    }
}
