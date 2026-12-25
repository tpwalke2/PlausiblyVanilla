package com.tpwalke2.plausiblyvanilla.familytest;

import com.tpwalke2.plausiblyvanilla.brewing.content.haste.SilverfishScale;
import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/** Server game tests: each mod's own loot injection still works while its siblings inject too. */
public class FamilyLootInjectionGameTest {
    private static final BlockPos SPAWN = new BlockPos(2, 2, 2);
    /** A Looting level high enough to push the drop chance past 100%. */
    private static final int HUGE_LOOTING = 100;
    /** At 10% per chest, all of these miss with probability 0.9^300 (about 2e-14). */
    private static final int CHESTS = 300;

    @GameTest
    public void machinesInjectsFuelEfficiencyBooksIntoMineshaftChests(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var fuelEfficiency = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(FuelEfficiency.ENCHANTMENT);
        LootTable table = level.getServer().reloadableRegistries().getLootTable(BuiltInLootTables.ABANDONED_MINESHAFT);
        LootParams params = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO).create(LootContextParamSets.CHEST);
        int books = 0;
        for (int i = 0; i < CHESTS; i++) {
            for (ItemStack stack : table.getRandomItems(params)) {
                var stored = stack.get(DataComponents.STORED_ENCHANTMENTS);
                if (stored != null && stored.getLevel(fuelEfficiency) > 0) {
                    books++;
                }
            }
        }
        helper.assertTrue(books > 0, "Fuel Efficiency books in mineshaft chests");
        helper.succeed();
    }

    @GameTest
    public void brewingInjectsScalesIntoSilverfishDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING), HUGE_LOOTING);
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        Silverfish silverfish = helper.spawn(EntityTypes.SILVERFISH, SPAWN);
        silverfish.hurtServer(level, level.damageSources().playerAttack(player), silverfish.getMaxHealth() * 10);

        Item scale = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(Family.BREWING, SilverfishScale.PATH));
        int scales = helper.getEntities(EntityTypes.ITEM, SPAWN, 3.0).stream()
                .filter(entity -> entity.getItem().is(scale))
                .mapToInt(entity -> entity.getItem().getCount())
                .sum();
        helper.assertValueEqual(scales, 1, "Silverfish Scales from one silverfish");
        helper.succeed();
    }
}
