package com.example.chessclock;

import static com.example.chessclock.ChessClock.LEFT;
import static com.example.chessclock.ChessClock.NONE;
import static com.example.chessclock.ChessClock.RIGHT;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ChessClockTest {

    /**
     * Left: 60 s + 2 s increment. Right: 30 s + 1 s increment.
     */
    private static ChessClock getClock() {
        return new ChessClock(60_000, 2_000, 30_000, 1_000);
    }

    @Test
    public void newGameWaitsForFirstTap() {
        ChessClock c = getClock();
        assertEquals(ChessClock.State.READY, c.state());
        assertEquals(60_000, c.remaining(LEFT, 99_999));
    }

    @Test
    public void firstTapStartsOtherClockWithoutIncrement() {
        ChessClock c = getClock();
        assertTrue(c.tap(LEFT, 0));
        assertEquals(RIGHT, c.active());
        assertEquals(60_000, c.remaining(LEFT, 5_000));
        assertEquals(25_000, c.remaining(RIGHT, 5_000));
    }

    @Test
    public void tapOnRunningClockAddsIncrementAndSwitches() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        assertTrue(c.tap(RIGHT, 5_000));
        assertEquals(26_000, c.remaining(RIGHT, 5_000));
        assertEquals(LEFT, c.active());
        assertEquals(57_000, c.remaining(LEFT, 8_000));
    }

    @Test
    public void tapOnStoppedClockIsIgnored() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        assertFalse(c.tap(LEFT, 1_000));
        assertEquals(RIGHT, c.active());
    }

    @Test
    public void pauseFreezesTimeAndResumeContinues() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        c.pause(10_000);
        assertEquals(ChessClock.State.PAUSED, c.state());
        assertEquals(20_000, c.remaining(RIGHT, 50_000));
        c.resume(50_000);
        assertEquals(15_000, c.remaining(RIGHT, 55_000));
    }

    @Test
    public void tapWhilePausedStartsOtherClockWithoutIncrement() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        c.pause(10_000);
        assertTrue(c.tap(RIGHT, 50_000));
        assertEquals(ChessClock.State.RUNNING, c.state());
        assertEquals(LEFT, c.active());
        assertEquals(20_000, c.remaining(RIGHT, 55_000));
        assertEquals(55_000, c.remaining(LEFT, 55_000));
    }

    @Test
    public void flagFallsAtZero() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        assertFalse(c.update(29_999));
        assertTrue(c.update(30_000));
        assertFalse(c.update(30_050)); // reported only once
        assertEquals(ChessClock.State.FINISHED, c.state());
        assertEquals(RIGHT, c.flagged());
        assertEquals(0, c.remaining(RIGHT, 40_000));
    }

    @Test
    public void lateTapDoesNotSaveFlaggedPlayer() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        assertFalse(c.tap(RIGHT, 31_000));
        assertEquals(ChessClock.State.FINISHED, c.state());
        assertEquals(RIGHT, c.flagged());
    }

    @Test
    public void resetRestoresStartingTimes() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        c.update(30_000);
        c.reset();
        assertEquals(ChessClock.State.READY, c.state());
        assertEquals(NONE, c.flagged());
        assertEquals(30_000, c.remaining(RIGHT, 0));
    }

    @Test
    public void saveAndRestoreKeepsGame() {
        ChessClock c = getClock();
        c.tap(LEFT, 0);
        c.pause(4_000);
        ChessClock r = ChessClock.restore(c.save());
        assertEquals(ChessClock.State.PAUSED, r.state());
        assertEquals(RIGHT, r.active());
        assertEquals(26_000, r.remaining(RIGHT, 0));
        r.reset();
        assertEquals(30_000, r.remaining(RIGHT, 0));
    }

    @Test
    public void formatsTime() {
        assertEquals("5:00", ChessClock.format(300_000));
        assertEquals("1:00:00", ChessClock.format(3_600_000));
        assertEquals("0:10", ChessClock.format(9_901)); // rounds up into the m:ss range
        assertEquals("0:09.9", ChessClock.format(9_900));
        assertEquals("0:00.0", ChessClock.format(0));
    }
}
