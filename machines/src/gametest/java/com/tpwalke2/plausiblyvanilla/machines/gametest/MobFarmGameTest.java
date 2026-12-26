package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarm;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarmBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.content.machine.MachineBlock;
import com.tpwalke2.plausiblyvanilla.machines.core.farm.MobFarmTuning;
import com.tpwalke2.plausiblyvanilla.machines.gametest.fixture.FarmSession;
import java.util.List;
import java.util.Optional;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;

/**
 * Server game tests for the Mob Farm (ticket 14). The farm stands on a stone floor in the middle of the
 * test area so most spawn attempts find ground. Tests that need a player near run in their own batch at
 * midnight with the cycle shortened (see {@link FarmSession}).
 * Cycle and cost math is JUnit-tested.
 */
public class MobFarmGameTest {
    private static final BlockPos FARM = new BlockPos(4, 1, 4);
    private static final BlockPos PLAYER_NEAR = new BlockPos(0, 6, 0);
    /** Past both the farm's player range (128) and the monster despawn distance (128). */
    private static final BlockPos PLAYER_FAR = new BlockPos(204, 6, 4);
    private static final int FLOOR_SIZE = 8;
    private static final int SEARCH_RADIUS = 8;
    private static final int FULL_RESERVE = 20;
    private static final String SKELETON = "{SpawnData:{entity:{id:\"minecraft:skeleton\"}},"
            + "SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:skeleton\"}}}]}";
    private static final String ZOMBIE_POTENTIALS_ONLY = "{SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}}]}";
    private static final String PERSISTENT_ZOMBIE = "{SpawnData:{entity:{id:\"minecraft:zombie\",PersistenceRequired:1b}}}";
    private static final String HUSK = "{SpawnData:{entity:{id:\"minecraft:husk\"}}}";
    private static final String ZOMBIE_AND_SKELETON = "{SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}},"
            + "{weight:1,data:{entity:{id:\"minecraft:skeleton\"}}}]}";

