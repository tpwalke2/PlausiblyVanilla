package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.GlassBlocks.VANILLA;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.entity.BeaconBeamOwner;
import net.minecraft.world.level.block.entity.BeaconBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;

/** Server game tests on glass blocks placed in a world: hidden faces, mob spawning and a real beacon beam. */
public class GlassInWorldGameTest {
    private static final String PLAIN = "glass";
    private static final String RED = "red_stained_glass";
    private static final BlockPos POS = new BlockPos(3, 3, 3);

    // ---- hidden faces --------------------------------------------------------------------------------

    @GameTest
    public void aFullNeighborOfTheSameGlassHidesEveryFace(GameTestHelper helper) {
        VANILLA.forEach((glass, vanilla) -> {
            for (Block shape : GlassBlocks.shapes(glass)) {
                for (Block neighbor : List.of(vanilla, GlassBlocks.bricks(glass), GlassBlocks.chiseled(glass))) {
                    for (Direction side : Direction.values()) {
                        assertHidden(helper, shape.defaultBlockState(), side, neighbor.defaultBlockState());
                    }
                }
            }
        });
        helper.succeed();
    }

    /** Down is the one side every shape fills from edge to edge. */
    @GameTest
    public void anotherGlassOrAirHidesNothing(GameTestHelper helper) {
        for (Block shape : GlassBlocks.shapes(RED)) {
            for (Block neighbor : List.of(Blocks.GLASS, GlassBlocks.bricks(PLAIN), Blocks.AIR)) {
                assertDrawn(helper, shape.defaultBlockState(), Direction.DOWN, neighbor.defaultBlockState());
            }
            assertHidden(helper, shape.defaultBlockState(), Direction.DOWN, Blocks.STONE.defaultBlockState());
        }
        helper.succeed();
    }

    @GameTest
    public void slabsHideOnlyWhatTheyCover(GameTestHelper helper) {
        for (Block slab : GlassBlocks.slabs(RED)) {
            // Glass slabs and glass brick slabs of one color count as the same glass.
            for (Block other : GlassBlocks.slabs(RED)) {
                assertHidden(helper, slab(slab, SlabType.BOTTOM), Direction.EAST, slab(other, SlabType.BOTTOM));
                assertHidden(helper, slab(slab, SlabType.TOP), Direction.EAST, slab(other, SlabType.TOP));
                assertHidden(helper, slab(slab, SlabType.BOTTOM), Direction.EAST, slab(other, SlabType.DOUBLE));
                assertHidden(helper, slab(slab, SlabType.DOUBLE), Direction.EAST, slab(other, SlabType.DOUBLE));
                assertDrawn(helper, slab(slab, SlabType.BOTTOM), Direction.EAST, slab(other, SlabType.TOP));
                assertDrawn(helper, slab(slab, SlabType.DOUBLE), Direction.EAST, slab(other, SlabType.BOTTOM));

                // The slab below touches this one only when it is a top slab.
                assertHidden(helper, slab(slab, SlabType.BOTTOM), Direction.DOWN, slab(other, SlabType.TOP));
                assertDrawn(helper, slab(slab, SlabType.BOTTOM), Direction.DOWN, slab(other, SlabType.BOTTOM));
            }
            BlockState halfCovered = GlassBlocks.bricks(RED).defaultBlockState();
            assertDrawn(helper, halfCovered, Direction.EAST, slab(slab, SlabType.BOTTOM));
            assertHidden(helper, halfCovered, Direction.DOWN, slab(slab, SlabType.TOP));
        }
        helper.succeed();
    }

    /** Stairs facing north are a bottom slab plus the north half of the block above it. */
    @GameTest
    public void stairsHideOnlyWhatTheyCover(GameTestHelper helper) {
        BlockState slab = slab(GlassBlocks.slab(RED), SlabType.BOTTOM);
        for (Block stairs : GlassBlocks.stairBlocks(RED)) {
            BlockState north = stairs(stairs, Direction.NORTH);
            for (Block other : GlassBlocks.stairBlocks(RED)) {
                assertHidden(helper, north, Direction.EAST, stairs(other, Direction.NORTH));
                assertDrawn(helper, north, Direction.EAST, stairs(other, Direction.SOUTH));
                assertHidden(helper, north, Direction.NORTH, stairs(other, Direction.SOUTH));
                assertDrawn(helper, north, Direction.NORTH, stairs(other, Direction.NORTH));
                assertHidden(helper, north, Direction.SOUTH, stairs(other, Direction.NORTH));
            }

            assertHidden(helper, slab, Direction.EAST, north);
            assertHidden(helper, slab, Direction.SOUTH, north);
            assertDrawn(helper, north, Direction.EAST, slab);
            assertDrawn(helper, north, Direction.NORTH, slab);
            assertHidden(helper, north, Direction.SOUTH, slab);
            assertDrawn(helper, GlassBlocks.bricks(RED).defaultBlockState(), Direction.EAST, north);
            assertHidden(helper, GlassBlocks.bricks(RED).defaultBlockState(), Direction.SOUTH, north);
        }
        helper.succeed();
    }

    private static void assertHidden(GameTestHelper helper, BlockState state, Direction side, BlockState neighbor) {
        helper.assertFalse(isDrawn(helper, state, side, neighbor), side + " of " + state + " is hidden by " + neighbor);
    }

