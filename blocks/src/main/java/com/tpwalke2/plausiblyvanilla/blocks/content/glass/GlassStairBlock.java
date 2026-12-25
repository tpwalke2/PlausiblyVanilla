package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Stairs that look and behave like the glass they are made of. {@code TransparentBlock} gives vanilla glass the same light and view overrides. */
public class GlassStairBlock extends StairBlock implements GlassShapeBlock {
    private final GlassType type;

    public GlassStairBlock(GlassType type, Properties properties) {
        super(type.vanilla().defaultBlockState(), properties);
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

    /** Only the water inside dims light. */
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

    public static class Stained extends GlassStairBlock implements StainedGlassShapeBlock {
        public Stained(GlassType type, Properties properties) {
            super(type, properties);
        }
    }
}
