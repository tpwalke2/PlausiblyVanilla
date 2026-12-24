package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.content.ContentCatalog;
import com.tpwalke2.plausiblyvanilla.machines.content.Declaration;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Loops over content declarations and registers them. Any failure aborts startup. */
final class ContentRegistrar {
    private ContentRegistrar() {}

    static void registerAll() {
        register(BuiltInRegistries.BLOCK, ContentCatalog.blocks());
        register(BuiltInRegistries.ITEM, ContentCatalog.items());
        register(BuiltInRegistries.BLOCK_ENTITY_TYPE, ContentCatalog.blockEntityTypes());
        register(BuiltInRegistries.MENU, ContentCatalog.menuTypes());
        register(BuiltInRegistries.RECIPE_TYPE, ContentCatalog.recipeTypes());
        register(BuiltInRegistries.RECIPE_SERIALIZER, ContentCatalog.recipeSerializers());
        register(BuiltInRegistries.POTION, ContentCatalog.potions());
        register(BuiltInRegistries.ENCHANTMENT_EFFECT_COMPONENT_TYPE, ContentCatalog.enchantmentEffectComponents());
    }

    private static <T> void register(Registry<T> registry, List<Declaration<T>> declarations) {
        for (Declaration<T> declaration : declarations) {
            Identifier id = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, declaration.path());
            try {
                Registry.register(registry, id, declaration.factory().apply(id));
            } catch (RuntimeException e) {
                // Fail fast: a half-loaded mod is worse than a crash at boot.
                throw new IllegalStateException("Failed to register " + id + " in " + registry.key(), e);
            }
        }
    }
}
