package com.tpwalke2.plausiblyvanilla.blocks.datagen;

import com.tpwalke2.plausiblyvanilla.blocks.core.ModInfo;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/**
 * Writes every glass block's JSON from {@code GlassTable}, and the names of all blocks, to {@code src/main/generated}.
 * Never shipped. Run {@code ./gradlew :blocks:runDatagen} and commit the result; the build fails when it is stale.
 */
public final class BlocksDataGenerator implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(GlassModels::new);
        pack.addProvider(GlassLoot::new);
        pack.addProvider(GlassRecipes::new);
        GlassTags.Blocks blockTags = pack.addProvider(GlassTags.Blocks::new);
        pack.addProvider((output, registries) -> new GlassTags.Items(output, registries, blockTags));
        pack.addProvider(BlockNames::new);
    }

    /** Files belong to the mod, not to this generator. */
    @Override
    public String getEffectiveModId() {
        return ModInfo.MOD_ID;
    }
}
