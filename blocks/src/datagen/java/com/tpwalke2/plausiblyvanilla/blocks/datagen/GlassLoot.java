package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassTable;
import com.tpwalke2.plausiblyvanilla.blocks.content.glass.GlassVariant;
import java.util.concurrent.CompletableFuture;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

/** Drops: nothing without Silk Touch, as vanilla glass; a double slab gives both slabs back. */
final class GlassLoot extends FabricBlockLootSubProvider {
    GlassLoot(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        for (GlassVariant variant : GlassTable.VARIANTS) {
            Block block = variant.block();
            if (block instanceof SlabBlock) {
                add(block, slabWithSilkTouch(block));
            } else {
                dropWhenSilkTouch(block);
            }
        }
    }

    /** Vanilla has no slab that needs Silk Touch, so its two tables are combined here. */
    private LootTable.Builder slabWithSilkTouch(Block slab) {
        return LootTable.lootTable().withPool(LootPool.lootPool()
                .when(hasSilkTouch())
                .setRolls(ContextIntProviders.exactly(1))
                .add(LootItem.lootTableItem(slab).apply(SetItemCountFunction.setCount(ContextIntProviders.exactly(2))
                        .when(MatchBlock.blockMatches(blocks, slab,
                                StatePropertiesPredicate.Builder.properties().hasProperty(SlabBlock.TYPE, SlabType.DOUBLE))))));
    }
}
