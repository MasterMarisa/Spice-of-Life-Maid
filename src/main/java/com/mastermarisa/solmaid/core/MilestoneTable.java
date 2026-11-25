package com.mastermarisa.solmaid.core;

import java.util.ArrayList;
import java.util.List;

public record MilestoneTable(List<Integer> counts, Rewards rewards) {
    public static final MilestoneTable EMPTY = new MilestoneTable(List.of(), Rewards.NONE);

    public MilestoneTable {
        counts = List.copyOf(counts);
    }

    public static MilestoneTable of(List<Integer> rawCounts, Rewards rewards) {
        return new MilestoneTable(sanitize(rawCounts), rewards);
    }

    public static List<Integer> sanitize(List<Integer> rawCounts) {
        List<Integer> clean = new ArrayList<>(rawCounts.size());
        for (Integer count : rawCounts) {
            if (count == null || count <= 0) {
                continue;
            }
            if (!clean.isEmpty() && count <= clean.get(clean.size() - 1)) {
                continue;
            }
            clean.add(count);
        }
        return List.copyOf(clean);
    }

    public int size() {
        return this.counts.size();
    }

    public boolean isEmpty() {
        return this.counts.isEmpty();
    }

    public int nextThreshold(int reached) {
        return MilestoneEvaluator.nextThreshold(reached, this.counts);
    }

    public boolean isMaxed(int reached) {
        return MilestoneEvaluator.isMaxed(reached, this.counts);
    }

    public int evaluate(int count) {
        return MilestoneEvaluator.evaluate(count, this.counts);
    }
}
