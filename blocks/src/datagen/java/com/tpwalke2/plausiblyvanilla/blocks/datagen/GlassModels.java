package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import static net.minecraft.client.data.models.BlockModelGenerators.plainVariant;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassShape;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassType;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelLocationUtils;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

/** Blockstates, block models and item definitions. Translucent like vanilla glass; slabs and stairs reuse the texture of their full block. */
final class GlassModels extends FabricModelProvider {
    GlassModels(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators generators) {
        for (GlassType type : GlassTable.TYPES) {
            Block bricks = type.block(GlassShape.BRICKS);
            cube(generators, bricks);
            cube(generators, type.block(GlassShape.CHISELED));
            slab(generators, type.block(GlassShape.SLAB), type.vanilla());
            slab(generators, type.block(GlassShape.BRICK_SLAB), bricks);
            stairs(generators, type.block(GlassShape.STAIRS), type.vanilla());
            stairs(generators, type.block(GlassShape.BRICK_STAIRS), bricks);
        }
    }

    /** Vanilla's collector gives every block item without a definition its block model, which covers the cubes. */
    @Override
    public void generateItemModels(ItemModelGenerators generators) {}

    private static void cube(BlockModelGenerators generators, Block block) {
        Identifier model = ModelTemplates.CUBE_ALL.create(block, textureOf(block), generators.modelOutput);
        generators.blockStateOutput.accept(BlockModelGenerators.createSimpleBlock(block, plainVariant(model)));
    }

    private static void slab(BlockModelGenerators generators, Block slab, Block full) {
        TextureMapping texture = textureOf(full);
        Identifier bottom = ModelTemplates.SLAB_BOTTOM.create(slab, texture, generators.modelOutput);
        Identifier top = ModelTemplates.SLAB_TOP.create(slab, texture, generators.modelOutput);
        generators.blockStateOutput.accept(BlockModelGenerators.createSlab(slab,
                plainVariant(bottom), plainVariant(top), plainVariant(ModelLocationUtils.getModelLocation(full))));
        generators.registerSimpleItemModel(slab, bottom);
    }

    private static void stairs(BlockModelGenerators generators, Block stairs, Block full) {
        TextureMapping texture = textureOf(full);
        Identifier inner = ModelTemplates.STAIRS_INNER.create(stairs, texture, generators.modelOutput);
        Identifier straight = ModelTemplates.STAIRS_STRAIGHT.create(stairs, texture, generators.modelOutput);
        Identifier outer = ModelTemplates.STAIRS_OUTER.create(stairs, texture, generators.modelOutput);
        generators.blockStateOutput.accept(BlockModelGenerators.createStairs(stairs,
                plainVariant(inner), plainVariant(straight), plainVariant(outer)));
        generators.registerSimpleItemModel(stairs, straight);
    }

    private static TextureMapping textureOf(Block full) {
        return TextureMapping.cube(full).forceAllTranslucent();
    }
}
