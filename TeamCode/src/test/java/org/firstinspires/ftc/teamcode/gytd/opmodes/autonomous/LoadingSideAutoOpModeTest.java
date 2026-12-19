package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.TeleOpConstants;
import org.junit.Test;

public class LoadingSideAutoOpModeTest {
    @Test
    public void blueRouteRunsFromE1ToF2FacingRowSix() {
        LoadingSideBlueAutoOpMode blue = new LoadingSideBlueAutoOpMode();
        assertEquals(108.0, blue.getStartPose().x(), 0.0001);
        assertEquals(12.0, blue.getStartPose().y(), 0.0001);
        assertEquals(132.0, blue.getTargetPose().x(), 0.0001);
        assertEquals(36.0, blue.getTargetPose().y(), 0.0001);
        assertEquals(Math.PI / 2, blue.getStartPose().heading(), 0.0001);
        assertEquals(blue.getStartPose().heading(), blue.getTargetPose().heading(), 0.0001);
        assertEquals("E1", blue.getStartLocation());
        assertEquals("F2", blue.getTargetLocation());
    }

    @Test
    public void arrivalRequiresPositionAndHeading() {
        Pose target = new LoadingSideBlueAutoOpMode().getTargetPose();
        assertTrue(LoadingSideAutoOpMode.isAtTarget(new Pose(132, 36, -3 * Math.PI / 2), target));
        assertFalse(LoadingSideAutoOpMode.isAtTarget(new Pose(
                132 - TeleOpConstants.SHOOT_POSE_POSITION_TOLERANCE_IN - 0.01,
                36, Math.PI / 2), target));
        assertFalse(LoadingSideAutoOpMode.isAtTarget(new Pose(132, 36, Math.toRadians(100)),
                target));
    }

    @Test
    public void redRouteRunsFromB6ToA5FacingRowOne() {
        LoadingSideRedAutoOpMode red = new LoadingSideRedAutoOpMode();
        assertEquals(36.0, red.getStartPose().x(), 0.0001);
        assertEquals(132.0, red.getStartPose().y(), 0.0001);
        assertEquals(3 * Math.PI / 2, red.getStartPose().heading(), 0.0001);
        assertEquals(12.0, red.getTargetPose().x(), 0.0001);
        assertEquals(108.0, red.getTargetPose().y(), 0.0001);
        assertEquals(red.getStartPose().heading(), red.getTargetPose().heading(), 0.0001);
        assertEquals("B6", red.getStartLocation());
        assertEquals("A5", red.getTargetLocation());
        assertTrue(LoadingSideAutoOpMode.isAtTarget(new Pose(12, 108, -Math.PI / 2),
                red.getTargetPose()));
        assertFalse(LoadingSideAutoOpMode.isAtTarget(new Pose(12, 108, Math.toRadians(280)),
                red.getTargetPose()));
        assertFalse(LoadingSideAutoOpMode.isAtTarget(new Pose(132, 108, 3 * Math.PI / 2),
                red.getTargetPose()));
    }

    @Test
    public void allianceModesKeepTheirDriverStationNames() {
        Autonomous blue = LoadingSideBlueAutoOpMode.class.getAnnotation(Autonomous.class);
        Autonomous red = LoadingSideRedAutoOpMode.class.getAnnotation(Autonomous.class);
        assertEquals("Blue Loading side", blue.name());
        assertEquals("Blue Auto", blue.group());
        assertEquals("Red Loading side", red.name());
        assertEquals("Red Auto", red.group());
    }
}
