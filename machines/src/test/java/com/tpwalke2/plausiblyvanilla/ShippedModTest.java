package com.tpwalke2.plausiblyvanilla;

import com.tpwalke2.plausiblyvanilla.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.ModChecks;

/** Runs the shared mod checks on this mod. */
class ShippedModTest extends ModChecks {
    ShippedModTest() {
        super(LayerRulesTest.ROOT, ModInfo.MOD_ID);
    }
}
