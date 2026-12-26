package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreaker;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreakerBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;

/**
 * Server game tests for the Spawner Heart drop (ticket 13): the mob type survives the mod-owned loot table
 * for each spawner shape, a round trip back onto a spawner, the diamond gate and the fixed cost.
 */
public class SpawnerHeartGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final BlockPos TARGET = MACHINE.north();
    private static final double PICKUP_RADIUS = 1.5;
    private static final String ZOMBIE = "minecraft:zombie";
    private static final String BOTH = "{SpawnData:{entity:{id:\"minecraft:zombie\"}},"
            + "SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}}]}";
    private static final String ONLY_DATA = "{SpawnData:{entity:{id:\"minecraft:zombie\"}}}";
    private static final String ONLY_POTENTIALS = "{SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}}]}";
    private static final String UNKNOWN = "{SpawnData:{entity:{id:\"othermod:ghoul\"}}}";

    @GameTest(maxTicks = 100)
    public void destroyingASpawnerDropsAHeartWithItsMobTypeAndCostsTwentyUnits(GameTestHelper helper) {
        BlockBreakerBlockEntity machine = run(helper, GrindingTier.DIAMOND, BOTH);
        helper.succeedWhen(() -> {
            helper.assertBlockNotPresent(Blocks.SPAWNER, TARGET);
            ItemStack heart = heart(helper);
            helper.assertValueEqual(SpawnerHeart.mobId(heart), Optional.of(ZOMBIE), "mob type");
            CompoundTag data = heart.get(DataComponents.CUSTOM_DATA).copyTag();
            helper.assertTrue(data.contains(SpawnerHeart.SPAWN_DATA_KEY) && data.contains(SpawnerHeart.SPAWN_POTENTIALS_KEY),
                    "custom_data carries SpawnData and SpawnPotentials");
            helper.assertTrue(heart.has(DataComponents.CUSTOM_MODEL_DATA), "icon stamped");
            helper.assertTrue(heart.getTooltipLines(Item.TooltipContext.of(helper.getLevel()), null, TooltipFlag.NORMAL).stream()
                    .anyMatch(line -> line.getString().equals(EntityTypes.ZOMBIE.getDescription().getString())), "tooltip names the mob");
            helper.assertValueEqual(machine.reserveUnits(), 0, "fixed 20 units spent");
        });
    }

    @GameTest(maxTicks = 100)
    public void aSpawnerWithOnlySpawnDataStillDrops(GameTestHelper helper) {
        run(helper, GrindingTier.NETHERITE, ONLY_DATA);
        helper.succeedWhen(() -> helper.assertValueEqual(SpawnerHeart.mobId(heart(helper)), Optional.of(ZOMBIE), "mob type"));
    }

    @GameTest(maxTicks = 100)
    public void aSpawnerWithOnlySpawnPotentialsStillDrops(GameTestHelper helper) {
        run(helper, GrindingTier.NETHERITE, ONLY_POTENTIALS);
        helper.succeedWhen(() -> helper.assertValueEqual(SpawnerHeart.mobId(heart(helper)), Optional.of(ZOMBIE), "mob type"));
    }


    @GameTest(maxTicks = 80)
    public void aSpawnerWithNoMobIsRefused(GameTestHelper helper) {
        refused(helper, run(helper, GrindingTier.NETHERITE, "{}"));
    }

    @GameTest(maxTicks = 80)
    public void anUnknownOrModdedMobIsRefusedWithoutCrashing(GameTestHelper helper) {
        refused(helper, run(helper, GrindingTier.NETHERITE, UNKNOWN));
    }

    /** A Heart carries one mob type: a spawner whose potentials name a second type is left in place. */
    @GameTest(maxTicks = 80)
    public void aSpawnerHoldingTwoMobTypesIsRefused(GameTestHelper helper) {
        refused(helper, run(helper, GrindingTier.NETHERITE, "{SpawnData:{entity:{id:\"minecraft:zombie\"}},"
                + "SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}},{weight:1,data:{entity:{id:\"minecraft:skeleton\"}}}]}"));
    }

    @GameTest(maxTicks = 80)
    public void mobsNoVanillaSpawnerHoldsAreRefused(GameTestHelper helper) {
        refused(helper, run(helper, GrindingTier.NETHERITE, "{SpawnData:{entity:{id:\"minecraft:husk\"}}}"));
    }

    @GameTest
    public void onlyTheSevenVanillaSpawnerMobsAreAllowed(GameTestHelper helper) {
        for (String mob : new String[] {"zombie", "skeleton", "spider", "cave_spider", "silverfish", "blaze", "magma_cube"}) {
            helper.assertTrue(SpawnerHeart.isAllowedMob("minecraft:" + mob), mob + " allowed");
        }
        for (String mob : new String[] {"husk", "stray", "creeper", "pig", "wither_skeleton"}) {
            helper.assertFalse(SpawnerHeart.isAllowedMob("minecraft:" + mob), mob + " refused");
        }
        helper.assertFalse(SpawnerHeart.isAllowedMob("othermod:ghoul"), "unknown id refused");
        helper.assertFalse(SpawnerHeart.isAllowedMob("not an id!"), "malformed id refused");
        helper.succeed();
    }

    @GameTest(maxTicks = 100)
    public void aHeartsDataRoundTripsOntoAPlacedSpawner(GameTestHelper helper) {
        run(helper, GrindingTier.NETHERITE, BOTH);
        helper.succeedWhen(() -> {
            ItemStack heart = heart(helper);
            helper.assertTrue(heart.has(DataComponents.CUSTOM_DATA), "heart has custom_data: " + heart.getComponents());
            helper.setBlock(TARGET.above(), Blocks.SPAWNER);
            SpawnerBlockEntity spawner = helper.getBlockEntity(TARGET.above(), SpawnerBlockEntity.class);
            CompoundTag data = heart.get(DataComponents.CUSTOM_DATA).copyTag();
            spawner.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), data));
            String saved = spawner.saveWithFullMetadata(helper.getLevel().registryAccess()).toString();
            helper.assertTrue(saved.contains(ZOMBIE), "placed spawner holds the Heart's mob: " + saved);
        });
    }

    @GameTest(maxTicks = 80)
    public void aHeadBelowDiamondRefusesAndSpendsNothing(GameTestHelper helper) {
        for (GrindingTier tier : new GrindingTier[] {GrindingTier.GOLD, GrindingTier.IRON}) {
            // one machine per tier would collide; the gate is a pure function of tier, so check both then run iron
            helper.assertFalse(com.tpwalke2.plausiblyvanilla.machines.content.breaker.BreakerHead.canBreak(helper.getLevel(),
                    helper.absolutePos(TARGET), Blocks.SPAWNER.defaultBlockState(), tier), tier.id() + " head refuses a spawner");
        }
        BlockBreakerBlockEntity machine = run(helper, GrindingTier.IRON, BOTH);
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(Blocks.SPAWNER, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    @GameTest
    public void theHeartIsRegisteredEnchantableAndHasNoDurability(GameTestHelper helper) {
        ItemStack heart = new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, SpawnerHeart.PATH)));
        helper.assertFalse(heart.isEmpty(), "registered");
        helper.assertFalse(heart.isDamageableItem(), "no durability");
        helper.assertTrue(heart.has(DataComponents.ENCHANTABLE), "enchantable");
        helper.succeed();
    }

    private static void refused(GameTestHelper helper, BlockBreakerBlockEntity machine) {
        helper.runAfterDelay(60, () -> {
            helper.assertBlockPresent(Blocks.SPAWNER, TARGET);
            helper.assertFalse(machine.isWorking(), "does not run");
            helper.assertValueEqual(machine.reserveUnits(), 20, "no Reserve spent");
            helper.succeed();
        });
    }

    private static BlockBreakerBlockEntity run(GameTestHelper helper, GrindingTier tier, String spawnerNbt) {
        helper.setBlock(MACHINE, BlockBreaker.block().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        BlockBreakerBlockEntity machine = helper.getBlockEntity(MACHINE, BlockBreakerBlockEntity.class);
        helper.setBlock(TARGET, Blocks.SPAWNER);
        SpawnerBlockEntity spawner = helper.getBlockEntity(TARGET, SpawnerBlockEntity.class);
        try {
            CompoundTag tag = TagParser.parseCompoundFully(spawnerNbt);
            spawner.loadCustomOnly(TagValueInput.create(ProblemReporter.DISCARDING, helper.getLevel().registryAccess(), tag));
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        machine.setItem(BlockBreakerBlockEntity.FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(BlockBreakerBlockEntity.HEAD, new ItemStack(BuiltInRegistries.ITEM.getValue(
                Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.breakerHeadPath()))));
        return machine;
    }

    private static ItemStack heart(GameTestHelper helper) {
        Optional<ItemStack> found = helper.getEntities(EntityTypes.ITEM, TARGET, PICKUP_RADIUS).stream()
                .map(ItemEntity::getItem)
                .filter(stack -> stack.getItem() == BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, SpawnerHeart.PATH)))
                .findFirst()
                ;
        helper.assertTrue(found.isPresent(), "a Spawner Heart dropped; block=" + helper.getBlockState(TARGET) + " items=" + helper.getEntities(EntityTypes.ITEM, TARGET, PICKUP_RADIUS));
        return found.get();
    }
}