    // ---- spawning ------------------------------------------------------------------------------------

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 300)
    public void spawnsTheHeartsMobTypeWithAPlayerNear(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(SKELETON));
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(EntityTypes.SKELETON, FARM, SEARCH_RADIUS);
            helper.assertEntityNotPresent(EntityTypes.ZOMBIE);
            helper.assertTrue(farm.reserveUnits() < FULL_RESERVE, "Reserve spent");
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 300)
    public void aHeartWithOnlySpawnPotentialsSpawnsItsMob(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        placeFarm(helper, heart(ZOMBIE_POTENTIALS_ONLY));
        helper.succeedWhen(() -> {
            helper.assertEntityPresent(EntityTypes.ZOMBIE, FARM, SEARCH_RADIUS);
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 300)
    public void spawnedMobsAreNeverPersistentEvenIfTheHeartSaysSo(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        placeFarm(helper, heart(PERSISTENT_ZOMBIE));
        helper.succeedWhen(() -> {
            List<Zombie> zombies = helper.findEntities(EntityTypes.ZOMBIE, FARM.getX(), FARM.getY(), FARM.getZ(), SEARCH_RADIUS);
            helper.assertFalse(zombies.isEmpty(), "a zombie spawned");
            helper.assertTrue(zombies.stream().noneMatch(Zombie::isPersistenceRequired), "spawned zombies may despawn");
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 300)
    public void aHeartFromTheCreativeMenuRunsTheFarm(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        // The skeleton Heart as the creative menu lists it.
        CreativeModeTabs.tryRebuildTabContents(helper.getLevel().enabledFeatures(), false, helper.getLevel().registryAccess());
        ItemStack listed = CreativeModeTabs.searchTab().getDisplayItems().stream()
                .filter(stack -> SpawnerHeart.mobId(stack).equals(Optional.of("minecraft:skeleton")))
                .findFirst().orElseThrow().copy();
        placeFarm(helper, listed);
        helper.succeedWhen(() -> helper.assertEntityPresent(EntityTypes.SKELETON, FARM, SEARCH_RADIUS));
    }

    // ---- fuel and Efficiency ---------------------------------------------------------------------------

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 40)
    public void aCycleCostsOneUnit(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(SKELETON));
        helper.runAfterDelay(5, () -> {
            helper.assertTrue(farm.isWorking(), "cycle running");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE - 1, "one unit spent at start");
            helper.succeed();
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 40)
    public void heartEfficiencyAddsAUnitPerLevel(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        ItemStack heart = enchanted(helper.getLevel(), heart(SKELETON), Enchantments.EFFICIENCY, 3);
        MobFarmBlockEntity farm = placeFarm(helper, heart);
        helper.runAfterDelay(3, () -> {
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE - 4, "1 + 3 Efficiency surcharge");
            helper.succeed();
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 40)
    public void fuelEfficiencyCutsTheEfficiencySurcharge(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        ItemStack heart = enchanted(helper.getLevel(), heart(SKELETON), Enchantments.EFFICIENCY, 3);
        enchanted(helper.getLevel(), heart, FuelEfficiency.ENCHANTMENT, 3);
        MobFarmBlockEntity farm = placeFarm(helper, heart);
        helper.runAfterDelay(3, () -> {
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE - 2, "1 + ceil(3 x 0.25)");
            helper.succeed();
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 40)
    public void heartEfficiencyShortensTheCycle(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        // Efficiency V halves the 20-tick cycle to 10 and costs 1 + 5 a cycle: two cycles by tick 15, where a
        // plain Heart (20 ticks, 1 unit) has started only one.
        ItemStack heart = enchanted(helper.getLevel(), heart(SKELETON), Enchantments.EFFICIENCY, 5);
        MobFarmBlockEntity farm = placeFarm(helper, heart);
        helper.runAfterDelay(15, () -> {
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE - 6 - 6, "two cycles started");
            helper.succeed();
        });
    }

    // ---- when it holds still ---------------------------------------------------------------------------

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 60)
    public void waitsWhileTheMobCapIsFull(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(SKELETON));
        int cap = Tunings.current().getInt(MobFarmTuning.MAX_NEARBY_ENTITIES, -1);
        for (int i = 0; i < cap; i++) {
            helper.spawnWithNoFreeWill(EntityTypes.SKELETON, new BlockPos(1 + i, 1, 1));
        }
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(farm.isWorking(), "no cycle while the cap is full");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent");
            helper.assertEntitiesPresent(EntityTypes.SKELETON, FARM, cap, SEARCH_RADIUS);
            helper.succeed();
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 60)
    public void aHeartForAMobOutsideTheListIsRefused(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(HUSK));
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(farm.isWorking(), "refused");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent");
            helper.assertEntityNotPresent(EntityTypes.HUSK);
            helper.succeed();
        });
    }

    /** A Heart carries one mob type; one naming two (only possible by hand) is refused. */
    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 60)
    public void aHeartNamingTwoMobTypesIsRefused(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(ZOMBIE_AND_SKELETON));
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(farm.isWorking(), "refused");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent");
            helper.assertEntityNotPresent(EntityTypes.ZOMBIE);
            helper.assertEntityNotPresent(EntityTypes.SKELETON);
            helper.succeed();
        });
    }

    @GameTest(environment = FarmSession.ENVIRONMENT, maxTicks = 60)
    public void aHeartWithNoMobIsRefused(GameTestHelper helper) {
        FarmSession.begin(helper, PLAYER_NEAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart("{}"));
        helper.runAfterDelay(40, () -> {
            helper.assertFalse(farm.isWorking(), "refused");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent");
            helper.succeed();
        });
    }

    /** Default batch: no player exists anywhere in the level. */
    @GameTest(maxTicks = 80)
    public void staysIdleWithNoPlayerInTheWorld(GameTestHelper helper) {
        MobFarmBlockEntity farm = placeFarm(helper, heart(SKELETON));
        helper.runAfterDelay(60, () -> {
            helper.assertFalse(farm.isWorking(), "idle");
            helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent");
            helper.assertEntityNotPresent(EntityTypes.SKELETON);
            helper.succeed();
        });
    }

    /** Own batch, so no other test's player is near: idle out of range, runs in range, and its mobs despawn. */
    @GameTest(environment = FarmSession.RANGE_ENVIRONMENT, maxTicks = 400)
    public void runsOnlyWithAPlayerWithin128BlocksAndItsMobsDespawnNormally(GameTestHelper helper) {
        FarmSession session = FarmSession.begin(helper, PLAYER_FAR);
        MobFarmBlockEntity farm = placeFarm(helper, heart(SKELETON));
        helper.startSequence()
                .thenExecuteAfter(60, () -> {
                    helper.assertFalse(farm.isWorking(), "idle with the only player out of range");
                    helper.assertValueEqual(farm.reserveUnits(), FULL_RESERVE, "nothing spent out of range");
                    helper.assertEntityNotPresent(EntityTypes.SKELETON);
                    session.movePlayer(PLAYER_NEAR);
                })
                .thenWaitUntil(() -> helper.assertEntityPresent(EntityTypes.SKELETON, FARM, SEARCH_RADIUS))
                .thenExecute(() -> {
                    helper.assertTrue(farm.reserveUnits() < FULL_RESERVE, "Reserve spent in range");
                    session.movePlayer(PLAYER_FAR);
                    List<Skeleton> skeletons = helper.findEntities(EntityTypes.SKELETON, FARM.getX(), FARM.getY(), FARM.getZ(), SEARCH_RADIUS);
                    skeletons.forEach(Skeleton::checkDespawn);
                    helper.assertTrue(skeletons.stream().allMatch(Skeleton::isRemoved), "farm mobs despawn when the player leaves");
                })
                .thenSucceed();
    }

    // ---- data ----------------------------------------------------------------------------------------

    @GameTest
    public void shippedTuningIsVanillaSpawnerDefaults(GameTestHelper helper) {
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.MIN_SPAWN_DELAY, -1), 200, "min_spawn_delay");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.MAX_SPAWN_DELAY, -1), 800, "max_spawn_delay");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.SPAWN_COUNT, -1), 4, "spawn_count");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.MAX_NEARBY_ENTITIES, -1), 6, "max_nearby_entities");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.SPAWN_RANGE, -1), 4, "spawn_range");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.REQUIRED_PLAYER_RANGE, -1), 128, "required_player_range");
        helper.assertValueEqual(Tunings.current().getInt(MobFarmTuning.FUEL_COST, -1), 1, "fuel_cost");
        helper.succeed();
    }

    @GameTest
    public void farmBlockAndRecipeAreRegistered(GameTestHelper helper) {
        helper.assertFalse(MobFarm.block() == Blocks.AIR, "block registered");
        helper.assertTrue(BuiltInRegistries.ITEM.getValue(MobFarm.id()) != Items.AIR, "item registered");
        helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream()
                .anyMatch(holder -> holder.id().identifier().equals(MobFarm.id())), "crafting recipe loaded");
        helper.succeed();
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static MobFarmBlockEntity placeFarm(GameTestHelper helper, ItemStack heart) {
        for (int x = 0; x < FLOOR_SIZE; x++) {
            for (int z = 0; z < FLOOR_SIZE; z++) {
                helper.setBlock(new BlockPos(x, 0, z), Blocks.STONE);
            }
        }
        helper.setBlock(FARM, MobFarm.block().defaultBlockState().setValue(MachineBlock.FACING, Direction.NORTH));
        MobFarmBlockEntity farm = helper.getBlockEntity(FARM, MobFarmBlockEntity.class);
        farm.setItem(MobFarmBlockEntity.FUEL, new ItemStack(Items.BLAZE_POWDER));
        farm.setItem(MobFarmBlockEntity.HEART, heart);
        return farm;
    }

    private static ItemStack heart(String customData) {
        ItemStack heart = new ItemStack(BuiltInRegistries.ITEM.getValue(SpawnerHeart.id()));
        try {
            CompoundTag tag = TagParser.parseCompoundFully(customData);
            heart.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        return heart;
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
