package io.github.tpwalke2.plausiblyvanilla.content;

import io.github.tpwalke2.plausiblyvanilla.content.blazepower.BlazePowerItems;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

/**
 * Everything the mod adds to the game, in one loader-neutral place. Features append their
 * declarations here as they land; the adapter loops over them.
 */
public final class ContentCatalog {
    private ContentCatalog() {}

    public static List<Declaration<Block>> blocks() {
        return List.of();
    }

    public static List<Declaration<Item>> items() {
        return List.of(BlazePowerItems.BLAZE_POWER_CORE);
    }
}
