package com.tpwalke2.plausiblyvanilla.machines.core.press;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PressCostTest {
    @Test
    void oneSurchargeUnitPerThreeIngredientsRoundedDown() {
        assertEquals(0, PressCost.surcharge(1, 3));
        assertEquals(0, PressCost.surcharge(2, 3));
        assertEquals(1, PressCost.surcharge(3, 3));
        assertEquals(1, PressCost.surcharge(5, 3));
        assertEquals(2, PressCost.surcharge(6, 3));
        assertEquals(3, PressCost.surcharge(9, 3));
    }

    @Test
    void divisorIsLiftedToOneAndNegativeIngredientsCountAsNone() {
        assertEquals(4, PressCost.surcharge(4, 0));
        assertEquals(4, PressCost.surcharge(4, -2));
        assertEquals(0, PressCost.surcharge(-5, 3));
    }
}
