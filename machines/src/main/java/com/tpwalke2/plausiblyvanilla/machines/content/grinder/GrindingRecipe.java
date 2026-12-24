package com.tpwalke2.plausiblyvanilla.machines.content.grinder;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.tpwalke2.plausiblyvanilla.machines.core.gear.GrindingTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Ore Grinder recipe {@code plausiblyvanilla_machines:grinding}: one {@code ingredient} (item, list or tag),
 * the {@code min_tier} of Grinding gear needed, and the {@code loot_table} the result is rolled from
 * (Fortune comes from the gear). Output is random, so it is never assembled as a fixed stack and the
 * recipe never shows in the recipe book.
 */
public record GrindingRecipe(Ingredient ingredient, GrindingTier minTier, ResourceKey<LootTable> lootTable)
        implements Recipe<SingleRecipeInput> {
    public static final String PATH = "grinding";

    private static final String FIELD_INGREDIENT = "ingredient";
    private static final String FIELD_MIN_TIER = "min_tier";
    private static final String FIELD_LOOT_TABLE = "loot_table";
    private static final String NO_GROUP = "";

    public static final RecipeType<GrindingRecipe> TYPE = new RecipeType<>() {
        @Override
        public String toString() {
            return PATH;
        }
    };

    private static final Codec<GrindingTier> TIER_CODEC = Codec.STRING.comapFlatMap(
            id -> GrindingTier.byId(id).map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "Unknown grinding tier '" + id + "'")),
            GrindingTier::id);

    private static final MapCodec<GrindingRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC.fieldOf(FIELD_INGREDIENT).forGetter(GrindingRecipe::ingredient),
            TIER_CODEC.fieldOf(FIELD_MIN_TIER).forGetter(GrindingRecipe::minTier),
            LootTable.KEY_CODEC.fieldOf(FIELD_LOOT_TABLE).forGetter(GrindingRecipe::lootTable)
    ).apply(instance, GrindingRecipe::new));

    private static final StreamCodec<RegistryFriendlyByteBuf, GrindingRecipe> STREAM_CODEC = StreamCodec.composite(
            Ingredient.CONTENTS_STREAM_CODEC, GrindingRecipe::ingredient,
            ByteBufCodecs.idMapper(i -> GrindingTier.values()[i], GrindingTier::ordinal), GrindingRecipe::minTier,
            ResourceKey.streamCodec(Registries.LOOT_TABLE), GrindingRecipe::lootTable,
            GrindingRecipe::new);

    public static final RecipeSerializer<GrindingRecipe> SERIALIZER = new RecipeSerializer<>(CODEC, STREAM_CODEC);

    @Override
    public boolean matches(SingleRecipeInput input, Level level) {
        return ingredient.test(input.item());
    }

    @Override
    public ItemStack assemble(SingleRecipeInput input) {
        return ItemStack.EMPTY; // rolled from the loot table when the Operation completes
    }

    @Override
    public boolean showNotification() {
        return false;
    }

    @Override
    public String group() {
        return NO_GROUP;
    }

    @Override
    public RecipeSerializer<GrindingRecipe> getSerializer() {
        return SERIALIZER;
    }

    @Override
    public RecipeType<GrindingRecipe> getType() {
        return TYPE;
    }

    @Override
    public PlacementInfo placementInfo() {
        return PlacementInfo.create(ingredient); // NOT_PLACEABLE makes vanilla warn once per recipe on every load
    }

    @Override
    public RecipeBookCategory recipeBookCategory() {
        return RecipeBookCategories.CRAFTING_MISC; // required by the interface; display() is empty so it is never listed
    }
}
