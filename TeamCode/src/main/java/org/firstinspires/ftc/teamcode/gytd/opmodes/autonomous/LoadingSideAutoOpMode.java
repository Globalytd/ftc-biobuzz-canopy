package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static com.pedropathing.api.Paths.line;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.LoadingAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.ParkingStallDetector;
import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.TeleOpConstants;
import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.pathing.PedroFollowerFactory;
import org.firstinspires.ftc.teamcode.gytd.robot.Robot;

/** Shared loading-side autonomous behavior for both alliances. */
public abstract class LoadingSideAutoOpMode extends LinearOpMode {

    @Override
    public void runOpMode() {
        Robot robot = null;
        Follower follower = null;
        try {
            PathingConfig.setUsePedroPathing(true);
            robot = new Robot(hardwareMap);
            follower = PedroFollowerFactory.createTwoWheelFollower(hardwareMap, robot.getDrive());
            Pose start = getStartPose();
            Pose target = getTargetPose();
            follower.setPose(start);

            telemetry.addData("Route", "%s to %s", getStartLocation(), getTargetLocation());
            telemetry.addData("Robot tuning", robot.getHardware().getTuning().name);
            telemetry.addData("Starting heading (degrees)", "%.0f", Math.toDegrees(start.heading()));
            telemetry.addLine("Diagonal path: verify field-edge and obstacle clearance.");
            telemetry.update();
            waitForStart();
            if (isStopRequested()) {
                return;
            }

            follower.follow(line(start, target).linear(start.heading(), target.heading()));
            double startTime = getRuntime();
            ParkingStallDetector stallDetector = new ParkingStallDetector();
            boolean holdingTarget = false;
            String result = "Driving to " + getTargetLocation();

            while (opModeIsActive()) {
                follower.update();
                Pose pose = follower.pose();
                double now = getRuntime();
                if (!holdingTarget && follower.atParametricEnd()) {
                    follower.hold(target);
                    holdingTarget = true;
                }
                if (holdingTarget && isAtTarget(pose, target)) {
                    result = "Reached " + getTargetLocation();
                } else if (now - startTime >= LoadingAutoConstants.MOVE_TIMEOUT_S) {
                    result = "Move timed out; stopped";
                } else if (stallDetector.update(now, distanceToTarget(pose, target), maxDrivePower(robot))) {
                    result = "Suspected stall; stopped";
                } else {
                    telemetry.addData("Status", result);
                    telemetry.addData("Pose", "(%.1f, %.1f, %.1f deg)",
                            pose.x(), pose.y(), Math.toDegrees(pose.heading()));
                    telemetry.addData("Distance to " + getTargetLocation() + " (in)",
                            "%.1f", distanceToTarget(pose, target));
                    telemetry.update();
                    idle();
                    continue;
                }
                break;
            }
            telemetry.addData("Autonomous", result);
            telemetry.update();
        } finally {
            if (follower != null) {
                follower.stop();
            }
            if (robot != null) {
                robot.shutdown();
            }
            PathingConfig.resetToLegacyDrive();
        }
    }

    protected abstract Pose getStartPose();

    protected abstract Pose getTargetPose();

    protected abstract String getStartLocation();

    protected abstract String getTargetLocation();

    static boolean isAtTarget(Pose pose, Pose target) {
        double headingError = Math.atan2(Math.sin(target.heading() - pose.heading()),
                Math.cos(target.heading() - pose.heading()));
        return distanceToTarget(pose, target) <= TeleOpConstants.SHOOT_POSE_POSITION_TOLERANCE_IN
                && Math.abs(headingError) <= GardenAutoConstants.TURN_HEADING_TOLERANCE_RAD;
    }

    private static double distanceToTarget(Pose pose, Pose target) {
        return Math.hypot(target.x() - pose.x(), target.y() - pose.y());
    }

    private static double maxDrivePower(Robot robot) {
        return Math.max(Math.max(Math.abs(robot.getHardware().getFrontLeftDrive().getPower()),
                        Math.abs(robot.getHardware().getFrontRightDrive().getPower())),
                Math.max(Math.abs(robot.getHardware().getBackLeftDrive().getPower()),
                        Math.abs(robot.getHardware().getBackRightDrive().getPower())));
    }
}
