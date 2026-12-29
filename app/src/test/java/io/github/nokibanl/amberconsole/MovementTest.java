package io.github.nokibanl.amberconsole;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class MovementTest {
    private static final long START = 1_000_000;

    private static Movement make(boolean lively, boolean alert) {
        Movement movement = new Movement(lively, alert, START, alert ? Movement.ALERT_REST : Movement.REST);
        movement.motion.total = 17;
        return movement;
    }

    @Test
    public void nothingMovesWithoutPermission() {
        for (boolean lively : new boolean[] {true, false}) {
            Movement movement = make(lively, true);
            assertTrue(movement.at(START + Movement.ALERT_REST + 700, false) >= 1000);
            assertEquals(-1, movement.motion.turn, 0);
            assertEquals(WallpaperArt.NONE, movement.motion.dimmed);
        }
    }

    @Test
    public void movementReturnsSoonAfterPermission() {
        Movement movement = make(true, false);
        long wait = movement.at(START, false);
        assertTrue("waits " + wait, wait <= 5000);
        movement.at(START + wait, true);
        assertTrue(movement.motion.turn >= 0);
    }

    @Test
    public void livelyGoesRoundAndEndsWhereItBegan() {
        Movement movement = make(true, false);
        movement.at(START, true);
        assertEquals(0, movement.motion.turn, 0);
        movement.at(START + Movement.LOOP / 2, true);
        assertEquals(0.5f, movement.motion.turn, 0.001f);
        movement.at(START + Movement.LOOP, true);
        assertEquals(0, movement.motion.turn, 0);
        assertEquals(WallpaperArt.NONE, movement.motion.dimmed);
    }

    @Test
    public void calmRestsThenDimsOneSegment() {
        Movement movement = make(false, false);
        assertEquals(Movement.REST, movement.at(START, true));
        assertEquals(WallpaperArt.NONE, movement.motion.dimmed);
        movement.at(START + Movement.REST + Movement.DIM / 2, true);
        int chosen = movement.motion.dimmed;
        assertTrue(chosen >= 0 && chosen < 17);
        assertEquals(0.6f, movement.motion.dimming, 0.001f);
        // The same segment until it is light again
        movement.at(START + Movement.REST + Movement.DIM - 1, true);
        assertEquals(chosen, movement.motion.dimmed);
        assertEquals(0, movement.motion.dimming, 0.01f);
    }

    /** Fast and large changes of light can be harmful to people with epilepsy. */
    @Test
    public void redAlertNeverFlashes() {
        for (boolean lively : new boolean[] {true, false}) {
            Movement movement = make(lively, true);
            float last = 0;
            boolean falling = false;
            long lastPeak = -10_000;
            for (long time = 0; time < 5 * Movement.LOOP; time += 10) {
                movement.at(START + time, true);
                float now = movement.motion.dimming;
                assertTrue(Math.abs(now - last) < 0.02f);
                if (now < last && !falling) {
                    assertTrue("peaks follow too fast", time - lastPeak > 1000);
                    lastPeak = time;
                }
                if (now != last) falling = now < last;
                last = now;
            }
        }
    }
}
