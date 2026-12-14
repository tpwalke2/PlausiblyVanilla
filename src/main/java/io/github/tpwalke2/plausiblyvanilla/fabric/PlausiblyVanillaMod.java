package io.github.tpwalke2.plausiblyvanilla.fabric;

import io.github.tpwalke2.plausiblyvanilla.core.ModInfo;
import net.fabricmc.api.ModInitializer;

/** Fabric entrypoint. Registration failures propagate and stop the game at boot. */
public final class PlausiblyVanillaMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ContentRegistrar.registerAll();
        ModInfo.logger().info("Loaded {}", ModInfo.MOD_ID);
    }
}
