package com.tpwalke2.plausiblyvanilla.machines.content;

/**
 * How content reads datapack tuning. Always pass the built-in default: a missing key or file must
 * never break a machine. Obtain the live instance from {@link Tunings#current()} at use time, not
 * at construction, so {@code /reload} takes effect.
 */
public interface Tuning {
    int getInt(String key, int fallback);

    double getDouble(String key, double fallback);
}
