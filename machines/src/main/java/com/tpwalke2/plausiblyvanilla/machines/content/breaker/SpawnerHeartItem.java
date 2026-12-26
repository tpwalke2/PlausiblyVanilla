package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** The {@link SpawnerHeart}'s item: names its mob in the tooltip, which creative search also reads. */
final class SpawnerHeartItem extends Item {
    SpawnerHeartItem(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation") // vanilla's mark on the hook every item with its own tooltip line still overrides
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder,
                                TooltipFlag flag) {
        SpawnerHeart.mobTooltipLine(stack).ifPresent(builder);
    }
}
