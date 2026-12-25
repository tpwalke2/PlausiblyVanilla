package com.tpwalke2.plausiblyvanilla.blocks.content.glass;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A block made of one glass type, whatever its shape. */
public interface GlassShapeBlock {
    GlassType glassType();

    /**
     * True when {@code neighbor} is the same glass, in any shape or as the vanilla block, and covers all of this
     * block's face on that side. A partly covered face counts as open: a side is drawn whole or not at all.
     */
    default boolean isCoveredBySameGlass(BlockState state, BlockState neighbor, Direction side) {
        return glassType().includes(neighbor.getBlock())
                && !Shapes.joinIsNotEmpty(face(state, side), face(neighbor, side.getOpposite()), BooleanOp.ONLY_FIRST);
    }

    private static VoxelShape face(BlockState state, Direction side) {
        return state.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO).getFaceShape(side);
    }
}
