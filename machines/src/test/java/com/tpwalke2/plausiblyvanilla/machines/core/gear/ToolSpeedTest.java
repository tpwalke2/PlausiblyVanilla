package com.tpwalke2.plausiblyvanilla.machines.core.gear;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ToolSpeedTest {
    @Test
    void speedIsTheTierSpeedWithoutEfficiency() {
        for (GrindingTier tier : GrindingTier.values()) {
            assertEquals(tier.miningSpeed(), ToolSpeed.of(tier, 0));
        }
    }

    @Test
    void efficiencyAddsLevelSquaredPlusOneLikeVanilla() {
        assertEquals(6.0 + 1 + 1, ToolSpeed.of(GrindingTier.IRON, 1));
        assertEquals(6.0 + 9 + 1, ToolSpeed.of(GrindingTier.IRON, 3));
        assertEquals(6.0 + 25 + 1, ToolSpeed.of(GrindingTier.IRON, 5));
    }

    @Test
    void everyLevelIsFasterThanTheOneBelow() {
        for (GrindingTier tier : GrindingTier.values()) {
            for (int level = 1; level <= 5; level++) {
                assertTrue(ToolSpeed.of(tier, level) > ToolSpeed.of(tier, level - 1), tier.id() + " " + level);
            }
        }
    }

    @Test
    void negativeEfficiencyCountsAsNone() {
        assertEquals(6.0, ToolSpeed.of(GrindingTier.IRON, -2));
    }
}
