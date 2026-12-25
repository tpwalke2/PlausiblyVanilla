package com.tpwalke2.plausiblyvanilla.machines.core.press;

/**
 * Tuning keys and built-in defaults for the Item Press, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/item_press.json}. Defaults apply when a key is
 * missing. Which ingredient needs which platen tier is tag data, not tuning.
 */
public final class ItemPressTuning {
    /** Base ticks of one craft before the multiplier and the platen's tool speed. */
    public static final String BASE_TICKS = "item_press.base_ticks";
    public static final int DEFAULT_BASE_TICKS = 200;
    /** Scales operation time; below 1 is a slight automation advantage. */
    public static final String TIME_MULTIPLIER = "item_press.time_multiplier";
    public static final double DEFAULT_TIME_MULTIPLIER = 0.8;
    /** Fuel units every craft costs (the machine base never charges less than 1). */
    public static final String FUEL_COST = "item_press.fuel_cost";
    public static final int DEFAULT_FUEL_COST = 1;
    /** One surcharge unit per this many ingredient items consumed by a craft. */
    public static final String INGREDIENTS_PER_SURCHARGE_UNIT = "item_press.ingredients_per_surcharge_unit";
    public static final int DEFAULT_INGREDIENTS_PER_SURCHARGE_UNIT = 3;

    /** Extra fuel units per Efficiency level on the tool; Fuel Efficiency scales this, never the baseline. */
    public static final String FUEL_SURCHARGE_PER_EFFICIENCY = "item_press.fuel_surcharge_per_efficiency_level";
    public static final int DEFAULT_FUEL_SURCHARGE_PER_EFFICIENCY = 1;

    private ItemPressTuning() {}
}
