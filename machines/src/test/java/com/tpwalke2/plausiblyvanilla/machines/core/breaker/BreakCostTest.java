package com.tpwalke2.plausiblyvanilla.machines.core.breaker;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.FuelCost;
import org.junit.jupiter.api.Test;

class BreakCostTest {
    @Test
    void plainHeadAddsNoSurcharge() {
        assertEquals(0, BreakCost.surchargeLevels(0, 0, false));
    }

    @Test
    void efficiencyAndFortuneLevelsAdd() {
        assertEquals(5, BreakCost.surchargeLevels(2, 3, false));
    }

    @Test
    void silkTouchCountsAsOneLevel() {
        assertEquals(1, BreakCost.surchargeLevels(0, 0, true));
        assertEquals(4, BreakCost.surchargeLevels(3, 0, true));
    }

    @Test
    void negativeLevelsCountAsZero() {
        assertEquals(2, BreakCost.surchargeLevels(-3, 2, false));
    }

    @Test
    void surchargeIsLevelsTimesUnitsPerLevel() {
        assertEquals(6, BreakCost.surcharge(3, 2));
        assertEquals(0, BreakCost.surcharge(0, 2));
        assertEquals(0, BreakCost.surcharge(3, -1));
    }

    @Test
    void plainBreakCostsTheOneUnitBaseline() {
        assertEquals(1, FuelCost.total(1, BreakCost.surcharge(BreakCost.surchargeLevels(0, 0, false), 1), 1.0));
    }

    @Test
    void fortuneThreeCostsBaselinePlusThree() {
        assertEquals(4, FuelCost.total(1, BreakCost.surcharge(BreakCost.surchargeLevels(0, 3, false), 1), 1.0));
    }

    @Test
    void fuelEfficiencyCutsTheSurchargeNeverTheBaseline() {
        int surcharge = BreakCost.surcharge(BreakCost.surchargeLevels(2, 3, true), 1); // 6
        assertEquals(1 + 2, FuelCost.total(1, surcharge, 0.25)); // 6 * 0.25 = 1.5, rounds up to 2
        assertEquals(1, FuelCost.total(1, surcharge, 0.0));
    }
}
