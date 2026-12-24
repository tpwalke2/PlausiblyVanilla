package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.tpwalke2.plausiblyvanilla.machines.core.ModInfo;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * Rolls a grinding recipe's loot table with the gear's Fortune, as {@code docs/research/fortune-synthetic-tool.md}
 * lays out: the {@code block} parameter set ({@code ORIGIN}, {@code BLOCK_STATE}, {@code TOOL}), with a fresh
 * synthetic tool stack that carries Fortune only, never Silk Touch, so tables always take their Fortune branch.
 */
public final class GrindingLoot {
    private static final Logger LOG = ModInfo.logger(ModInfo.LOG_GRINDING);

    private GrindingLoot() {}

    /**
     * The drops for grinding one {@code input} at {@code machine} with {@code gear}. Empty (after an error
     * log) when the loot table cannot be found: that is a failure, distinct from a table that drops nothing.
     */
    public static Optional<List<ItemStack>> roll(ServerLevel level, BlockPos machine, GrindingRecipe recipe, ItemStack input,
                                                 ItemStack gear) {
        Optional<LootTable> table = level.getServer().reloadableRegistries().lookup().lookup(Registries.LOOT_TABLE)
                .flatMap(loot -> loot.get(recipe.lootTable()))
                .map(Holder.Reference::value);
        if (table.isEmpty()) {
            LOG.error("Grinding loot table {} not found; nothing was dropped (is the datapack missing it?)",
                    recipe.lootTable().identifier());
            return Optional.empty();
        }
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(machine))
                .withParameter(LootContextParams.BLOCK_STATE, blockStateOf(input))
                .withParameter(LootContextParams.TOOL, syntheticTool(level, gear))
                .create(LootContextParamSets.BLOCK);
        // Explicit random source: vanilla ore tables name a world-persisted sequence shared with player mining.
        return Optional.of(table.get().getRandomItems(params, level.getRandom()));
    }

    /** Fortune level of {@code gear}; 0 when the Fortune enchantment is not in the loaded datapacks. */
    public static int fortuneLevel(ServerLevel level, ItemStack gear) {
        return fortune(level).map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, gear)).orElse(0);
    }

    private static ItemStack syntheticTool(ServerLevel level, ItemStack gear) {
        ItemStack tool = new ItemStack(gear.getItem());
        int fortune = fortuneLevel(level, gear);
        if (fortune > 0) {
            // The holder must be the live registry instance: enchantment levels are compared by identity.
            ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
            fortune(level).ifPresent(holder -> enchantments.set(holder, fortune));
            tool.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
        }
        return tool;
    }

    private static Optional<Holder.Reference<Enchantment>> fortune(ServerLevel level) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(Enchantments.FORTUNE);
    }

    private static BlockState blockStateOf(ItemStack input) {
        return input.getItem() instanceof BlockItem blockItem ? blockItem.getBlock().defaultBlockState() : Blocks.AIR.defaultBlockState();
    }
}
