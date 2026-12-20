package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.gytd.config.RobotTuning;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.ParkingStallDetector;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.ShotSequence;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.TagGate;
import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.TeleOpConstants;
import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.pathing.PedroFollowerFactory;
import org.firstinspires.ftc.teamcode.gytd.robot.Robot;
import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherConstants;
import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherSubsystem;
import org.firstinspires.ftc.teamcode.gytd.vision.HiveAprilTags;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/**
 * Shared garden-side autonomous behavior for both alliances.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public abstract class GardenSideAutoOpMode extends LinearOpMode {
    private enum State {
        START_FORWARD, WAIT_FOR_SHOT, TO_WAYPOINT, TO_PARK, RECOVERY_BACKUP, RECOVERY_LEFT,
        DONE, ABORTED
    }

    @Override
    public void runOpMode() {
        Robot robot = null;
        VisionPortal portal = null;
        Follower follower = null;
        try {
            PathingConfig.setUsePedroPathing(true);
            robot = new Robot(hardwareMap);
            RobotTuning tuning = robot.getHardware().getTuning();
            LauncherSubsystem launcher = robot.getLauncher();
            robot.configureLauncherAssist();
            launcher.setTargetVelocity(LauncherConstants.DEFAULT_TARGET_VELOCITY_RAD_PER_SEC);

            follower = PedroFollowerFactory.createTwoWheelFollower(hardwareMap, robot.getDrive());
            follower.setPose(getStartPose());

            AprilTagProcessor processor = new AprilTagProcessor.Builder().build();
            portal = new VisionPortal.Builder()
                    .setCamera(robot.getHardware().getWebcam())
                    .addProcessor(processor)
                    .build();

            telemetry.addLine(getRouteDescription());
            telemetry.addData("Robot tuning", tuning.name);
            telemetry.addData("Shot wait timeout (s)", tuning.autoShotWaitTimeoutS);
            telemetry.addLine("Verify webcam, launcher tuning, and hive clearance before running.");
            telemetry.update();
            waitForStart();
            if (isStopRequested()) {
                return;
            }

            Pose startPose = getStartPose();
            Pose shotTarget = createShotTarget(startPose, getForwardHeadingRad(),
                    tuning.autoStartForwardIn);
            followTo(follower, shotTarget);
            State state = State.START_FORWARD;
            double stateStart = getRuntime();
            double stableSince = -1;
            long lastValidTagNanos = 0;
            int lastTagId = -1;
            String observedTags = "none";
            ShotSequence shot = null;
            Pose parkTarget = null;
            boolean holdingParkTarget = false;
            boolean recoveryAttempted = false;
            State resumeParkingState = null;
            Pose recoveryTarget = null;
            Pose recoveryLeftTarget = null;
            boolean holdingRecoveryTarget = false;
            ParkingStallDetector stallDetector = new ParkingStallDetector();
            String result = "In progress";

            while (opModeIsActive() && state != State.DONE && state != State.ABORTED) {
                double now = getRuntime();
                boolean startParking = false;
                if (robot.getDrive().areBrakesEngaged()) {
                    follower.localizer.update();
                } else {
                    follower.update();
                }

                List<AprilTagDetection> detections = processor.getFreshDetections();
                if (detections != null) {
                    lastTagId = -1;
                    StringBuilder ids = new StringBuilder();
                    for (AprilTagDetection detection : detections) {
                        if (detection instanceof AprilTagSingleDetection) {
                            AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
                            if (ids.length() > 0) {
                                ids.append(", ");
                            }
                            ids.append(single.id);
                            if (lastTagId < 0 && getGardenHive().contains(single.id)) {
                                lastTagId = single.id;
                                lastValidTagNanos = single.frameAcquisitionNanoTime;
                            }
                        }
                    }
                    observedTags = ids.length() == 0 ? "none" : ids.toString();
                    if (lastTagId < 0) {
                        lastValidTagNanos = 0;
                    }
                }
                boolean validTag = TagGate.isFresh(lastValidTagNanos, System.nanoTime(),
                        portal.getCameraState() == VisionPortal.CameraState.STREAMING);

                if (state == State.START_FORWARD) {
                    if (isAtPose(follower.pose(), shotTarget)
                            || now - stateStart >= GardenAutoConstants.START_FORWARD_TIMEOUT_S) {
                        follower.stop();
                        follower.hold(shotTarget);
                        shot = new ShotSequence(now, tuning.autoShotWaitTimeoutS,
                                GardenAutoConstants.FIRE_DURATION_S);
                        state = State.WAIT_FOR_SHOT;
                        stateStart = now;
                        stableSince = -1;
                        result = "Start move complete; waiting to shoot";
                    }
                } else if (state == State.WAIT_FOR_SHOT) {
                    if (isAtPose(follower.pose(), shotTarget)) {
                        if (stableSince < 0) {
                            stableSince = now;
                        }
                    } else {
                        stableSince = -1;
                    }
                    boolean poseReady = stableSince >= 0
                            && now - stableSince >= TeleOpConstants.SHOOT_POSE_SETTLE_TIME_S;
                    if (poseReady && validTag && !robot.getDrive().areBrakesEngaged()) {
                        follower.stop();
                        robot.getDrive().engageBrakes();
                    } else if ((!poseReady || !validTag) && robot.getDrive().areBrakesEngaged()) {
                        launcher.stopLauncher();
                        robot.getDrive().releaseBrakes();
                        follower.hold(shotTarget);
                    }
                    launcher.updateState();
                    ShotSequence.State shotState = shot.update(now, poseReady && robot.getDrive().areBrakesEngaged(),
                            validTag, launcher.atTargetVelocity() && launcher.isAssistActivated());
                    if (shotState == ShotSequence.State.SPINNING_UP) {
                        if (launcher.getState() == LauncherSubsystem.LauncherState.OFF) {
                            launcher.startLauncher();
                        }
                    } else if (shotState == ShotSequence.State.FIRING) {
                        launcher.markFiring();
                    } else if (state == State.RECOVERY_BACKUP || state == State.RECOVERY_LEFT) {
                        if (!holdingRecoveryTarget && follower.atParametricEnd()) {
                            follower.hold(recoveryTarget);
                            holdingRecoveryTarget = true;
                        }
                        if (holdingRecoveryTarget && isAtRecoveryPose(follower.pose(), recoveryTarget)) {
                            if (state == State.RECOVERY_BACKUP) {
                                recoveryTarget = recoveryLeftTarget;
                                followTo(follower, recoveryTarget);
                                state = State.RECOVERY_LEFT;
                                stateStart = now;
                                holdingRecoveryTarget = false;
                            } else {
                                followTo(follower, parkTarget);
                                state = resumeParkingState;
                                stateStart = now;
                                holdingParkTarget = false;
                                stallDetector.reset();
                                result += "; recovery complete, retrying";
                            }
                        } else if (now - stateStart >= GardenAutoConstants.RECOVERY_LEG_TIMEOUT_S) {
                            state = State.ABORTED;
                            result += "; recovery timed out; stopped";
                        }
                    } else {
                        launcher.stopLauncher();
                    }

                    if (shotState == ShotSequence.State.COMPLETE
                            || shotState == ShotSequence.State.TIMED_OUT) {
                        result = shotState == ShotSequence.State.COMPLETE
                                ? "Shooting interval complete" : "Shot timed out; parking";
                        startParking = true;
                    }
                } else {
                    if (!holdingParkTarget && follower.atParametricEnd()) {
                        follower.hold(parkTarget);
                        holdingParkTarget = true;
                    }
                    if (holdingParkTarget && isAtPose(follower.pose(), parkTarget)) {
                        if (state == State.TO_WAYPOINT) {
                            parkTarget = getParkPose();
                            followTo(follower, parkTarget);
                            state = State.TO_PARK;
                            stateStart = now;
                            holdingParkTarget = false;
                        } else {
                            state = State.DONE;
                            result += "; parked at " + getParkLocation();
                        }
                    } else if (now - stateStart >= GardenAutoConstants.PARK_LEG_TIMEOUT_S) {
                        state = State.ABORTED;
                        result += "; parking leg timed out; stopped";
                    } else if (stallDetector.update(now, distanceTo(follower.pose(), parkTarget),
                            maxDrivePower(robot))) {
                        if (recoveryAttempted) {
                            state = State.ABORTED;
                            result += "; still stuck after recovery; stopped";
                        } else {
                            Pose current = follower.pose();
                            Pose backup = new Pose(
                                    current.x() - GardenAutoConstants.RECOVERY_BACKUP_IN * Math.cos(current.heading()),
                                    current.y() - GardenAutoConstants.RECOVERY_BACKUP_IN * Math.sin(current.heading()),
                                    current.heading());
                            Pose left = new Pose(
                                    backup.x() - GardenAutoConstants.RECOVERY_LEFT_IN * Math.sin(current.heading()),
                                    backup.y() + GardenAutoConstants.RECOVERY_LEFT_IN * Math.cos(current.heading()),
                                    current.heading());
                            if (!isInsideRecoveryBounds(current) || !isInsideRecoveryBounds(backup)
                                    || !isInsideRecoveryBounds(left)) {
                                state = State.ABORTED;
                                result += "; suspected stall near field edge; stopped";
                            } else {
                                recoveryAttempted = true;
                                resumeParkingState = state;
                                recoveryTarget = backup;
                                recoveryLeftTarget = left;
                                follower.stop();
                                followTo(follower, recoveryTarget);
                                state = State.RECOVERY_BACKUP;
                                stateStart = now;
                                holdingRecoveryTarget = false;
                                result += "; suspected stall, recovering";
                            }
                        }
                    }
                }

                if (startParking) {
                    launcher.stopLauncher();
                    robot.getDrive().releaseBrakes();
                    follower.stop();
                    parkTarget = getParkWaypoint();
                    followTo(follower, parkTarget);
                    state = State.TO_WAYPOINT;
                    stateStart = now;
                    holdingParkTarget = false;
                }

                Pose pose = follower.pose();
                telemetry.addData("State", state);
                telemetry.addData("Result", result);
                telemetry.addData("Pose", "(%.1f, %.1f, %.1f deg)",
                        pose.x(), pose.y(), Math.toDegrees(pose.heading()));
                telemetry.addData("Camera", portal.getCameraState());
                telemetry.addData("Tag", validTag ? Integer.toString(lastTagId) : "not visible");
                telemetry.addData("Observed tag IDs (last frame)", observedTags);
                telemetry.addData("Shot", shot == null ? "not started" : shot.getState());
                telemetry.addData("Drive powers", robot.getDrive().getMotorPowers());
                telemetry.addData("Brakes", robot.getDrive().areBrakesEngaged() ? "engaged" : "released");
                if (state == State.WAIT_FOR_SHOT) {
                    telemetry.addData("Shot wait remaining (s)", "%.1f",
                            Math.max(0, tuning.autoShotWaitTimeoutS - (now - stateStart)));
                }
                telemetry.addData("Launcher", "%s, %.1f / %.1f rad/s",
                        launcher.getStatus(), launcher.getVelocity(), launcher.getTargetVelocity());
                telemetry.update();
                idle();
            }

            telemetry.addData("Autonomous", result);
            telemetry.update();
        } finally {
            if (robot != null) {
                robot.getDrive().releaseBrakes();
            }
            if (follower != null) {
                follower.stop();
            }
            if (robot != null) {
                robot.shutdown();
            }
            if (portal != null) {
                portal.close();
            }
            PathingConfig.resetToLegacyDrive();
        }
    }

    private static void followTo(Follower follower, Pose target) {
        Pose start = follower.pose();
        follower.follow(line(start, target).linear(start.heading(), target.heading()));
    }

    static Pose createShotTarget(Pose startPose, double forwardHeadingRad, double distanceIn) {
        return new Pose(
                startPose.x() + Math.cos(forwardHeadingRad) * distanceIn,
                startPose.y() + Math.sin(forwardHeadingRad) * distanceIn,
                forwardHeadingRad);
    }

    protected abstract Pose getStartPose();

    protected abstract double getForwardHeadingRad();

    protected abstract Pose getParkWaypoint();

    protected abstract Pose getParkPose();

    protected abstract String getRouteDescription();

    protected abstract String getParkLocation();

    protected abstract HiveAprilTags.Hive getGardenHive();

    private static boolean isAtPose(Pose pose, Pose target) {
        return isAtPose(pose, target, TeleOpConstants.SHOOT_POSE_HEADING_TOLERANCE_RAD);
    }

    private static boolean isAtPose(Pose pose, Pose target, double headingTolerance) {
        return distanceTo(pose, target)
                <= TeleOpConstants.SHOOT_POSE_POSITION_TOLERANCE_IN
                && Math.abs(headingError(pose, target)) <= headingTolerance;
    }

    private static boolean isAtRecoveryPose(Pose pose, Pose target) {
        return distanceTo(pose, target) <= GardenAutoConstants.RECOVERY_POSITION_TOLERANCE_IN
                && Math.abs(headingError(pose, target))
                <= GardenAutoConstants.TURN_HEADING_TOLERANCE_RAD;
    }

    private static double distanceTo(Pose pose, Pose target) {
        return Math.hypot(target.x() - pose.x(), target.y() - pose.y());
    }

    static boolean isInsideRecoveryBounds(Pose pose) {
        double margin = GardenAutoConstants.RECOVERY_FIELD_MARGIN_IN;
        double max = GardenAutoConstants.FIELD_SIZE_IN - margin;
        return pose.x() >= margin && pose.x() <= max && pose.y() >= margin && pose.y() <= max;
    }

    private static double maxDrivePower(Robot robot) {
        return Math.max(Math.max(Math.abs(robot.getHardware().getFrontLeftDrive().getPower()),
                        Math.abs(robot.getHardware().getFrontRightDrive().getPower())),
                Math.max(Math.abs(robot.getHardware().getBackLeftDrive().getPower()),
                        Math.abs(robot.getHardware().getBackRightDrive().getPower())));
    }

    private static double headingError(Pose pose, Pose target) {
        return Math.atan2(Math.sin(target.heading() - pose.heading()),
                Math.cos(target.heading() - pose.heading()));
    }

}
