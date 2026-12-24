package com.tpwalke2.plausiblyvanilla.machines.content.press;

import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The identity the Item Press matches on: the item and its complete component map, so custom names,
 * enchantments, potion contents and every other component must agree. Count is not part of it.
 */
public record ExactItem(Item item, DataComponentMap components) {
    public static ExactItem of(ItemStack stack) {
        return new ExactItem(stack.getItem(), stack.immutableComponents());
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && equals(of(stack));
    }
}
