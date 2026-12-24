package com.tpwalke2.plausiblyvanilla.machines.core.blazepower;

/**
 * A Machine's stored fuel units, brewing-stand style: refilled from one fuel item only when empty,
 * storing at most the cap. An operation's cost is paid whole at start and may span several fuel
 * items (spend what is held, refill when empty, keep paying), so nothing is wasted. An operation the
 * Reserve plus the fuel slot cannot cover spends nothing. Cap and fuel values are passed per call
 * because they come from reloadable tuning; a lowered cap never takes stored units away.
 */
public final class Reserve {
    /** Every operation costs at least this many units. */
    public static final int MIN_COST = 1;

    private int units;

    public int units() {
        return units;
    }

    /** Takes one fuel item worth {@code unitsPerFuel} when empty. True when the caller must consume one item. */
    public boolean refillIfEmpty(int unitsPerFuel, int cap) {
        int perItem = storedPerItem(unitsPerFuel, cap);
        if (units > 0 || perItem <= 0) {
            return false;
        }
        units = perItem;
        return true;
    }

    /** Whether the units held plus {@code fuelCount} fuel items cover {@code cost}. */
    public boolean canAfford(int cost, int fuelCount, int unitsPerFuel, int cap) {
        long fromFuel = (long) Math.max(0, fuelCount) * Math.max(0, storedPerItem(unitsPerFuel, cap));
        return units + fromFuel >= effectiveCost(cost);
    }

    /**
     * Pays {@code cost}, refilling from fuel items whenever the Reserve empties. Returns the number of
     * fuel items the caller must consume, or -1 when unaffordable (then nothing changes).
     */
    public int pay(int cost, int fuelCount, int unitsPerFuel, int cap) {
        if (!canAfford(cost, fuelCount, unitsPerFuel, cap)) {
            return -1;
        }
        int perItem = storedPerItem(unitsPerFuel, cap);
        int remaining = effectiveCost(cost);
        int used = 0;
        while (remaining > 0) {
            if (units == 0) {
                units = perItem;
                used++;
            }
            int spent = Math.min(units, remaining);
            units -= spent;
            remaining -= spent;
        }
        return used;
    }

    /** Restores a saved value, floored at 0. Not clamped to the cap: stored units are never taken away. */
    public void load(int saved) {
        units = Math.max(0, saved);
    }

    private static int effectiveCost(int cost) {
        return Math.max(MIN_COST, cost);
    }

    /** Units one fuel item adds to an empty Reserve. */
    private static int storedPerItem(int unitsPerFuel, int cap) {
        return Math.min(Math.max(MIN_COST, cap), unitsPerFuel);
    }
}
