package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Reads a Grinding gear item's tier from the cumulative {@code #plausiblyvanilla_machines:grinding_gear/tier_<id>}
 * tags ("this tier or better"), so modded gear joins the ladder in data.
 */
public final class GrindingGear {
    private static final String TIER_TAG_PREFIX = "grinding_gear/tier_";

    private GrindingGear() {}

    public static TagKey<Item> tierTag(GrindingTier tier) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, TIER_TAG_PREFIX + tier.id()));
    }

    /** Whether {@code gear} is of {@code minimum} tier or better. */
    public static boolean meets(ItemStack gear, GrindingTier minimum) {
        return !gear.isEmpty() && gear.is(tierTag(minimum));
    }

    /** The highest tier {@code gear} belongs to; empty when it is not Grinding gear. */
    public static Optional<GrindingTier> tierOf(ItemStack gear) {
        GrindingTier[] tiers = GrindingTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (meets(gear, tiers[i])) {
                return Optional.of(tiers[i]);
            }
        }
        return Optional.empty();
    }

    public static boolean isGear(ItemStack stack) {
        return meets(stack, GrindingTier.WOOD);
    }
}
