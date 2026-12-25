package com.tpwalke2.plausiblyvanilla.machines.content.placer;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Placer Arm tiers, all from tags so datapacks retune them. An arm's tier is its membership in the
 * cumulative {@code #plausiblyvanilla_machines:placer_arm/tier_<id>} tags ("this tier or better", like Breaker
 * Heads). Tier and Efficiency set cycle speed only; neither gates what can be placed.
 */
public final class PlacerArm {
    private static final String ARM_TAG_PREFIX = "placer_arm/tier_";
    /** An arm with this much durability left or less stops working, so it is never lost to the machine. */
    public static final int RESERVED_DURABILITY = 1;

    private PlacerArm() {}

    public static TagKey<Item> tierTag(GrindingTier tier) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, ARM_TAG_PREFIX + tier.id()));
    }

    /** Whether {@code arm} is of {@code minimum} tier or better. */
    public static boolean meets(ItemStack arm, GrindingTier minimum) {
        return !arm.isEmpty() && arm.is(tierTag(minimum));
    }

    /** The highest tier {@code arm} belongs to; empty when it is not a Placer Arm. */
    public static Optional<GrindingTier> tierOf(ItemStack arm) {
        GrindingTier[] tiers = GrindingTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (meets(arm, tiers[i])) {
                return Optional.of(tiers[i]);
            }
        }
        return Optional.empty();
    }

    public static boolean isArm(ItemStack stack) {
        return meets(stack, GrindingTier.WOOD);
    }

    /** Whether an arm has durability to spare: it works until one point is left. */
    public static boolean hasDurability(ItemStack arm) {
        return arm.getMaxDamage() - arm.getDamageValue() > RESERVED_DURABILITY;
    }
}
