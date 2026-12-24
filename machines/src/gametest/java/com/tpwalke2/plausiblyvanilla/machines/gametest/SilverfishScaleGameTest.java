package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.google.gson.JsonParser;
import com.tpwalke2.plausiblyvanilla.machines.content.haste.HastePotions;
import com.tpwalke2.plausiblyvanilla.machines.content.haste.SilverfishScale;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.io.IOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Silverfish;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.BrewingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;

/**
 * Server game tests for the Silverfish Scale and the Haste / Mining Fatigue brew paths (ticket 15): the
 * scale drops on a player kill only, Looting scales the chance, and every brew path yields the expected
 * potion with the expected effect and duration.
 */
public class SilverfishScaleGameTest {
    private static final BlockPos SPAWN = new BlockPos(2, 2, 2);
    private static final int KILLS = 100;
    /** A Looting level high enough to push the chance past 100%, so scaling shows up deterministically. */
    private static final int HUGE_LOOTING = 100;

    // ---- names ---------------------------------------------------------------------------------------

    /** Vanilla builds these keys at runtime from the potion's name, so the static asset check cannot see them. */
    @GameTest
    public void everyPotionItemHasATranslatedName(GameTestHelper helper) throws IOException {
        Set<String> translated = JsonParser.parseString(Files.readString(FabricLoader.getInstance().getModContainer(ModInfo.MOD_ID).orElseThrow()
                .findPath("assets/" + ModInfo.MOD_ID + "/lang/en_us.json").orElseThrow())).getAsJsonObject().keySet();
        for (var declaration : HastePotions.ALL) {
            Holder<Potion> potion = BuiltInRegistries.POTION.get(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, declaration.path())).orElseThrow();
            for (Item item : List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION, Items.TIPPED_ARROW)) {
                TranslatableContents name = (TranslatableContents) PotionContents.createItemStack(item, potion).getHoverName().getContents();
                helper.assertTrue(translated.contains(name.getKey()), "missing translation " + name.getKey());
            }
        }
        helper.succeed();
    }

    // ---- the drop -----------------------------------------------------------------------------------

    @GameTest
    public void aPlayerKillDropsScales(GameTestHelper helper) {
        // 100 kills at 15% miss every time with probability 0.85^100 (about 1e-7).
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        kill(helper, KILLS, level -> level.damageSources().playerAttack(player));
        helper.assertTrue(scales(helper) > 0, "silverfish killed by a player drop Silverfish Scales");
        helper.assertTrue(scales(helper) < KILLS, "the drop is a chance, not a certainty");
        helper.succeed();
    }

    @GameTest
    public void anEnvironmentKillDropsNothing(GameTestHelper helper) {
        kill(helper, KILLS, level -> level.damageSources().genericKill());
        helper.assertValueEqual(scales(helper), 0, "scales from environment kills");
        helper.succeed();
    }

    @GameTest
    public void lootingRaisesTheChance(GameTestHelper helper) {
        Player player = helper.makeMockPlayer(GameType.SURVIVAL);
        ItemStack sword = new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(helper.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING),
                HUGE_LOOTING);
        player.setItemInHand(InteractionHand.MAIN_HAND, sword);
        kill(helper, 20, level -> level.damageSources().playerAttack(player));
        helper.assertValueEqual(scales(helper), 20, "scales with a Looting level that pushes the chance past 100%");
        helper.succeed();
    }

    private static void kill(GameTestHelper helper, int count, Function<ServerLevel, DamageSource> source) {
        ServerLevel level = helper.getLevel();
        for (int i = 0; i < count; i++) {
            Silverfish silverfish = helper.spawn(EntityTypes.SILVERFISH, SPAWN);
            silverfish.hurtServer(level, source.apply(level), silverfish.getMaxHealth() * 10);
        }
    }

    private static int scales(GameTestHelper helper) {
        return helper.getEntities(EntityTypes.ITEM, SPAWN, 3.0).stream()
                .map(ItemEntity::getItem)
                .filter(s -> s.is(scale()))
                .mapToInt(ItemStack::getCount)
                .sum();
    }

    private static Item scale() {
        return BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, SilverfishScale.PATH));
    }

    // ---- potions and brew paths --------------------------------------------------------------------

    @GameTest
    public void potionsCarryTheSpecifiedEffectsAndDurations(GameTestHelper helper) {
        expect(helper, HastePotions.HASTE_PATH, MobEffects.HASTE, 3 * 60 * 20, 0);
        expect(helper, HastePotions.LONG_HASTE_PATH, MobEffects.HASTE, 8 * 60 * 20, 0);
        expect(helper, HastePotions.STRONG_HASTE_PATH, MobEffects.HASTE, 90 * 20, 1);
        expect(helper, HastePotions.MINING_FATIGUE_PATH, MobEffects.MINING_FATIGUE, 90 * 20, 0);
        expect(helper, HastePotions.LONG_MINING_FATIGUE_PATH, MobEffects.MINING_FATIGUE, 4 * 60 * 20, 0);
        helper.succeed();
    }

    @GameTest
    public void awkwardPlusScaleBrewsHaste(GameTestHelper helper) {
        for (Item form : forms()) {
            helper.assertTrue(brew(helper, form, Potions.AWKWARD, scale()).contains(form, HastePotions.HASTE_PATH),
                    "awkward + scale in " + form);
        }
        helper.succeed();
    }

    @GameTest
    public void redstoneExtendsAndGlowstoneAmplifiesHaste(GameTestHelper helper) {
        for (Item form : forms()) {
            helper.assertTrue(brew(helper, form, potion(HastePotions.HASTE_PATH), Items.REDSTONE).contains(form, HastePotions.LONG_HASTE_PATH),
                    "Haste + redstone in " + form);
            helper.assertTrue(brew(helper, form, potion(HastePotions.HASTE_PATH), Items.GLOWSTONE_DUST).contains(form, HastePotions.STRONG_HASTE_PATH),
                    "Haste + glowstone in " + form);
        }
        helper.succeed();
    }

    @GameTest
    public void fermentedSpiderEyeCorruptsHasteIntoMiningFatigueWithNoTierTwo(GameTestHelper helper) {
        for (Item form : forms()) {
            helper.assertTrue(brew(helper, form, potion(HastePotions.HASTE_PATH), Items.FERMENTED_SPIDER_EYE)
                    .contains(form, HastePotions.MINING_FATIGUE_PATH), "Haste -> Mining Fatigue in " + form);
            helper.assertTrue(brew(helper, form, potion(HastePotions.LONG_HASTE_PATH), Items.FERMENTED_SPIDER_EYE)
                    .contains(form, HastePotions.LONG_MINING_FATIGUE_PATH), "long Haste -> long Mining Fatigue in " + form);
            helper.assertTrue(brew(helper, form, potion(HastePotions.STRONG_HASTE_PATH), Items.FERMENTED_SPIDER_EYE)
                    .contains(form, HastePotions.MINING_FATIGUE_PATH), "Haste II -> plain Mining Fatigue in " + form);
            helper.assertTrue(brew(helper, form, potion(HastePotions.MINING_FATIGUE_PATH), Items.GLOWSTONE_DUST).isEmpty(),
                    "Mining Fatigue has no tier II in " + form);
        }
        helper.succeed();
    }

    @GameTest
    public void gunpowderAndDragonBreathMakeSplashAndLingering(GameTestHelper helper) {
        List<String> all = List.of(HastePotions.HASTE_PATH, HastePotions.LONG_HASTE_PATH, HastePotions.STRONG_HASTE_PATH,
                HastePotions.MINING_FATIGUE_PATH, HastePotions.LONG_MINING_FATIGUE_PATH);
        for (String path : all) {
            helper.assertTrue(brew(helper, Items.POTION, potion(path), Items.GUNPOWDER).contains(Items.SPLASH_POTION, path),
                    path + " + gunpowder");
            helper.assertTrue(brew(helper, Items.SPLASH_POTION, potion(path), Items.DRAGON_BREATH).contains(Items.LINGERING_POTION, path),
                    path + " + dragon's breath");
        }
        helper.succeed();
    }

    @GameTest
    public void theBrewPathChainsFromAwkwardToLongMiningFatigue(GameTestHelper helper) {
        Brewed haste = brew(helper, Items.POTION, Potions.AWKWARD, scale());
        Brewed longHaste = brew(helper, Items.POTION, haste.potion(), Items.REDSTONE);
        Brewed fatigue = brew(helper, Items.POTION, longHaste.potion(), Items.FERMENTED_SPIDER_EYE);
        helper.assertTrue(fatigue.contains(Items.POTION, HastePotions.LONG_MINING_FATIGUE_PATH), "chain ends in long Mining Fatigue");
        helper.succeed();
    }

    private static List<Item> forms() {
        return List.of(Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);
    }

    private static Holder<Potion> potion(String path) {
        return BuiltInRegistries.POTION.get(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, path)).orElseThrow();
    }

    private static void expect(GameTestHelper helper, String path, Holder<MobEffect> effect,
            int ticks, int amplifier) {
        List<MobEffectInstance> effects = potion(path).value().getEffects();
        helper.assertValueEqual(effects.size(), 1, path + " effect count");
        MobEffectInstance instance = effects.get(0);
        helper.assertTrue(instance.getEffect().equals(effect), path + " effect");
        helper.assertValueEqual(instance.getDuration(), ticks, path + " duration");
        helper.assertValueEqual(instance.getAmplifier(), amplifier, path + " amplifier");
    }

    /** One brewing-stand step through the real brewing recipes: the result, or empty when no recipe matches. */
    private static Brewed brew(GameTestHelper helper, Item form, Holder<Potion> potion, Item reagent) {
        ServerLevel level = helper.getLevel();
        ItemStack input = PotionContents.createItemStack(form, potion);
        var recipe = level.recipeAccess().getRecipeFor(RecipeType.BREWING, new BrewingInput(input, new ItemStack(reagent)), level);
        return new Brewed(recipe.map(r -> r.value().assemble(new BrewingInput(input, new ItemStack(reagent)))).orElse(ItemStack.EMPTY));
    }

    private record Brewed(ItemStack stack) {
        boolean isEmpty() {
            return stack.isEmpty();
        }

        boolean contains(Item form, String path) {
            PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
            return stack.is(form) && contents != null && contents.is(SilverfishScaleGameTest.potion(path));
        }

        Holder<Potion> potion() {
            return stack.get(DataComponents.POTION_CONTENTS).potion().orElseThrow();
        }
    }
}
