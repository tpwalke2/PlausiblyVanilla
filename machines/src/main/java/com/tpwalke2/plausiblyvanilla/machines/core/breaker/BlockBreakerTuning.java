package com.tpwalke2.plausiblyvanilla.machines.core.breaker;

/**
 * Tuning keys and built-in defaults for the Block Breaker, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/block_breaker.json}. Defaults apply when a key is
 * missing. Which blocks it may break is the {@code breaker_mineable} tag and the tier ladder, not tuning.
 */
public final class BlockBreakerTuning {
    /** Scales vanilla break time at the head's speed; below 1 is a slight automation advantage. */
    public static final String TIME_MULTIPLIER = "block_breaker.time_multiplier";
    public static final double DEFAULT_TIME_MULTIPLIER = 0.8;
    /** Fuel units every break costs (the machine base never charges less than 1). */
    public static final String FUEL_COST = "block_breaker.fuel_cost";
    public static final int DEFAULT_FUEL_COST = 1;
    /** Extra fuel units per Efficiency or Fortune level (Silk Touch is one level); Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_LEVEL = "block_breaker.fuel_surcharge_per_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_LEVEL = 1;

    /** Fixed fuel units destroying a spawner costs; no surcharge, so Fuel Efficiency does not cut it. */
    public static final String SPAWNER_FUEL_COST = "block_breaker.spawner_fuel_cost";
    public static final int DEFAULT_SPAWNER_FUEL_COST = 20;

    private BlockBreakerTuning() {}
}
