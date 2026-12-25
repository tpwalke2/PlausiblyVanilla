package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassVariant;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;

/** Tags of the vanilla counterparts. {@code #slabs} and {@code #stairs} are already part of {@code #blocks_motion_no_leaves}. */
final class GlassTags {
    private GlassTags() {}

    static final class Blocks extends FabricTagsProvider.BlockTagsProvider {
        Blocks(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
            super(output, registries);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            for (GlassVariant variant : GlassTable.VARIANTS) {
                Block block = variant.block();
                ResourceKey<Block> key = BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
                builder(BlockTags.IMPERMEABLE).add(key);
                if (block instanceof SlabBlock) {
                    builder(BlockItemTags.SLABS).add(key);
                } else if (block instanceof StairBlock) {
                    builder(BlockItemTags.STAIRS).add(key);
                } else {
                    builder(BlockTags.BLOCKS_MOTION_NO_LEAVES).add(key);
                }
            }
        }
    }

    static final class Items extends FabricTagsProvider.ItemTagsProvider {
        Items(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries, Blocks blockTags) {
            super(output, registries, blockTags);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            copy(BlockItemTags.SLABS);
            copy(BlockItemTags.STAIRS);
        }
    }
}
