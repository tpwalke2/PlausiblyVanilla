package com.tpwalke2.plausiblyvanilla.brewing.fabric;

import com.tpwalke2.plausiblyvanilla.brewing.content.ContentCatalog;
import com.tpwalke2.plausiblyvanilla.brewing.content.Declaration;
import com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Loops over content declarations and registers them. Any failure aborts startup. Differs from Machines' copy
 * on purpose: only the registries Brewing adds to.
 */
final class ContentRegistrar {
    private ContentRegistrar() {}

    static void registerAll() {
        register(BuiltInRegistries.ITEM, ContentCatalog.items());
        register(BuiltInRegistries.POTION, ContentCatalog.potions());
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
