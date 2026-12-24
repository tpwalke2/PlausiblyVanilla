package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;

/** Solid blocks of this mod block motion as vanilla solid blocks do: 26.4 reads that from tags. */
public class BlocksMotionGameTest {
    private static final BlockPos PLACED = new BlockPos(1, 2, 1);

    @GameTest(skyAccess = true)
    public void everyModBlockRaisesTheMotionBlockingHeightmap(GameTestHelper helper) {
        // Control: proves the setup can see a block at all.
        helper.assertTrue(raisesHeightmap(helper, Blocks.FURNACE), "vanilla furnace raises heightmap");

        List<String> ignored = new ArrayList<>();
        for (Block block : modBlocks(helper)) {
            if (!raisesHeightmap(helper, block)) {
                ignored.add(BuiltInRegistries.BLOCK.getKey(block).getPath());
            }
        }
        helper.assertTrue(ignored.isEmpty(), "heightmap ignores " + ignored);
        helper.succeed();
    }

    @GameTest
    public void everyModBlockIsInBlocksMotion(GameTestHelper helper) {
        List<String> missing = modBlocks(helper).stream()
                .filter(block -> !block.defaultBlockState().is(BlockTags.BLOCKS_MOTION))
                .map(block -> BuiltInRegistries.BLOCK.getKey(block).getPath())
                .toList();
        helper.assertTrue(missing.isEmpty(), "not in #minecraft:blocks_motion: " + missing);
        helper.succeed();
    }

    private static List<Block> modBlocks(GameTestHelper helper) {
        List<Block> blocks = BuiltInRegistries.BLOCK.stream()
                .filter(block -> BuiltInRegistries.BLOCK.getKey(block).getNamespace().equals(ModInfo.MOD_ID))
                .toList();
        helper.assertFalse(blocks.isEmpty(), "mod registers blocks");
        return blocks;
    }

    private static boolean raisesHeightmap(GameTestHelper helper, Block block) {
        helper.setBlock(PLACED, block);
        BlockPos placed = helper.absolutePos(PLACED);
        int height = helper.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING, placed.getX(), placed.getZ());
        helper.setBlock(PLACED, Blocks.AIR);
        return height == placed.getY() + 1;
    }
}
