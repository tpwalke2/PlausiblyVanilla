package com.tpwalke2.plausiblyvanilla.blocks.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Mod-wide constants. The single source for the mod id and logger names. */
public final class ModInfo {
    public static final String MOD_ID = "plausiblyvanilla_blocks";

    /**
     * Logger area: its own logger, {@code <MOD_ID>/<area>}, so admins can tune levels per area.
     * Differs from the siblings' copies on purpose: only the area Blocks logs to.
     */
    public static final String LOG_DOOR = "door";

    private ModInfo() {}

    /** Logger named from {@link #MOD_ID}; pass the owning area, or null for the root logger. */
    public static Logger logger() {
        return logger(null);
    }

    public static Logger logger(String area) {
        return LoggerFactory.getLogger(area == null || area.isEmpty() ? MOD_ID : MOD_ID + "/" + area);
    }
}
