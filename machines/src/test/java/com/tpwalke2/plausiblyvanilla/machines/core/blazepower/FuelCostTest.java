package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class FuelCostTest {
    @Test
    void noEfficiencyChargesBaselinePlusFullSurcharge() {
        assertEquals(5, FuelCost.total(1, 4, 1.0));
    }

    @ParameterizedTest
    @CsvSource({"0.75,4", "0.5,3", "0.25,2", "0.0,1"})
    void factorShrinksSurchargeOnly(double factor, int expected) {
        // baseline 1 + surcharge 4 scaled by the factor, rounded up
        assertEquals(expected, FuelCost.total(1, 4, factor));
    }

    @Test
    void surchargeRoundsUpSoALeftoverFractionStillCosts() {
        assertEquals(3, FuelCost.total(1, 3, 0.5)); // 1.5 -> 2
        assertEquals(2, FuelCost.total(1, 1, 0.25)); // 0.25 -> 1
    }

    @Test
    void neverBelowTheOneUnitBaseline() {
        assertEquals(1, FuelCost.total(1, 0, 0.0));
        assertEquals(1, FuelCost.total(0, 0, 1.0)); // a zero baseline is lifted to 1
        assertEquals(1, FuelCost.total(-3, 5, 0.0));
    }

    @Test
    void outOfRangeFactorsAreClamped() {
        assertEquals(1, FuelCost.total(1, 4, -2.0)); // cannot go below baseline
        assertEquals(5, FuelCost.total(1, 4, 3.0)); // efficiency never raises the surcharge
        assertEquals(1, FuelCost.total(1, 4, Double.NaN) - 4); // NaN reads as no reduction
    }

    @Test
    void negativeSurchargeIsIgnored() {
        assertEquals(1, FuelCost.total(1, -4, 1.0));
    }

    @Test
    void floatRoundingNoiseDoesNotAddAUnit() {
        assertEquals(4, FuelCost.total(1, 4, 0.75f)); // 0.75f widened to double is exact; guard against 3.0000001
        assertEquals(2, FuelCost.total(1, 10, 0.1f)); // 0.1f is 0.100000001...: 1.0000000149 must not round to 2
    }

    @Test
    void levelZeroAddsNoSurcharge() {
        assertEquals(0, FuelCost.perLevel(0, 3));
    }

    @Test
    void surchargeGrowsWithTheLevel() {
        assertEquals(6, FuelCost.perLevel(3, 2));
    }

    @Test
    void aNegativePriceOrLevelCountsAsZero() {
        assertEquals(0, FuelCost.perLevel(3, -1));
        assertEquals(0, FuelCost.perLevel(-3, 1));
    }
}
