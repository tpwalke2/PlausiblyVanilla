package com.tpwalke2.plausiblyvanilla.machines.core.tuning;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Immutable snapshot of all tuning numbers, keyed {@code <file path>.<json path>}. */
public final class TuningSet {
    public static final TuningSet EMPTY = new TuningSet(Map.of());

    private final Map<String, Double> values;

    private TuningSet(Map<String, Double> values) {
        this.values = values;
    }

    public static TuningSet of(Map<String, Double> values) {
        return values.isEmpty() ? EMPTY : new TuningSet(Map.copyOf(values));
    }

    /** Later sets override earlier ones key by key. */
    public static TuningSet merge(List<TuningSet> sets) {
        Map<String, Double> all = new HashMap<>();
        for (TuningSet set : sets) {
            all.putAll(set.values);
        }
        return of(all);
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    public double getDouble(String key, double fallback) {
        Double v = values.get(key);
        return v == null ? fallback : v;
    }

    /** Whole-number read; fractional values truncate toward zero. */
    public int getInt(String key, int fallback) {
        Double v = values.get(key);
        return v == null ? fallback : (int) v.doubleValue();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TuningSet other && values.equals(other.values);
    }

    @Override
    public int hashCode() {
        return values.hashCode();
    }
}
