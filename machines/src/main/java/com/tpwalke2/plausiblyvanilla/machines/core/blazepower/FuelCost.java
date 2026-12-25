package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

/**
 * An Operation's fuel cost: the baseline plus a surcharge. Fuel Efficiency scales the surcharge only, by
 * a factor in [0, 1]; the result rounds up and the total never falls below {@link Reserve#MIN_COST}.
 */
public final class FuelCost {
    /** Tolerance so float noise in a factor (0.1f is slightly above 0.1) does not round up an extra unit. */
    private static final double EPSILON = 1e-6;

    private FuelCost() {}

    /** Surcharge units from an enchantment's level, before Fuel Efficiency; a negative level or price counts as 0. */
    public static int perLevel(int level, int unitsPerLevel) {
        return Math.max(0, level) * Math.max(0, unitsPerLevel);
    }

    /**
     * @param baseline        units every operation pays; lifted to at least 1
     * @param surcharge       extra units before Fuel Efficiency; negative counts as 0
     * @param surchargeFactor multiplier on the surcharge; clamped to [0, 1], NaN counts as 1 (no reduction)
     */
    public static int total(int baseline, int surcharge, double surchargeFactor) {
        double factor = Double.isNaN(surchargeFactor) ? 1.0 : Math.clamp(surchargeFactor, 0.0, 1.0);
        int reduced = (int) Math.ceil(Math.max(0, surcharge) * factor - EPSILON);
        return Math.max(Reserve.MIN_COST, baseline) + Math.max(0, reduced);
    }
}
