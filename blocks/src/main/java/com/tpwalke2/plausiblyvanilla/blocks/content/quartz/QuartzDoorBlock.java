package com.tpwalke2.plausiblyvanilla.blocks.content.quartz;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Orientation;
import org.jspecify.annotations.Nullable;

/** A door that ignores redstone and wind charges, and that mobs cannot break or force open. */
public class QuartzDoorBlock extends DoorBlock implements MobProofDoor {
    public QuartzDoorBlock(Properties properties) {
        super(QuartzDoors.HAND_ONLY, properties);
    }

    /** Empty on purpose: vanilla only reads redstone here. Support and the other half are checked in {@code updateShape}. */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, @Nullable Orientation orientation, boolean movedByPiston) {}

    /** Vanilla places a door open next to a signal. Null when there is no room for the upper half. */
    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(OPEN, false).setValue(POWERED, false);
    }
}
