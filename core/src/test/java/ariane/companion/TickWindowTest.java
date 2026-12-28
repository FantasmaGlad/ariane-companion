package ariane.companion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TickWindowTest {
    private static TickWindow filled(int capacity, int ticks) {
        TickWindow window = new TickWindow(capacity);
        for (int tick = 1; tick <= ticks; tick++) {
            window.recordFromTickThread(tick);
        }
        return window;
    }

    private static long percentile(TickWindow window, int percent) {
        return TickWindow.percentile(window.sortedDurations(), percent);
    }

    @Test
    void anEmptyWindowMeasuresNothing() {
        TickWindow window = new TickWindow(4);
        assertEquals(0, window.size());
        assertEquals(0L, percentile(window, 99));
    }

    @Test
    void percentilesFollowTheNearestRank() {
        TickWindow window = filled(100, 100);
        assertEquals(1L, percentile(window, 1));
        assertEquals(50L, percentile(window, 50));
        assertEquals(95L, percentile(window, 95));
        assertEquals(100L, percentile(window, 100));
        assertEquals(2L, percentile(filled(3, 3), 50));
    }

    @Test
    void theOldestTickLeavesFirst() {
        TickWindow window = filled(3, 5);
        assertEquals(3, window.size());
        assertEquals(3L, percentile(window, 1));
        assertEquals(5L, percentile(window, 100));
    }

    @Test
    void readingDoesNotDisturbTheOrderOfArrival() {
        TickWindow window = new TickWindow(3);
        window.recordFromTickThread(9);
        window.recordFromTickThread(1);
        window.recordFromTickThread(5);
        assertEquals(5L, percentile(window, 50));
        window.recordFromTickThread(2);
        assertEquals(5L, percentile(window, 100));
    }

    @Test
    void aClockThatGoesBackCountsAsZero() {
        TickWindow window = new TickWindow(1);
        window.recordFromTickThread(-7L);
        assertEquals(0L, percentile(window, 100));
    }

    @Test
    void boundsAreRefused() {
        assertThrows(IllegalArgumentException.class, () -> new TickWindow(0));
        assertThrows(IllegalArgumentException.class, () -> new TickWindow(TickWindow.MAX_CAPACITY + 1));
        assertEquals(0, new TickWindow(TickWindow.MAX_CAPACITY).size());
        TickWindow window = new TickWindow(1);
        assertThrows(IllegalArgumentException.class, () -> percentile(window, 0));
        assertThrows(IllegalArgumentException.class, () -> percentile(window, 101));
    }

    @Test
    void aReaderNeverSeesATickThatWasNotRecorded() throws InterruptedException {
        TickWindow window = new TickWindow(64);
        Thread game = new Thread(() -> {
            for (int tick = 0; tick < 200_000; tick++) {
                window.recordFromTickThread(5L + tick % 3);
            }
        });
        game.start();
        do {
            long[] sorted = window.sortedDurations();
            if (sorted.length > 0) {
                assertTrue(sorted[0] >= 5L && sorted[sorted.length - 1] <= 7L);
            }
        } while (game.isAlive());
        game.join();
        assertEquals(64, window.size());
    }
}
