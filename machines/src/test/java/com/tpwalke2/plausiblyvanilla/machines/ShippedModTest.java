package com.tpwalke2.plausiblyvanilla.machines;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.testsupport.ModChecks;

/** Runs the shared mod checks on this mod. */
class ShippedModTest extends ModChecks {
    ShippedModTest() {
        super(LayerRulesTest.ROOT, ModInfo.MOD_ID);
    }
}
