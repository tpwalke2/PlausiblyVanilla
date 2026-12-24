package com.tpwalke2.plausiblyvanilla.machines.core.farm;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class MobFarmCycleTest {
    @Test
    void delayIsRolledBetweenMinAndMaxInclusive() {
        assertEquals(200, MobFarmCycle.delay(200, 800, bound -> 0));
        assertEquals(800, MobFarmCycle.delay(200, 800, bound -> bound - 1)); // vanilla spawner: 200..800 inclusive
        assertEquals(450, MobFarmCycle.delay(200, 800, bound -> 250));
    }

    @Test
    void aMaxBelowMinMeansAFixedDelayOfMin() {
        assertEquals(300, MobFarmCycle.delay(300, 100, bound -> {
            throw new AssertionError("nothing to roll");
        }));
    }

    @Test
    void aDelayIsAtLeastOneTick() {
        assertEquals(1, MobFarmCycle.delay(0, 0, bound -> 0));
        assertEquals(1, MobFarmCycle.delay(-50, -10, bound -> 0));
    }

    @Test
    void efficiencyShortensTheCycle() {
        assertEquals(400, MobFarmCycle.ticks(400, 0, 0.2));
        assertEquals(250, MobFarmCycle.ticks(400, 3, 0.2)); // 400 / 1.6
        assertEquals(200, MobFarmCycle.ticks(400, 5, 0.2)); // Efficiency V halves it
    }

    @Test
    void negativeEfficiencyOrSpeedupNeverLengthensTheCycle() {
        assertEquals(400, MobFarmCycle.ticks(400, -2, 0.2));
        assertEquals(400, MobFarmCycle.ticks(400, 5, -1.0));
    }

    @Test
    void aCycleTakesAtLeastOneTick() {
        assertEquals(1, MobFarmCycle.ticks(1, 5, 10.0));
        assertEquals(1, MobFarmCycle.ticks(0, 0, 0.2));
    }

    @Test
    void surchargeIsUnitsPerEfficiencyLevel() {
        assertEquals(0, MobFarmCycle.surcharge(0, 1));
        assertEquals(3, MobFarmCycle.surcharge(3, 1));
        assertEquals(10, MobFarmCycle.surcharge(5, 2));
    }

    @Test
    void negativeLevelsOrPricesAddNoSurcharge() {
        assertEquals(0, MobFarmCycle.surcharge(-1, 1));
        assertEquals(0, MobFarmCycle.surcharge(3, -1));
    }
}
