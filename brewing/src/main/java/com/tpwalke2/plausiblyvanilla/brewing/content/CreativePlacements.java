package com.tpwalke2.plausiblyvanilla.brewing.content;

import com.tpwalke2.plausiblyvanilla.brewing.content.haste.SilverfishScale;
import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Where the mod's items sit in vanilla's creative tabs. The potions need no entry: vanilla fills them from the
 * potion registry. Code, not data: vanilla has no data-driven tabs.
 */
public final class CreativePlacements {
    private static final ResourceKey<CreativeModeTab> INGREDIENTS = vanillaTab("ingredients");

    private CreativePlacements() {}

    public static List<TabPlacement> all() {
        return List.of(new TabPlacement(INGREDIENTS, Items.PHANTOM_MEMBRANE,
                holders -> List.of(stack(SilverfishScale.PATH))));
    }

    /** Vanilla keeps its tab keys private; a key built from the id is the same key. */
    private static ResourceKey<CreativeModeTab> vanillaTab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(path));
    }

    private static ItemStack stack(String path) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path)));
    }
}
