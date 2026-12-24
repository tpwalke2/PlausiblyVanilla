package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ReserveTest {
    private static final int POWDER = 20;
    private static final int CAP = 20;

    private static Reserve holding(int units) {
        Reserve reserve = new Reserve();
        reserve.load(units);
        return reserve;
    }

    @Test
    void newReserveIsEmpty() {
        assertEquals(0, new Reserve().units());
    }

    @Test
    void emptyReserveRefillsFromOneFuelItem() {
        Reserve reserve = new Reserve();
        assertTrue(reserve.refillIfEmpty(POWDER, CAP), "empty reserve takes one fuel item");
        assertEquals(20, reserve.units());
    }

    @Test
    void partFullReserveNeverRefills() {
        Reserve reserve = holding(1);
        assertFalse(reserve.refillIfEmpty(POWDER, CAP), "refill happens only when empty, like the brewing stand");
        assertEquals(1, reserve.units());
    }

    @Test
    void refillStoresNoMoreThanTheCap() {
        Reserve reserve = new Reserve();
        reserve.refillIfEmpty(POWDER, 10);
        assertEquals(10, reserve.units());
    }

    @Test
    void itemsWorthNoUnitsAreNotFuel() {
        Reserve reserve = new Reserve();
        assertFalse(reserve.refillIfEmpty(0, CAP));
        assertFalse(reserve.refillIfEmpty(-5, CAP), "a bad negative value is not fuel");
        assertEquals(0, reserve.units());
    }

    @Test
    void payingFromTheReserveUsesNoFuel() {
        Reserve reserve = holding(20);
        assertEquals(0, reserve.pay(6, 3, POWDER, CAP));
        assertEquals(14, reserve.units());
    }

    @Test
    void exactFitEmptiesTheReserve() {
        Reserve reserve = holding(6);
        assertEquals(0, reserve.pay(6, 0, POWDER, CAP));
        assertEquals(0, reserve.units());
    }

    @Test
    void costLargerThanTheReserveSpansIntoOneFuelItem() {
        Reserve reserve = holding(2);
        assertEquals(1, reserve.pay(6, 1, POWDER, CAP), "2 held, then refill from one powder for the other 4");
        assertEquals(16, reserve.units(), "nothing wasted: 2 + 20 - 6");
    }

    @Test
    void costCanSpanSeveralFuelItemsAndExceedTheCap() {
        Reserve reserve = holding(5);
        assertEquals(2, reserve.pay(45, 3, POWDER, CAP), "5 + 20 + 20 = 45: two powders");
        assertEquals(0, reserve.units());
    }

    @Test
    void cappedFuelValueCountsOnlyWhatARefillStores() {
        Reserve reserve = new Reserve();
        assertFalse(reserve.canAfford(15, 1, POWDER, 10), "one powder stores only 10 under a cap of 10");
        assertTrue(reserve.canAfford(15, 2, POWDER, 10));
        assertEquals(2, reserve.pay(15, 2, POWDER, 10));
        assertEquals(5, reserve.units());
    }

    @Test
    void unaffordableCostChangesNothing() {
        Reserve reserve = holding(2);
        assertFalse(reserve.canAfford(30, 1, POWDER, CAP), "2 + 20 < 30");
        assertEquals(-1, reserve.pay(30, 1, POWDER, CAP), "refused");
        assertEquals(2, reserve.units(), "nothing spent when the whole cost cannot be covered");
    }

    @Test
    void nonFuelInTheFuelSlotPaysNothing() {
        Reserve reserve = holding(2);
        assertFalse(reserve.canAfford(6, 64, 0, CAP));
        assertEquals(-1, reserve.pay(6, 64, 0, CAP));
        assertEquals(2, reserve.units());
    }

    @Test
    void costBelowOneIsRaisedToOne() {
        Reserve reserve = holding(20);
        assertEquals(0, reserve.pay(0, 0, POWDER, CAP));
        assertEquals(19, reserve.units(), "every operation costs at least 1 unit");
        assertEquals(0, reserve.pay(-4, 0, POWDER, CAP), "a bad negative cost must not mint fuel");
        assertEquals(18, reserve.units());
        assertFalse(new Reserve().canAfford(0, 0, POWDER, CAP), "an empty reserve with no fuel cannot pay even a zero cost");
    }

    @Test
    void reserveAboveALoweredCapIsKeptAndDrainsThroughUse() {
        Reserve reserve = holding(18);
        assertEquals(0, reserve.pay(6, 0, POWDER, 10), "fuel already paid for is never taken away");
        assertEquals(12, reserve.units());
    }

    @Test
    void loadFloorsAtZeroButNeverClampsToTheCap() {
        assertEquals(0, holding(-4).units());
        assertEquals(99, holding(99).units());
    }
}
