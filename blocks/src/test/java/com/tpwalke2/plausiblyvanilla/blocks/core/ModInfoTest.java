package com.tpwalke2.plausiblyvanilla.blocks.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModInfoTest {
    @Test
    void loggersAreNamedFromModId() {
        assertEquals("plausiblyvanilla_blocks", ModInfo.logger().getName());
        assertEquals("plausiblyvanilla_blocks/door", ModInfo.logger(ModInfo.LOG_DOOR).getName());
    }
}
