package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.ParkingStallDetector;
import org.junit.Test;

public class ParkingStallDetectorTest {
    @Test
    public void detectsInsufficientProgressOnlyAfterWindowWithDrivePower() {
        ParkingStallDetector detector = new ParkingStallDetector();
        assertFalse(detector.update(0, 20, 0.2));
        assertFalse(detector.update(1.99, 19.5, 0.2));
        assertTrue(detector.update(2, 19.5, 0.2));
    }

    @Test
    public void sufficientProgressAndLowPowerResetDoNotTrigger() {
        ParkingStallDetector detector = new ParkingStallDetector();
        assertFalse(detector.update(0, 20, 0.2));
        assertFalse(detector.update(2, 19.25, 0.2));
        assertFalse(detector.update(3, 19.25, 0.01));
        assertFalse(detector.update(10, 19.25, 0.2));
        assertTrue(detector.update(12, 19.25, 0.2));
    }

    @Test
    public void recoveryBoundsKeepClearOfFieldEdges() {
        assertTrue(GardenSideAutoOpMode.isInsideRecoveryBounds(new Pose(14, 14, 0)));
        assertTrue(GardenSideAutoOpMode.isInsideRecoveryBounds(new Pose(130, 130, 0)));
        assertFalse(GardenSideAutoOpMode.isInsideRecoveryBounds(new Pose(13.99, 60, 0)));
        assertFalse(GardenSideAutoOpMode.isInsideRecoveryBounds(new Pose(60, 130.01, 0)));
    }
}
