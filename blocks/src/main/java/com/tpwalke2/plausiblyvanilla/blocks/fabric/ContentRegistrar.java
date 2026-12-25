package com.tpwalke2.plausiblyvanilla.blocks.fabric;

import com.tpwalke2.plausiblyvanilla.blocks.content.ContentCatalog;
import com.tpwalke2.plausiblyvanilla.blocks.content.Declaration;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * Loops over content declarations and registers them. Any failure aborts startup. Differs from the siblings'
 * copies on purpose: only the registries Blocks adds to.
 */
final class ContentRegistrar {
    private ContentRegistrar() {}

    static void registerAll() {
        register(BuiltInRegistries.BLOCK, ContentCatalog.blocks());
        register(BuiltInRegistries.ITEM, ContentCatalog.items());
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
