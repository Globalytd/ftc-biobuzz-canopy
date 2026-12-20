package org.firstinspires.ftc.teamcode.gytd.config;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

/**
 * Per-robot IMU mounting, drive directions, Pedro gains, and autonomous tuning.
 * Select a profile by naming the configured IMU as specified below.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class RobotTuning {
    public static final String FIXED_IMU_NAME = "imu_fixed";
    public static final String TURRET_IMU_NAME = "imu_turret";

    // Both profiles start with the existing robot's values. Measure and tune each robot separately.
    public static final RobotTuning FIXED_LAUNCH = new RobotTuning(
            "Fixed launch", FIXED_IMU_NAME,
            RevHubOrientationOnRobot.LogoFacingDirection.UP,
            RevHubOrientationOnRobot.UsbFacingDirection.LEFT,
            // Motor directions: front left, front right, back left, back right.
            DcMotorSimple.Direction.REVERSE, DcMotorSimple.Direction.REVERSE,
            DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE,
            0.04, // Translation P.
            0.08, // Translation P for large errors.
            2.5,  // Large-error threshold (in).
            0.20, // Heading P.
            18.0, // Maximum forward velocity (in/s).
            18.0, // Maximum strafe velocity (in/s).
            18.0, // Forward deceleration (in/s^2).
            18.0, // Strafe deceleration (in/s^2).
            4.0,  // Auto start distance (in).
            10.0); // Auto shot wait timeout (s).

    public static final RobotTuning TURRET_LAUNCH = new RobotTuning(
            "Turret launch", TURRET_IMU_NAME,
            RevHubOrientationOnRobot.LogoFacingDirection.UP,
            RevHubOrientationOnRobot.UsbFacingDirection.FORWARD,
            // Motor directions: front left, front right, back left, back right.
            DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.FORWARD,
            DcMotorSimple.Direction.FORWARD, DcMotorSimple.Direction.REVERSE,
            0.04, // Translation P.
            0.08, // Translation P for large errors.
            2.5,  // Large-error threshold (in).
            0.40, // Heading P.
            18.0, // Maximum forward velocity (in/s).
            18.0, // Maximum strafe velocity (in/s).
            18.0, // Forward deceleration (in/s^2).
            18.0, // Strafe deceleration (in/s^2).
            4.0,  // Auto start distance (in).
            10.0); // Auto shot wait timeout (s).

    public final String name;
    public final String imuName;
    public final RevHubOrientationOnRobot.LogoFacingDirection imuLogoFacingDirection;
    public final RevHubOrientationOnRobot.UsbFacingDirection imuUsbFacingDirection;
    public final DcMotorSimple.Direction frontLeftDirection;
    public final DcMotorSimple.Direction frontRightDirection;
    public final DcMotorSimple.Direction backLeftDirection;
    public final DcMotorSimple.Direction backRightDirection;
    public final double translationalKp;
    public final double translationalKpFar;
    public final double translationalFarThresholdIn;
    public final double headingKp;
    public final double maxForwardVelocityInPerS;
    public final double maxStrafeVelocityInPerS;
    public final double forwardDecelerationInPerS2;
    public final double strafeDecelerationInPerS2;
    public final double autoStartForwardIn;
    public final double autoShotWaitTimeoutS;

    private RobotTuning(String name, String imuName,
                        RevHubOrientationOnRobot.LogoFacingDirection logo,
                        RevHubOrientationOnRobot.UsbFacingDirection usb,
                        DcMotorSimple.Direction frontLeft, DcMotorSimple.Direction frontRight,
                        DcMotorSimple.Direction backLeft, DcMotorSimple.Direction backRight,
                        double translationalKp, double translationalKpFar,
                        double translationalFarThresholdIn, double headingKp,
                        double maxForwardVelocityInPerS, double maxStrafeVelocityInPerS,
                        double forwardDecelerationInPerS2, double strafeDecelerationInPerS2,
                        double autoStartForwardIn, double autoShotWaitTimeoutS) {
        this.name = name;
        this.imuName = imuName;
        this.imuLogoFacingDirection = logo;
        this.imuUsbFacingDirection = usb;
        this.frontLeftDirection = frontLeft;
        this.frontRightDirection = frontRight;
        this.backLeftDirection = backLeft;
        this.backRightDirection = backRight;
        this.translationalKp = translationalKp;
        this.translationalKpFar = translationalKpFar;
        this.translationalFarThresholdIn = translationalFarThresholdIn;
        this.headingKp = headingKp;
        this.maxForwardVelocityInPerS = maxForwardVelocityInPerS;
        this.maxStrafeVelocityInPerS = maxStrafeVelocityInPerS;
        this.forwardDecelerationInPerS2 = forwardDecelerationInPerS2;
        this.strafeDecelerationInPerS2 = strafeDecelerationInPerS2;
        this.autoStartForwardIn = autoStartForwardIn;
        this.autoShotWaitTimeoutS = autoShotWaitTimeoutS;
    }

    public static RobotTuning fromHardwareMap(HardwareMap hardwareMap) {
        return select(hardwareMap.tryGet(IMU.class, FIXED_IMU_NAME) != null,
                hardwareMap.tryGet(IMU.class, TURRET_IMU_NAME) != null);
    }

    static RobotTuning select(boolean hasFixedImu, boolean hasTurretImu) {
        if (hasFixedImu == hasTurretImu) {
            throw new IllegalStateException("Configure exactly one robot IMU: "
                    + FIXED_IMU_NAME + " or " + TURRET_IMU_NAME);
        }
        return hasFixedImu ? FIXED_LAUNCH : TURRET_LAUNCH;
    }

    public RevHubOrientationOnRobot imuOrientation() {
        return new RevHubOrientationOnRobot(imuLogoFacingDirection, imuUsbFacingDirection);
    }
}
