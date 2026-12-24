package com.tpwalke2.plausiblyvanilla.machines.core.breaker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import org.junit.jupiter.api.Test;

class BreakTimingTest {
    @Test
    void speedIsTheTierSpeedWithoutEfficiency() {
        assertEquals(6.0, BreakTiming.speed(GrindingTier.IRON, 0));
        assertEquals(12.0, BreakTiming.speed(GrindingTier.GOLD, 0));
    }

    @Test
    void efficiencyAddsLevelSquaredPlusOneLikeVanilla() {
        assertEquals(6.0 + 1 + 1, BreakTiming.speed(GrindingTier.IRON, 1));
        assertEquals(6.0 + 9 + 1, BreakTiming.speed(GrindingTier.IRON, 3));
        assertEquals(6.0 + 25 + 1, BreakTiming.speed(GrindingTier.IRON, 5));
    }

    @Test
    void negativeEfficiencyCountsAsNone() {
        assertEquals(6.0, BreakTiming.speed(GrindingTier.IRON, -2));
    }

    @Test
    void ticksFollowVanillaHarvestTimeTimesMultiplier() {
        // Stone (hardness 1.5) with an iron head (speed 6): 1.5 * 30 / 6 = 7.5 ticks, x0.8 = 6.
        assertEquals(6, BreakTiming.ticks(1.5F, 6.0, 0.8));
        // Obsidian (hardness 50) with a diamond head (speed 8): 50 * 30 / 8 = 187.5, x0.8 = 150.
        assertEquals(150, BreakTiming.ticks(50F, 8.0, 0.8));
    }

    @Test
    void harderBlocksTakeLonger() {
        assertTrue(BreakTiming.ticks(50F, 6.0, 0.8) > BreakTiming.ticks(1.5F, 6.0, 0.8));
    }

    @Test
    void fasterHeadsTakeLessTime() {
        assertTrue(BreakTiming.ticks(3F, 12.0, 0.8) < BreakTiming.ticks(3F, 2.0, 0.8));
    }

    @Test
    void neverFasterThanOneTick() {
        assertEquals(1, BreakTiming.ticks(0F, 12.0, 0.8));
        assertEquals(1, BreakTiming.ticks(0.2F, 40.0, 0.0));
    }

    @Test
    void aZeroSpeedTakesForeverRatherThanDividingByZero() {
        assertEquals(Integer.MAX_VALUE, BreakTiming.ticks(1F, 0.0, 0.8));
    }
}
