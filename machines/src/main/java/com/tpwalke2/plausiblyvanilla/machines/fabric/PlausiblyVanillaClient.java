package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreaker;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreakerMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.breaker.BlockBreakerScreen;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarm;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarmMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.farm.MobFarmScreen;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinder;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinderMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.grinder.OreGrinderScreen;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacer;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacerMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.placer.BlockPlacerScreen;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPress;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressMenu;
import com.tpwalke2.plausiblyvanilla.machines.content.press.ItemPressScreen;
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
