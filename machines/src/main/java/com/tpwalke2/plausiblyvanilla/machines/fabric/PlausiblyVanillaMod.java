package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint. Registration failures propagate and stop the game at boot. */
public final class PlausiblyVanillaMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ContentRegistrar.registerAll();
        TuningReloadListener.register();
        LootInjection.register();
        CreativeTabRegistrar.register();
        ModInfo.logger().info("Loaded {}", ModInfo.MOD_ID);
    }
}
