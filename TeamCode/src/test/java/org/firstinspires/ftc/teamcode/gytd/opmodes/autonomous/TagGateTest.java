package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class TagGateTest {
    @Test
    public void acceptsOnlyRedGardenIds() {
        assertFalse(TagGate.acceptsId(33));
        for (int id = 34; id <= 37; id++) {
            assertTrue(TagGate.acceptsId(id));
        }
        assertFalse(TagGate.acceptsId(38));
    }

    @Test
    public void requiresStreamingAndRecentNonFutureFrame() {
        long frame = 1_000_000_000L;
        assertTrue(TagGate.isFresh(frame, frame + 300_000_000L, true));
        assertFalse(TagGate.isFresh(frame, frame + 300_000_001L, true));
        assertFalse(TagGate.isFresh(frame, frame - 1, true));
        assertFalse(TagGate.isFresh(0, frame, true));
        assertFalse(TagGate.isFresh(frame, frame, false));
    }
}
