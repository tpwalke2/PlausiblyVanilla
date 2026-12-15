package io.github.tpwalke2.plausiblyvanilla.core.gear;

import io.github.tpwalke2.plausiblyvanilla.core.IdPath;

/**
 * The Grinding gear set's tier ladder, mirroring vanilla tools: wood, stone, gold, iron, diamond,
 * netherite. Durability is the vanilla pickaxe durability times {@link #DURABILITY_MULTIPLIER}.
 */
public enum GrindingTier {
    WOOD("wood", 59, 15),
    STONE("stone", 131, 5),
    GOLD("gold", 32, 22),
    IRON("iron", 250, 14),
    DIAMOND("diamond", 1561, 10),
    NETHERITE("netherite", 2031, 15);

    /** Default from the gear model: tool durability is vanilla pickaxe durability x 3.5. */
    public static final double DURABILITY_MULTIPLIER = 3.5;
    public static final String ITEM_PATH_PREFIX = "grinding_gear_";

    private final String id;
    private final int pickaxeDurability;
    private final int enchantability;

    GrindingTier(String id, int pickaxeDurability, int enchantability) {
        this.id = IdPath.require(id);
        this.pickaxeDurability = pickaxeDurability;
        this.enchantability = enchantability;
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
}
