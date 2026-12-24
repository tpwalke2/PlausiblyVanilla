package com.tpwalke2.plausiblyvanilla.testsupport;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Finds recipes, loot tables and advancements a mod ships that the running server does not hold. A bad type or
 * item id already fails server start. Vanilla ignores a file in a pre-1.21 plural folder and only logs one with an
 * invalid name. A folder name with any other typo is not recognised here.
 */
public final class LoadCheck {
    private static final String DATA_DIR = "data";
    private static final List<Kind<?>> KINDS = List.of(
            new Kind<Recipe<?>>(Registries.RECIPE),
            new Kind<LootTable>(Registries.LOOT_TABLE),
            new Kind<Advancement>(Registries.ADVANCEMENT));

    private LoadCheck() {}

    /** Shipped files the server does not hold, sorted, as paths from the mod's root. */
    public static List<String> missing(MinecraftServer server, String modId) {
        HolderLookup.Provider loaded = server.reloadableRegistries().lookup();
        int checked = 0;
        List<String> missing = new ArrayList<>();
        for (Path root : FabricLoader.getInstance().getModContainer(modId).orElseThrow().getRootPaths()) {
            for (String file : jsonUnder(root.resolve(DATA_DIR))) {
                int slash = file.indexOf('/');
                String namespace = file.substring(0, slash);
                String path = file.substring(slash + 1);
                for (Kind<?> kind : KINDS) {
                    if (kind.claims(path)) {
                        checked++;
                        if (!kind.isLoaded(loaded, namespace, path)) {
                            missing.add(DATA_DIR + "/" + file);
                        }
                    }
                }
            }
        }
        if (checked == 0) {
            throw new IllegalStateException(modId + " ships no recipe, loot table or advancement; is the mod id right?");
        }
        return missing.stream().sorted().toList();
    }

    /** Files as {@code <namespace>/<path>}. */
    private static List<String> jsonUnder(Path data) {
        return JsonFiles.under(data, JsonFiles.SUFFIX).stream()
                .map(file -> JsonFiles.relative(data, file))
                .filter(file -> file.indexOf('/') > 0)
                .toList();
    }

    private record Kind<T>(ResourceKey<Registry<T>> registry) {
        private String folder() {
            return Registries.elementsDirPath(registry) + "/";
        }

        /** Folder names were plural before 1.21; a file there is meant for this registry but never read. */
        private String pluralFolder() {
            return Registries.elementsDirPath(registry) + "s/";
        }

        boolean claims(String path) {
            return path.startsWith(folder()) || path.startsWith(pluralFolder());
        }

        boolean isLoaded(HolderLookup.Provider loaded, String namespace, String path) {
            if (!path.startsWith(folder())) {
                return false;
            }
            Identifier id = Identifier.tryBuild(namespace, path.substring(folder().length(), path.length() - JsonFiles.SUFFIX.length()));
            return id != null && loaded.lookupOrThrow(registry).get(ResourceKey.create(registry, id)).isPresent();
        }
    }
}
