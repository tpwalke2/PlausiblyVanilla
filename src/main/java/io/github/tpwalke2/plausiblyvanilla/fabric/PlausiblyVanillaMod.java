package io.github.tpwalke2.plausiblyvanilla.fabric;

import io.github.tpwalke2.plausiblyvanilla.core.ModInfo;
import io.github.tpwalke2.plausiblyvanilla.core.config.ConfigLoader;
import io.github.tpwalke2.plausiblyvanilla.core.config.ModConfig;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric entrypoint. Registration failures propagate and stop the game at boot. */
public final class PlausiblyVanillaMod implements ModInitializer {
    private static volatile ModConfig config = ModConfig.defaults();

    /** The loaded config; defaults until {@link #onInitialize()} has run. */
    public static ModConfig config() {
        return config;
    }

    @Override
    public void onInitialize() {
        // ConfigLoader never throws: bad files fall back to defaults with a log line.
        config = new ConfigLoader(FabricLoader.getInstance().getConfigDir(), ModInfo.logger(ModInfo.LOG_CONFIG)).load();
        ContentRegistrar.registerAll();
        TuningReloadListener.register();
        LootInjection.register();
        ModInfo.logger().info("Loaded {}", ModInfo.MOD_ID);
    }
}
