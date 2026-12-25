package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import com.tpwalke2.plausiblyvanilla.blocks.content.BlockItems;
import com.tpwalke2.plausiblyvanilla.blocks.content.Declaration;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** One block of the {@link GlassTable}: a glass type in one shape. */
public record GlassVariant(GlassType type, GlassShape shape) {
    public String path() {
        return shape.path(type);
    }

    /** The registered block. */
    public Block block() {
        return BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path()));
    }

    /** Copied from the vanilla glass, so hardness, sound, map color, spawning and redstone follow it. */
    Declaration<Block> declareBlock() {
        return new Declaration<>(path(), id -> shape.create(type,
                BlockBehaviour.Properties.ofFullCopy(type.vanilla()).setId(ResourceKey.create(Registries.BLOCK, id))));
    }

    Declaration<Item> declareItem() {
        return BlockItems.declare(path());
    }
}
