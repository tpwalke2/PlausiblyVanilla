package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import com.tpwalke2.plausiblyvanilla.blocks.content.ContentCatalog;
import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import java.util.Arrays;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** English names of every block in the mod, quartz included, since a mod has one file per language. Each is its id in title case. */
final class BlockNames extends FabricLanguageProvider {
    BlockNames(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder translations) {
        ContentCatalog.blocks().forEach(block -> translations.add(
                BuiltInRegistries.BLOCK.getValue(Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, block.path())), titleCase(block.path())));
    }

    private static String titleCase(String path) {
        return Arrays.stream(path.split("_"))
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
}
