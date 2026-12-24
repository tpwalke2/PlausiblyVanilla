package com.tpwalke2.plausiblyvanilla.machines.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class IdPathTest {
    @ParameterizedTest
    @ValueSource(strings = {"blaze_power_core", "machine/ore_grinder", "a-b.c/d_e"})
    void acceptsValidPaths(String path) {
        assertEquals(path, IdPath.require(path));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "Upper", "has space", "/leading", "trailing/", "double//slash", "colon:path"})
    void rejectsInvalidPaths(String path) {
        assertThrows(IllegalArgumentException.class, () -> IdPath.require(path));
    }

    @Test
    void rejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> IdPath.require(null));
    }
}
