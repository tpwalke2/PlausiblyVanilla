package com.tpwalke2.plausiblyvanilla.blocks.content.quartz;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/** A trapdoor that ignores redstone and wind charges. */
public class QuartzTrapdoorBlock extends TrapDoorBlock {
    public QuartzTrapdoorBlock(Properties properties) {
        super(QuartzDoors.HAND_ONLY, properties);
    }

    /** Empty on purpose: vanilla only reads redstone here. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {}

    /** Vanilla places a trapdoor open next to a signal. */
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(OPEN, false).setValue(POWERED, false);
    }
}
