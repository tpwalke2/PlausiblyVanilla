package com.tpwalke2.plausiblyvanilla.brewing.fabric;

import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint. Registration failures propagate and stop the game at boot. */
public final class PlausiblyVanillaMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ContentRegistrar.registerAll();
        LootInjection.register();
        CreativeTabRegistrar.register();
        ModInfo.logger().info("Loaded {}", ModInfo.MOD_ID);
    }
}
