package ariane.companion;

import java.util.Arrays;
import java.util.concurrent.atomic.AtomicLongArray;

public final class TickWindow {
    public static final int MAX_CAPACITY = 72_000;

    private final AtomicLongArray durations;
    private volatile long recorded;

    public TickWindow(int capacity) {
        if (capacity < 1 || capacity > MAX_CAPACITY) {
            throw new IllegalArgumentException("capacity must be from 1 to " + MAX_CAPACITY + ", not " + capacity);
        }
        durations = new AtomicLongArray(capacity);
    }

    public void recordFromTickThread(long nanoseconds) {
        long position = recorded;
        durations.set((int) (position % durations.length()), Math.max(0L, nanoseconds));
        recorded = position + 1;
    }

    public int size() {
        return (int) Math.min(recorded, durations.length());
    }

    public long[] sortedDurations() {
        long[] copy = new long[size()];
        for (int slot = 0; slot < copy.length; slot++) {
            copy[slot] = durations.get(slot);
        }
        Arrays.sort(copy);
        return copy;
    }

    public static long percentile(long[] sorted, int percent) {
        if (percent < 1 || percent > 100) {
            throw new IllegalArgumentException("percent must be from 1 to 100, not " + percent);
        }
        if (sorted.length == 0) {
            return 0L;
        }
        int rank = (int) (((long) percent * sorted.length + 99) / 100);
        return sorted[rank - 1];
    }
}
