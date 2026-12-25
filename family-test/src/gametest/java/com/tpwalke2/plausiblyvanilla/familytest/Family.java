package com.tpwalke2.plausiblyvanilla.familytest;

import com.tpwalke2.plausiblyvanilla.testsupport.Siblings;
import java.util.List;

/** The mods this server holds. The build puts every shipped mod on it. */
final class Family {
    static final String MACHINES = com.tpwalke2.plausiblyvanilla.machines.core.ModInfo.MOD_ID;
    static final String BREWING = com.tpwalke2.plausiblyvanilla.brewing.core.ModInfo.MOD_ID;
    static final String BLOCKS = com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo.MOD_ID;
    static final String TEST_MOD_ID = "plausiblyvanilla_family-test";

    private Family() {}

    /** Ids of every shipped mod loaded, sorted. */
    static List<String> mods() {
        return Siblings.loaded(TEST_MOD_ID);
    }
}
