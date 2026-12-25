package com.tpwalke2.plausiblyvanilla.blocks.content;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

/** Items that place a block of the same id. */
public final class BlockItems {
    private BlockItems() {}

    /** The item for the block declared under {@code path}. */
    public static Declaration<Item> declare(String path) {
        return new Declaration<>(path, id -> new BlockItem(BuiltInRegistries.BLOCK.getValue(id), properties(id)));
    }

    /** Named after its block. */
    public static Item.Properties properties(Identifier id) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id)).useBlockDescriptionPrefix();
    }
}
