package com.tpwalke2.plausiblyvanilla.testsupport;

import java.util.List;
import net.fabricmc.loader.api.FabricLoader;

/** Finds other mods of the family in the running game. A mod's own game-test server must hold none. */
public final class Siblings {
    private static final String FAMILY_PREFIX = "plausiblyvanilla_";

    private Siblings() {}

    /** Ids of loaded family mods other than {@code modId} and its test mod, sorted. */
    public static List<String> loaded(String modId) {
        return FabricLoader.getInstance().getAllMods().stream()
                .map(mod -> mod.getMetadata().getId())
                .filter(id -> id.startsWith(FAMILY_PREFIX))
                .filter(id -> !id.equals(modId) && !id.equals(modId + ModChecks.TEST_MOD_SUFFIX))
                .sorted()
                .toList();
    }
}
