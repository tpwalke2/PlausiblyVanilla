package com.tpwalke2.plausiblyvanilla.machines.content;

import java.util.List;
import java.util.function.Function;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Loader-neutral statement that stacks belong in a vanilla creative tab, directly after {@code anchor}: a vanilla
 * item or one of this mod's, never a sibling's. Content declares; the adapter adds them. The stacks are asked for
 * on every tab rebuild, with the registries of that world, so a tag-driven list follows its datapacks.
 */
public record TabPlacement(ResourceKey<CreativeModeTab> tab, Item anchor, Function<HolderLookup.Provider, List<ItemStack>> stacks) {}
