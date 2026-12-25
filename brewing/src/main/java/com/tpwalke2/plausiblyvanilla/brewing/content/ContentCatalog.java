package com.tpwalke2.plausiblyvanilla.brewing.content;

import com.tpwalke2.plausiblyvanilla.brewing.content.haste.HastePotions;
import com.tpwalke2.plausiblyvanilla.brewing.content.haste.SilverfishScale;
import java.util.List;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;

/** Everything the mod adds to the game, in one loader-neutral place. The adapter loops over the declarations. */
public final class ContentCatalog {
    private ContentCatalog() {}

    public static List<Declaration<Item>> items() {
        return List.of(SilverfishScale.ITEM);
    }

    public static List<Declaration<Potion>> potions() {
        return HastePotions.ALL;
    }
}
