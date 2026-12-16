package io.github.tpwalke2.plausiblyvanilla.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod-wide constants. The single source for the mod id and logger names. */
public final class ModInfo {
    public static final String MOD_ID = "plausiblyvanilla";

    /** Logger areas: each is its own logger, {@code <MOD_ID>/<area>}, so admins can tune levels per area. */
    public static final String LOG_CONFIG = "config";
    public static final String LOG_TUNING = "tuning";
    public static final String LOG_LOOT = "loot";
    public static final String LOG_MACHINE = "machine";
    public static final String LOG_GRINDING = "grinding";
    public static final String LOG_PRESS = "press";

    private ModInfo() {}

    /** Logger named from {@link #MOD_ID}; pass the owning area, or null for the root logger. */
    public static Logger logger() {
        return logger(null);
    }

    public static Logger logger(String area) {
        return LoggerFactory.getLogger(area == null || area.isEmpty() ? MOD_ID : MOD_ID + "/" + area);
    }
}
