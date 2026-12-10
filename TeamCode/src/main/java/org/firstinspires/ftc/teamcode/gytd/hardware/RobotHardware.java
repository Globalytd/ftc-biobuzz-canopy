package org.firstinspires.ftc.teamcode.gytd.hardware;

import com.qualcomm.hardware.lynx.LynxModule;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.teamcode.gytd.config.RobotTuning;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

import java.util.List;

/**
 * Central hardware container for the GYTD robot.
 * Holds references to all hardware devices and manages their lifecycle.
 *
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public class RobotHardware {
    private final HardwareMap hardwareMap;
    private DcMotorEx frontLeftDrive;
    private DcMotorEx frontRightDrive;
    private DcMotorEx backLeftDrive;
    private DcMotorEx backRightDrive;
    private DcMotorEx intakeMotor;
    private DcMotorEx launchMotor;
    private IMU imu;
    private WebcamName webcam;
    private List<LynxModule> lynxModules;

    public RobotHardware(HardwareMap hardwareMap) {
        this.hardwareMap = hardwareMap;
        init();
    }

    private void init() {
        frontLeftDrive = hardwareMap.get(DcMotorEx.class, HardwareConstants.FRONT_LEFT_DRIVE);
        frontRightDrive = hardwareMap.get(DcMotorEx.class, HardwareConstants.FRONT_RIGHT_DRIVE);
        backLeftDrive = hardwareMap.get(DcMotorEx.class, HardwareConstants.BACK_LEFT_DRIVE);
        backRightDrive = hardwareMap.get(DcMotorEx.class, HardwareConstants.BACK_RIGHT_DRIVE);

        // Positive axial input should move the robot forward.
        assert frontLeftDrive != null;
        frontLeftDrive.setDirection(RobotTuning.FRONT_LEFT_DIRECTION);
        assert backLeftDrive != null;
        backLeftDrive.setDirection(RobotTuning.BACK_LEFT_DIRECTION);
        assert frontRightDrive != null;
        frontRightDrive.setDirection(RobotTuning.FRONT_RIGHT_DIRECTION);
        assert backRightDrive != null;
        backRightDrive.setDirection(RobotTuning.BACK_RIGHT_DIRECTION);

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize intake motor
        intakeMotor = hardwareMap.get(DcMotorEx.class, HardwareConstants.INTAKE_MOTOR);
        intakeMotor.setDirection(DcMotorSimple.Direction.REVERSE);
        intakeMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        // Initialize intake motor
        launchMotor = hardwareMap.get(DcMotorEx.class, HardwareConstants.LAUNCH_MOTOR);
        launchMotor.setDirection(DcMotorSimple.Direction.FORWARD);
        launchMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        imu = hardwareMap.get(IMU.class, HardwareConstants.IMU_NAME);
        IMU.Parameters parameters = new IMU.Parameters(HardwareConstants.IMU_ORIENTATION_ON_ROBOT);
        imu.initialize(parameters);
        imu.resetYaw();

        lynxModules = hardwareMap.getAll(LynxModule.class);
        for (LynxModule module : lynxModules) {
            module.setBulkCachingMode(LynxModule.BulkCachingMode.AUTO);
        }
    }

    public HardwareMap getHardwareMap() {
        return hardwareMap;
    }

    public DcMotorEx getFrontLeftDrive() {
        return frontLeftDrive;
    }

    public DcMotorEx getFrontRightDrive() {
        return frontRightDrive;
    }

    public DcMotorEx getBackLeftDrive() {
        return backLeftDrive;
    }

    public DcMotorEx getBackRightDrive() {
        return backRightDrive;
    }

    public DcMotorEx getIntakeMotor() {
        return intakeMotor;
    }

    public DcMotorEx getLaunchMotor() {
        return launchMotor;
    }

    /** Look up the camera on demand so OpModes that do not use vision need no webcam. */
    public WebcamName getWebcam() {
        if (webcam == null) {
            webcam = hardwareMap.get(WebcamName.class, HardwareConstants.WEBCAM_NAME);
        }
        return webcam;
    }

    public double getHeadingRadians() {
        return imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
    }

    public void resetYaw() {
        imu.resetYaw();
    }

    public void clearBulkCache() {
        for (LynxModule module : lynxModules) {
            if (module.getBulkCachingMode() == LynxModule.BulkCachingMode.AUTO) {
                module.clearBulkCache();
            }
        }
    }

    public void shutdown() {
        frontLeftDrive.setPower(0.0);
        frontRightDrive.setPower(0.0);
        backLeftDrive.setPower(0.0);
        backRightDrive.setPower(0.0);
        intakeMotor.setPower(0.0);
    }
}
