package com.tpwalke2.plausiblyvanilla.machines.content.press;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * Printing Platen set: one plain item per tier, stats as data components exactly like the Grinding gear
 * set (durability, enchantability, repair material). Enchantability tags are datapack JSON.
 */
public final class PrintingPlatenItems {
    private static final String REPAIR_TAG_NAMESPACE = "minecraft";
    private static final String REPAIR_TAG_SUFFIX = "_tool_materials";

    public static final List<Declaration<Item>> ALL = Arrays.stream(GrindingTier.values())
            .map(PrintingPlatenItems::declare)
            .toList();

    private PrintingPlatenItems() {}

    private static Declaration<Item> declare(GrindingTier tier) {
        return new Declaration<>(tier.platenPath(), id -> new Item(new Item.Properties()
                .setId(ResourceKey.create(Registries.ITEM, id))
                .stacksTo(1)
                .durability(tier.maxDamage())
                .enchantable(tier.enchantability())
                .repairable(repairMaterials(tier))));
    }

    private static TagKey<Item> repairMaterials(GrindingTier tier) {
        String tag = tier.vanillaMaterialName() + REPAIR_TAG_SUFFIX;
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(REPAIR_TAG_NAMESPACE, tag));
    }
}
