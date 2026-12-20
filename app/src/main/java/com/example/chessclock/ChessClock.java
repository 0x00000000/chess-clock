package com.example.chessclock;

import java.util.Locale;

/**
 * Chess clock logic with no Android dependencies.
 *
 * <p>Time is never decremented per tick. Instead the clock remembers when the active turn
 * started and computes the remaining time from the caller-supplied "now" (milliseconds from
 * a monotonic source such as {@code SystemClock.elapsedRealtime()}).
 */
public final class ChessClock {

    public static final int NONE = -1;
    public static final int LEFT = 0;
    public static final int RIGHT = 1;

    public enum State {
        READY,
        RUNNING,
        PAUSED,
        FINISHED
    }

    private final long[] initial = new long[2];
    private final long[] increment = new long[2];
    private final long[] remaining = new long[2];

    private State state = State.READY;
    private int active = NONE;
    private int flagged = NONE;
    private long turnStartedAt;

    public ChessClock(
        long leftTimeMs,
        long leftIncrementMs,
        long rightTimeMs,
        long rightIncrementMs
    ) {
        initial[LEFT] = leftTimeMs;
        initial[RIGHT] = rightTimeMs;
        increment[LEFT] = leftIncrementMs;
        increment[RIGHT] = rightIncrementMs;
        reset();
    }

    /**
     * Back to a new game with the same settings. 
     */
    public void reset() {
        remaining[LEFT] = initial[LEFT];
        remaining[RIGHT] = initial[RIGHT];
        state = State.READY;
        active = NONE;
        flagged = NONE;
    }

    /**
     * A player tapped their clock.
     *
     * <p>In a new or paused game, a tap on either clock starts the other one,
     * with no increment.
     * While running, only a tap on the running clock counts: it adds
     * that player's increment and starts the other clock.
     *
     * @return true if the tap was accepted (the caller plays the click sound)
     */
    public boolean tap(int player, long now) {
        switch (state) {
            case READY:
            case PAUSED:
                active = other(player);
                turnStartedAt = now;
                state = State.RUNNING;
                return true;
            case RUNNING:
                if (player != active || update(now)) {
                    return false;
                }
                commit(now);
                remaining[player] += increment[player];
                active = other(player);
                turnStartedAt = now;
                return true;
            default:
                return false;
        }
    }

    public void pause(long now) {
        if (state != State.RUNNING || update(now)) {
            return;
        }
        commit(now);
        state = State.PAUSED;
    }

    public void resume(long now) {
        if (state == State.PAUSED) {
            turnStartedAt = now;
            state = State.RUNNING;
        }
    }

    /**
     * Checks whether the running clock reached zero.
     *
     * @return true only on the call that detected the flag fall
     */
    public boolean update(long now) {
        if (state != State.RUNNING || remaining(active, now) > 0) {
            return false;
        }
        remaining[active] = 0;
        flagged = active;
        state = State.FINISHED;
        return true;
    }

    public long remaining(int player, long now) {
        if (state == State.RUNNING && player == active) {
            return Math.max(0, remaining[player] - (now - turnStartedAt));
        }
        return remaining[player];
    }

    public State state() {
        return state;
    }

    /**
     * The player whose clock runs (or will run after resume);
     * NONE in a new game.
     */
    public int active() {
        return active;
    }

    /**
     * The player who ran out of time; NONE if nobody has.
     */
    public int flagged() {
        return flagged;
    }

    /**
     * Snapshot for saving across activity recreation.
     * Pause first: a running turn is not saved.
     */
    public long[] save() {
        return new long[] {
            initial[LEFT], increment[LEFT], initial[RIGHT], increment[RIGHT],
            remaining[LEFT], remaining[RIGHT], state.ordinal(), active, flagged
        };
    }

    public static ChessClock restore(long[] saved) {
        ChessClock chessClock = new ChessClock(saved[0], saved[1], saved[2], saved[3]);
        chessClock.remaining[LEFT] = saved[4];
        chessClock.remaining[RIGHT] = saved[5];
        chessClock.state = State.values()[(int) saved[6]];
        chessClock.active = (int) saved[7];
        chessClock.flagged = (int) saved[8];
        if (chessClock.state == State.RUNNING) {
            chessClock.state = State.PAUSED;
        }
        return chessClock;
    }

    /**
     * h:mm:ss from one hour, m:ss below, m:ss.t under ten seconds.
     * Rounds up, so 0:00 means time is out.
     */
    public static String format(long ms) {
        long tenths = (ms + 99) / 100;
        if (tenths < 100) {
            return String.format(Locale.ROOT, "0:%02d.%d", tenths / 10, tenths % 10);
        }
        long seconds = (ms + 999) / 1000;
        long h = seconds / 3600;
        long m = seconds / 60 % 60;
        long s = seconds % 60;
        return h > 0
            ? String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
            : String.format(Locale.ROOT, "%d:%02d", m, s);
    }

    private void commit(long now) {
        remaining[active] = remaining(active, now);
        turnStartedAt = now;
    }

    private static int other(int player) {
        return player == LEFT ? RIGHT : LEFT;
    }
}