    private static void assertDrawn(GameTestHelper helper, BlockState state, Direction side, BlockState neighbor) {
        helper.assertTrue(isDrawn(helper, state, side, neighbor), side + " of " + state + " is drawn next to " + neighbor);
    }

    /** Places both and asks what the renderer asks for each side of a block. */
    private static boolean isDrawn(GameTestHelper helper, BlockState state, Direction side, BlockState neighbor) {
        BlockPos beside = POS.relative(side);
        helper.setBlock(beside, Blocks.AIR);
        helper.setBlock(POS, state);
        helper.setBlock(beside, neighbor);
        boolean drawn = Block.shouldRenderFace(helper.getBlockState(POS), helper.getBlockState(beside), side);
        helper.setBlock(beside, Blocks.AIR);
        return drawn;
    }

    // ---- mob spawning --------------------------------------------------------------------------------

    @GameTest
    public void nothingSpawnsOnGlass(GameTestHelper helper) {
        helper.assertTrue(canSpawnOn(helper, Blocks.STONE.defaultBlockState()), "a zombie can spawn on stone here");
        helper.assertTrue(canSpawnOn(helper, slab(Blocks.STONE_SLAB, SlabType.TOP)), "a zombie can spawn on a stone top slab here");
        VANILLA.forEach((glass, vanilla) -> {
            helper.assertFalse(canSpawnOn(helper, vanilla.defaultBlockState()), "a zombie can spawn on " + vanilla);
            for (Block slab : GlassBlocks.slabs(glass)) {
                for (SlabType type : SlabType.values()) {
                    helper.assertFalse(canSpawnOn(helper, slab(slab, type)), "a zombie can spawn on " + slab + " " + type);
                }
            }
            for (Block stairs : GlassBlocks.stairBlocks(glass)) {
                for (Half half : Half.values()) {
                    BlockState state = stairs.defaultBlockState().setValue(StairBlock.HALF, half);
                    helper.assertFalse(canSpawnOn(helper, state), "a zombie can spawn on " + state);
                }
            }
            for (Block block : GlassBlocks.fullBlocks(glass)) {
                helper.assertFalse(canSpawnOn(helper, block.defaultBlockState()), "a zombie can spawn on " + block);
            }
        });
        helper.succeed();
    }

    private static boolean canSpawnOn(GameTestHelper helper, BlockState ground) {
        helper.setBlock(POS, ground);
        return SpawnPlacements.isSpawnPositionOk(EntityTypes.ZOMBIE, helper.getLevel(), helper.absolutePos(POS.above()));
    }

    // ---- beacon beam ---------------------------------------------------------------------------------

    /** One iron floor carries every beacon. A bare one and one under vanilla glass show what the others must match. */
    @GameTest(maxTicks = 400)
    public void aBeaconBeamTakesTheColorOfStainedShapesOnly(GameTestHelper helper) {
        for (int x = 0; x < 8; x++) {
            for (int z = 0; z < 8; z++) {
                helper.setBlock(x, 1, z, Blocks.IRON_BLOCK);
            }
        }
        BlockPos bare = beaconUnder(helper, 1, 6, Blocks.AIR);
        BlockPos vanillaRed = beaconUnder(helper, 3, 6, VANILLA.get(RED));
        Map<Block, BlockPos> red = beaconsUnder(helper, 1, GlassBlocks.shapes(RED));
        Map<Block, BlockPos> plain = beaconsUnder(helper, 4, GlassBlocks.shapes(PLAIN));
        helper.succeedWhen(() -> {
            List<Integer> untinted = beam(helper, bare);
            List<Integer> tinted = beam(helper, vanillaRed);
            helper.assertFalse(untinted.isEmpty(), "the bare beacon has no beam yet");
            helper.assertFalse(tinted.equals(untinted), "vanilla red glass has not tinted its beam yet");
            red.forEach((shape, beacon) -> helper.assertValueEqual(beam(helper, beacon), tinted, "beam colors through " + shape));
            plain.forEach((shape, beacon) -> helper.assertValueEqual(beam(helper, beacon), untinted, "beam colors through " + shape));
        });
    }

    private static Map<Block, BlockPos> beaconsUnder(GameTestHelper helper, int z, List<Block> shapes) {
        Map<Block, BlockPos> beacons = new HashMap<>();
        for (int i = 0; i < shapes.size(); i++) {
            beacons.put(shapes.get(i), beaconUnder(helper, i + 1, z, shapes.get(i)));
        }
        return beacons;
    }

    private static BlockPos beaconUnder(GameTestHelper helper, int x, int z, Block cover) {
        BlockPos beacon = new BlockPos(x, 2, z);
        helper.setBlock(beacon, Blocks.BEACON);
        helper.setBlock(beacon.above(), cover);
        return beacon;
    }

    /** Colors of the beam from bottom to top. */
    private static List<Integer> beam(GameTestHelper helper, BlockPos beacon) {
        return helper.getBlockEntity(beacon, BeaconBlockEntity.class).getBeamSections().stream()
                .map(BeaconBeamOwner.Section::getColor)
                .toList();
    }

    private static BlockState slab(Block slab, SlabType type) {
        return slab.defaultBlockState().setValue(SlabBlock.TYPE, type);
    }

    private static BlockState stairs(Block stairs, Direction facing) {
        return stairs.defaultBlockState().setValue(StairBlock.FACING, facing);
    }
}
