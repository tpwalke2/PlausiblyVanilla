package com.tpwalke2.plausiblyvanilla.machines.core.placer;

/**
 * Tuning keys and built-in defaults for the Block Placer, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/block_placer.json}. Defaults apply when a key is
 * missing. The arm tier only changes speed, so nothing here gates what may be placed.
 */
public final class BlockPlacerTuning {
    /** Ticks one placement takes at tier speed 1; the arm's tier speed divides it. */
    public static final String TICKS_AT_SPEED_ONE = "block_placer.ticks_at_speed_one";
    public static final int DEFAULT_TICKS_AT_SPEED_ONE = 40;
    /** Scales the cycle after the tier speed; below 1 is a slight automation advantage. */
    public static final String TIME_MULTIPLIER = "block_placer.time_multiplier";
    public static final double DEFAULT_TIME_MULTIPLIER = 1.0;
    /** Fuel units every placement costs (the machine base never charges less than 1). */
    public static final String FUEL_COST = "block_placer.fuel_cost";
    public static final int DEFAULT_FUEL_COST = 1;

    /** Extra fuel units per Efficiency level on the tool; Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_EFFICIENCY = "block_placer.fuel_surcharge_per_efficiency_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY = 1;

    private BlockPlacerTuning() {}
}
