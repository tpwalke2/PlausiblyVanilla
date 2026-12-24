package com.tpwalke2.plausiblyvanilla.machines.content.placer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;

/**
 * Block Placer screen, drawn on the vanilla four-row container background (vanilla GUI layout). The
 * furnace flame shows the Reserve; the arrow shows progress.
 */
public class BlockPlacerScreen extends AbstractContainerScreen<BlockPlacerMenu> {
    private static final Identifier BACKGROUND = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");
    private static final Identifier FLAME_SPRITE = Identifier.withDefaultNamespace("container/furnace/lit_progress");
    private static final Identifier ARROW_SPRITE = Identifier.withDefaultNamespace("container/furnace/burn_progress");
    private static final int BACKGROUND_TEXTURE_SIZE = 256;
    private static final int IMAGE_WIDTH = 176;
    private static final int ROW_HEIGHT = 18;
    private static final int IMAGE_HEIGHT = 114 + BlockPlacerMenu.ROWS * ROW_HEIGHT;
    private static final int TOP_BORDER = 17;
    private static final int INVENTORY_TEXTURE_V = 126;
    private static final int INVENTORY_HEIGHT = 96;
    private static final int FLAME_SIZE = 14;
    private static final int FLAME_X = BlockPlacerMenu.FUEL_X + 2;
    private static final int FLAME_Y = 38;
    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 16;
    private static final int ARROW_X = 32;
    private static final int ARROW_Y = 37;

    public BlockPlacerScreen(BlockPlacerMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, IMAGE_WIDTH, IMAGE_HEIGHT);
        inventoryLabelY = IMAGE_HEIGHT - 94;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        super.extractBackground(graphics);
        int containerHeight = BlockPlacerMenu.ROWS * ROW_HEIGHT + TOP_BORDER;
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos, topPos, 0F, 0F, imageWidth, containerHeight,
                BACKGROUND_TEXTURE_SIZE, BACKGROUND_TEXTURE_SIZE);
        graphics.blit(GuiPipeline.TEXTURED, BACKGROUND, leftPos, topPos + containerHeight, 0F, (float) INVENTORY_TEXTURE_V,
                imageWidth, INVENTORY_HEIGHT, BACKGROUND_TEXTURE_SIZE, BACKGROUND_TEXTURE_SIZE);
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
