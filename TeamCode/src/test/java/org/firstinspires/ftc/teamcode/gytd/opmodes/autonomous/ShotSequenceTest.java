package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.ShotSequence;
import org.junit.Test;

public class ShotSequenceTest {
    @Test
    public void requiresPoseAndTagBeforeSpinningAndSpeedBeforeFiring() {
        ShotSequence shot = new ShotSequence(0, 15, 2);
        assertEquals(ShotSequence.State.WAITING, shot.update(0, false, true, true));
        assertEquals(ShotSequence.State.WAITING, shot.update(1, true, false, true));
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(2, true, true, true));
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(3, true, true, false));
        assertEquals(ShotSequence.State.FIRING, shot.update(4, true, true, true));
        assertEquals(ShotSequence.State.FIRING, shot.update(5.99, true, true, true));
        assertEquals(ShotSequence.State.COMPLETE, shot.update(6, true, true, true));
        assertEquals(ShotSequence.State.COMPLETE, shot.update(20, false, false, false));
    }

    @Test
    public void losingEitherGateStopsAndRestartsTheFiringInterval() {
        ShotSequence shot = new ShotSequence(0, 15, 2);
        shot.update(0, true, true, false);
        assertEquals(ShotSequence.State.FIRING, shot.update(1, true, true, true));
        assertEquals(ShotSequence.State.WAITING, shot.update(2, true, false, true));
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(3, true, true, true));
        assertEquals(ShotSequence.State.FIRING, shot.update(4, true, true, true));
        assertEquals(ShotSequence.State.WAITING, shot.update(5, false, true, true));
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(6, true, true, true));
        assertEquals(ShotSequence.State.FIRING, shot.update(7, true, true, true));
        assertEquals(ShotSequence.State.COMPLETE, shot.update(9, true, true, true));
    }

    @Test
    public void timeoutIncludesSpinUpAndIsTerminal() {
        ShotSequence shot = new ShotSequence(5, 15, 2);
        assertEquals(ShotSequence.State.WAITING, shot.update(19.99, true, false, false));
        assertEquals(ShotSequence.State.TIMED_OUT, shot.update(20, true, true, true));
        assertEquals(ShotSequence.State.TIMED_OUT, shot.update(21, true, true, true));
    }

    @Test
    public void neverReachingSpeedTimesOutWithoutFiring() {
        ShotSequence shot = new ShotSequence(0, 15, 2);
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(0, true, true, false));
        assertEquals(ShotSequence.State.SPINNING_UP, shot.update(14.99, true, true, false));
        assertEquals(ShotSequence.State.TIMED_OUT, shot.update(15, true, true, false));
    }
}
