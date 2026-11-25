package com.mastermarisa.solmaid.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FoodJournalCodecTest {
    private static CompoundTag v1Tag(List<String> ids, int reached) {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        ids.forEach(id -> list.add(StringTag.valueOf(id)));
        tag.put(FoodJournal.TAG_RECORDED, list);
        tag.putInt(FoodJournal.TAG_REACHED, reached);
        return tag;
    }

    @Test
    void readsLegacyTagAndMarksPastMilestonesAsGranted() {
        CompoundTag v1 = v1Tag(List.of("minecraft:apple", "minecraft:bread"), 1);

        FoodJournal journal = FoodJournal.fromTag(v1);

        assertEquals(2, journal.count());
        assertEquals(1, journal.reached());

        assertTrue(journal.isGranted(0));
        assertTrue(journal.isGranted(1));
        assertFalse(journal.isGranted(2));
    }

    @Test
    void legacyTagWithNoMilestonesGrantsNothing() {
        FoodJournal journal = FoodJournal.fromTag(v1Tag(List.of("minecraft:apple"), -1));
        assertTrue(journal.granted().isEmpty());
        assertFalse(journal.isGranted(0));
    }

    @Test
    void missingReachedMeansMinusOne() {
        CompoundTag tag = new CompoundTag();
        tag.put(FoodJournal.TAG_RECORDED, new ListTag());
        assertEquals(-1, FoodJournal.fromTag(tag).reached());
    }

    @Test
    void emptyTagIsAnEmptyJournal() {
        FoodJournal journal = FoodJournal.fromTag(new CompoundTag());
        assertEquals(0, journal.count());
        assertEquals(-1, journal.reached());
        assertTrue(journal.granted().isEmpty());
    }

    @Test
    void writesExactlyThreeKeys() {
        FoodJournal journal = new FoodJournal();
        journal.record("minecraft:apple");
        CompoundTag tag = journal.toTag();

        assertEquals(Set.of(FoodJournal.TAG_RECORDED, FoodJournal.TAG_REACHED, FoodJournal.TAG_GRANTED),
                tag.getAllKeys());
        assertEquals(Tag.TAG_LIST, tag.getTagType(FoodJournal.TAG_RECORDED));
        assertEquals(Tag.TAG_INT, tag.getTagType(FoodJournal.TAG_REACHED));
        assertEquals(Tag.TAG_LONG_ARRAY, tag.getTagType(FoodJournal.TAG_GRANTED));
    }

    @Test
    void roundTripPreservesOrderAndContent() {
        FoodJournal journal = new FoodJournal();
        journal.record("minecraft:bread");
        journal.record("minecraft:apple");
        journal.record("somemod:weird_food");
        journal.setReached(2);
        journal.markGranted(0);
        journal.markGranted(1);
        journal.markGranted(2);

        FoodJournal restored = FoodJournal.fromTag(journal.toTag());

        assertEquals(List.of("minecraft:bread", "minecraft:apple", "somemod:weird_food"), restored.ids());
        assertEquals(2, restored.reached());
        assertEquals(journal.granted(), restored.granted());
        assertEquals(3, restored.count());
    }

    @Test
    void roundTripFillsGrantedUpToReached() {
        FoodJournal journal = new FoodJournal();
        journal.setReached(2);
        journal.markGranted(0);

        FoodJournal restored = FoodJournal.fromTag(journal.toTag());

        assertTrue(restored.isGranted(0));
        assertTrue(restored.isGranted(1));
        assertTrue(restored.isGranted(2));
    }

    @Test
    void keepsUnresolvableEntriesSoOldProgressDoesNotShrink() {
        CompoundTag v1 = v1Tag(List.of("removedmod:gone_food", "minecraft:apple"), 0);
        FoodJournal journal = FoodJournal.fromTag(v1);

        assertEquals(2, journal.count());

        assertEquals(List.of("minecraft:apple"), journal.validIds(id -> id.startsWith("minecraft:")));
    }

    @Test
    void skipsEmptyStringsButKeepsEverythingElse() {
        CompoundTag v1 = v1Tag(List.of("", "minecraft:apple", "  "), 0);
        FoodJournal journal = FoodJournal.fromTag(v1);
        assertEquals(2, journal.count());
        assertTrue(journal.hasEaten("  "));
    }

    @Test
    void recordAndMergeReportNewEntriesOnly() {
        FoodJournal journal = new FoodJournal();
        assertTrue(journal.record("minecraft:apple"));
        assertFalse(journal.record("minecraft:apple"));
        assertEquals(2, journal.merge(List.of("minecraft:apple", "minecraft:bread", "minecraft:cake")));
        assertEquals(3, journal.count());
    }

    @Test
    void recomputeReachedUsesCountIncludingDeadEntries() {
        CompoundTag v1 = v1Tag(List.of("gone:a", "gone:b", "minecraft:apple", "minecraft:bread"), 1);
        FoodJournal journal = FoodJournal.fromTag(v1);
        assertEquals(4, journal.count());
        assertEquals(1, journal.recomputeReached(List.of(2, 4, 6)));
        assertEquals(0, journal.recomputeReached(List.of(4, 8, 12)));
        assertEquals(-1, journal.recomputeReached(List.of(5, 10, 20)));
    }

    @Test
    void grantIsIdempotent() {
        FoodJournal journal = new FoodJournal();
        assertTrue(journal.markGranted(0));
        assertFalse(journal.markGranted(0));
        assertTrue(journal.isGranted(0));
    }

    @Test
    void grantedBitsAreFilledUpToStoredReachedOnLoad() {
        CompoundTag tag = v1Tag(List.of("minecraft:apple"), 2);
        tag.putLongArray(FoodJournal.TAG_GRANTED, new long[]{1L});

        FoodJournal journal = FoodJournal.fromTag(tag);

        assertEquals(2, journal.reached());
        assertTrue(journal.isGranted(0));
        assertTrue(journal.isGranted(1));
        assertTrue(journal.isGranted(2));
    }
}
