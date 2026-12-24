package com.tpwalke2.plausiblyvanilla.machines.content.press;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * The Item Press's 3x3 ghost grid: a non-consumed pattern, one item per cell (count 1), row by row. It
 * is a pattern, not storage: nothing drops from it when the block breaks, and it saves with the block so
 * it survives chunk unloads. Both the block entity and the client-side menu use it.
 */
public class GhostGrid extends SimpleContainer {
    public static final int SIZE = 9;
    public static final int WIDTH = 3;
    public static final int HEIGHT = 3;
    private static final String TAG_GHOSTS = "ghost_grid";

    private final @Nullable Runnable onChange;

    /** @param onChange called whenever a cell changes; the block entity marks itself dirty */
    public GhostGrid(@Nullable Runnable onChange) {
        super(SIZE);
        this.onChange = onChange;
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (onChange != null) {
            onChange.run();
        }
    }

    /** Cells in row order; {@code null} for an empty cell. */
    public List<ExactItem> pattern() {
        List<ExactItem> pattern = new ArrayList<>(SIZE);
        for (int i = 0; i < SIZE; i++) {
            ItemStack cell = getItem(i);
            pattern.add(cell.isEmpty() ? null : ExactItem.of(cell));
        }
        return pattern;
    }

    /** Whether {@code stack} is exactly one of the pattern's items. */
    public boolean accepts(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ExactItem key = ExactItem.of(stack);
        return pattern().stream().anyMatch(key::equals);
    }

    public void save(ValueOutput output) {
        ContainerHelper.saveAllItems(output.child(TAG_GHOSTS), getItems());
    }

    public void load(ValueInput input) {
        getItems().clear();
        ContainerHelper.loadAllItems(input.childOrEmpty(TAG_GHOSTS), getItems());
    }
}
