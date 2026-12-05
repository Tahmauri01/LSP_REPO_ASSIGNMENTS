package org.howard.edu.lsp.project;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A controllable {@link Clock} for tests: it starts at a fixed time and only
 * moves when a test calls {@link #advance(Duration)}.
 */
public class TestClock extends Clock {

    /** The time every test starts at: 1 Sept 2026, 09:00 UTC. */
    public static final LocalDateTime START = LocalDateTime.of(2026, 9, 1, 9, 0);

    private Instant now = START.toInstant(ZoneOffset.UTC);

    /**
     * Moves the clock forward.
     *
     * @param amount how far to move
     */
    public void advance(Duration amount) {
        now = now.plus(amount);
    }

    /** {@inheritDoc} */
    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    /** {@inheritDoc} */
    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    /** {@inheritDoc} */
    @Override
    public Instant instant() {
        return now;
    }
}
