package com.tpwalke2.plausiblyvanilla.blocks.fabric;

import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint. Registration failures propagate and stop the game at boot. */
public final class PlausiblyVanillaMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ContentRegistrar.registerAll();
        CreativeTabRegistrar.register();
        ModInfo.logger().info("Loaded {}", ModInfo.MOD_ID);
    }
}
