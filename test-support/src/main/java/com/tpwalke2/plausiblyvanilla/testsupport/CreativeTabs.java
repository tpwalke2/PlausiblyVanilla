package com.tpwalke2.plausiblyvanilla.testsupport;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Reads the creative tabs as a running server builds them, loader additions included. */
public final class CreativeTabs {
    private CreativeTabs() {}

    /** Items registered under {@code modId} that no tab, or creative search, holds. Sorted, one line per gap. */
    public static List<String> unlisted(ServerLevel level, String modId) {
        build(level);
        Set<Identifier> inTabs = new HashSet<>();
        CreativeModeTabs.allTabs().stream()
                .filter(tab -> tab.getType() == CreativeModeTab.Type.CATEGORY)
                .forEach(tab -> tab.getDisplayItems().forEach(stack -> inTabs.add(id(stack))));
        Set<Identifier> inSearch = new HashSet<>();
        CreativeModeTabs.searchTab().getDisplayItems().forEach(stack -> inSearch.add(id(stack)));
        List<Identifier> registered = BuiltInRegistries.ITEM.keySet().stream()
                .filter(key -> key.getNamespace().equals(modId))
                .toList();
        return unlisted(registered, inTabs, inSearch);
    }

    static List<String> unlisted(Collection<Identifier> registered, Set<Identifier> inTabs, Set<Identifier> inSearch) {
        if (registered.isEmpty()) {
            throw new IllegalStateException("No item to check; is the mod id right?");
        }
        List<String> problems = new ArrayList<>();
        for (Identifier item : registered) {
            if (!inTabs.contains(item)) {
                problems.add(item + " is in no tab");
            }
            if (!inSearch.contains(item)) {
                problems.add(item + " is not in search");
            }
        }
        return problems.stream().sorted().toList();
    }

    /**
     * The {@code count} stacks of {@code tab} directly after {@code anchor}, fewer when the tab ends first. A tab
     * without the anchor is a mistake and throws.
     */
    public static List<ItemStack> following(ServerLevel level, ResourceKey<CreativeModeTab> tab, Item anchor, int count) {
        build(level);
        List<ItemStack> stacks = List.copyOf(BuiltInRegistries.CREATIVE_MODE_TAB.getValueOrThrow(tab).getDisplayItems());
        for (int i = stacks.size() - 1; i >= 0; i--) {
            if (stacks.get(i).is(anchor)) {
                return stacks.subList(i + 1, Math.min(stacks.size(), i + 1 + count));
            }
        }
        throw new IllegalStateException(tab.identifier() + " does not hold " + anchor);
    }

    /** {@link #following} as item ids. */
    public static List<String> idsFollowing(ServerLevel level, ResourceKey<CreativeModeTab> tab, Item anchor, int count) {
        return following(level, tab, anchor, count).stream().map(stack -> id(stack).toString()).toList();
    }

    /** The vanilla tab with this path, e.g. {@code building_blocks}; vanilla keeps its own keys private. */
    public static ResourceKey<CreativeModeTab> vanillaTab(String path) {
        return ResourceKey.create(Registries.CREATIVE_MODE_TAB, Identifier.withDefaultNamespace(path));
    }

    /** Builds the tab contents as a client does when the creative menu opens; vanilla keeps them until parameters change. */
    private static void build(ServerLevel level) {
        CreativeModeTabs.tryRebuildTabContents(level.enabledFeatures(), false, level.registryAccess());
    }

    private static Identifier id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem());
    }
}
