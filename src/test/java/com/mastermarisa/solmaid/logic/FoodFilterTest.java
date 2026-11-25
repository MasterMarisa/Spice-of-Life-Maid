package com.mastermarisa.solmaid.logic;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodFilterTest {
    private static final ResourceLocation APPLE = ResourceLocation.parse("minecraft:apple");
    private static final ResourceLocation ROTTEN_FLESH = ResourceLocation.parse("minecraft:rotten_flesh");

    private static FoodFilter.Rules parse(boolean whitelist, boolean blacklist,
                                          List<String> black, List<String> white, List<String> warnings) {
        return FoodFilter.Rules.parse(whitelist, blacklist, black, white, warnings::add);
    }

    @Test
    void modeTable() {
        assertEquals(FoodFilter.Mode.ALL, FoodFilter.Rules.modeOf(false, false));
        assertEquals(FoodFilter.Mode.BLACKLIST, FoodFilter.Rules.modeOf(false, true));

        assertEquals(FoodFilter.Mode.WHITELIST, FoodFilter.Rules.modeOf(true, true));
        assertEquals(FoodFilter.Mode.WHITELIST, FoodFilter.Rules.modeOf(true, false));
    }

    @Test
    void allModeAcceptsEverythingAndIgnoresLists() {
        FoodFilter.Rules rules = parse(false, false, List.of("minecraft:apple"), List.of("minecraft:bread"), List.of());
        assertTrue(rules.isAcceptAll());
        assertTrue(rules.accepts(APPLE, tag -> false));
        assertTrue(rules.accepts(ROTTEN_FLESH, tag -> false));
        assertTrue(rules.items().isEmpty());
        assertTrue(rules.tags().isEmpty());
    }

    @Test
    void blacklistModeRejectsListedItems() {
        FoodFilter.Rules rules = parse(false, true, List.of("minecraft:rotten_flesh"), List.of(), List.of());
        assertEquals(FoodFilter.Mode.BLACKLIST, rules.mode());
        assertFalse(rules.accepts(ROTTEN_FLESH, tag -> false));
        assertTrue(rules.accepts(APPLE, tag -> false));
    }

    @Test
    void whitelistModeOnlyAcceptsListedItems() {
        FoodFilter.Rules rules = parse(true, false, List.of(), List.of("minecraft:apple"), List.of());
        assertEquals(FoodFilter.Mode.WHITELIST, rules.mode());
        assertTrue(rules.accepts(APPLE, tag -> false));
        assertFalse(rules.accepts(ROTTEN_FLESH, tag -> false));
    }

    @Test
    void whitelistWinsOverBlacklist() {
        FoodFilter.Rules rules = parse(true, true,
                List.of("minecraft:apple"),
                List.of("minecraft:apple"),
                List.of());
        assertEquals(FoodFilter.Mode.WHITELIST, rules.mode());

        assertTrue(rules.accepts(APPLE, tag -> false));
        assertFalse(rules.accepts(ROTTEN_FLESH, tag -> false));
    }

    @Test
    void emptyWhitelistAcceptsNothing() {
        FoodFilter.Rules rules = parse(true, false, List.of(), List.of(), List.of());
        assertEquals(FoodFilter.Mode.WHITELIST, rules.mode());
        assertFalse(rules.accepts(APPLE, tag -> false));
        assertFalse(rules.accepts(ROTTEN_FLESH, tag -> false));
    }

    @Test
    void emptyBlacklistAcceptsEverything() {
        FoodFilter.Rules rules = parse(false, true, List.of(), List.of(), List.of());
        assertTrue(rules.accepts(APPLE, tag -> false));
        assertTrue(rules.accepts(ROTTEN_FLESH, tag -> false));
    }

    @Test
    void tagEntriesAreMatchedThroughTheInjectedPredicate() {
        ResourceLocation foodsTag = ResourceLocation.parse("c:foods");
        FoodFilter.Rules rules = parse(false, true, List.of("#c:foods"), List.of(), List.of());

        assertTrue(rules.items().isEmpty());
        assertEquals(1, rules.tags().size());
        assertTrue(rules.tags().contains(foodsTag));

        assertFalse(rules.accepts(APPLE, tag -> tag.equals(foodsTag)));
        assertTrue(rules.accepts(APPLE, tag -> false));
    }

    @Test
    void invalidEntriesAreDroppedWithAWarning() {
        List<String> warnings = new ArrayList<>();
        FoodFilter.Rules rules = FoodFilter.Rules.parse(false, true,
                List.of("minecraft:apple", "not a valid id!", "#", "minecraft:", "   ", ""),
                List.of(), warnings::add);

        assertEquals(1, rules.items().size());
        assertTrue(rules.tags().isEmpty());

        assertEquals(3, warnings.size(), "应各产生一条警告: " + warnings);
    }

    @Test
    void emptyPathEntriesAreRejected() {
        List<String> warnings = new ArrayList<>();

        FoodFilter.Rules rules = FoodFilter.Rules.parse(true, false, List.of(), List.of("#", "minecraft:"), warnings::add);
        assertTrue(rules.items().isEmpty());
        assertTrue(rules.tags().isEmpty());
        assertEquals(2, warnings.size());
    }

    @Test
    void entriesAreTrimmedAndWhitespaceIgnored() {
        FoodFilter.Rules rules = parse(true, false, List.of(), List.of("  minecraft:apple  ", "   "), List.of());
        assertTrue(rules.accepts(APPLE, tag -> false));
        assertEquals(1, rules.items().size());
    }

    @Test
    void unqualifiedIdGetsMinecraftNamespace() {
        FoodFilter.Rules rules = parse(true, false, List.of(), List.of("apple"), List.of());
        assertTrue(rules.accepts(APPLE, tag -> false));
    }
}
