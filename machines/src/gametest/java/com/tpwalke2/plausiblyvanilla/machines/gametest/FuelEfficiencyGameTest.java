package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.efficiency.FuelEfficiency;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinder;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinderBlockEntity;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

/**
 * Server game tests for Fuel Efficiency (ticket 08): the data enchantment, the surcharge it cuts on the
 * Ore Grinder (never below the 1-unit baseline) and the three loot sources. The cost math itself is
 * JUnit-tested in {@code FuelCostTest}.
 */
public class FuelEfficiencyGameTest {
    private static final BlockPos MACHINE = new BlockPos(2, 2, 2);
    private static final int ROLLS = 600;

    // ---- the enchantment ----------------------------------------------------------------------------

    @GameTest
    public void enchantmentIsDataDefinedWithWeightTwoAndThreeLevels(GameTestHelper helper) {
        Enchantment enchantment = holder(helper.getLevel()).value();
        helper.assertValueEqual(enchantment.definition().weight(), 2, "weight");
        helper.assertValueEqual(enchantment.getMaxLevel(), 3, "max level");
        helper.assertTrue(enchantment.exclusiveSet().size() == 0, "no exclusivity");
        helper.succeed();
    }

    @GameTest
    public void everyGrindingGearTierAcceptsIt(GameTestHelper helper) {
        Enchantment enchantment = holder(helper.getLevel()).value();
        for (GrindingTier tier : GrindingTier.values()) {
            helper.assertTrue(enchantment.isSupportedItem(gear(tier)), tier.id() + " gear accepts Fuel Efficiency");
        }
        helper.assertFalse(enchantment.isSupportedItem(new ItemStack(Items.DIAMOND_PICKAXE)), "a pickaxe is not a machine tool item");
        helper.succeed();
    }

    @GameTest
    public void tablesAndLibrariansCanOfferIt(GameTestHelper helper) {
        Holder<Enchantment> holder = holder(helper.getLevel());
        helper.assertTrue(holder.is(EnchantmentTags.IN_ENCHANTING_TABLE), "enchanting table");
        helper.assertTrue(holder.is(EnchantmentTags.TRADEABLE), "librarian trades");
        helper.assertFalse(holder.is(EnchantmentTags.ON_RANDOM_LOOT), "generic random loot stays vanilla-only");
        helper.succeed();
    }

    // ---- surcharge ----------------------------------------------------------------------------------

    @GameTest
    public void factorFallsTwentyFivePercentPerLevel(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        double[] expected = {1.0, 0.75, 0.5, 0.25};
        for (int i = 0; i < expected.length; i++) {
            double factor = FuelEfficiency.surchargeFactor(level, withFuelEfficiency(level, gear(GrindingTier.IRON), i));
            helper.assertTrue(Math.abs(factor - expected[i]) < 1e-6, "level " + i + " factor " + factor);
        }
        helper.succeed();
    }

    @GameTest(maxTicks = 150)
    public void fortuneSurchargeIsFullWithoutFuelEfficiency(GameTestHelper helper) {
        spends(helper, 3, 0, 4); // 1 baseline + 3 surcharge
    }

    @GameTest(maxTicks = 150)
    public void levelTwoCutsTheSurchargeToTwo(GameTestHelper helper) {
        spends(helper, 3, 2, 3); // 1 + ceil(3 x 0.5)
    }

    @GameTest(maxTicks = 150)
    public void levelThreeCutsTheSurchargeToOne(GameTestHelper helper) {
        spends(helper, 3, 3, 2); // 1 + ceil(3 x 0.25)
    }

    @GameTest(maxTicks = 150)
    public void costNeverDropsBelowTheBaseline(GameTestHelper helper) {
        spends(helper, 0, 3, 1); // no surcharge to cut: still the 1-unit baseline
    }

