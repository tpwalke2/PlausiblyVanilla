package com.tpwalke2.plausiblyvanilla.machines.core.gear;

/** How fast a Tool item works, the way vanilla rates a mining tool. Shared by every Machine that Efficiency speeds up. */
public final class ToolSpeed {
    private ToolSpeed() {}

    /** Vanilla destroy speed: the tier's tool speed, plus {@code level^2 + 1} per Efficiency level above 0. */
    public static double of(GrindingTier tier, int efficiencyLevel) {
        double base = tier.miningSpeed();
        int level = Math.max(0, efficiencyLevel);
        return level > 0 && base > 1.0 ? base + (double) level * level + 1.0 : base;
    }
}
