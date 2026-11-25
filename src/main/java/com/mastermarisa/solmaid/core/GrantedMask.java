package com.mastermarisa.solmaid.core;

import java.util.Arrays;

public final class GrantedMask {
    private long[] words;

    private GrantedMask(long[] words) {
        this.words = words;
    }

    public static GrantedMask empty() {
        return new GrantedMask(new long[0]);
    }

    public static GrantedMask fromLongArray(long[] source) {
        if (source.length == 0) {
            return empty();
        }
        int length = source.length;
        while (length > 0 && source[length - 1] == 0L) {
            length--;
        }
        return new GrantedMask(length == 0 ? new long[0] : Arrays.copyOf(source, length));
    }

    public static GrantedMask upTo(int inclusive) {
        GrantedMask mask = empty();
        mask.orUpTo(inclusive);
        return mask;
    }

    public long[] toLongArray() {
        return Arrays.copyOf(this.words, this.words.length);
    }

    public boolean get(int bit) {
        if (bit < 0) {
            return false;
        }
        int word = bit >>> 6;
        if (word >= this.words.length) {
            return false;
        }
        return (this.words[word] & (1L << (bit & 63))) != 0L;
    }

    public boolean set(int bit) {
        if (bit < 0) {
            return false;
        }
        int word = bit >>> 6;
        if (word >= this.words.length) {
            this.words = Arrays.copyOf(this.words, word + 1);
        }
        long mask = 1L << (bit & 63);
        boolean wasUnset = (this.words[word] & mask) == 0L;
        this.words[word] |= mask;
        return wasUnset;
    }

    public void orUpTo(int inclusive) {
        for (int i = 0; i <= inclusive; i++) {
            set(i);
        }
    }

    public boolean isEmpty() {
        for (long word : this.words) {
            if (word != 0L) {
                return false;
            }
        }
        return true;
    }

    public GrantedMask copy() {
        return new GrantedMask(Arrays.copyOf(this.words, this.words.length));
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof GrantedMask mask && Arrays.equals(this.words, mask.words);
    }

    @Override
    public int hashCode() {
        return Arrays.hashCode(this.words);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("GrantedMask[");
        boolean first = true;
        for (int i = 0; i < this.words.length * 64; i++) {
            if (get(i)) {
                if (!first) {
                    sb.append(',');
                }
                sb.append(i);
                first = false;
            }
        }
        return sb.append(']').toString();
    }
}
