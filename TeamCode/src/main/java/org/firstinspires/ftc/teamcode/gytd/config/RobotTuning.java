package org.firstinspires.ftc.teamcode.gytd.config;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * Single place for the per-robot values that differ between bots or need field tuning:
 * IMU mounting, drive motor directions, Pedro follower gains, and the autonomous start move.
 * Edit only this file when deploying to a different robot.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class RobotTuning {
    // ---- IMU mounting ----
    public static final RevHubOrientationOnRobot.LogoFacingDirection IMU_LOGO_FACING_DIRECTION = RevHubOrientationOnRobot.LogoFacingDirection.UP;
    public static final RevHubOrientationOnRobot.UsbFacingDirection IMU_USB_FACING_DIRECTION = RevHubOrientationOnRobot.UsbFacingDirection.LEFT;

    // ---- Drive motor directions (positive power must drive the robot forward) ----
    public static final DcMotorSimple.Direction FRONT_LEFT_DIRECTION = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction FRONT_RIGHT_DIRECTION = DcMotorSimple.Direction.REVERSE;
    public static final DcMotorSimple.Direction BACK_LEFT_DIRECTION = DcMotorSimple.Direction.FORWARD;
    public static final DcMotorSimple.Direction BACK_RIGHT_DIRECTION = DcMotorSimple.Direction.REVERSE;

    // ---- Pedro follower gains ----
    // Translational P gain, and the larger gain used once the error exceeds the threshold.
    public static final double TRANSLATIONAL_KP = 0.04;
    public static final double TRANSLATIONAL_KP_FAR = 0.08;
    public static final double TRANSLATIONAL_FAR_THRESHOLD_IN = 2.5;
    // Heading feedback proportional gain.
    public static final double HEADING_KP = 0.20;

    public static final double MAX_FORWARD_VELOCITY_IN_PER_S = 18.0;
    public static final double MAX_STRAFE_VELOCITY_IN_PER_S = 18.0;
    public static final double FORWARD_DECELERATION_IN_PER_S2 = 18.0;
    public static final double STRAFE_DECELERATION_IN_PER_S2 = 18.0;

    // ---- Autonomous ----
    // >>> Distance (inches) the robot drives forward at the start of Auto, before reading the tag. <<<
    public static final double AUTO_START_FORWARD_IN = 4.0;

    // Maximum time to wait for the shot after the start move, before driving to the waypoint.
    // A completed shot starts the waypoint route sooner.
    public static final double AUTO_SHOT_WAIT_TIMEOUT_S = 10.0;

    private RobotTuning() {
    }
}
