package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** A shape every {@link GlassType} comes in, named as vanilla names it for stone bricks. */
public enum GlassShape {
    SLAB("%s_slab", GlassSlabBlock::new, GlassSlabBlock.Stained::new),
    STAIRS("%s_stairs", GlassStairBlock::new, GlassStairBlock.Stained::new),
    BRICKS("%s_bricks", GlassFullBlock::new, GlassFullBlock.Stained::new),
    BRICK_SLAB("%s_brick_slab", GlassSlabBlock::new, GlassSlabBlock.Stained::new),
    BRICK_STAIRS("%s_brick_stairs", GlassStairBlock::new, GlassStairBlock.Stained::new),
    CHISELED("chiseled_%s", GlassFullBlock::new, GlassFullBlock.Stained::new);

    private final String pathFormat;
    private final Factory plain;
    private final Factory stained;

    GlassShape(String pathFormat, Factory plain, Factory stained) {
        this.pathFormat = pathFormat;
        this.plain = plain;
        this.stained = stained;
    }

    String path(GlassType type) {
        return pathFormat.formatted(type.path());
    }

    Block create(GlassType type, BlockBehaviour.Properties properties) {
        return (type.color() == null ? plain : stained).create(type, properties);
    }

    @FunctionalInterface
    private interface Factory {
        Block create(GlassType type, BlockBehaviour.Properties properties);
    }
}
