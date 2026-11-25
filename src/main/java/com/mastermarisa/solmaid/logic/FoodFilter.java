package com.mastermarisa.solmaid.logic;

import com.mastermarisa.solmaid.SOLMaid;
import com.mastermarisa.solmaid.config.ServerConfig;
import com.mastermarisa.solmaid.config.Settings;
import com.mastermarisa.solmaid.core.FoodKey;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;

public final class FoodFilter {
    public enum Mode {
        ALL, BLACKLIST, WHITELIST;

        public boolean isFiltering() {
            return this != ALL;
        }
    }

    private static final Rules ACCEPT_ALL = new Rules(Mode.ALL, Set.of(), Set.of());
    private static Rules cached;

    private FoodFilter() {
    }

    public record Rules(Mode mode, Set<ResourceLocation> items, Set<ResourceLocation> tags) {
        public static Mode modeOf(boolean enableWhitelist, boolean enableBlacklist) {
            if (enableWhitelist) {
                return Mode.WHITELIST;
            }
            return enableBlacklist ? Mode.BLACKLIST : Mode.ALL;
        }

        public static Rules parse(boolean enableWhitelist, boolean enableBlacklist,
                                  List<String> blacklist, List<String> whitelist,
                                  Consumer<String> warn) {
            Mode mode = modeOf(enableWhitelist, enableBlacklist);
            if (mode == Mode.ALL) {
                return ACCEPT_ALL;
            }
            List<String> entries = mode == Mode.WHITELIST ? whitelist : blacklist;
            Set<ResourceLocation> items = new LinkedHashSet<>();
            Set<ResourceLocation> tags = new LinkedHashSet<>();
            for (String raw : entries) {
                if (raw == null) {
                    continue;
                }
                String entry = raw.trim();
                if (entry.isEmpty()) {
                    continue;
                }
                boolean isTag = entry.startsWith("#");
                ResourceLocation id = ResourceLocation.tryParse(isTag ? entry.substring(1) : entry);

                if (id == null || id.getPath().isEmpty()) {
                    warn.accept("Ignoring invalid " + (isTag ? "tag" : "item") + " id in "
                            + (mode == Mode.WHITELIST ? "whitelist" : "blacklist") + ": '" + entry + "'");
                    continue;
                }
                if (isTag) {
                    tags.add(id);
                } else {
                    items.add(id);
                }
            }
            return new Rules(mode, Set.copyOf(items), Set.copyOf(tags));
        }

        public boolean accepts(ResourceLocation itemId, Predicate<ResourceLocation> inTag) {
            if (this.mode == Mode.ALL) {
                return true;
            }
            boolean hit = this.items.contains(itemId) || this.tags.stream().anyMatch(inTag);
            return (this.mode == Mode.WHITELIST) == hit;
        }

        public boolean isAcceptAll() {
            return this.mode == Mode.ALL;
        }
    }

    public static Rules rules() {
        if (!Settings.ready()) {
            return ACCEPT_ALL;
        }
        if (cached == null) {
            cached = Rules.parse(
                    ServerConfig.enableWhitelist(),
                    ServerConfig.enableBlacklist(),
                    List.copyOf(ServerConfig.blacklist()),
                    List.copyOf(ServerConfig.whitelist()),
                    SOLMaid.LOGGER::warn);
            if (cached.mode() == Mode.WHITELIST && cached.items().isEmpty() && cached.tags().isEmpty()) {
                SOLMaid.LOGGER.warn("'enable_whitelist' is on but 'whitelist' is empty - NOTHING will be counted.");
            }
        }
        return cached;
    }

    public static void invalidate() {
        cached = null;
    }

    public static boolean test(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Rules rules = rules();
        if (rules.isAcceptAll()) {
            return true;
        }
        return rules.accepts(BuiltInRegistries.ITEM.getKey(stack.getItem()),
                tag -> stack.is(TagKey.create(Registries.ITEM, tag)));
    }

    public static boolean test(String id) {
        Rules rules = rules();
        if (rules.isAcceptAll()) {
            return true;
        }
        FoodKey key = FoodKey.parse(id);
        if (key == null) {
            return false;
        }
        Item item = key.resolve();
        return item != null && test(new ItemStack(item));
    }
}
