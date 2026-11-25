package com.mastermarisa.solmaid.core;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GrantedMaskTest {
    @Test
    void emptyMask() {
        GrantedMask mask = GrantedMask.empty();
        assertTrue(mask.isEmpty());
        assertFalse(mask.get(0));
        assertArrayEquals(new long[0], mask.toLongArray());
    }

    @Test
    void setReportsOnlyFirstTime() {
        GrantedMask mask = GrantedMask.empty();
        assertTrue(mask.set(3));
        assertFalse(mask.set(3));
        assertTrue(mask.get(3));
        assertFalse(mask.get(2));
        assertFalse(mask.isEmpty());
    }

    @Test
    void negativeBitIsIgnored() {
        GrantedMask mask = GrantedMask.empty();
        assertFalse(mask.set(-1));
        assertFalse(mask.get(-1));
        mask.orUpTo(-1);
        assertTrue(mask.isEmpty());
    }

    @Test
    void orUpToSetsInclusiveRange() {
        GrantedMask mask = GrantedMask.empty();
        mask.orUpTo(2);
        assertTrue(mask.get(0));
        assertTrue(mask.get(1));
        assertTrue(mask.get(2));
        assertFalse(mask.get(3));
    }

    @Test
    void upToFactory() {
        assertEquals(GrantedMask.empty(), GrantedMask.upTo(-1));
        assertTrue(GrantedMask.upTo(0).get(0));
    }

    @Test
    void crossesWordBoundary() {
        GrantedMask mask = GrantedMask.empty();
        mask.set(31);
        mask.set(32);
        mask.set(63);
        mask.set(64);

        assertEquals(2, mask.toLongArray().length);
        assertTrue(mask.get(31));
        assertTrue(mask.get(32));
        assertTrue(mask.get(63));
        assertTrue(mask.get(64));
        assertFalse(mask.get(33));
    }

    @Test
    void longArrayRoundTripTrimsTrailingZeros() {
        GrantedMask mask = GrantedMask.empty();
        mask.set(5);
        long[] raw = mask.toLongArray();
        assertEquals(1, raw.length);
        assertArrayEquals(raw, GrantedMask.fromLongArray(raw).toLongArray());
        assertEquals(mask, GrantedMask.fromLongArray(raw));

        assertArrayEquals(new long[0], GrantedMask.fromLongArray(new long[]{0L, 0L}).toLongArray());
        assertArrayEquals(new long[0], GrantedMask.fromLongArray(new long[0]).toLongArray());
    }

    @Test
    void copyIsIndependent() {
        GrantedMask mask = GrantedMask.empty();
        mask.set(1);
        GrantedMask copy = mask.copy();
        assertNotSame(mask, copy);
        assertEquals(mask, copy);
        copy.set(2);
        assertFalse(mask.get(2));
    }

    @Test
    void toLongArrayIsDefensive() {
        GrantedMask mask = GrantedMask.empty();
        mask.set(0);
        long[] raw = mask.toLongArray();
        raw[0] = 0L;
        assertTrue(mask.get(0));
    }
}
