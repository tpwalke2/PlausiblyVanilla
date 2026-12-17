package io.github.tpwalke2.plausiblyvanilla.fabric;

import io.github.tpwalke2.plausiblyvanilla.content.breaker.BlockBreaker;
import io.github.tpwalke2.plausiblyvanilla.content.breaker.BlockBreakerMenu;
import io.github.tpwalke2.plausiblyvanilla.content.breaker.BlockBreakerScreen;
import io.github.tpwalke2.plausiblyvanilla.content.farm.MobFarm;
import io.github.tpwalke2.plausiblyvanilla.content.farm.MobFarmMenu;
import io.github.tpwalke2.plausiblyvanilla.content.farm.MobFarmScreen;
import io.github.tpwalke2.plausiblyvanilla.content.grinder.OreGrinder;
import io.github.tpwalke2.plausiblyvanilla.content.grinder.OreGrinderMenu;
import io.github.tpwalke2.plausiblyvanilla.content.grinder.OreGrinderScreen;
import io.github.tpwalke2.plausiblyvanilla.content.placer.BlockPlacer;
import io.github.tpwalke2.plausiblyvanilla.content.placer.BlockPlacerMenu;
import io.github.tpwalke2.plausiblyvanilla.content.placer.BlockPlacerScreen;
import io.github.tpwalke2.plausiblyvanilla.content.press.ItemPress;
import io.github.tpwalke2.plausiblyvanilla.content.press.ItemPressMenu;
import io.github.tpwalke2.plausiblyvanilla.content.press.ItemPressScreen;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;

/** Fabric client entrypoint: binds each menu type to its screen. A failure stops the client at boot. */
public final class PlausiblyVanillaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Vanilla keeps screens in a registry keyed by menu type id (MenuScreens.register is private).
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, OreGrinder.id()),
                (MenuScreens.ScreenConstructor<OreGrinderMenu, OreGrinderScreen>) OreGrinderScreen::new);
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, ItemPress.id()),
                (MenuScreens.ScreenConstructor<ItemPressMenu, ItemPressScreen>) ItemPressScreen::new);
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, BlockBreaker.id()),
                (MenuScreens.ScreenConstructor<BlockBreakerMenu, BlockBreakerScreen>) BlockBreakerScreen::new);
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, BlockPlacer.id()),
                (MenuScreens.ScreenConstructor<BlockPlacerMenu, BlockPlacerScreen>) BlockPlacerScreen::new);
        Registry.register(BuiltInClientRegistries.MENU_SCREEN,
                ResourceKey.create(ClientRegistries.MENU_SCREEN, MobFarm.id()),
                (MenuScreens.ScreenConstructor<MobFarmMenu, MobFarmScreen>) MobFarmScreen::new);
    }
}
