package com.tpwalke2.plausiblyvanilla.machines.core.press;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ExactMatchingTest {
    private static final List<String> PLANKS_AND_STICK = Arrays.asList("plank", "plank", null, "stick", null, null, null, null, null);

    @Test
    void needsOneOfEachNonEmptyCell() {
        assertEquals(Map.of("plank", 2, "stick", 1), ExactMatching.needed(PLANKS_AND_STICK));
        assertEquals(3, ExactMatching.ingredientCount(PLANKS_AND_STICK));
    }

    @Test
    void anEmptyPatternNeedsNothing() {
        List<String> empty = Arrays.asList(null, null, null);
        assertTrue(ExactMatching.needed(empty).isEmpty());
        assertEquals(0, ExactMatching.ingredientCount(empty));
    }

    @Test
    void coversWhenStockHoldsEnough() {
        assertTrue(ExactMatching.covers(PLANKS_AND_STICK, Map.of("plank", 2, "stick", 1)));
        assertTrue(ExactMatching.covers(PLANKS_AND_STICK, Map.of("plank", 64, "stick", 64, "extra", 5)));
    }

    @Test
    void doesNotCoverWhenOneKeyRunsShort() {
        assertFalse(ExactMatching.covers(PLANKS_AND_STICK, Map.of("plank", 1, "stick", 1)));
        assertFalse(ExactMatching.covers(PLANKS_AND_STICK, Map.of("plank", 2)));
    }

    @Test
    void aNearMissKeyDoesNotSubstitute() {
        // Same item with a different name or component is a different key: it never stands in.
        record Key(String item, String name) {}
        List<Key> pattern = List.of(new Key("plank", "plain"));
        assertFalse(ExactMatching.covers(pattern, Map.of(new Key("plank", "renamed"), 64)));
        assertTrue(ExactMatching.covers(pattern, Map.of(new Key("plank", "plain"), 1)));
    }
}
