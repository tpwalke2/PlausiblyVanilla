package com.tpwalke2.plausiblyvanilla.machines.core.grinding;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import org.junit.jupiter.api.Test;

class GrindingTimingTest {
    @Test
    void durationIsBaseTimesMultiplierOverTierSpeed() {
        // iron mines at 6: 300 base ticks x 0.8 / 6 = 40
        assertEquals(40, GrindingTiming.ticks(GrindingTier.IRON, 0, 300, 0.8));
        // wood mines at 2: 300 x 0.8 / 2 = 120
        assertEquals(120, GrindingTiming.ticks(GrindingTier.WOOD, 0, 300, 0.8));
    }

    @Test
    void higherVanillaToolSpeedIsFaster() {
        assertTrue(GrindingTiming.ticks(GrindingTier.DIAMOND, 0, 300, 0.8) < GrindingTiming.ticks(GrindingTier.IRON, 0, 300, 0.8));
        assertTrue(GrindingTiming.ticks(GrindingTier.NETHERITE, 0, 300, 0.8) < GrindingTiming.ticks(GrindingTier.DIAMOND, 0, 300, 0.8));
        assertTrue(GrindingTiming.ticks(GrindingTier.GOLD, 0, 300, 0.8) < GrindingTiming.ticks(GrindingTier.NETHERITE, 0, 300, 0.8),
                "gold is the fastest vanilla material");
    }

    @Test
    void efficiencyShortensTheGrind() {
        // wood: 300 x 0.8 / (2 + 3*3 + 1) = 20
        assertEquals(20, GrindingTiming.ticks(GrindingTier.WOOD, 3, 300, 0.8));
        assertEquals(1, GrindingTiming.ticks(GrindingTier.GOLD, 5, 1, 0.8));
    }

    @Test
    void durationNeverDropsBelowOneTick() {
        assertEquals(1, GrindingTiming.ticks(GrindingTier.GOLD, 0, 1, 0.0));
        assertEquals(1, GrindingTiming.ticks(GrindingTier.GOLD, 0, -50, 0.8));
    }

    @Test
    void tiersAreFoundById() {
        assertEquals(GrindingTier.NETHERITE, GrindingTier.byId("netherite").orElseThrow());
        assertTrue(GrindingTier.byId("copper").isEmpty());
    }
}
