package io.github.tpwalke2.plausiblyvanilla.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod-wide constants. The single source for the mod id and logger names. */
public final class ModInfo {
    public static final String MOD_ID = "plausiblyvanilla";

    private ModInfo() {}

    /** Logger named from {@link #MOD_ID}; pass the owning area, or null for the root logger. */
    public static Logger logger() {
        return logger(null);
    }

    public static Logger logger(String area) {
        return LoggerFactory.getLogger(area == null || area.isEmpty() ? MOD_ID : MOD_ID + "/" + area);
    }
}
