package com.tpwalke2.plausiblyvanilla.machines.core.press;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Exact-item matching for the Item Press, independent of what an item is: a key is whatever identity
 * the caller trusts (the Item Press uses item plus full component map, so names, enchantments and every
 * other component must agree). Keys match by {@code equals}; there is no tag or substitute matching. A
 * pattern is the ghost grid read cell by cell, with {@code null} for an empty cell.
 */
public final class ExactMatching {
    private ExactMatching() {}

    /** How many of each key one craft of {@code pattern} consumes: one per non-empty cell. */
    public static <K> Map<K, Integer> needed(List<K> pattern) {
        Map<K, Integer> needed = new HashMap<>();
        for (K cell : pattern) {
            if (cell != null) {
                needed.merge(cell, 1, Integer::sum);
            }
        }
        return needed;
    }

    /** Non-empty cells in {@code pattern}. */
    public static <K> int ingredientCount(List<K> pattern) {
        return (int) pattern.stream().filter(cell -> cell != null).count();
    }

    /**
     * Whether {@code stock} (key to item count held) holds enough for one craft of {@code pattern}. An
     * empty pattern needs nothing, so it is the caller's job not to craft from one.
     */
    public static <K> boolean covers(List<K> pattern, Map<K, Integer> stock) {
        return needed(pattern).entrySet().stream()
                .allMatch(need -> stock.getOrDefault(need.getKey(), 0) >= need.getValue());
    }
}
