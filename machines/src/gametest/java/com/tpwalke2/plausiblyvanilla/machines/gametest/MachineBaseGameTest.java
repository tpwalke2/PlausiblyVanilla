package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.blazepower.BlazePowerTuning;
import com.tpwalke2.plausiblyvanilla.machines.gametest.fixture.FixtureMachine;
import com.tpwalke2.plausiblyvanilla.machines.gametest.fixture.FixtureMachineBlockEntity;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ComparatorBlock;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.ComparatorBlockEntity;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

/**
 * Server game tests for the shared Machine base (Blaze Power, ticket 05), through a game-test-only
 * fixture Machine that moves one item from input to output per operation (cost 6, 10 ticks).
 */
public class MachineBaseGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final int INPUT = FixtureMachineBlockEntity.INPUT;
    private static final int FUEL = FixtureMachineBlockEntity.FUEL;
    private static final int OUTPUT = FixtureMachineBlockEntity.OUTPUT;

    @GameTest
    public void powderInFuelSlotFillsReserve(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER, 3));
        helper.succeedWhen(() -> {
            helper.assertValueEqual(machine.reserveUnits(), 20, "reserve after one powder");
            helper.assertValueEqual(machine.getItem(FUEL).getCount(), 2, "powder left in fuel slot");
        });
    }

    @GameTest
    public void nonFuelNeverEntersTheFuelSlotOrFillsReserve(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        helper.assertFalse(machine.canPlaceItem(FUEL, new ItemStack(Items.BLAZE_ROD)), "blaze rod is not fuel by default");
        helper.assertTrue(machine.canPlaceItem(FUEL, new ItemStack(Items.BLAZE_POWDER)), "blaze powder is fuel");
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE));
        helper.runAfterDelay(15, () -> {
            helper.assertFalse(machine.isWorking(), "no fuel, no work");
            helper.assertValueEqual(machine.reserveUnits(), 0, "reserve");
            helper.assertValueEqual(machine.getItem(INPUT).getCount(), 1, "input untouched");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void fuelIsSpentAtStartAndInputConsumedOnCompletion(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE, 2));
        helper.startSequence()
                .thenWaitUntil(() -> {
                    helper.assertTrue(machine.isWorking(), "operation started");
                    helper.assertValueEqual(machine.reserveUnits(), 14, "reserve right after start (20 - 6)");
                    helper.assertValueEqual(machine.getItem(INPUT).getCount(), 2, "input not consumed at start");
                    helper.assertTrue(machine.getItem(OUTPUT).isEmpty(), "no output yet");
                })
                .thenWaitUntil(() -> {
                    helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 2, "both items processed");
                    helper.assertFalse(machine.isWorking(), "idle when input runs out");
                })
                .thenExecute(() -> {
                    helper.assertValueEqual(machine.reserveUnits(), 8, "two operations cost 6 each");
                    helper.assertTrue(machine.getItem(INPUT).isEmpty(), "input consumed");
                    helper.assertTrue(machine.getItem(FUEL).isEmpty(), "one powder consumed");
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 100)
    public void costSpansIntoTheNextPowder(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER, 2));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE, 4));
        // 20 -> 14 -> 8 -> 2. The fourth 6-unit operation pays the 2 held, refills from the second
        // powder, pays the other 4: 2 + 20 - 6 = 16, nothing wasted.
        helper.succeedWhen(() -> {
            helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 4, "output");
            helper.assertValueEqual(machine.reserveUnits(), 16, "reserve after spanning into the second powder");
            helper.assertTrue(machine.getItem(FUEL).isEmpty(), "second powder consumed");
        });
    }

    @GameTest(maxTicks = 100)
    public void unaffordableOperationWaitsAndSpendsNothing(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE, 4));
        // 20 -> 14 -> 8 -> 2. The fourth operation costs 6 with 2 held and no powder: it waits.
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 3, "output"))
                .thenIdle(20)
                .thenExecute(() -> {
                    helper.assertFalse(machine.isWorking(), "cannot start what it cannot pay for");
                    helper.assertValueEqual(machine.reserveUnits(), 2, "nothing spent while waiting");
                    helper.assertValueEqual(machine.getItem(INPUT).getCount(), 1, "input kept");
                    machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
                })
                .thenWaitUntil(() -> {
                    helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 4, "resumes once fuel arrives");
                    helper.assertValueEqual(machine.reserveUnits(), 16, "2 + 20 - 6");
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 60)
    public void bottomHopperPullsStaleFuelButNeverRealFuel(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        // setItem bypasses the fuel check: stands in for an item whose fuel value /reload set to 0.
        machine.setItem(FUEL, new ItemStack(Items.COBBLESTONE));
        placeHopper(helper, MACHINE.below(), Direction.NORTH);
        HopperBlockEntity bottom = helper.getBlockEntity(MACHINE.below(), HopperBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(bottom.countItem(Items.COBBLESTONE), 1, "stale fuel pulled out");
            helper.assertTrue(machine.getItem(FUEL).isEmpty(), "fuel slot cleared");
        });
    }

    @GameTest(maxTicks = 60)
    public void abortedOperationRefundsNothing(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machine.isWorking(), "operation started"))
                .thenExecute(() -> machine.setItem(INPUT, ItemStack.EMPTY))
                .thenWaitUntil(() -> helper.assertFalse(machine.isWorking(), "operation aborted"))
                .thenExecute(() -> {
                    helper.assertValueEqual(machine.reserveUnits(), 14, "units spent at start are lost");
                    helper.assertTrue(machine.getItem(OUTPUT).isEmpty(), "aborted operation produces nothing");
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 80)
    public void swappingInputMidOperationAbortsWithoutRefund(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE));
        // Paid 6 for cobblestone; a diamond costs 12. The swap must not ride on the cheap payment.
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machine.isWorking(), "operation started"))
                .thenExecute(() -> machine.setItem(INPUT, new ItemStack(Items.DIAMOND)))
                .thenWaitUntil(() -> helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 1, "output"))
                .thenExecute(() -> {
                    helper.assertTrue(machine.getItem(OUTPUT).is(Items.DIAMOND), "diamond processed");
                    helper.assertValueEqual(machine.reserveUnits(), 2, "20 - 6 (aborted cobblestone) - 12 (diamond)");
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 60)
    public void litOnlyWhileWorking(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        helper.assertBlockProperty(MACHINE, MachineBlock.LIT, false);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertBlockProperty(MACHINE, MachineBlock.LIT, true))
                .thenWaitUntil(() -> {
                    helper.assertValueEqual(machine.getItem(OUTPUT).getCount(), 1, "output");
                    helper.assertBlockProperty(MACHINE, MachineBlock.LIT, false);
                })
                .thenExecute(() -> helper.assertValueEqual(machine.reserveUnits(), 14, "a charged reserve does not keep it lit"))
                .thenSucceed();
    }

    @GameTest
    public void breakingDropsContentsButNeverTheReserve(GameTestHelper helper) {
        helper.setBlock(MACHINE.below(), Blocks.STONE);
        FixtureMachineBlockEntity machine = placeMachine(helper);
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER, 3));
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertValueEqual(machine.reserveUnits(), 20, "reserve"))
                .thenExecute(() -> helper.getLevel().destroyBlock(helper.absolutePos(MACHINE), true))
                .thenWaitUntil(() -> helper.assertItemEntityPresent(FixtureMachine.ITEM, MACHINE, 3))
                .thenExecute(() -> {
                    helper.assertItemEntityCountIs(Items.BLAZE_POWDER, MACHINE, 3, 2);
                    List<ItemEntity> drops = helper.getEntities(EntityTypes.ITEM, MACHINE, 3);
                    for (ItemEntity drop : drops) {
                        helper.assertFalse(drop.getItem().has(DataComponents.BLOCK_ENTITY_DATA),
                                "dropped machine must not carry its reserve");
                    }
                })
                .thenSucceed();
    }

    @GameTest(maxTicks = 200)
    public void hoppersFeedFurnaceStyle(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        // Top feeds input, side feeds fuel, bottom drains output.
        placeHopper(helper, MACHINE.above(), Direction.DOWN);
        placeHopper(helper, MACHINE.east(), Direction.WEST);
        placeHopper(helper, MACHINE.below(), Direction.NORTH);
        helper.getBlockEntity(MACHINE.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.COBBLESTONE));
        helper.getBlockEntity(MACHINE.east(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.BLAZE_POWDER, 2));
        HopperBlockEntity bottom = helper.getBlockEntity(MACHINE.below(), HopperBlockEntity.class);
        helper.succeedWhen(() -> {
            helper.assertValueEqual(bottom.countItem(Items.COBBLESTONE), 1, "processed item drained by bottom hopper");
            helper.assertValueEqual(machine.getItem(FUEL).getCount(), 1, "side hopper fed fuel slot");
            helper.assertValueEqual(machine.reserveUnits(), 14, "reserve");
            helper.assertValueEqual(bottom.countItem(Items.BLAZE_POWDER), 0, "bottom never drains fuel");
        });
    }

    @GameTest(maxTicks = 60)
    public void hopperSidesRejectWrongItems(GameTestHelper helper) {
        FixtureMachineBlockEntity machine = placeMachine(helper);
        // Side hopper with non-fuel: nothing enters. Top hopper with powder: goes to input, not fuel.
        placeHopper(helper, MACHINE.east(), Direction.WEST);
        placeHopper(helper, MACHINE.above(), Direction.DOWN);
        HopperBlockEntity side = helper.getBlockEntity(MACHINE.east(), HopperBlockEntity.class);
        side.setItem(0, new ItemStack(Items.COBBLESTONE));
        helper.getBlockEntity(MACHINE.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.BLAZE_POWDER));
        helper.runAfterDelay(40, () -> {
            helper.assertValueEqual(side.countItem(Items.COBBLESTONE), 1, "non-fuel stays in side hopper");
            helper.assertTrue(machine.getItem(FUEL).isEmpty(), "fuel slot");
            helper.assertValueEqual(machine.getItem(INPUT).getCount(), 1, "top hopper fed powder into input");
            helper.assertValueEqual(machine.reserveUnits(), 0, "powder in input is not fuel");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 60)
    public void comparatorReadsContainerFullness(GameTestHelper helper) {
        helper.setBlock(MACHINE.east().below(), Blocks.STONE);
        FixtureMachineBlockEntity machine = placeMachine(helper);
        BlockPos comparator = MACHINE.east();
        helper.setBlock(comparator, Blocks.COMPARATOR.defaultBlockState().setValue(ComparatorBlock.FACING, Direction.WEST));
        // No fuel, so nothing runs. One full slot of three: floor(1/3 * 14) + 1 = 5 (vanilla formula).
        machine.setItem(INPUT, new ItemStack(Items.COBBLESTONE, 64));
        helper.succeedWhen(() -> helper.assertValueEqual(
                helper.getBlockEntity(comparator, ComparatorBlockEntity.class).getOutputSignal(), 5, "comparator signal"));
    }

    @GameTest
    public void shippedBlazePowerTuningIsRead(GameTestHelper helper) {
        // Fallback -1 proves the values come from the shipped tuning file, not code defaults.
        helper.assertValueEqual(Tunings.current().getInt(BlazePowerTuning.RESERVE_CAP, -1), 20, "reserve_cap");
        helper.assertValueEqual(Tunings.current().getInt(BlazePowerTuning.fuelUnitsKey(BlazePowerTuning.DEFAULT_FUEL_ITEM), -1),
                20, "fuel_units for blaze powder");
        helper.succeed();
    }

    private static FixtureMachineBlockEntity placeMachine(GameTestHelper helper) {
        helper.setBlock(MACHINE, FixtureMachine.BLOCK);
        return helper.getBlockEntity(MACHINE, FixtureMachineBlockEntity.class);
    }

    private static void placeHopper(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, facing));
    }
}
