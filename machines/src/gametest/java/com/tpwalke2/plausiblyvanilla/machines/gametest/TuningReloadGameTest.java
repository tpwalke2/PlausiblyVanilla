package com.tpwalke2.plausiblyvanilla.machines.gametest;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.core.tuning.TuningSet;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;

/** Server game test: {@code /reload} re-reads datapack tuning at runtime. */
public class TuningReloadGameTest {
    @GameTest(maxTicks = 400)
    public void reloadAppliesTuning(GameTestHelper helper) {
        helper.assertTrue(Tunings.current().getInt("gametest.marker", -1) == 42, "tuning from the datapack is loaded at boot");

        // Wipe live tuning, then prove /reload restores it from the datapack.
        Tunings.replace(TuningSet.EMPTY);
        helper.assertTrue(Tunings.current().getInt("gametest.marker", -1) == -1, "tuning was cleared");

        MinecraftServer server = helper.getLevel().getServer();
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), "reload");

        helper.succeedWhen(() -> {
            helper.assertTrue(Tunings.current().getInt("gametest.marker", -1) == 42, "tuning restored by /reload");
            helper.assertTrue(Tunings.current().getInt("gametest.nested.value", -1) == 7, "nested tuning restored");
        });
    }
}
