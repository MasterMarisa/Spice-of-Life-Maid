package com.mastermarisa.solmaid.core;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

public final class FoodJournal {
    public static final String TAG_RECORDED = "recorded";
    public static final String TAG_REACHED = "reached";
    public static final String TAG_GRANTED = "granted";

    private final LinkedHashSet<String> recorded = new LinkedHashSet<>();
    private int reached = -1;
    private GrantedMask granted = GrantedMask.empty();

    public FoodJournal() {
    }

    public static FoodJournal fromTag(CompoundTag tag) {
        FoodJournal journal = new FoodJournal();
        ListTag list = tag.getList(TAG_RECORDED, Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            String id = list.getString(i);
            if (!id.isEmpty()) {
                journal.recorded.add(id);
            }
        }
        journal.reached = tag.contains(TAG_REACHED, Tag.TAG_INT) ? tag.getInt(TAG_REACHED) : -1;
        if (tag.contains(TAG_GRANTED, Tag.TAG_LONG_ARRAY)) {
            journal.granted = GrantedMask.fromLongArray(tag.getLongArray(TAG_GRANTED));
        }

        journal.granted.orUpTo(journal.reached);
        return journal;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        for (String id : this.recorded) {
            list.add(StringTag.valueOf(id));
        }
        tag.put(TAG_RECORDED, list);
        tag.putInt(TAG_REACHED, this.reached);
        tag.putLongArray(TAG_GRANTED, this.granted.toLongArray());
        return tag;
    }

    public FoodJournal copy() {
        FoodJournal copy = new FoodJournal();
        copy.recorded.addAll(this.recorded);
        copy.reached = this.reached;
        copy.granted = this.granted.copy();
        return copy;
    }

    public boolean record(String id) {
        return !id.isEmpty() && this.recorded.add(id);
    }

    public int merge(Collection<String> ids) {
        int added = 0;
        for (String id : ids) {
            if (record(id)) {
                added++;
            }
        }
        return added;
    }

    public boolean hasEaten(String id) {
        return this.recorded.contains(id);
    }

    public int count() {
        return this.recorded.size();
    }

    public List<String> ids() {
        return List.copyOf(this.recorded);
    }

    public List<String> validIds(Predicate<String> resolvable) {
        List<String> result = new ArrayList<>();
        for (String id : this.recorded) {
            if (resolvable.test(id)) {
                result.add(id);
            }
        }
        return result;
    }

    public Set<String> rawIds() {
        return Set.copyOf(this.recorded);
    }

    public int reached() {
        return this.reached;
    }

    public int recomputeReached(List<Integer> milestoneCounts) {
        this.reached = MilestoneEvaluator.evaluate(count(), milestoneCounts);
        return this.reached;
    }

    public void setReached(int reached) {
        this.reached = reached;
    }

    public GrantedMask granted() {
        return this.granted;
    }

    public boolean markGranted(int milestoneIndex) {
        return this.granted.set(milestoneIndex);
    }

    public boolean isGranted(int milestoneIndex) {
        return this.granted.get(milestoneIndex);
    }
}
