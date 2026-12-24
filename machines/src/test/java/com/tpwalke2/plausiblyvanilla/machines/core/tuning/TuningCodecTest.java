package com.tpwalke2.plausiblyvanilla.machines.core.tuning;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.slf4j.helpers.NOPLogger;

class TuningCodecTest {
    private static TuningSet parse(String name, String json) {
        return TuningCodec.parse(name, json, NOPLogger.NOP_LOGGER);
    }

    @Test
    void flatNumbersAreKeyedByFileName() {
        TuningSet set = parse("grinder", "{\"fuel\": 3, \"speed\": 1.5}");
        assertEquals(3, set.getInt("grinder.fuel", 0));
        assertEquals(1.5, set.getDouble("grinder.speed", 0));
    }

    @Test
    void nestedObjectsFlattenWithDots() {
        TuningSet set = parse("mob_farm", "{\"spawn\": {\"radius\": 4, \"cap\": 8}}");
        assertEquals(4, set.getInt("mob_farm.spawn.radius", 0));
        assertEquals(8, set.getInt("mob_farm.spawn.cap", 0));
    }

    @Test
    void pathStyleNamesWork() {
        assertEquals(2, parse("machine/core", "{\"n\": 2}").getInt("machine/core.n", 0));
    }

    @Test
    void missingKeyReturnsDefault() {
        TuningSet set = parse("a", "{}");
        assertEquals(9, set.getInt("a.x", 9));
        assertEquals(0.25, set.getDouble("a.x", 0.25));
    }

    @Test
    void nonNumericValuesAreSkippedNotFatal() {
        TuningSet set = parse("a", "{\"ok\": 1, \"bad\": \"text\", \"arr\": [1]}");
        assertEquals(1, set.getInt("a.ok", 0));
        assertEquals(5, set.getInt("a.bad", 5));
        assertEquals(5, set.getInt("a.arr", 5));
    }

    @Test
    void malformedFileYieldsEmptySet() {
        assertEquals(TuningSet.EMPTY, parse("a", "{not json"));
        assertEquals(TuningSet.EMPTY, parse("a", "[1,2]"));
        assertEquals(TuningSet.EMPTY, parse("a", ""));
    }

    @Test
    void fractionalValueReadAsIntTruncatesToDefaultSafeInt() {
        assertEquals(2, parse("a", "{\"x\": 2.9}").getInt("a.x", 0));
    }

    @Test
    void mergeLetsLaterSetsOverride() {
        TuningSet merged = TuningSet.merge(java.util.List.of(
                TuningSet.of(Map.of("a.x", 1.0, "a.y", 2.0)),
                TuningSet.of(Map.of("a.x", 5.0))));
        assertEquals(5, merged.getInt("a.x", 0));
        assertEquals(2, merged.getInt("a.y", 0));
        assertFalse(merged.isEmpty());
    }
}
