package com.tpwalke2.plausiblyvanilla.machines.core.breaker;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;

/**
 * How long one break takes: vanilla's harvest time (hardness x 30 ticks at speed 1, the rate for a tool
 * that may harvest the block) at the head's speed, scaled by a tuning multiplier (default 0.8). The
 * machine only breaks what its head may harvest, so vanilla's slower unharvestable rate never applies.
 */
public final class BreakTiming {
    /** Ticks to break a block of hardness 1 at speed 1 with a correct tool (vanilla: 1.5 s). */
    public static final int VANILLA_TICKS_PER_HARDNESS = 30;

    private BreakTiming() {}

    /** Vanilla destroy speed: the tier's tool speed, plus {@code level^2 + 1} per Efficiency level above 0. */
    public static double speed(GrindingTier tier, int efficiencyLevel) {
        double base = tier.miningSpeed();
        int level = Math.max(0, efficiencyLevel);
        return level > 0 && base > 1.0 ? base + (double) level * level + 1.0 : base;
    }

    /** Ticks to break a block of {@code hardness} at {@code speed}; at least 1, and a zero speed does not divide by zero. */
    public static int ticks(float hardness, double speed, double timeMultiplier) {
        double ticks = Math.max(0.0F, hardness) * VANILLA_TICKS_PER_HARDNESS / Math.max(speed, Double.MIN_NORMAL)
                * Math.max(0.0, timeMultiplier);
        return (int) Math.clamp(Math.round(ticks), 1L, Integer.MAX_VALUE);
    }
}
