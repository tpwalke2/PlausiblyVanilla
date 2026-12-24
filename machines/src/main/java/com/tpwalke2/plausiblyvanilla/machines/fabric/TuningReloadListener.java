package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.content.Tunings;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.safety.Guard;
import com.tpwalke2.plausiblyvanilla.machines.core.tuning.TuningCodec;
import com.tpwalke2.plausiblyvanilla.machines.core.tuning.TuningSet;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener.SharedState;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;

/**
 * Reads {@code data/plausiblyvanilla_machines/plausiblyvanilla_machines/tuning/<name>.json} on every data reload and
 * swaps the result into {@link Tunings}. Datapack registries are not used: they only load with the world.
 */
final class TuningReloadListener extends SimpleReloadListener<TuningSet> {
    static final String DIRECTORY = ModInfo.MOD_ID + "/tuning";
    private static final String SUFFIX = ".json";
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_TUNING);

    static void register() {
        Identifier id = Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, "tuning");
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(id, new TuningReloadListener());
    }

    @Override
    protected TuningSet prepare(SharedState state) {
        // A failure keeps the previous tuning rather than failing the whole /reload.
        return Guard.call(LOG, "Reading tuning files", () -> read(state), null);
    }

    @Override
    protected void apply(TuningSet prepared, SharedState state) {
        if (prepared == null) {
            return;
        }
        Guard.run(LOG, "Applying tuning", () -> {
            Tunings.replace(prepared);
            LOG.info("Tuning loaded");
        });
    }

    private static TuningSet read(SharedState state) {
        Map<Identifier, Resource> files = state.resourceManager().listResources(
                DIRECTORY, id -> id.getNamespace().equals(ModInfo.MOD_ID) && id.getPath().endsWith(SUFFIX));
        List<TuningSet> sets = new ArrayList<>();
        for (Map.Entry<Identifier, Resource> file : new java.util.TreeMap<>(files).entrySet()) { // sorted: deterministic merge
            String path = file.getKey().getPath();
            String name = path.substring(DIRECTORY.length() + 1, path.length() - SUFFIX.length());
            try {
                sets.add(TuningCodec.parse(name, file.getValue().readAllAsString(), LOG));
            } catch (IOException | RuntimeException e) {
                LOG.warn("Could not read tuning file {}: {}", file.getKey(), e.toString());
            }
        }
        return TuningSet.merge(sets);
    }
}
