package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.door;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.isOpen;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.place;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.trapdoor;

import java.util.Map;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * Server game tests: a hand moves the quartz door and trapdoor, redstone and wind charges do not. In the tests
 * where quartz must not move, an oak counterpart gets the same treatment, to prove it moves a vanilla one.
 */
public class HandOnlyGameTest {
    private static final BlockPos QUARTZ = new BlockPos(2, 2, 3);
    private static final BlockPos OAK = new BlockPos(6, 2, 3);
    private static final double CHARGE_SPEED = 0.5;
    private static final Vec3 IN_FRONT = new Vec3(0, 0, -2);
    private static final Vec3 FORWARD = new Vec3(0, 0, CHARGE_SPEED);
    private static final Vec3 ABOVE = new Vec3(0, 2, 0);
    private static final Vec3 DOWN = new Vec3(0, -CHARGE_SPEED, 0);

    /** Everything a player would try, switched on. Each stands next to the block. */
    private static final Map<String, BlockState> SIGNALS = Map.of(
            "redstone block", Blocks.REDSTONE_BLOCK.defaultBlockState(),
            "lever", powered(Blocks.LEVER),
            "button", powered(Blocks.STONE_BUTTON),
            "pressure plate", powered(Blocks.STONE_PRESSURE_PLATE));

    // ---- hand ----------------------------------------------------------------------------------------

    @GameTest
    public void aHandOpensAndClosesTheDoor(GameTestHelper helper) {
        place(helper, door(), QUARTZ);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        helper.useBlock(QUARTZ, player);
        helper.assertTrue(isOpen(helper, QUARTZ), "lower half opens");
        helper.assertTrue(isOpen(helper, QUARTZ.above()), "upper half opens with it");

        helper.useBlock(QUARTZ.above(), player);
        helper.assertFalse(isOpen(helper, QUARTZ), "lower half closes from the upper half");
        helper.assertFalse(isOpen(helper, QUARTZ.above()), "upper half closes");
        helper.succeed();
    }

    @GameTest
    public void aHandOpensAndClosesTheTrapdoor(GameTestHelper helper) {
        place(helper, trapdoor(), QUARTZ);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);

