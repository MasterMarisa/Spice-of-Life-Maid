package com.mastermarisa.solmaid.core;

import java.util.List;

public final class MilestoneEvaluator {
    private MilestoneEvaluator() {
    }

    public static int evaluate(int count, List<Integer> milestoneCounts) {
        int reached = -1;
        for (int i = 0; i < milestoneCounts.size(); i++) {
            if (count >= milestoneCounts.get(i)) {
                reached = i;
            } else {
                break;
            }
        }
        return reached;
    }

    public static int nextThreshold(int reached, List<Integer> milestoneCounts) {
        int next = reached + 1;
        return next >= 0 && next < milestoneCounts.size() ? milestoneCounts.get(next) : -1;
    }

    public static boolean isMaxed(int reached, List<Integer> milestoneCounts) {
        return reached >= milestoneCounts.size() - 1;
    }
}
