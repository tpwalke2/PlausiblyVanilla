package com.tpwalke2.plausiblyvanilla.machines.core.press;

/** Item Press fuel math: complex crafts cost more. Only the surcharge is Fuel Efficiency's to reduce. */
public final class PressCost {
    private PressCost() {}

    /**
     * Surcharge units before Fuel Efficiency: one per {@code ingredientsPerUnit} ingredient items consumed,
     * rounded down. A divisor below 1 counts as 1; a negative ingredient count counts as 0.
     */
    public static int surcharge(int ingredients, int ingredientsPerUnit) {
        return Math.max(0, ingredients) / Math.max(1, ingredientsPerUnit);
    }
}
