package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

/**
 * Tuning keys and built-in defaults for Blaze Power, read from
 * {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/blaze_power.json}. Defaults apply when a key is
 * missing, so the shipped file documents the knobs but is not required.
 */
public final class BlazePowerTuning {
    public static final String RESERVE_CAP = "blaze_power.reserve_cap";
    public static final int DEFAULT_RESERVE_CAP = 20;
    public static final String DEFAULT_FUEL_ITEM = "minecraft:blaze_powder";
    public static final int DEFAULT_FUEL_UNITS = 20;
    private static final String FUEL_UNITS_PREFIX = "blaze_power.fuel_units.";

    private BlazePowerTuning() {}

    /** Key holding the fuel units one {@code itemId} (e.g. {@code minecraft:blaze_powder}) is worth. */
    public static String fuelUnitsKey(String itemId) {
        return FUEL_UNITS_PREFIX + itemId;
    }

    /** Built-in fuel value: Blaze Powder only. Every other item is not fuel unless tuning says so. */
    public static int defaultFuelUnits(String itemId) {
        return DEFAULT_FUEL_ITEM.equals(itemId) ? DEFAULT_FUEL_UNITS : 0;
    }
}
