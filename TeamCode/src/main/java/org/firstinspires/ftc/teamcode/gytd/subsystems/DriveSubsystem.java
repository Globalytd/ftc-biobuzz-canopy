package org.firstinspires.ftc.teamcode.gytd.subsystems;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.gytd.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.gytd.pathing.DriveBackend;
import org.firstinspires.ftc.teamcode.gytd.pathing.LegacyDriveBackend;
import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.pathing.PedroDriveBackend;

/**
 * Drive subsystem facade for the robot.
 * It now selects a backend so we can switch between legacy drive and Pedro Pathing later.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public class DriveSubsystem {
    private final RobotHardware hardware;
    private final DriveBackend backend;
    private final EncoderBrakes brakes;

    public DriveSubsystem(RobotHardware hardware) {
        this.hardware = hardware;
        this.brakes = new EncoderBrakes(new DcMotorEx[] { hardware.getFrontLeftDrive(),
                hardware.getFrontRightDrive(), hardware.getBackLeftDrive(), hardware.getBackRightDrive() });
        this.backend = PathingConfig.usePedroPathing()
                ? new PedroDriveBackend(hardware)
                : new LegacyDriveBackend(hardware);
    }

    public void clearCache() {
        hardware.clearBulkCache();
    }

    public void driveRobotCentric(double axial, double lateral, double yaw) {
        requireBrakesReleased();
        backend.driveRobotCentric(axial, lateral, yaw);
    }

    public void driveFieldCentric(double axial, double lateral, double yaw, double headingRadians) {
        requireBrakesReleased();
        backend.driveFieldCentric(axial, lateral, yaw, headingRadians);
    }

    public void setSpeedScale(double speedScale) {
        backend.setSpeedScale(speedScale);
    }

    public double getSpeedScale() {
        return backend.getSpeedScale();
    }

    public void stop() {
        releaseBrakes();
        backend.stop();
    }

    /** Caller must stop Pedro before engaging; do not update its drivetrain while brakes are on. */
    public void engageBrakes() {
        brakes.engage();
    }

    public void releaseBrakes() {
        brakes.release();
    }

    public boolean areBrakesEngaged() {
        return brakes.isEngaged();
    }

    private void requireBrakesReleased() {
        if (brakes.isEngaged()) {
            throw new IllegalStateException("Release drive brakes before commanding movement");
        }
    }

    public String getMotorPowers() {
        return backend.getMotorPowers();
    }

    public String getStatus() {
        return backend.getStatus();
    }

    public String getBackendName() {
        return backend.getBackendName();
    }

    public RobotHardware getHardware() {
        return hardware;
    }
}
