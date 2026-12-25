package com.tpwalke2.plausiblyvanilla.machines.core.placer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import org.junit.jupiter.api.Test;

class PlaceTimingTest {
    @Test
    void cycleIsTicksAtSpeedOneDividedByTierSpeed() {
        assertEquals(20, PlaceTiming.ticks(GrindingTier.WOOD, 0, 40, 1.0)); // 40 / 2
        assertEquals(10, PlaceTiming.ticks(GrindingTier.STONE, 0, 40, 1.0)); // 40 / 4
        assertEquals(7, PlaceTiming.ticks(GrindingTier.IRON, 0, 40, 1.0)); // 40 / 6 = 6.67
    }

    @Test
    void fasterTiersCycleFasterAndGoldIsFastest() {
        int wood = PlaceTiming.ticks(GrindingTier.WOOD, 0, 40, 1.0);
        int stone = PlaceTiming.ticks(GrindingTier.STONE, 0, 40, 1.0);
        int gold = PlaceTiming.ticks(GrindingTier.GOLD, 0, 40, 1.0);
        assertTrue(wood > stone && stone > gold, wood + " > " + stone + " > " + gold);
    }

    @Test
    void efficiencyShortensTheCycle() {
        assertEquals(3, PlaceTiming.ticks(GrindingTier.WOOD, 3, 40, 1.0)); // 40 / (2 + 9 + 1)
        assertEquals(1, PlaceTiming.ticks(GrindingTier.NETHERITE, 5, 1, 1.0));
    }

    @Test
    void multiplierScalesTheCycle() {
        assertEquals(10, PlaceTiming.ticks(GrindingTier.WOOD, 0, 40, 0.5));
    }

    @Test
    void aCycleTakesAtLeastOneTickWhateverTheTuning() {
        assertEquals(1, PlaceTiming.ticks(GrindingTier.GOLD, 0, 1, 0.1));
        assertEquals(1, PlaceTiming.ticks(GrindingTier.GOLD, 0, 0, 1.0));
        assertEquals(1, PlaceTiming.ticks(GrindingTier.GOLD, 0, 40, -3.0));
    }
}
