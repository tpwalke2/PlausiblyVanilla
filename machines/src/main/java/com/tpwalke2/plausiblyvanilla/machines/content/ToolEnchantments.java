package com.tpwalke2.plausiblyvanilla.machines.content;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** Reads enchantment levels off a Machine's Tool item. */
public final class ToolEnchantments {
    private ToolEnchantments() {}

    /** The level of {@code enchantment} on {@code tool}; 0 when absent or not registered. */
    public static int level(ServerLevel level, ItemStack tool, ResourceKey<Enchantment> enchantment) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, tool))
                .orElse(0);
    }
}
