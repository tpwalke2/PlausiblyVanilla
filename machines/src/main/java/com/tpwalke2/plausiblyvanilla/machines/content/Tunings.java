package com.tpwalke2.plausiblyvanilla.machines.content;

import com.tpwalke2.plausiblyvanilla.machines.core.tuning.TuningSet;

/** Holder of the live {@link Tuning}. The adapter's reload listener swaps it on every data reload. */
public final class Tunings {
    /** The live numbers and their {@link Tuning} view, swapped together so the two never disagree. */
    private record Live(TuningSet set, Tuning tuning) {}

    private static volatile Live live = live(TuningSet.EMPTY);

    private Tunings() {}

    public static Tuning current() {
        return live.tuning();
    }

    /** The live tuning numbers, so a caller can merge an override over them and later put them back. */
    public static TuningSet currentSet() {
        return live.set();
    }

    /** Replaces the live tuning. Called by the adapter after a successful (re)load. */
    public static void replace(TuningSet set) {
        live = live(set);
    }

    private static Live live(TuningSet set) {
        return new Live(set, new Tuning() {
            @Override
            public int getInt(String key, int fallback) {
                return set.getInt(key, fallback);
            }

            @Override
            public double getDouble(String key, double fallback) {
                return set.getDouble(key, fallback);
            }
        });
    }
}
