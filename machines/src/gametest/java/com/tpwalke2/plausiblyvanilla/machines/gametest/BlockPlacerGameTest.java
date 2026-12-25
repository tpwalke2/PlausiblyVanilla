package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacer;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacerBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.PlacerArm;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import com.tpwalke2.plausiblyvanilla.machines.core.placer.BlockPlacerTuning;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;

/**
 * Server game tests for the Block Placer (ticket 12): the happy path, the occupied face, the redstone
 * pause, the speed ladder, the Reserve spend and the arm's durability rules. The machine faces north
 * unless a test says otherwise, so its target is the block north of it. Netherite arms stand in wherever
 * a test is not about the tier. Cycle-time math is JUnit-tested.
 */
public class BlockPlacerGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final BlockPos TARGET = MACHINE.north();
    private static final int FUEL = BlockPlacerBlockEntity.FUEL;
    private static final int ARM = BlockPlacerBlockEntity.ARM;
    private static final int FIRST_BLOCK = BlockPlacerBlockEntity.FIRST_BLOCK;

    // ---- happy path ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void placesOneBlockFromItsInventoryIntoTheFace(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 5));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.getItem(FIRST_BLOCK).getCount(), 4, "exactly one block used");
            helper.assertValueEqual(machine.reserveUnits(), 19, "Reserve spent one unit (20 - 1)");
            helper.assertValueEqual(machine.getItem(ARM).getDamageValue(), 1, "arm wore by one");
            helper.assertFalse(machine.isWorking(), "operation finished");
        });
    }

    @GameTest(maxTicks = 120)
    public void placesOnlyOneBlockPerCycleAndThenWaitsOnTheOccupiedFace(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 5));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(100, () -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.getItem(FIRST_BLOCK).getCount(), 4, "the occupied face stops further placing");
            helper.assertValueEqual(machine.reserveUnits(), 19, "only the one placement was paid");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void placesTowardsWhicheverSideItFaces(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.EAST);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.DIRT, 2));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.DIRT, MACHINE.east());
            helper.assertBlockNotPresent(Blocks.DIRT, TARGET);
        });
    }

    @GameTest(maxTicks = 100)
    public void usesTheNextBlockSlotWhenTheFirstIsEmpty(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK + 4, new ItemStack(Items.COBBLESTONE, 3));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.COBBLESTONE, TARGET);
            helper.assertValueEqual(machine.getItem(FIRST_BLOCK + 4).getCount(), 2, "taken from the slot that held blocks");
        });
    }

    @GameTest(maxTicks = 100)
    public void anyTierPlacesAnyBlock(GameTestHelper helper) {
        // Tier sets speed only: a wooden arm places obsidian, which a wooden Breaker Head could never break.
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.OBSIDIAN));
        arm(machine, armOf(GrindingTier.WOOD));
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.OBSIDIAN, TARGET));
    }

    @GameTest(maxTicks = 100)
    public void aBlockThatCannotStandThereIsNotPlacedAndSpendsNothing(GameTestHelper helper) {
        // A rail needs a solid block below; the face has open air below, so the placement is refused.
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.RAIL));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(60, () -> {
            helper.assertBlockNotPresent(Blocks.RAIL, TARGET);
            helper.assertValueEqual(machine.getItem(FIRST_BLOCK).getCount(), 1, "block kept");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    // ---- occupied face ------------------------------------------------------------------------------

    @GameTest(maxTicks = 80)
    public void anOccupiedFaceSkipsAndSpendsNothing(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.DIAMOND_BLOCK);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(Blocks.DIAMOND_BLOCK, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertValueEqual(machine.getItem(FIRST_BLOCK).getCount(), 3, "no block used");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.assertValueEqual(machine.getItem(ARM).getDamageValue(), 0, "arm unworn");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void clearingTheFaceLetsItPlaceAgain(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.DIAMOND_BLOCK);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(30, () -> helper.setBlock(TARGET, Blocks.AIR));
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.STONE, TARGET));
    }

    @GameTest(maxTicks = 80)
    public void withNoBlocksItIdlesAndSpendsNothing(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(machine.isWorking(), "nothing to place");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    // ---- redstone pause -----------------------------------------------------------------------------

    @GameTest(maxTicks = 120)
    public void redstonePowerPausesAndReleaseResumes(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(MACHINE.east(), Blocks.REDSTONE_BLOCK);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.runAfterDelay(40, () -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertFalse(machine.isWorking(), "paused before starting");
            helper.assertValueEqual(machine.reserveUnits(), 20, "nothing spent while paused");
            helper.setBlock(MACHINE.east(), Blocks.AIR);
        });
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.reserveUnits(), 19, "resumed and spent one unit");
        });
    }

    @GameTest(maxTicks = 160)
    public void powerMidOperationHoldsTheProgressWithoutLosingTheFuel(GameTestHelper helper) {
        // A wooden arm takes 20 ticks; power arrives at once, so the placement cannot finish until released.
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(machine, armOf(GrindingTier.WOOD));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(machine.isWorking(), "started");
            helper.setBlock(MACHINE.east(), Blocks.REDSTONE_BLOCK);
        });
        helper.runAfterDelay(60, () -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertTrue(machine.isWorking(), "operation held, not aborted");
            helper.assertValueEqual(machine.reserveUnits(), 19, "the unit spent at start is still the only one spent");
            helper.setBlock(MACHINE.east(), Blocks.AIR);
        });
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.STONE, TARGET));
    }

    // ---- speed --------------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void aFasterTierCyclesFaster(GameTestHelper helper) {
        // Gold (speed 12) cycles in 40 / 12 = 3 ticks, wood (speed 2) in 20: at tick 12 only gold has placed.
        BlockPos fastMachine = new BlockPos(1, 2, 2);
        BlockPos slowMachine = new BlockPos(4, 2, 2);
        BlockPlacerBlockEntity fast = placeMachine(helper, fastMachine, Direction.NORTH);
        BlockPlacerBlockEntity slow = placeMachine(helper, slowMachine, Direction.NORTH);
        fast.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        slow.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(fast, armOf(GrindingTier.GOLD));
        arm(slow, armOf(GrindingTier.WOOD));
        helper.runAfterDelay(12, () -> {
            helper.assertBlockPresent(Blocks.STONE, fastMachine.north());
            helper.assertBlockNotPresent(Blocks.STONE, slowMachine.north());
        });
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.STONE, slowMachine.north()));
    }

    // ---- fuel ---------------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void withoutEfficiencyFuelEfficiencyHasNothingToCut(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(machine, enchanted(helper.getLevel(), armOf(GrindingTier.NETHERITE), fuelEfficiency(), 3));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.reserveUnits(), 19, "the 1-unit baseline is never reduced");
        });
    }

    @GameTest(maxTicks = 100)
    public void efficiencyPlacesSoonerAndCostsMoreFuel(GameTestHelper helper) {
        // A wooden arm takes 20 ticks plain and 3 with Efficiency III: at tick 10 only the latter has placed.
        BlockPos plainMachine = new BlockPos(1, 2, 2);
        BlockPos efficientMachine = new BlockPos(4, 2, 2);
        BlockPlacerBlockEntity plain = placeMachine(helper, plainMachine, Direction.NORTH);
        BlockPlacerBlockEntity efficient = placeMachine(helper, efficientMachine, Direction.NORTH);
        plain.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        efficient.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        arm(plain, armOf(GrindingTier.WOOD));
        arm(efficient, enchanted(helper.getLevel(), armOf(GrindingTier.WOOD), Enchantments.EFFICIENCY, 3));
        helper.runAfterDelay(10, () -> {
            helper.assertBlockPresent(Blocks.STONE, efficientMachine.north());
            helper.assertBlockNotPresent(Blocks.STONE, plainMachine.north());
        });
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, plainMachine.north());
            helper.assertValueEqual(plain.reserveUnits(), 19, "plain: the 1-unit baseline");
            helper.assertValueEqual(efficient.reserveUnits(), 16, "Efficiency III: 1 + 3 units");
        });
    }

    @GameTest(maxTicks = 100)
    public void fuelEfficiencyCutsTheEfficiencySurchargeButNotTheBaseline(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        ItemStack efficient = enchanted(level, armOf(GrindingTier.NETHERITE), Enchantments.EFFICIENCY, 3);
        arm(machine, enchanted(level, efficient, fuelEfficiency(), 2));
        helper.succeedWhen(() -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.reserveUnits(), 17, "1 + ceil(3 x 0.5) = 3 units");
        });
    }

    @GameTest
    public void everyArmTierAcceptsTheListedEnchantments(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ResourceKey<Enchantment>> listed = List.of(Enchantments.EFFICIENCY, Enchantments.UNBREAKING, Enchantments.MENDING, fuelEfficiency());
        for (GrindingTier tier : GrindingTier.values()) {
            for (ResourceKey<Enchantment> key : listed) {
                Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
                helper.assertTrue(holder.value().isSupportedItem(armOf(tier)), tier.id() + " arm accepts " + key.identifier());
            }
        }
        helper.succeed();
    }

    // ---- durability ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 80)
    public void anArmWithOneDurabilityLeftStopsAndIsNeverLost(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        machine.setItem(FIRST_BLOCK, new ItemStack(Items.STONE, 3));
        ItemStack worn = armOf(GrindingTier.NETHERITE);
        worn.setDamageValue(worn.getMaxDamage() - 1);
        arm(machine, worn);
        helper.runAfterDelay(40, () -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertTrue(!machine.getItem(ARM).isEmpty(), "arm kept");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    // ---- slots, registration, data ------------------------------------------------------------------

    @GameTest
    public void hoppersFeedBlocksFromAboveAndNeverReachTheArm(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.assertTrue(machine.canPlaceItem(FIRST_BLOCK, new ItemStack(Items.STONE)), "block slots take blocks");
        helper.assertFalse(machine.canPlaceItem(FIRST_BLOCK, new ItemStack(Items.DIAMOND)), "block slots refuse plain items");
        helper.assertTrue(machine.canPlaceItem(ARM, armOf(GrindingTier.IRON)), "arm slot takes an arm");
        helper.assertFalse(machine.canPlaceItem(ARM, new ItemStack(Items.IRON_SHOVEL)), "a shovel is not a Placer Arm");
        helper.assertTrue(machine.canPlaceItem(FUEL, new ItemStack(Items.BLAZE_POWDER)), "fuel slot takes Blaze Powder");
        helper.assertValueEqual(machine.getContainerSize(), BlockPlacerBlockEntity.BLOCK_SLOTS + 2, "nine blocks, fuel and arm; no output buffer");
        for (Direction face : Direction.values()) {
            for (int slot : machine.getSlotsForFace(face)) {
                helper.assertFalse(slot == ARM, "no hopper face reaches the arm slot (" + face + ")");
            }
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void aHopperAboveFeedsTheMachineWhichPlaces(GameTestHelper helper) {
        BlockPlacerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(MACHINE.above(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        helper.getBlockEntity(MACHINE.above(), HopperBlockEntity.class).setItem(0, new ItemStack(Items.STONE, 2));
        arm(machine, armOf(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> helper.assertBlockPresent(Blocks.STONE, TARGET));
    }

    @GameTest
    public void placerArmsRepairWithTheirVanillaToolMaterial(GameTestHelper helper) {
        helper.assertTrue(armOf(GrindingTier.IRON).has(DataComponents.REPAIRABLE), "repairable");
        helper.assertValueEqual(armOf(GrindingTier.IRON).getMaxDamage(), GrindingTier.IRON.maxDamage(), "durability follows the tier");
        for (GrindingTier tier : GrindingTier.values()) {
            helper.assertTrue(PlacerArm.tierOf(armOf(tier)).orElseThrow() == tier, tier.id() + " arm reads as its own tier");
        }
        helper.succeed();
    }

    @GameTest
    public void shippedTuningIsRead(GameTestHelper helper) {
        helper.assertValueEqual(Tunings.current().getInt(BlockPlacerTuning.TICKS_AT_SPEED_ONE, -1), 40, "ticks_at_speed_one");
        helper.assertValueEqual(Tunings.current().getDouble(BlockPlacerTuning.TIME_MULTIPLIER, -1), 1.0, "time_multiplier");
        helper.assertValueEqual(Tunings.current().getInt(BlockPlacerTuning.FUEL_COST, -1), 1, "fuel_cost");
        helper.assertValueEqual(Tunings.current().getInt(BlockPlacerTuning.FUEL_SURCHARGE_PER_EFFICIENCY, -1), 1, "fuel_surcharge_per_efficiency_level");
        helper.succeed();
    }

    @GameTest
    public void placerBlockAndRecipesAreRegistered(GameTestHelper helper) {
        helper.assertFalse(BlockPlacer.block() == Blocks.AIR, "block registered");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(BlockPlacer.id()) != Items.AIR, "item registered");
        List<String> recipes = List.of("block_placer", "placer_arm_wood", "placer_arm_stone", "placer_arm_gold",
                "placer_arm_iron", "placer_arm_diamond", "placer_arm_netherite");
        for (String path : recipes) {
            helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream()
                            .anyMatch(holder -> holder.id().identifier().equals(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path))),
                    "crafting recipe loaded: " + path);
        }
        helper.succeed();
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static BlockPlacerBlockEntity placeMachine(GameTestHelper helper, Direction facing) {
        return placeMachine(helper, MACHINE, facing);
    }

    private static BlockPlacerBlockEntity placeMachine(GameTestHelper helper, BlockPos pos, Direction facing) {
        helper.setBlock(pos, BlockPlacer.block().defaultBlockState().setValue(MachineBlock.FACING, facing));
        return helper.getBlockEntity(pos, BlockPlacerBlockEntity.class);
    }

    private static void arm(BlockPlacerBlockEntity machine, ItemStack arm) {
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(ARM, arm);
    }

    private static ItemStack armOf(GrindingTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.placerArmPath())));
    }

    private static ResourceKey<Enchantment> fuelEfficiency() {
        return ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "fuel_efficiency"));
    }

    private static ItemStack enchanted(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> enchantment, int levelValue) {
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(
                stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        all.set(holder, levelValue);
        stack.set(DataComponents.ENCHANTMENTS, all.toImmutable());
        return stack;
    }
}
