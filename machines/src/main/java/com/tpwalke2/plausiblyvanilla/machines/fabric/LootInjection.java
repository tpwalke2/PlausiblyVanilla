package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.core.InjectPath;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.safety.Guard;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.NestedLootTable;
import org.slf4j.Logger;

/**
 * Generic loot injection: a table {@code <modid>:inject/<ns>/<path>} is appended to {@code <ns>:<path>}
 * as one extra pool. Holds no per-feature loot code; weights, conditions and items stay in JSON.
 *
 * <p>Loot tables load through the registry loader, where the lookup cannot say whether a table exists:
 * referencing a missing one aborts the whole reload. So inject tables are indexed up front from the data
 * of loaded mods, and only those are referenced. Inject tables shipped by a world datapack are therefore
 * not picked up; ship them in a mod.
 */
final class LootInjection {
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_LOOT);
    private static final String INJECT_DIR = "data/" + ModInfo.MOD_ID + "/loot_table/inject";
    private static final String SUFFIX = ".json";
    private static volatile Set<String> known = Set.of();

    private LootInjection() {}

    static void register() {
        known = Guard.call(LOG, "Indexing inject loot tables", LootInjection::index, Set.of());
        LOG.info("Found {} inject loot table(s)", known.size());
        LootTableEvents.MODIFY.register((key, builder, source, registries) ->
                Guard.run(LOG, "Loot injection for " + key.identifier(), () -> inject(key, builder, registries)));
    }

    /** Inject paths (as {@link InjectPath#of} yields them) shipped by any loaded mod. */
    private static Set<String> index() {
        Set<String> found = new HashSet<>();
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            mod.findPath(INJECT_DIR).ifPresent(root -> collect(root, found));
        }
        return Set.copyOf(found);
    }

    private static void collect(Path root, Set<String> found) {
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(f -> Files.isRegularFile(f) && f.getFileName().toString().endsWith(SUFFIX)).forEach(f -> {
                String relative = root.relativize(f).toString().replace('\\', '/');
                found.add(InjectPath.ofFile(relative.substring(0, relative.length() - SUFFIX.length())));
            });
        } catch (IOException e) {
            LOG.warn("Could not scan {}: {}", root, e.toString());
        }
    }

    private static void inject(ResourceKey<LootTable> key, LootTable.Builder builder, HolderLookup.Provider registries) {
        Identifier target = key.identifier();
        if (InjectPath.isInjectTable(target.getNamespace(), target.getPath())) {
            return;
        }
        String injectPath = InjectPath.of(target.getNamespace(), target.getPath());
        if (!known.contains(injectPath)) {
            return;
        }
        ResourceKey<LootTable> injectKey = ResourceKey.create(Registries.LOOT_TABLE,
                Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, injectPath));
        registries.lookup(Registries.LOOT_TABLE)
                .flatMap(lookup -> lookup.get(injectKey))
                .ifPresent(holder -> {
                    builder.pool(LootPool.lootPool().add(NestedLootTable.lootTableReference(holder)).build());
                    LOG.debug("Injected {} into {}", injectKey.identifier(), target);
                });
    }
}
