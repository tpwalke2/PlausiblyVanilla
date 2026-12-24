package com.tpwalke2.plausiblyvanilla.machines.core.gear;

import com.tpwalke2.plausiblyvanilla.machines.core.IdPath;
import java.util.Arrays;
import java.util.Optional;

/**
 * The Grinding gear set's tier ladder, mirroring vanilla tools: wood, stone, gold, iron, diamond,
 * netherite. Durability is the vanilla pickaxe durability times {@link #DURABILITY_MULTIPLIER}. The
 * Printing Platen set shares the ladder and its stats.
 */
public enum GrindingTier {
    WOOD("wood", 59, 15, 2),
    STONE("stone", 131, 5, 4),
    GOLD("gold", 32, 22, 12),
    IRON("iron", 250, 14, 6),
    DIAMOND("diamond", 1561, 10, 8),
    NETHERITE("netherite", 2031, 15, 9);

    /** Default from the gear model: tool durability is vanilla pickaxe durability x 3.5. */
    public static final double DURABILITY_MULTIPLIER = 3.5;
    public static final String ITEM_PATH_PREFIX = "grinding_gear_";
    public static final String PLATEN_PATH_PREFIX = "printing_platen_";
    public static final String BREAKER_HEAD_PATH_PREFIX = "breaker_head_";
    public static final String PLACER_ARM_PATH_PREFIX = "placer_arm_";

    private final String id;
    private final int pickaxeDurability;
    private final int enchantability;
    private final int miningSpeed;

    GrindingTier(String id, int pickaxeDurability, int enchantability, int miningSpeed) {
        this.id = IdPath.require(id);
        this.pickaxeDurability = pickaxeDurability;
        this.enchantability = enchantability;
        this.miningSpeed = miningSpeed;
    }

    /** The tier with this {@link #id()}, e.g. from recipe JSON. */
    public static Optional<GrindingTier> byId(String id) {
        return Arrays.stream(values()).filter(tier -> tier.id.equals(id)).findFirst();
    }

    /** Mining speed of the vanilla tool material of the same name (gold is fastest, wood slowest). */
    public int miningSpeed() {
        return miningSpeed;
    }

    public String id() {
        return id;
    }

    public int maxDamage() {
        return (int) (pickaxeDurability * DURABILITY_MULTIPLIER);
    }

    /** Enchantability matches the vanilla tool material of the same name. */
    public int enchantability() {
        return enchantability;
    }

    /** Vanilla tool-material tag path stem: wood is "wooden", the rest share the tier id. */
    public String vanillaMaterialName() {
        return this == WOOD ? "wooden" : id;
    }

    public String itemPath() {
        return ITEM_PATH_PREFIX + id;
    }

    /** Item path of this tier's Printing Platen. */
    public String platenPath() {
        return PLATEN_PATH_PREFIX + id;
    }

    /** Item path of this tier's Breaker Head. */
    public String breakerHeadPath() {
        return BREAKER_HEAD_PATH_PREFIX + id;
    }

    /** Item path of this tier's Placer Arm. */
    public String placerArmPath() {
        return PLACER_ARM_PATH_PREFIX + id;
    }
}
