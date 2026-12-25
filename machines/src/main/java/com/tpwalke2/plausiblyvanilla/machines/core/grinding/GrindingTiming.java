package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.ToolSpeed;

/**
 * How long one grind takes: a base time scaled by a multiplier (default 0.8, a slight automation
 * advantage) and divided by the tool's vanilla speed, Efficiency included, so the ladder feels like mining.
 * Both numbers come from tuning.
 */
public final class GrindingTiming {
    private GrindingTiming() {}

    /** Ticks for one grind with gear of {@code tier} and {@code efficiencyLevel}; at least 1. */
    public static int ticks(GrindingTier tier, int efficiencyLevel, int baseTicks, double timeMultiplier) {
        double ticks = Math.max(0, baseTicks) * Math.max(0.0, timeMultiplier) / ToolSpeed.of(tier, efficiencyLevel);
        return Math.max(1, (int) Math.round(ticks));
    }
}
