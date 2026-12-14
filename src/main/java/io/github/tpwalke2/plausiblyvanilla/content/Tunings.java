package io.github.tpwalke2.plausiblyvanilla.content;

import io.github.tpwalke2.plausiblyvanilla.core.tuning.TuningSet;

/** Holder of the live {@link Tuning}. The adapter's reload listener swaps it on every data reload. */
public final class Tunings {
    private static final Tuning EMPTY = of(TuningSet.EMPTY);
    private static volatile Tuning current = EMPTY;

    private Tunings() {}

    public static Tuning current() {
        return current;
    }

    /** Replaces the live tuning. Called by the adapter after a successful (re)load. */
    public static void replace(TuningSet set) {
        current = of(set);
    }

    private static Tuning of(TuningSet set) {
        return new Tuning() {
            @Override
            public int getInt(String key, int fallback) {
                return set.getInt(key, fallback);
            }

            @Override
            public double getDouble(String key, double fallback) {
                return set.getDouble(key, fallback);
            }
        };
    }
}
