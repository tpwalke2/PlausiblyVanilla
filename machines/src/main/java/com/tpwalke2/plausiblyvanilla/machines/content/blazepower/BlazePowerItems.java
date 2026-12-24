package com.tpwalke2.plausiblyvanilla.machines.content.blazepower;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/** Blaze Power items. The Core is a plain crafting ingredient; its recipe is datapack JSON. */
public final class BlazePowerItems {
    public static final String BLAZE_POWER_CORE_PATH = "blaze_power_core";
    public static final Declaration<Item> BLAZE_POWER_CORE = new Declaration<>(BLAZE_POWER_CORE_PATH,
            id -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

    private BlazePowerItems() {}
}
