package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Ore Grinder screen, drawn on the vanilla furnace background (vanilla GUI layout). The furnace flame
 * shows the Reserve like a brewing stand's fuel gauge; the arrow shows progress; the gear slot to the left
 * has no art on the furnace texture, so it gets the vanilla slot sprite.
 */
public class OreGrinderScreen extends AbstractContainerScreen<OreGrinderMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Identifier FLAME_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier ARROW_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int BACKGROUND_TEXTURE_SIZE = 256;
    private static final int SLOT_SIZE = 18;
    private static final int FLAME_SIZE = 14;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 36;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 16;
    private static final int ARROW_X = 79;
    private static final int ARROW_Y = 34;

    public OreGrinderScreen(OreGrinderMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos, topPos, 0F, 0F, imageWidth, imageHeight,
                BACKGROUND_TEXTURE_SIZE, BACKGROUND_TEXTURE_SIZE);
        graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_SPRITE, SLOT_SIZE, SLOT_SIZE, 0, 0,
                leftPos + OreGrinderMenu.GEAR_X - 1, topPos + OreGrinderMenu.GEAR_Y - 1, SLOT_SIZE, SLOT_SIZE);
        int flame = Mth.ceil(menu.reserveFraction() * (FLAME_SIZE - 1));
        if (menu.reserveFraction() > 0F) {
            flame++;
            graphics.blitSprite(GuiPipeline.TEXTURED, FLAME_SPRITE, FLAME_SIZE, FLAME_SIZE, 0, FLAME_SIZE - flame,
                    leftPos + FLAME_X, topPos + FLAME_Y + FLAME_SIZE - flame, FLAME_SIZE, flame);
        }
        int arrow = Mth.ceil(menu.progressFraction() * ARROW_WIDTH);
        if (arrow > 0) {
            graphics.blitSprite(GuiPipeline.TEXTURED, ARROW_SPRITE, ARROW_WIDTH, ARROW_HEIGHT, 0, 0,
                    leftPos + ARROW_X, topPos + ARROW_Y, arrow, ARROW_HEIGHT);
        }
    }
}
