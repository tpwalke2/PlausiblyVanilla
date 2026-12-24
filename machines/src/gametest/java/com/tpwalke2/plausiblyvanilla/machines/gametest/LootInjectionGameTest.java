package com.tpwalke2.plausiblyvanilla.machines.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.phys.Vec3;

/** Server game test: generic loot injection appends {@code plausiblyvanilla_machines:inject/<ns>/<path>} pools. */
public class LootInjectionGameTest {
    @GameTest
    public void injectTableAddsItsPool(GameTestHelper helper) {
        helper.assertTrue(roll(helper, "chests/simple_dungeon"), "inject pool for simple_dungeon rolls its item");
        helper.succeed();
    }

    @GameTest
    public void missingInjectTableChangesNothing(GameTestHelper helper) {
        // No inject table ships for this vanilla table; its output must stay free of the injected item.
        helper.assertTrue(!roll(helper, "chests/spawn_bonus_chest"), "no injection without an inject table");
        helper.succeed();
    }

    private static boolean roll(GameTestHelper helper, String path) {
        var level = helper.getLevel();
        var key = ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace(path));
        LootTable table = level.getServer().reloadableRegistries().getLootTable(key);
        LootParams params = new LootParams.Builder(level)
                .withParameter(net.minecraft.world.level.storage.loot.parameters.LootContextParams.ORIGIN, Vec3.ZERO)
                .create(LootContextParamSets.CHEST);
        for (int i = 0; i < 20; i++) {
            if (table.getRandomItems(params).stream().anyMatch(s -> s.is(Items.NETHER_STAR))) {
                return true;
            }
        }
        return false;
    }
}
