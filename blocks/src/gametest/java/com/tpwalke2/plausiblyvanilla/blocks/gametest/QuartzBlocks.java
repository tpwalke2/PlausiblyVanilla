package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import com.tpwalke2.plausiblyvanilla.blocks.content.quartz.QuartzDoors;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/** The registered door and trapdoor, and how tests place and read them. */
final class QuartzBlocks {
    private QuartzBlocks() {}

    static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path);
    }

    static Block door() {
        return BuiltInRegistries.BLOCK.getValue(id(QuartzDoors.DOOR_PATH));
    }

    static Block trapdoor() {
        return BuiltInRegistries.BLOCK.getValue(id(QuartzDoors.TRAPDOOR_PATH));
    }

    /** Places {@code block} on a stone floor through its item, as a player does. A door gets both halves. */
    static void place(GameTestHelper helper, Block block, BlockPos pos) {
        helper.setBlock(pos.below(), Blocks.STONE);
        helper.placeBlock(pos, block, Direction.NORTH);
    }

    static boolean isOpen(GameTestHelper helper, BlockPos pos) {
        return helper.getBlockState(pos).getValue(BlockStateProperties.OPEN);
    }
}
