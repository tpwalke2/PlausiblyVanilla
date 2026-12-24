package com.tpwalke2.plausiblyvanilla.machines.content.haste;

import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

/**
 * The Silverfish Scale: the mod's one Completion item. A plain brewing ingredient; its drop (an inject
 * loot table on the silverfish) and its brew recipes are datapack JSON.
 */
public final class SilverfishScale {
    public static final String PATH = "silverfish_scale";
    public static final Declaration<Item> ITEM = new Declaration<>(PATH,
            id -> new Item(new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id))));

    private SilverfishScale() {}
}
