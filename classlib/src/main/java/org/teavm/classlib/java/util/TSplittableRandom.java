package org.teavm.classlib.java.util;

import java.util.SplittableRandom;

public class TSplittableRandom {
    private long seed;

    public TSplittableRandom() {
        this(System.nanoTime());
    }

    public TSplittableRandom(long seed) {
        this.seed = seed;
    }

    private long nextLongInternal() {
        seed += 0x9E3779B97F4A7C15L;
        long z = seed;
        z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
        z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
        return z ^ (z >>> 31);
    }

    public long nextLong() {
        return nextLongInternal();
    }

    public long nextLong(long bound) {
        if (bound <= 0) {
            throw new IllegalArgumentException("bound must be positive");
        }
        long r = nextLongInternal() >>> 1;
        long m = bound - 1;
        if ((bound & m) == 0) {
            return r & m;
        }
        long u = r % bound;
        while (r - u + m < 0L) {
            r = nextLongInternal() >>> 1;
            u = r % bound;
        }
        return u;
    }

    public long nextLong(long origin, long bound) {
        return origin + nextLong(bound - origin);
    }

    public int nextInt() {
        return (int) nextLongInternal();
    }

    public int nextInt(int bound) {
        return (int) nextLong(bound);
    }

    public int nextInt(int origin, int bound) {
        return origin + nextInt(bound - origin);
    }

    public double nextDouble() {
        return (nextLongInternal() >>> 11) * 0x1.0p-53;
    }

    public double nextDouble(double bound) {
        return nextDouble() * bound;
    }

    public double nextDouble(double origin, double bound) {
        return origin + nextDouble() * (bound - origin);
    }

    public SplittableRandom split() {
        return new SplittableRandom(nextLongInternal());
    }
}
