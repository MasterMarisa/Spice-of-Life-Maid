package com.mastermarisa.solmaid.core;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MilestoneEvaluatorTest {
    private static final List<Integer> DEFAULT = List.of(10, 20, 30, 40, 50);

    @Test
    void emptyTableNeverReachesAnything() {
        assertEquals(-1, MilestoneEvaluator.evaluate(0, List.of()));
        assertEquals(-1, MilestoneEvaluator.evaluate(999, List.of()));
    }

    @Test
    void belowFirstThreshold() {
        assertEquals(-1, MilestoneEvaluator.evaluate(0, DEFAULT));
        assertEquals(-1, MilestoneEvaluator.evaluate(9, DEFAULT));
    }

    @Test
    void exactlyOnThresholdCounts() {
        assertEquals(0, MilestoneEvaluator.evaluate(10, DEFAULT));
        assertEquals(1, MilestoneEvaluator.evaluate(20, DEFAULT));
        assertEquals(4, MilestoneEvaluator.evaluate(50, DEFAULT));
    }

    @Test
    void betweenThresholds() {
        assertEquals(0, MilestoneEvaluator.evaluate(15, DEFAULT));
        assertEquals(3, MilestoneEvaluator.evaluate(45, DEFAULT));
    }

    @Test
    void beyondLastThresholdStaysAtLast() {
        assertEquals(4, MilestoneEvaluator.evaluate(10_000, DEFAULT));
    }

    @Test
    void nextThresholdAndMaxed() {
        assertEquals(10, MilestoneEvaluator.nextThreshold(-1, DEFAULT));
        assertEquals(50, MilestoneEvaluator.nextThreshold(3, DEFAULT));
        assertEquals(-1, MilestoneEvaluator.nextThreshold(4, DEFAULT));
        assertEquals(-1, MilestoneEvaluator.nextThreshold(-1, List.of()));

        assertFalse(MilestoneEvaluator.isMaxed(-1, DEFAULT));
        assertFalse(MilestoneEvaluator.isMaxed(3, DEFAULT));
        assertTrue(MilestoneEvaluator.isMaxed(4, DEFAULT));
        assertTrue(MilestoneEvaluator.isMaxed(-1, List.of()));
    }

    @Test
    void sanitizeDropsNullsNonPositiveAndNonIncreasing() {
        List<Integer> raw = Arrays.asList(10, null, 10, 5, -3, 20, 0, 30, 25, 40);
        assertEquals(List.of(10, 20, 30, 40), MilestoneTable.sanitize(raw));
    }

    @Test
    void sanitizeOfEmptyAndAllInvalid() {
        assertEquals(List.of(), MilestoneTable.sanitize(List.of()));
        assertEquals(List.of(), MilestoneTable.sanitize(Arrays.asList(0, -1, null)));
    }

    @Test
    void tableWithSanitizedCountsBehavesLikeEvaluator() {
        MilestoneTable table = MilestoneTable.of(List.of(5, 5, 12), Rewards.NONE);
        assertEquals(List.of(5, 12), table.counts());
        assertEquals(2, table.size());
        assertEquals(0, table.evaluate(5));
        assertEquals(1, table.evaluate(12));

        assertEquals(12, table.nextThreshold(0));
        assertEquals(-1, table.nextThreshold(1));
    }

    @Test
    void accumulatedRewardsFollowOldFormula() {
        Rewards rewards = new Rewards(4, 1, 1, 16);
        assertEquals(0, rewards.accumulated(-1).hp());
        assertEquals(4, rewards.accumulated(0).hp());
        assertEquals(12, rewards.accumulated(2).hp());
        assertEquals(3, rewards.accumulated(2).armor());
        assertEquals(0, rewards.accumulated(2).favorability());
    }
}
