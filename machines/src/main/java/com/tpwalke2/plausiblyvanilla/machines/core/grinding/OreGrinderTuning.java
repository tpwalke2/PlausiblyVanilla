package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

/**
 * Tuning keys and built-in defaults for the Ore Grinder, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/ore_grinder.json}. Defaults apply when a key is
 * missing. Which ores run, at which tier and what they yield is recipe and loot-table JSON, not tuning.
 */
public final class OreGrinderTuning {
    /** Base ticks of one grind before the multiplier and the gear's tool speed. */
    public static final String BASE_TICKS = "ore_grinder.base_ticks";
    public static final int DEFAULT_BASE_TICKS = 300;
    /** Scales operation time; below 1 is a slight automation advantage over mining by hand. */
    public static final String TIME_MULTIPLIER = "ore_grinder.time_multiplier";
    public static final double DEFAULT_TIME_MULTIPLIER = 0.8;
    /** Fuel units one grind costs (the machine base never charges less than 1). */
    public static final String FUEL_COST = "ore_grinder.fuel_cost";
    public static final int DEFAULT_FUEL_COST = 1;

    /** Extra fuel units per Fortune level on the gear; Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_FORTUNE = "ore_grinder.fuel_surcharge_per_fortune_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_FORTUNE = 1;

    /** Extra fuel units per Efficiency level on the tool; Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_EFFICIENCY = "ore_grinder.fuel_surcharge_per_efficiency_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY = 1;

    private OreGrinderTuning() {}
}
