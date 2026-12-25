package com.tpwalke2.plausiblyvanilla.machines.core.breaker;

import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;

/**
 * Block Breaker fuel math: the surcharge grows with the head's Efficiency and Fortune levels, and Silk
 * Touch counts as one level. Only the surcharge is Fuel Efficiency's to reduce (see {@code FuelCost}).
 */
public final class BreakCost {
    private BreakCost() {}

    /** Levels that drive the surcharge; negative levels count as 0. */
    public static int surchargeLevels(int efficiencyLevel, int fortuneLevel, boolean silkTouch) {
        return Math.max(0, efficiencyLevel) + Math.max(0, fortuneLevel) + (silkTouch ? 1 : 0);
    }

    /** Surcharge units before Fuel Efficiency; a negative per-level price counts as 0. */
    public static int surcharge(int levels, int unitsPerLevel) {
        return FuelCost.perLevel(levels, unitsPerLevel);
    }
}
