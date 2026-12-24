package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.blazepower.BlazePowerItems;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;

/**
 * Server game tests for the advancement tree (ticket 16): every advancement loads, the unlock chain
 * blaze rod, Core, Machine, tool recipes fires, and the Spawner Heart advancement stays hidden until its trigger.
 */
public class AdvancementTreeGameTest {
    private static final List<String> TREE = List.of("blaze_power", "blaze_power_core", "ore_grinder", "ore_grinder_upgrade",
            "fuel_efficiency", "item_press", "block_breaker", "block_breaker_upgrade", "block_placer", "block_placer_upgrade",
            "mob_farm", "spawner_heart", "silverfish_scale");
    private static final String HIDDEN = "spawner_heart";
    private static final List<String> MACHINES = List.of("ore_grinder", "item_press", "block_breaker", "block_placer", "mob_farm");

    @GameTest
    public void everyAdvancementLoadsWithAVanillaRootedParent(GameTestHelper helper) {
        for (String name : TREE) {
            AdvancementHolder holder = advancement(helper, name);
            helper.assertTrue(holder.value().display().isPresent(), name + " has display text");
            helper.assertTrue(holder.value().parent().isPresent(), name + " hangs off a parent, never a new root tab");
        }
        helper.assertTrue(advancement(helper, "blaze_power").value().parent().orElseThrow().getNamespace().equals("minecraft"),
                "the entry advancement hangs off a vanilla tab");
        helper.succeed();
    }

    @GameTest
    public void onlyTheSpawnerHeartAdvancementIsHidden(GameTestHelper helper) {
        for (String name : TREE) {
            boolean hidden = advancement(helper, name).value().display().orElseThrow().hidden();
            helper.assertValueEqual(hidden, name.equals(HIDDEN), name + " hidden flag");
        }
        helper.succeed();
    }

    @GameTest
    public void everyRewardedRecipeExists(GameTestHelper helper) {
        for (String name : TREE) {
            for (ResourceKey<Recipe<?>> key : advancement(helper, name).value().rewards().recipes()) {
                helper.assertTrue(helper.getLevel().recipeAccess().getRecipes().stream().anyMatch(holder -> holder.id().equals(key)),
                        name + " rewards unknown recipe " + key.identifier());
            }
        }
        helper.succeed();
    }

    @GameTest
    public void theUnlockChainFiresFromBlazeRodToToolRecipes(GameTestHelper helper) {
        ServerPlayer player = joinedPlayer(helper);
        helper.assertTrue(!knows(player, "blaze_power_core"), "Core recipe starts locked");

        obtain(player, new ItemStack(Items.BLAZE_ROD));
        helper.assertTrue(done(helper, player, "blaze_power"), "a blaze rod grants Blaze Power");
        helper.assertTrue(knows(player, "blaze_power_core"), "a blaze rod unlocks the Core recipe");
        for (String machine : MACHINES) {
            helper.assertTrue(!knows(player, machine), machine + " recipe starts locked");
        }

        obtain(player, new ItemStack(item(BlazePowerItems.BLAZE_POWER_CORE_PATH)));
        for (String machine : MACHINES) {
            helper.assertTrue(knows(player, machine), "the Core unlocks the " + machine + " recipe");
        }
        helper.assertTrue(!knows(player, "grinding_gear_iron"), "tool recipes wait for their Machine");

        obtain(player, new ItemStack(item("ore_grinder")));
        helper.assertTrue(done(helper, player, "ore_grinder"), "the Ore Grinder advancement fires");
        helper.assertTrue(knows(player, "grinding_gear_iron"), "an Ore Grinder unlocks its Grinding Gear recipes");
        helper.assertTrue(!knows(player, "breaker_head_iron"), "other Machines' tool recipes stay locked");
        helper.succeed();
    }

    @GameTest
    public void theSpawnerHeartAdvancementStaysHiddenUntilAHeartIsObtained(GameTestHelper helper) {
        ServerPlayer player = joinedPlayer(helper);
        obtain(player, new ItemStack(Items.BLAZE_ROD));
        obtain(player, new ItemStack(item("block_breaker")));
        helper.assertTrue(!done(helper, player, HIDDEN), "unrelated progress does not reveal it");
        obtain(player, new ItemStack(BuiltInRegistries.ITEM.getValue(SpawnerHeart.id())));
        helper.assertTrue(done(helper, player, HIDDEN), "obtaining a Spawner Heart completes it");
        helper.succeed();
    }

    /** A mock server player whose advancement listeners are registered, as vanilla does when a player joins. */
    private static ServerPlayer joinedPlayer(GameTestHelper helper) {
        ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.SURVIVAL);
        // The mock player has no connection; vanilla builds this object on join, and it attaches itself to the player.
        new ServerGamePacketListenerImpl(helper.getLevel().getServer(), new Connection(PacketFlow.SERVERBOUND), player,
                CommonListenerCookie.createInitial(player.getGameProfile(), false));
        player.getAdvancements().reload(helper.getLevel().getServer().getAdvancements());
        return player;
    }

    @GameTest
    public void upgradeAndFuelEfficiencyTriggersCanBeEarned(GameTestHelper helper) {
        ServerPlayer player = joinedPlayer(helper);
        obtain(player, new ItemStack(item("grinding_gear_stone")));
        obtain(player, new ItemStack(item("breaker_head_stone")));
        obtain(player, new ItemStack(item("placer_arm_stone")));
        for (String name : List.of("ore_grinder_upgrade", "block_breaker_upgrade", "block_placer_upgrade")) {
            helper.assertTrue(done(helper, player, name), name + " fires on a stone-tier tool");
        }
        helper.assertTrue(!done(helper, player, "fuel_efficiency"), "fuel efficiency starts unearned");
        ItemStack book = new ItemStack(Items.ENCHANTED_BOOK);
        var enchantment = helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(ResourceKey.create(Registries.ENCHANTMENT, id("fuel_efficiency")));
        var builder = new net.minecraft.world.item.enchantment.ItemEnchantments.Mutable(net.minecraft.world.item.enchantment.ItemEnchantments.EMPTY);
        builder.set(enchantment, 1);
        book.set(net.minecraft.core.component.DataComponents.STORED_ENCHANTMENTS, builder.toImmutable());
        obtain(player, book);
        helper.assertTrue(done(helper, player, "fuel_efficiency"), "a Fuel Efficiency book completes it");
        helper.succeed();
    }

    private static void obtain(ServerPlayer player, ItemStack stack) {
        ItemStack held = stack.copy();
        player.getInventory().add(held);
        CriteriaTriggers.INVENTORY_CHANGED.trigger(player, player.getInventory(), stack);
    }

    private static AdvancementHolder advancement(GameTestHelper helper, String name) {
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(id(name));
        helper.assertTrue(holder != null, "advancement " + name + " is loaded");
        return holder;
    }

    private static boolean done(GameTestHelper helper, ServerPlayer player, String name) {
        return player.getAdvancements().getOrStartProgress(advancement(helper, name)).isDone();
    }

    private static boolean knows(ServerPlayer player, String recipePath) {
        return player.getRecipeBook().contains(ResourceKey.create(Registries.RECIPE, id(recipePath)));
    }

    private static Item item(String path) {
        return BuiltInRegistries.ITEM.getValue(id(path));
    }

    private static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path);
    }
}