    private static void spends(GameTestHelper helper, int fortune, int fuelEfficiency, int expectedCost) {
        ServerLevel level = helper.getLevel();
        helper.setBlock(MACHINE, OreGrinder.block());
        OreGrinderBlockEntity machine = helper.getBlockEntity(MACHINE, OreGrinderBlockEntity.class);
        ItemStack gear = gear(GrindingTier.NETHERITE);
        if (fortune > 0) {
            enchant(level, gear, level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.FORTUNE), fortune);
        }
        withFuelEfficiency(level, gear, fuelEfficiency);
        machine.setItem(OreGrinderBlockEntity.FUEL, new ItemStack(Items.BLAZE_POWDER));
        machine.setItem(OreGrinderBlockEntity.INPUT, new ItemStack(Items.IRON_ORE));
        machine.setItem(OreGrinderBlockEntity.GEAR, gear);
        helper.succeedWhen(() -> {
            helper.assertTrue(!machine.getItem(OreGrinderBlockEntity.OUTPUT).isEmpty(), "grind finished");
            helper.assertValueEqual(machine.reserveUnits(), 20 - expectedCost, "Reserve spent " + expectedCost);
        });
    }

    // ---- loot sources -------------------------------------------------------------------------------

    @GameTest
    public void mineshaftChestsCanHoldAFuelEfficiencyBook(GameTestHelper helper) {
        helper.assertTrue(rollsBook(helper, "chests/abandoned_mineshaft", false), "mineshaft chest");
        helper.succeed();
    }

    @GameTest
    public void netherFortressChestsCanHoldAFuelEfficiencyBook(GameTestHelper helper) {
        helper.assertTrue(rollsBook(helper, "chests/nether_bridge", false), "nether fortress chest");
        helper.succeed();
    }

    @GameTest
    public void fishingTreasureCanHoldAFuelEfficiencyBook(GameTestHelper helper) {
        helper.assertTrue(rollsBook(helper, "gameplay/fishing/treasure", true), "fishing treasure");
        helper.succeed();
    }

    @GameTest
    public void otherChestsStayVanilla(GameTestHelper helper) {
        helper.assertFalse(rollsBook(helper, "chests/simple_dungeon", false), "dungeon chest has no injected book");
        helper.assertFalse(rollsBook(helper, "chests/stronghold_library", false), "stronghold library has no injected book");
        helper.succeed();
    }

    /** Rolls the vanilla table; true when a Fuel Efficiency book shows up. Throws on a level above II. */
    private static boolean rollsBook(GameTestHelper helper, String path, boolean fishing) {
        ServerLevel level = helper.getLevel();
        LootTable table = level.getServer().reloadableRegistries()
                .getLootTable(ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(path)));
        LootParams.Builder builder = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.ZERO);
        LootParams params = fishing
                ? builder.withParameter(LootContextParams.TOOL, new ItemStack(Items.FISHING_ROD)).create(LootContextParamSets.FISHING)
                : builder.create(LootContextParamSets.CHEST);
        Holder<Enchantment> holder = holder(level);
        boolean found = false;
        for (int i = 0; i < ROLLS; i++) {
            for (ItemStack drop : table.getRandomItems(params, level.getRandom())) {
                int bookLevel = drop.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).getLevel(holder);
                helper.assertTrue(bookLevel <= 2, "loot never carries Fuel Efficiency III, found " + bookLevel);
                found |= bookLevel > 0;
            }
        }
        return found;
    }

    // ---- helpers ------------------------------------------------------------------------------------

    private static Holder<Enchantment> holder(ServerLevel level) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(FuelEfficiency.ENCHANTMENT);
    }

    private static ItemStack gear(GrindingTier tier) {
        return new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, tier.itemPath())));
    }

    private static ItemStack withFuelEfficiency(ServerLevel level, ItemStack stack, int levelValue) {
        return levelValue > 0 ? enchant(level, stack, holder(level), levelValue) : stack;
    }

    private static ItemStack enchant(ServerLevel level, ItemStack stack, Holder<Enchantment> holder, int levelValue) {
        ItemEnchantments.Mutable all = new ItemEnchantments.Mutable(stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
        all.set(holder, levelValue);
        stack.set(DataComponents.ENCHANTMENTS, all.toImmutable());
        return stack;
    }
}
