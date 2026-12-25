package com.tpwalke2.plausiblyvanilla.machines.core.farm;

import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import java.util.function.IntUnaryOperator;

/**
 * Mob Farm cycle math. A cycle waits a delay rolled like a vanilla spawner's (min to max inclusive),
 * shortened by the Spawner Heart's Efficiency: {@code delay / (1 + level x speedup per level)}. Efficiency
 * also adds a fuel surcharge per level, which Fuel Efficiency reduces (see {@code FuelCost}).
 */
public final class MobFarmCycle {
    private MobFarmCycle() {}

    /**
     * A delay in ticks between {@code min} and {@code max} inclusive; at least 1. A {@code max} below
     * {@code min} means a fixed delay of {@code min}.
     *
     * @param nextInt returns a uniform value in {@code [0, bound)} for the bound it is given
     */
    public static int delay(int min, int max, IntUnaryOperator nextInt) {
        int low = Math.max(1, min);
        int high = Math.max(1, max);
        return high <= low ? low : low + nextInt.applyAsInt(high - low + 1);
    }

    /** Ticks a cycle of {@code delay} takes at {@code efficiencyLevel}; at least 1, never longer than the delay. */
    public static int ticks(int delay, int efficiencyLevel, double speedupPerLevel) {
        double speed = 1.0 + Math.max(0, efficiencyLevel) * Math.max(0.0, speedupPerLevel);
        return (int) Math.clamp(Math.round(Math.max(0, delay) / speed), 1L, Integer.MAX_VALUE);
    }

    /** Fuel surcharge before Fuel Efficiency: units per Efficiency level; negatives count as 0. */
    public static int surcharge(int efficiencyLevel, int unitsPerLevel) {
        return FuelCost.perLevel(efficiencyLevel, unitsPerLevel);
    }
}
