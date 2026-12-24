package com.tpwalke2.plausiblyvanilla.machines.content.breaker;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Block Breaker screen, drawn on the vanilla furnace background (vanilla GUI layout). The furnace flame
 * shows the Reserve; the arrow shows progress. The machine has no output, so the furnace's output frame
 * is painted over in the panel colour.
 */
public class BlockBreakerScreen extends AbstractContainerScreen<BlockBreakerMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final Identifier FLAME_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier ARROW_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final int BACKGROUND_TEXTURE_SIZE = 256;
    private static final int PANEL_COLOR = 0xFFC6C6C6;
    private static final int OUTPUT_FRAME_X = 111;
    private static final int OUTPUT_FRAME_Y = 30;
    private static final int OUTPUT_FRAME_SIZE = 28;
    private static final int FLAME_SIZE = 14;
    private static final int FLAME_X = 56;
    private static final int FLAME_Y = 36;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 16;
    private static final int ARROW_X = 79;
    private static final int ARROW_Y = 34;

    public BlockBreakerScreen(BlockBreakerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos, topPos, 0F, 0F, imageWidth, imageHeight,
                BACKGROUND_TEXTURE_SIZE, BACKGROUND_TEXTURE_SIZE);
        graphics.fill(leftPos + OUTPUT_FRAME_X, topPos + OUTPUT_FRAME_Y,
                leftPos + OUTPUT_FRAME_X + OUTPUT_FRAME_SIZE, topPos + OUTPUT_FRAME_Y + OUTPUT_FRAME_SIZE, PANEL_COLOR);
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
