package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.SpawnerHeart;
import java.util.List;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;

/** Server game tests: the Spawner Heart's tooltip names its mob (#67). */
public class SpawnerHeartTooltipGameTest {
    @GameTest
    public void aHeartNamingOneMobShowsItsNameInGray(GameTestHelper helper) {
        List<Component> zombie = List.of(Component.translatable("entity.minecraft.zombie").withStyle(ChatFormatting.GRAY));
        assertLines(helper, "{SpawnData:{entity:{id:\"minecraft:zombie\"}}}", zombie);
        assertLines(helper, "{SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}}]}", zombie);
        assertLines(helper, "{SpawnData:{entity:{id:\"minecraft:zombie\"}},"
                + "SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:zombie\"}}}]}", zombie);
        // Registered, though no vanilla spawner holds it: the line is about what the Heart names.
        assertLines(helper, "{SpawnData:{entity:{id:\"minecraft:husk\"}}}",
                List.of(Component.translatable("entity.minecraft.husk").withStyle(ChatFormatting.GRAY)));
        helper.succeed();
    }

    @GameTest
    public void aHeartNamingNoneSeveralOrAnUnknownMobShowsNoLine(GameTestHelper helper) {
        assertLines(helper, "{}", List.of());
        assertLines(helper, "{SpawnData:{entity:{id:\"minecraft:zombie\"}},"
                + "SpawnPotentials:[{weight:1,data:{entity:{id:\"minecraft:skeleton\"}}}]}", List.of());
        assertLines(helper, "{SpawnData:{entity:{id:\"othermod:ghoul\"}}}", List.of());
        assertLines(helper, "{SpawnData:{entity:{id:\"not an id!\"}}}", List.of());
        assertLines(helper, "{SpawnData:\"zombie\",SpawnPotentials:7}", List.of());
        helper.succeed();
    }

    /** Asserts the tooltip lines below the name of a Heart holding {@code customData}. */
    private static void assertLines(GameTestHelper helper, String customData, List<Component> expected) {
        ItemStack heart = new ItemStack(BuiltInRegistries.ITEM.getValue(SpawnerHeart.id()));
        try {
            heart.set(DataComponents.CUSTOM_DATA, CustomData.of(TagParser.parseCompoundFully(customData)));
        } catch (CommandSyntaxException e) {
            throw new IllegalStateException(e);
        }
        List<Component> lines = heart.getTooltipLines(Item.TooltipContext.of(helper.getLevel()), null, TooltipFlag.NORMAL);
        helper.assertValueEqual(lines.subList(1, lines.size()), expected, "tooltip below the name for " + customData);
    }
}
