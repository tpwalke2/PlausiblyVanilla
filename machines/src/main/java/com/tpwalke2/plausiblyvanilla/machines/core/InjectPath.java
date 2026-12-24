package com.tpwalke2.plausiblyvanilla.machines.core;

/** Naming rule for loot injection: table {@code <ns>:<path>} is extended by {@code <modid>:inject/<ns>/<path>}. */
public final class InjectPath {
    private static final String PREFIX = "inject/";

    private InjectPath() {}

    /** Path, inside the mod namespace, of the inject table for {@code <namespace>:<path>}. */
    public static String of(String namespace, String path) {
        return PREFIX + namespace + "/" + path;
    }

    /** Inject path for a file under the mod's {@code loot_table/inject} data directory, e.g. {@code minecraft/blocks/dirt}. */
    public static String ofFile(String relativeToInjectDir) {
        return PREFIX + relativeToInjectDir;
    }

    /** True for the mod's own inject tables, which must never be injected into themselves. */
    public static boolean isInjectTable(String namespace, String path) {
        return ModInfo.MOD_ID.equals(namespace) && path.startsWith(PREFIX);
    }
}
