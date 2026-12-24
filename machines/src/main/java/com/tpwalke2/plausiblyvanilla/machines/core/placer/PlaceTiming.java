package com.tpwalke2.plausiblyvanilla.machines.core.placer;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;

/**
 * How long one Block Placer cycle takes. The tier sets speed only: the cycle is a tuned tick count at
 * tier speed 1, divided by the arm's tier speed (the vanilla tool speed ladder, so gold is fastest),
 * then scaled by a tuning multiplier. Nothing here decides what can be placed.
 */
public final class PlaceTiming {
    private PlaceTiming() {}

    /** Ticks per placement; at least 1, and negative or zero tuning cannot stall or divide by zero. */
    public static int ticks(GrindingTier tier, int ticksAtSpeedOne, double timeMultiplier) {
        double ticks = (double) Math.max(0, ticksAtSpeedOne) / Math.max(1, tier.miningSpeed()) * Math.max(0.0, timeMultiplier);
        return (int) Math.clamp(Math.round(ticks), 1L, Integer.MAX_VALUE);
    }
}
