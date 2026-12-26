package com.tpwalke2.plausiblyvanilla.machines.fabric;

import com.tpwalke2.plausiblyvanilla.machines.content.CreativePlacements;
import com.tpwalke2.plausiblyvanilla.machines.content.TabPlacement;
import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import com.tpwalke2.plausiblyvanilla.machines.core.safety.Guard;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import org.slf4j.Logger;

/** Loops over content's creative-tab placements and adds each to its vanilla tab. */
final class CreativeTabRegistrar {
    private static final Logger LOG = ModInfo.logger();

    private CreativeTabRegistrar() {}

    static void register() {
        for (TabPlacement placement : CreativePlacements.all()) {
            CreativeModeTabEvents.modifyOutputEvent(placement.tab()).register(output ->
                    Guard.run(LOG, "Adding to creative tab " + placement.tab().identifier(), () ->
                            output.insertAfter(placement.anchor(), placement.stacks().apply(output.getContext().holders()))));
        }
    }
}
