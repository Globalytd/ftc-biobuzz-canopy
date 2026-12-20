package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.TagGate;
import org.firstinspires.ftc.teamcode.gytd.vision.HiveAprilTags;
import org.junit.Test;

public class TagGateTest {
    @Test
    public void gardenAutonomousUsesGardenHiveForEachAlliance() {
        HiveAprilTags.Hive red = new GardenSideRedAutoOpMode().getGardenHive();
        HiveAprilTags.Hive blue = new GardenSideBlueAutoOpMode().getGardenHive();
        for (int id = 29; id <= 46; id++) {
            assertTrue(red.contains(id) == (id >= 30 && id <= 33));
            assertTrue(blue.contains(id) == (id >= 38 && id <= 41));
        }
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
