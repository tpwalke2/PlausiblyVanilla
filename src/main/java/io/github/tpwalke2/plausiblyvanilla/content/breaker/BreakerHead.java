package io.github.tpwalke2.plausiblyvanilla.content.breaker;

import io.github.tpwalke2.plausiblyvanilla.core.ModInfo;
import io.github.tpwalke2.plausiblyvanilla.core.gear.GrindingTier;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a Breaker Head may break, all from tags so datapacks retune it. A head's own tier is its
 * membership in the cumulative {@code #plausiblyvanilla:breaker_head/tier_<id>} tags ("this tier or
 * better", like Grinding gear). A block is breakable when it is in the {@code #plausiblyvanilla:breaker_mineable}
 * block tag and not in {@code #plausiblyvanilla:breaker_refused}, has a hardness (not bedrock), and either needs no tool for drops or is not in the head
 * tier's vanilla {@code #minecraft:incorrect_for_<tier>_tool} tag (the vanilla harvest ladder).
 */
public final class BreakerHead {
    private static final String HEAD_TAG_PREFIX = "breaker_head/tier_";
    private static final String MINEABLE_TAG = "breaker_mineable";
    private static final String REFUSED_TAG = "breaker_refused";
    private static final String INCORRECT_TAG_PREFIX = "incorrect_for_";
    private static final String INCORRECT_TAG_SUFFIX = "_tool";
    /** A head with this much durability left or less stops working, so it is never lost to the machine. */
    public static final int RESERVED_DURABILITY = 1;

    private BreakerHead() {}

    public static TagKey<Item> tierTag(GrindingTier tier) {
        return TagKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, HEAD_TAG_PREFIX + tier.id()));
    }

    /** Blocks a Block Breaker may break at all, given a high enough tier. */
    public static TagKey<Block> mineableTag() {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, MINEABLE_TAG));
    }

    /**
     * Blocks a Block Breaker never breaks, whatever the tier: vanilla drops nothing for them, so breaking
     * one would only destroy it. Seeded with spawners and vaults; the Spawner Heart feature takes spawners
     * out of it.
     */
    public static TagKey<Block> refusedTag() {
        return TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModInfo.MOD_ID, REFUSED_TAG));
    }

    /** Vanilla's tag of blocks a tool of {@code tier}'s material cannot harvest. */
    public static TagKey<Block> incorrectTag(GrindingTier tier) {
        return TagKey.create(Registries.BLOCK, Identifier.withDefaultNamespace(
                INCORRECT_TAG_PREFIX + tier.vanillaMaterialName() + INCORRECT_TAG_SUFFIX));
    }

    /** Whether {@code head} is of {@code minimum} tier or better. */
    public static boolean meets(ItemStack head, GrindingTier minimum) {
        return !head.isEmpty() && head.is(tierTag(minimum));
    }

    /** The highest tier {@code head} belongs to; empty when it is not a Breaker Head. */
    public static Optional<GrindingTier> tierOf(ItemStack head) {
        GrindingTier[] tiers = GrindingTier.values();
        for (int i = tiers.length - 1; i >= 0; i--) {
            if (meets(head, tiers[i])) {
                return Optional.of(tiers[i]);
            }
        }
        return Optional.empty();
    }

    public static boolean isHead(ItemStack stack) {
        return meets(stack, GrindingTier.WOOD);
    }

    /** Whether a head has durability to spare: it works until one point is left. */
    public static boolean hasDurability(ItemStack head) {
        return head.getMaxDamage() - head.getDamageValue() > RESERVED_DURABILITY;
    }

    /** Whether a head of {@code tier} may break {@code state} at {@code pos}; a refused block is left untouched. */
    public static boolean canBreak(ServerLevel level, BlockPos pos, BlockState state, GrindingTier tier) {
        return !state.isAir()
                && state.is(mineableTag())
                && !state.is(refusedTag())
                && state.getDestroySpeed(level, pos) >= 0.0F
                && (!state.requiresCorrectToolForDrops() || !state.is(incorrectTag(tier)));
    }

    /** Level of {@code enchantment} on {@code head}; 0 when it is absent or not in the loaded datapacks. */
    public static int enchantmentLevel(ServerLevel level, ItemStack head, ResourceKey<Enchantment> enchantment) {
        return level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(enchantment)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, head))
                .orElse(0);
    }
}
