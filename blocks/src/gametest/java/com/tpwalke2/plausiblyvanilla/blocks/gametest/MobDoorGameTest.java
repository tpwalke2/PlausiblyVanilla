package com.tpwalke2.plausiblyvanilla.blocks.gametest;

import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.door;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.isOpen;
import static com.tpwalke2.plausiblyvanilla.blocks.gametest.QuartzBlocks.place;

import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

/** Server game tests: villagers use the quartz door; mobs that break or force wooden doors leave it alone. */
public class MobDoorGameTest {
    private static final int CORRIDOR_X = 2;
    private static final int FLOOR_Y = 1;
    private static final int LAST_Z = 7;
    private static final BlockPos VILLAGER = new BlockPos(CORRIDOR_X, FLOOR_Y + 1, 1);
    private static final BlockPos DOOR = new BlockPos(CORRIDOR_X, FLOOR_Y + 1, 3);
    private static final BlockPos TARGET = new BlockPos(CORRIDOR_X, FLOOR_Y + 1, 6);
    private static final float WALK_SPEED = 0.5F;

    @GameTest(maxTicks = 300)
    public void aVillagerOpensTheDoorAndWalksThrough(GameTestHelper helper) {
        buildCorridor(helper);
        place(helper, door(), DOOR);
        Villager villager = helper.spawn(EntityTypes.VILLAGER, VILLAGER);
        WalkTarget target = new WalkTarget(helper.absolutePos(TARGET), WALK_SPEED, 0);
        AtomicBoolean opened = new AtomicBoolean();
        helper.onEachTick(() -> {
            // Its other goals may drop the target.
            villager.getBrain().setMemory(MemoryModuleType.WALK_TARGET, target);
            opened.compareAndSet(false, isOpen(helper, DOOR));
        });
        helper.succeedWhen(() -> {
            helper.assertTrue(opened.get(), "the villager opened the door");
            helper.assertTrue(helper.relativeVec(villager.position()).z() > DOOR.getZ() + 1, "the villager is past the door");
        });
    }

    /** Zombies ask this before they break a door, vindicators before they break or open one. */
    @GameTest
    public void zombiesAndVindicatorsDoNotTakeItForAWoodenDoor(GameTestHelper helper) {
        for (BlockState half : door().getStateDefinition().getPossibleStates()) {
            helper.assertFalse(DoorBlock.isWoodenDoor(half), half + " is not wooden");
        }
        helper.assertTrue(DoorBlock.isWoodenDoor(Blocks.OAK_DOOR.defaultBlockState()), "an oak door still counts as wooden");
        helper.assertTrue(DoorBlock.isWoodenDoor(Blocks.COPPER_DOOR.weathering().unaffected().defaultBlockState()),
                "a copper door still counts as wooden");
        helper.assertFalse(DoorBlock.isWoodenDoor(Blocks.IRON_DOOR.defaultBlockState()), "an iron door still does not");
        helper.succeed();
    }

    /** One block wide and closed at both ends, so the door is the only way through. */
    private static void buildCorridor(GameTestHelper helper) {
        for (int z = 0; z <= LAST_Z; z++) {
            for (int x = CORRIDOR_X - 1; x <= CORRIDOR_X + 1; x++) {
                helper.setBlock(x, FLOOR_Y, z, Blocks.STONE);
                boolean wall = x != CORRIDOR_X || z == 0 || z == LAST_Z;
                for (int y = FLOOR_Y + 1; wall && y <= FLOOR_Y + 3; y++) {
                    helper.setBlock(x, y, z, Blocks.STONE);
                }
            }
        }
        // Closes the gap above the door.
        helper.setBlock(DOOR.above(2), Blocks.STONE);
    }
}
