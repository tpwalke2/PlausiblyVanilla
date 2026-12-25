package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Bricks and chiseled glass: vanilla glass with another texture, that joins up with every shape of the same glass. */
public class GlassFullBlock extends TransparentBlock implements GlassShapeBlock {
    private final GlassType type;

    public GlassFullBlock(GlassType type, Properties properties) {
        super(properties);
        this.type = type;
    }

    @Override
    public GlassType glassType() {
        return type;
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState neighbor, Direction side) {
        return isCoveredBySameGlass(state, neighbor, side);
    }

    public static class Stained extends GlassFullBlock implements StainedGlassShapeBlock {
        public Stained(GlassType type, Properties properties) {
            super(type, properties);
        }
    }
}
