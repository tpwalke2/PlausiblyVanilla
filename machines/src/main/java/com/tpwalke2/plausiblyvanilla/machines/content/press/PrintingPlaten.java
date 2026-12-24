package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Tier lookups for the Printing Platen, all from tags so datapacks retune them. A platen's own tier
 * is its membership in the cumulative {@code #plausiblyvanilla_machines:printing_platen/tier_<id>} tags ("this tier
 * or better", like Grinding gear). What tier a recipe ingredient asks for is membership in the
 * non-cumulative {@code #plausiblyvanilla_machines:platen_tier/<id>} tags; an item in none asks for wood.
 */
public final class PrintingPlaten {
    private static final String PLATEN_TAG_PREFIX = "printing_platen/tier_";
    private static final String INGREDIENT_TAG_PREFIX = "platen_tier/";

    private PrintingPlaten() {}

    public static TagKey<Item> tierTag(GrindingTier tier) {
        return tag(PLATEN_TAG_PREFIX + tier.id());
    }

    public static TagKey<Item> ingredientTierTag(GrindingTier tier) {
        return tag(INGREDIENT_TAG_PREFIX + tier.id());
    }

    private static TagKey<Item> tag(String path) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path));
    }

    /** Whether {@code platen} is of {@code minimum} tier or better. */
    public static boolean meets(ItemStack platen, GrindingTier minimum) {
        return !platen.isEmpty() && platen.is(tierTag(minimum));
    }

    /** The highest tier {@code platen} belongs to; empty when it is not a Printing Platen. */
    public static Optional<GrindingTier> tierOf(ItemStack platen) {
        return highestTier(tier -> meets(platen, tier));
    }

    public static boolean isPlaten(ItemStack stack) {
        return meets(stack, GrindingTier.WOOD);
    }

    /** The tier pressing {@code ingredient} asks for: the highest {@code platen_tier} tag it is in, else wood. */
    public static GrindingTier ingredientTier(ItemStack ingredient) {
        return highestTier(tier -> ingredient.is(ingredientTierTag(tier))).orElse(GrindingTier.WOOD);
    }

    private static Optional<GrindingTier> highestTier(Predicate<GrindingTier> test) {
        GrindingTier[] tiers = GrindingTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (test.test(tiers[i])) {
                return Optional.of(tiers[i]);
            }
        }
        return Optional.empty();
    }
}
