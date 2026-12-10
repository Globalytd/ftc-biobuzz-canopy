package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.TeleOpConstants;
import org.junit.Test;

public class GardenAutoConstantsTest {
    @Test
    public void parkingWaypointIsA3AndFinishIsA5FacingNinety() {
        assertEquals(12.0, GardenAutoConstants.RED_PARK_WAYPOINT.x(), 0.0001);
        assertEquals(60.0, GardenAutoConstants.RED_PARK_WAYPOINT.y(), 0.0001);
        assertEquals(12.0, GardenAutoConstants.RED_PARK.x(), 0.0001);
        assertEquals(108.0, GardenAutoConstants.RED_PARK.y(), 0.0001);
        assertEquals(Math.PI / 2, GardenAutoConstants.RED_PARK.heading(), 0.0001);
    }

    @Test
    public void initialTurnToleranceDoesNotChangeShootingTolerance() {
        assertEquals(Math.toRadians(9), GardenAutoConstants.TURN_HEADING_TOLERANCE_RAD, 0.0001);
        assertEquals(Math.toRadians(6), TeleOpConstants.SHOOT_POSE_HEADING_TOLERANCE_RAD, 0.0001);
    }
}
