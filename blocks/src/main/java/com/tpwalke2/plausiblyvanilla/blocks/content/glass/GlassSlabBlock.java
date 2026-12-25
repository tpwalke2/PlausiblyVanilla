package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A slab that looks and behaves like the glass it is made of. {@code TransparentBlock} gives vanilla glass the same light and view overrides. */
public class GlassSlabBlock extends SlabBlock implements GlassShapeBlock {
    private final GlassType type;

    public GlassSlabBlock(GlassType type, Properties properties) {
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

    /** Only the water inside dims light; vanilla would let a double slab dim it too. */
    @Override
    protected boolean propagatesSkylightDown(BlockState state) {
        return state.getFluidState().isEmpty();
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    protected VoxelShape getVisualShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    public static class Stained extends GlassSlabBlock implements StainedGlassShapeBlock {
        public Stained(GlassType type, Properties properties) {
            super(type, properties);
        }
    }
}