        helper.useBlock(QUARTZ, player);
        helper.assertTrue(isOpen(helper, QUARTZ), "opens");
        helper.useBlock(QUARTZ, player);
        helper.assertFalse(isOpen(helper, QUARTZ), "closes");
        helper.succeed();
    }

    // ---- redstone ------------------------------------------------------------------------------------

    @GameTest
    public void redstoneDoesNotOpenTheDoor(GameTestHelper helper) {
        signalsDoNotOpen(helper, door(), Blocks.OAK_DOOR);
    }

    @GameTest
    public void redstoneDoesNotOpenTheTrapdoor(GameTestHelper helper) {
        signalsDoNotOpen(helper, trapdoor(), Blocks.OAK_TRAPDOOR);
    }

    @GameTest
    public void redstoneDoesNotCloseTheDoor(GameTestHelper helper) {
        signalsDoNotClose(helper, door(), Blocks.OAK_DOOR);
    }

    @GameTest
    public void redstoneDoesNotCloseTheTrapdoor(GameTestHelper helper) {
        signalsDoNotClose(helper, trapdoor(), Blocks.OAK_TRAPDOOR);
    }

    @GameTest
    public void aDoorPlacedNextToASignalStaysClosed(GameTestHelper helper) {
        placedNextToASignalStaysClosed(helper, door(), Blocks.OAK_DOOR);
    }

    @GameTest
    public void aTrapdoorPlacedNextToASignalStaysClosed(GameTestHelper helper) {
        placedNextToASignalStaysClosed(helper, trapdoor(), Blocks.OAK_TRAPDOOR);
    }

    private static void signalsDoNotOpen(GameTestHelper helper, Block quartz, Block oak) {
        place(helper, quartz, QUARTZ);
        place(helper, oak, OAK);
        SIGNALS.forEach((name, signal) -> {
            setBesideBoth(helper, signal);
            helper.assertTrue(isOpen(helper, OAK), name + " opens oak");
            helper.assertFalse(isOpen(helper, QUARTZ), name + " leaves quartz closed");
            setBesideBoth(helper, Blocks.AIR.defaultBlockState());
        });
        helper.succeed();
    }

    private static void signalsDoNotClose(GameTestHelper helper, Block quartz, Block oak) {
        place(helper, quartz, QUARTZ);
        place(helper, oak, OAK);
        openBothByHand(helper);
        setBesideBoth(helper, Blocks.REDSTONE_BLOCK.defaultBlockState());
        setBesideBoth(helper, Blocks.AIR.defaultBlockState());
        helper.assertFalse(isOpen(helper, OAK), "a signal that ends closes oak");
        helper.assertTrue(isOpen(helper, QUARTZ), "a signal that ends leaves quartz open");
        helper.succeed();
    }

    private static void placedNextToASignalStaysClosed(GameTestHelper helper, Block quartz, Block oak) {
        setBesideBoth(helper, Blocks.REDSTONE_BLOCK.defaultBlockState());
        place(helper, quartz, QUARTZ);
        place(helper, oak, OAK);
        helper.assertTrue(isOpen(helper, OAK), "oak is placed open");
        helper.assertFalse(isOpen(helper, QUARTZ), "quartz is placed closed");
        helper.assertFalse(helper.getBlockState(QUARTZ).getValue(BlockStateProperties.POWERED), "quartz ignores the signal");
        helper.succeed();
    }

    // ---- wind charge ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 60)
    public void aWindChargeDoesNotOpenTheDoor(GameTestHelper helper) {
        placeDoorsWithBackstop(helper);
        aWindChargeMovesOnlyOak(helper, IN_FRONT, FORWARD);
    }

    @GameTest(maxTicks = 60)
    public void aWindChargeDoesNotCloseTheDoor(GameTestHelper helper) {
        placeDoorsWithBackstop(helper);
        openBothByHand(helper);
        aWindChargeMovesOnlyOak(helper, IN_FRONT, FORWARD);
    }

    @GameTest(maxTicks = 60)
    public void aWindChargeDoesNotOpenTheTrapdoor(GameTestHelper helper) {
        placeTrapdoors(helper);
        aWindChargeMovesOnlyOak(helper, ABOVE, DOWN);
    }

    @GameTest(maxTicks = 60)
    public void aWindChargeDoesNotCloseTheTrapdoor(GameTestHelper helper) {
        placeTrapdoors(helper);
        openBothByHand(helper);
        aWindChargeMovesOnlyOak(helper, ABOVE, DOWN);
    }

    /** A charge flies through an open door, so it needs a wall behind it to burst on. */
    private static void placeDoorsWithBackstop(GameTestHelper helper) {
        place(helper, door(), QUARTZ);
        place(helper, Blocks.OAK_DOOR, OAK);
        helper.setBlock(QUARTZ.south(), Blocks.STONE);
        helper.setBlock(OAK.south(), Blocks.STONE);
    }

    /** The floor stops a charge that falls through an open trapdoor. */
    private static void placeTrapdoors(GameTestHelper helper) {
        place(helper, trapdoor(), QUARTZ);
        place(helper, Blocks.OAK_TRAPDOOR, OAK);
    }

    private static void aWindChargeMovesOnlyOak(GameTestHelper helper, Vec3 offset, Vec3 movement) {
        boolean openBefore = isOpen(helper, QUARTZ);
        helper.assertValueEqual(isOpen(helper, OAK), openBefore, "oak starts as quartz does");
        for (BlockPos target : new BlockPos[] {QUARTZ, OAK}) {
            helper.spawn(EntityTypes.WIND_CHARGE, Vec3.atCenterOf(target).add(offset)).setDeltaMovement(movement);
        }
        helper.succeedWhen(() -> {
            helper.assertEntityNotPresent(EntityTypes.WIND_CHARGE);
            helper.assertValueEqual(isOpen(helper, OAK), !openBefore, "oak open after a wind charge");
            helper.assertValueEqual(isOpen(helper, QUARTZ), openBefore, "quartz open after a wind charge");
        });
    }

    // ---- setup ---------------------------------------------------------------------------------------

    private static void openBothByHand(GameTestHelper helper) {
        helper.useBlock(QUARTZ);
        helper.useBlock(OAK);
    }

    private static void setBesideBoth(GameTestHelper helper, BlockState state) {
        helper.setBlock(QUARTZ.east(), state);
        helper.setBlock(OAK.east(), state);
    }

    private static BlockState powered(Block block) {
        return block.defaultBlockState().setValue(BlockStateProperties.POWERED, true);
    }
}
