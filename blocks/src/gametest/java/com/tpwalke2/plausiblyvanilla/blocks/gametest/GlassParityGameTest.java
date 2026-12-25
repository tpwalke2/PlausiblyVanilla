package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.GlassBlocks.VANILLA;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Server game tests over every state of every glass block: it behaves like the vanilla glass it is made of. */
public class GlassParityGameTest {
    private static final BlockPos POS = new BlockPos(2, 2, 2);

    /** Double slabs matter most: vanilla takes a full-sized slab for something that dims light. */
    @GameTest
    public void lightPassesAsThroughVanillaGlass(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        forEveryState((state, vanilla) -> {
            // Water inside a slab or stairs dims light on its own.
            BlockState expected = state.getFluidState().isEmpty() ? vanilla : Blocks.WATER.defaultBlockState();
            helper.assertValueEqual(state.getLightDampening(), expected.getLightDampening(), state + " light dampening");
            helper.assertValueEqual(state.propagatesSkylightDown(), expected.propagatesSkylightDown(), state + " lets skylight down");
            helper.assertValueEqual(state.canOcclude(), vanilla.canOcclude(), state + " blocks light at its faces");
            helper.assertValueEqual(state.getShadeBrightness(level, pos), vanilla.getShadeBrightness(level, pos), state + " shade");
            helper.assertTrue(state.getVisualShape(level, pos, CollisionContext.empty()).isEmpty(), state + " can be seen through");
        });
        helper.succeed();
    }

    @GameTest
    public void everyShapeBreaksSoundsAndConductsLikeVanillaGlass(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(POS);
        forEveryState((state, vanilla) -> {
            helper.assertValueEqual(state.getDestroySpeed(level, pos), vanilla.getDestroySpeed(level, pos), state + " hardness");
            helper.assertValueEqual(state.getBlock().getExplosionResistance(), vanilla.getBlock().getExplosionResistance(), state + " blast resistance");
            helper.assertValueEqual(state.requiresCorrectToolForDrops(), vanilla.requiresCorrectToolForDrops(), state + " needs a tool");
            helper.assertValueEqual(state.getSounds(), vanilla.getSounds(), state + " sounds");
            helper.assertValueEqual(state.instrument(), vanilla.instrument(), state + " note block instrument");
            helper.assertValueEqual(state.getMapColor(level, pos), vanilla.getMapColor(level, pos), state + " map color");
            helper.assertValueEqual(state.isRedstoneConductor(level, pos), vanilla.isRedstoneConductor(level, pos), state + " conducts redstone");
            helper.assertValueEqual(state.isSuffocating(level, pos), vanilla.isSuffocating(level, pos), state + " suffocates");
        });
        helper.succeed();
    }

    @GameTest
    public void stainedShapesTintABeamInTheirColorAndPlainOnesDoNot(GameTestHelper helper) {
        VANILLA.forEach((glass, vanilla) -> {
            for (Block shape : GlassBlocks.shapes(glass)) {
                if (GlassBlocks.isStained(glass)) {
                    helper.assertTrue(shape instanceof BeaconBeamBlock, shape + " tints a beacon beam");
                    helper.assertValueEqual(((BeaconBeamBlock) shape).getColor(), ((BeaconBeamBlock) vanilla).getColor(), shape + " beam color");
                } else {
                    helper.assertFalse(shape instanceof BeaconBeamBlock, shape + " leaves a beacon beam alone");
                }
            }
        });
        helper.succeed();
    }

    private interface StateCheck {
        void check(BlockState state, BlockState vanilla);
    }

    private static void forEveryState(StateCheck check) {
        VANILLA.forEach((glass, vanilla) -> {
            for (Block shape : GlassBlocks.shapes(glass)) {
                shape.getStateDefinition().getPossibleStates().forEach(state -> check.check(state, vanilla.defaultBlockState()));
            }
        });
    }
}
