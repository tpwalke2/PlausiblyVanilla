package com.tpwalke2.plausiblyvanilla.brewing.gametest;

import com.tpwalke2.plausiblyvanilla.brewing.content.haste.SilverfishScale;
import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.GameTestPlayers;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Server game tests: Brewing's one advancement hangs off vanilla's brewing advancement and fires on obtaining a scale. */
public class AdvancementGameTest {
    private static final Identifier SCALE = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, SilverfishScale.PATH);
    private static final Identifier VANILLA_BREWING = Identifier.withDefaultNamespace("nether/brew_potion");

    @GameTest
    public void theOnlyAdvancementHangsOffVanillaBrewing(GameTestHelper helper) {
        List<Identifier> own = helper.getLevel().getServer().getAdvancements().getAllAdvancements().stream()
                .map(AdvancementHolder::id)
                .filter(id -> id.getNamespace().equals(ModInfo.MOD_ID))
                .toList();
        helper.assertValueEqual(own, List.of(SCALE), "Brewing advancements");
        var scale = advancement(helper).value();
        helper.assertValueEqual(scale.parent().orElseThrow(), VANILLA_BREWING, "parent");
        helper.assertTrue(helper.getLevel().getServer().getAdvancements().get(VANILLA_BREWING) != null, "the vanilla parent exists");
        helper.assertFalse(scale.display().orElseThrow().hidden(), "visible");
        helper.succeed();
    }

    @GameTest
    public void obtainingAScaleCompletesIt(GameTestHelper helper) {
        ServerPlayer player = GameTestPlayers.joined(helper);
        GameTestPlayers.obtain(player, new ItemStack(Items.IRON_NUGGET));
        helper.assertFalse(done(helper, player), "another item does not complete it");
        GameTestPlayers.obtain(player, new ItemStack(BuiltInRegistries.ITEM.getValue(SCALE)));
        helper.assertTrue(done(helper, player), "a Silverfish Scale completes it");
        helper.succeed();
    }

    private static boolean done(GameTestHelper helper, ServerPlayer player) {
        return player.getAdvancements().getOrStartProgress(advancement(helper)).isDone();
    }

    private static AdvancementHolder advancement(GameTestHelper helper) {
        AdvancementHolder holder = helper.getLevel().getServer().getAdvancements().get(SCALE);
        helper.assertTrue(holder != null, SCALE + " is loaded");
        return holder;
    }
}
