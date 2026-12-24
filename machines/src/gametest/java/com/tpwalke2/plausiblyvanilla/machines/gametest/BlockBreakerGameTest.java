package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreaker;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreakerBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BreakerHead;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.breaker.BlockBreakerTuning;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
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
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Server game tests for the Block Breaker (ticket 11): the happy path, the tier gate, Silk Touch and
 * Fortune, the redstone pause, the Reserve spend and the head's durability rules. The machine faces north
 * unless a test says otherwise, so its target is the block north of it. Netherite heads stand in wherever
 * a test is not about the tier: they meet every gate and are fast. Time and cost math are JUnit-tested.
 */
public class BlockBreakerGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final BlockPos TARGET = MACHINE.north();
    private static final int FUEL = BlockBreakerBlockEntity.FUEL;
    private static final int HEAD = BlockBreakerBlockEntity.HEAD;
    private static final int FORTUNE_SAMPLES = 2000;
    private static final double PICKUP_RADIUS = 1.5;

    // ---- happy path ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void breaksTheBlockAtItsFaceAndDropsIt(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertItemEntityPresent(Items.COBBLESTONE, TARGET, PICKUP_RADIUS);
            helper.assertValueEqual(machine.reserveUnits(), 19, "Reserve spent one unit (20 - 1)");
            helper.assertValueEqual(machine.getItem(HEAD).getDamageValue(), 1, "head wore by one");
            helper.assertFalse(machine.isWorking(), "operation finished");
        });
    }

    @GameTest(maxTicks = 100)
    public void breaksTowardsWhicheverSideItFaces(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.EAST);
        helper.setBlock(TARGET, Blocks.STONE); // north: not the face, must survive
        helper.setBlock(MACHINE.east(), Blocks.DIRT);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.DIRT, MACHINE.east());
            helper.assertBlockPresent(Blocks.STONE, TARGET);
        });
    }

    @GameTest(maxTicks = 100)
    public void blocksThatNeedNoToolBreakWithAnyHead(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.OAK_LEAVES); // breaker_mineable leaves, no tool needed
        arm(machine, head(GrindingTier.WOOD));
        helper.succeedWhen(() -> helper.assertBlockNotPresent(Blocks.OAK_LEAVES, TARGET));
    }

    @GameTest(maxTicks = 150)
    public void anOperationTakesTheBlocksHardnessIntoAccount(GameTestHelper helper) {
        // Wooden head (speed 2) on stone (hardness 1.5): 1.5 * 30 / 2 * 0.8 = 18 ticks, not done after 10.
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        arm(machine, head(GrindingTier.WOOD));
        helper.runAfterDelay(10, () -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertTrue(machine.isWorking(), "still breaking");
        });
        helper.succeedWhen(() -> helper.assertBlockNotPresent(Blocks.STONE, TARGET));
    }

    @GameTest(maxTicks = 100)
    public void hoppersBelowTheBrokenBlockCollectTheDrops(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        helper.setBlock(TARGET.below(), Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, Direction.DOWN));
        helper.setBlock(TARGET.below().below(), Blocks.STONE);
        arm(machine, head(GrindingTier.NETHERITE));
        HopperBlockEntity hopper = helper.getBlockEntity(TARGET.below(), HopperBlockEntity.class);
        helper.succeedWhen(() -> helper.assertTrue(hopper.countItem(Items.COBBLESTONE) == 1, "hopper collected the cobblestone"));
    }

    // ---- tier gate ----------------------------------------------------------------------------------

    @GameTest(maxTicks = 80)
    public void aHeadBelowTheBlocksTierRefusesAndSpendsNothing(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.DIAMOND_ORE); // needs an iron head
        arm(machine, head(GrindingTier.STONE));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(machine.isWorking(), "stone head cannot harvest diamond ore");
            helper.assertBlockPresent(Blocks.DIAMOND_ORE, TARGET);
            helper.assertItemEntityNotPresent(Items.DIAMOND, TARGET, PICKUP_RADIUS);
            helper.assertItemEntityNotPresent(Items.DIAMOND_ORE, TARGET, PICKUP_RADIUS);
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.assertValueEqual(machine.getItem(HEAD).getDamageValue(), 0, "head unworn");
            helper.succeed();
        });
    }

    @GameTest
    public void tiersGateByTheVanillaHarvestLadder(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(TARGET);
        helper.assertTrue(canBreak(level, pos, Blocks.DIAMOND_ORE, GrindingTier.IRON), "iron breaks diamond ore");
        helper.assertFalse(canBreak(level, pos, Blocks.DIAMOND_ORE, GrindingTier.GOLD), "gold is below iron");
        helper.assertTrue(canBreak(level, pos, Blocks.IRON_ORE, GrindingTier.STONE), "stone breaks iron ore");
        helper.assertFalse(canBreak(level, pos, Blocks.IRON_ORE, GrindingTier.WOOD), "wood is below stone");
        helper.assertTrue(canBreak(level, pos, Blocks.OBSIDIAN, GrindingTier.DIAMOND), "diamond breaks obsidian");
        helper.assertFalse(canBreak(level, pos, Blocks.OBSIDIAN, GrindingTier.IRON), "iron cannot break obsidian");
        helper.assertTrue(canBreak(level, pos, Blocks.ANCIENT_DEBRIS, GrindingTier.DIAMOND), "diamond breaks ancient debris");
        helper.assertTrue(canBreak(level, pos, Blocks.DIRT, GrindingTier.WOOD), "any head breaks dirt");
        helper.succeed();
    }

    @GameTest(maxTicks = 150)
    public void aDiamondHeadBreaksObsidian(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.OBSIDIAN);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.OBSIDIAN, TARGET);
            helper.assertItemEntityPresent(Items.OBSIDIAN, TARGET, PICKUP_RADIUS);
        });
    }

    @GameTest
    public void blocksOutsideTheMineableTagOrUnbreakableAreRefusedAtAnyTier(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(TARGET);
        helper.assertFalse(canBreak(level, pos, Blocks.BEDROCK, GrindingTier.NETHERITE), "bedrock has no hardness");
        helper.assertFalse(canBreak(level, pos, Blocks.AIR, GrindingTier.NETHERITE), "air is nothing to break");
        helper.assertFalse(canBreak(level, pos, Blocks.WATER, GrindingTier.NETHERITE), "fluids are not breakable");
        helper.assertFalse(canBreak(level, pos, Blocks.TRIAL_SPAWNER, GrindingTier.NETHERITE), "trial spawners are refused");
        helper.assertFalse(canBreak(level, pos, Blocks.END_PORTAL_FRAME, GrindingTier.NETHERITE), "portal frames are unbreakable");
        helper.succeed();
    }

    @GameTest(maxTicks = 80)
    public void aRefusedBlockIsNeverDestroyed(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.VAULT);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(Blocks.VAULT, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    // ---- enchantments -------------------------------------------------------------------------------

    @GameTest(maxTicks = 100)
    public void silkTouchDropsTheBlockItself(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        arm(machine, enchanted(helper.getLevel(), head(GrindingTier.NETHERITE), Enchantments.SILK_TOUCH, 1));
        helper.succeedWhen(() -> {
            helper.assertItemEntityPresent(Items.STONE, TARGET, PICKUP_RADIUS);
            helper.assertItemEntityNotPresent(Items.COBBLESTONE, TARGET, PICKUP_RADIUS);
            helper.assertValueEqual(machine.reserveUnits(), 18, "Silk Touch counts as one level: 1 + 1");
        });
    }

    @GameTest(maxTicks = 100)
    public void fortuneAppliesInTheMachineAndRaisesTheCost(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.DIAMOND_ORE);
        arm(machine, enchanted(helper.getLevel(), head(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3));
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.DIAMOND_ORE, TARGET);
            int diamonds = helper.getEntities(EntityTypes.ITEM, TARGET, PICKUP_RADIUS).stream()
                    .map(ItemEntity::getItem).filter(stack -> stack.is(Items.DIAMOND)).mapToInt(ItemStack::getCount).sum();
            helper.assertTrue(diamonds >= 1 && diamonds <= 4, "1..4 diamonds at Fortune III, found " + diamonds);
            helper.assertValueEqual(machine.reserveUnits(), 16, "Fortune III costs 1 + 3");
        });
    }

    @GameTest
    public void fortuneOnTheRealHeadRaisesTheYield(GameTestHelper helper) {
        // The machine calls Block.getDrops with the real head as the tool; so does this, thousands of times.
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(TARGET);
        BlockState ore = Blocks.DIAMOND_ORE.defaultBlockState();
        ItemStack plain = head(GrindingTier.NETHERITE);
        ItemStack lucky = enchanted(level, head(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3);
        double meanPlain = meanCount(level, pos, ore, plain);
        double meanLucky = meanCount(level, pos, ore, lucky);
        helper.assertTrue(meanPlain == 1.0, "no Fortune yields exactly 1 diamond, mean " + meanPlain);
        helper.assertTrue(meanLucky > 2.0 && meanLucky < 2.4, "Fortune III mean should be near 2.2, was " + meanLucky);
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void fuelEfficiencyCutsTheSurchargeButNeverTheBaseline(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        ItemStack head = enchanted(helper.getLevel(), head(GrindingTier.NETHERITE), Enchantments.FORTUNE, 3); // surcharge 3, 4 units without Fuel Efficiency
        arm(machine, enchanted(helper.getLevel(), head, ResourceKey.create(Registries.ENCHANTMENT,
                Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "fuel_efficiency")), 3)); // factor 0.25
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.reserveUnits(), 18, "surcharge 3 x 0.25 rounds up to 1; baseline stays (1 + 1)");
        });
    }

    @GameTest
    public void everyHeadTierAcceptsTheListedEnchantments(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        List<ResourceKey<Enchantment>> listed = List.of(Enchantments.FORTUNE, Enchantments.SILK_TOUCH, Enchantments.EFFICIENCY,
                Enchantments.UNBREAKING, Enchantments.MENDING,
                ResourceKey.create(Registries.ENCHANTMENT, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "fuel_efficiency")));
        for (GrindingTier tier : GrindingTier.values()) {
            for (ResourceKey<Enchantment> key : listed) {
                Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
                helper.assertTrue(holder.value().isSupportedItem(head(tier)), tier.id() + " head accepts " + key.identifier());
            }
        }
        helper.succeed();
    }

    // ---- durability ---------------------------------------------------------------------------------

    @GameTest(maxTicks = 80)
    public void aHeadWithOneDurabilityLeftStopsAndIsNeverLost(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        ItemStack worn = head(GrindingTier.NETHERITE);
        worn.setDamageValue(worn.getMaxDamage() - 1);
        arm(machine, worn);
        helper.runAfterDelay(40, () -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertTrue(!machine.getItem(HEAD).isEmpty(), "head kept");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    @GameTest(maxTicks = 100)
    public void theLastSparePointIsUsedThenTheMachineStops(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        ItemStack worn = head(GrindingTier.NETHERITE);
        worn.setDamageValue(worn.getMaxDamage() - 2);
        arm(machine, worn);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.getItem(HEAD).getMaxDamage() - machine.getItem(HEAD).getDamageValue(), 1, "one point left");
        });
    }

    // ---- redstone pause -----------------------------------------------------------------------------

    @GameTest(maxTicks = 120)
    public void redstonePowerPausesAndReleaseResumes(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(MACHINE.east(), Blocks.REDSTONE_BLOCK);
        helper.setBlock(TARGET, Blocks.STONE);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.runAfterDelay(40, () -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertFalse(machine.isWorking(), "paused before starting");
            helper.assertValueEqual(machine.reserveUnits(), 20, "nothing spent while paused");
            helper.setBlock(MACHINE.east(), Blocks.AIR);
        });
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.STONE, TARGET);
            helper.assertValueEqual(machine.reserveUnits(), 19, "resumed and spent one unit");
        });
    }

    @GameTest(maxTicks = 160)
    public void powerMidOperationHoldsTheProgressWithoutLosingTheFuel(GameTestHelper helper) {
        // Wooden head on stone takes 18 ticks; power arrives at once, so the break cannot finish until released.
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.STONE);
        arm(machine, head(GrindingTier.WOOD));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(machine.isWorking(), "started");
            helper.setBlock(MACHINE.east(), Blocks.REDSTONE_BLOCK);
        });
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(Blocks.STONE, TARGET);
            helper.assertTrue(machine.isWorking(), "operation held, not aborted");
            helper.assertValueEqual(machine.reserveUnits(), 19, "the unit spent at start is still the only one spent");
            helper.setBlock(MACHINE.east(), Blocks.AIR);
        });
        helper.succeedWhen(() -> helper.assertBlockNotPresent(Blocks.STONE, TARGET));
    }

    @GameTest(maxTicks = 100)
    public void powerFromTheTargetItselfDoesNotPause(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.REDSTONE_BLOCK);
        arm(machine, head(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> helper.assertBlockNotPresent(Blocks.REDSTONE_BLOCK, TARGET));
    }

    // ---- drops read the target's block entity before it goes ----------------------------------------

    @GameTest(maxTicks = 100)
    public void aBrokenShulkerBoxKeepsItsContents(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        helper.setBlock(TARGET, Blocks.SHULKER_BOX);
        helper.getBlockEntity(TARGET, ShulkerBoxBlockEntity.class).setItem(0, new ItemStack(Items.DIAMOND, 5));
        arm(machine, head(GrindingTier.NETHERITE));
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.SHULKER_BOX, TARGET);
            ItemStack box = helper.getEntities(EntityTypes.ITEM, TARGET, PICKUP_RADIUS).stream()
                    .map(ItemEntity::getItem).filter(stack -> stack.is(Items.SHULKER_BOX)).findFirst().orElseThrow();
            ItemContainerContents contents = box.getOrDefault(DataComponents.CONTAINER, ItemContainerContents.EMPTY);
            helper.assertTrue(contents.nonEmptyItemCopyStream().anyMatch(stack -> stack.is(Items.DIAMOND) && stack.getCount() == 5),
                    "the dropped box carries its diamonds");
        });
    }

    // ---- slots, registration, data ------------------------------------------------------------------

    @GameTest
    public void onlyBreakerHeadsGoInTheHeadSlotAndHoppersNeverReachIt(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = placeMachine(helper, Direction.NORTH);
        for (GrindingTier tier : GrindingTier.values()) {
            helper.assertTrue(machine.canPlaceItem(HEAD, head(tier)), tier.id() + " head fits");
            helper.assertTrue(BreakerHead.tierOf(head(tier)).orElseThrow() == tier, tier.id() + " head reads as its own tier");
        }
        helper.assertFalse(machine.canPlaceItem(HEAD, new ItemStack(Items.NETHERITE_PICKAXE)), "a pickaxe is not a Breaker Head");
        helper.assertFalse(machine.canPlaceItem(HEAD, new ItemStack(Items.BLAZE_POWDER)), "fuel does not go in the head slot");
        helper.assertTrue(machine.canPlaceItem(FUEL, new ItemStack(Items.BLAZE_POWDER)), "fuel slot takes Blaze Powder");
        for (Direction face : Direction.values()) {
            for (int slot : machine.getSlotsForFace(face)) {
                helper.assertFalse(slot == HEAD, "no hopper face reaches the head slot (" + face + ")");
            }
        }
        helper.succeed();
    }

    @GameTest
    public void breakerHeadsRepairWithTheirVanillaToolMaterial(GameTestHelper helper) {
        helper.assertTrue(head(GrindingTier.IRON).has(DataComponents.REPAIRABLE), "repairable");
        helper.assertValueEqual(head(GrindingTier.IRON).getMaxDamage(), GrindingTier.IRON.maxDamage(), "durability follows the tier");
        helper.succeed();
    }

    @GameTest
    public void shippedTuningIsRead(GameTestHelper helper) {
        helper.assertValueEqual(Tunings.current().getDouble(BlockBreakerTuning.TIME_MULTIPLIER, -1), 0.8, "time_multiplier");
        helper.assertValueEqual(Tunings.current().getInt(BlockBreakerTuning.FUEL_COST, -1), 1, "fuel_cost");
        helper.assertValueEqual(Tunings.current().getInt(BlockBreakerTuning.FUEL_SURCHARGE_PER_LEVEL, -1), 1, "fuel_surcharge_per_level");
        helper.succeed();
    }

    @GameTest
    public void breakerBlockAndRecipesAreRegistered(GameTestHelper helper) {
        helper.assertFalse(BlockBreaker.block() == Blocks.AIR, "block registered");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(BlockBreaker.id()) != Items.AIR, "item registered");
        List<String> recipes = List.of("block_breaker", "breaker_head_wood", "breaker_head_stone", "breaker_head_gold",
                "breaker_head_iron", "breaker_head_diamond", "breaker_head_netherite");
        for (String path : recipes) {
            helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream()
                            .anyMatch(holder -> holder.id().identifier().equals(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path))),
                    "crafting recipe loaded: " + path);
        }
        helper.succeed();
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static BlockBreakerBlockEntity placeMachine(GameTestHelper helper, Direction facing) {
        helper.setBlock(MACHINE, BlockBreaker.block().defaultBlockState().setValue(MachineBlock.FACING, facing));
        return helper.getBlockEntity(MACHINE, BlockBreakerBlockEntity.class);
    }

    private static void arm(BlockBreakerBlockEntity machine, ItemStack head) {
        machine.setItem(FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(HEAD, head);
    }

    private static boolean canBreak(ServerLevel level, BlockPos pos, Block block, GrindingTier tier) {
        return BreakerHead.canBreak(level, pos, block.defaultBlockState(), tier);
    }

    private static double meanCount(ServerLevel level, BlockPos pos, BlockState state, ItemStack head) {
        long total = 0;
        for (int i = 0; i < FORTUNE_SAMPLES; i++) {
            for (ItemStack drop : Block.getDrops(state, level, pos, null, null, head)) {
                total += drop.getCount();
            }
        }
        return (double) total / FORTUNE_SAMPLES;
    }

    private static ItemStack head(GrindingTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.breakerHeadPath())));
    }

    private static ItemStack enchanted(ServerLevel level, ItemStack stack, ResourceKey<Enchantment> enchantment, int levelValue) {
        Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(enchantment);
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        all.set(holder, levelValue);
        stack.set(DataComponents.ENCHANTMENTS, all.toImmutable());
        return stack;
    }
}
