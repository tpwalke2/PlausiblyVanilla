package com.tpwalke2.plausiblyvanilla.blocks.content;

import com.tpwalke2.plausiblyvanilla.blocks.content.quartz.QuartzDoors;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Everything the mod adds to the game, in one loader-neutral place. The adapter registers each list in the
 * order below, so an item may look up its block.
 */
public final class ContentCatalog {
    private ContentCatalog() {}

    public static List<Declaration<Block>> blocks() {
        return List.of(QuartzDoors.DOOR, QuartzDoors.TRAPDOOR);
    }

    public static List<Declaration<Item>> items() {
        return List.of(QuartzDoors.DOOR_ITEM, QuartzDoors.TRAPDOOR_ITEM);
    }
}
