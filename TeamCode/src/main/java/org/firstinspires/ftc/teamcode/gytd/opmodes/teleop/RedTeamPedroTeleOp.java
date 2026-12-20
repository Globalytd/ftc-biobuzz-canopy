package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.LauncherSpeedControl;
import org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util.AssistTriggerControls;
import org.firstinspires.ftc.teamcode.gytd.pathing.PedroAutomationAssist;
import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.robot.Robot;
import org.firstinspires.ftc.teamcode.gytd.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.FlowerSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherConstants;
import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherSubsystem;

/**
 * RED team Pedro assist TeleOp.
 * All of the Pedro follower/route/state-machine logic now lives in the reusable
 * {@link PedroAutomationAssist} class. This OpMode only wires up gamepad buttons, drive, and the
 * launcher/intake mechanisms around it - making it easy to reuse the same assist behavior in other
 * field-centric TeleOps.
 * NOTE (2026-11-08): there is no magazine/indexer anymore - the team switched to a passive
 * gravity-fed chute from intake straight to the launcher wheel, so there is no "load"/"feed
 * one"/"reverse magazine" step.
 * NOTE (2026-11-08, later same day): intake/launcher moved from gamepad2 bumpers to gamepad2
 * joysticks - pushing the left stick forward/back runs intake forward/reverse, and pushing the
 * right stick forward spins up the launcher. This reads more naturally to drivers than holding a
 * bumper, and keeps both hands on the sticks instead of reaching for the bumpers.
 *
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
@TeleOp(name = "RED team Pedro", group = "TeleOp")
public class RedTeamPedroTeleOp extends LinearOpMode {
    // Joystick push past this magnitude counts as a deliberate command, not stick drift/noise.
    private static final double GAMEPAD2_STICK_DEADZONE = 0.2;

    private Robot robot;
    private DriveSubsystem drive;
    private FlowerSubsystem flower;
    private IntakeSubsystem intake;
    private LauncherSubsystem launcher;
    private PedroAutomationAssist assist;
    private final LauncherSpeedControl launcherSpeedControl = new LauncherSpeedControl();
    private final AssistTriggerControls triggerControls = new AssistTriggerControls();

    private boolean pendingShotRequest = false;
    private boolean lastShootButton = false;
    private boolean lastStopLauncherButton = false;
    private boolean lastStopAllButton = false;
    private boolean lastResetAssistButton = false;
    private boolean lastDecreaseVelocityButton = false;
    private boolean lastIncreaseVelocityButton = false;
    private boolean lastFlowerDeployButton = false;
    private boolean lastFlowerStowButton = false;

    private boolean lastCancel = false;
    private boolean lastResetHeadingButton = false;

    @Override
    public void runOpMode() {
        PathingConfig.setUsePedroPathing(true);

        while (!isStarted() && !isStopRequested()) {
            telemetry.addLine("RED team Pedro ready");
            telemetry.addLine("Hold both triggers = brakes; X = cancel (assists disabled)");
            telemetry.addLine("Left stick = drive, right stick = rotate");
            telemetry.addLine("Y = reset field heading (point robot field-forward and hold still)");
            telemetry.addLine("Gamepad 2 bumpers: launcher speed -/+");
            telemetry.addLine("Gamepad 2 D-pad up/down: deploy/stow flower");
            telemetry.addData("Pedro backend", PathingConfig.getActiveBackendName());
            telemetry.update();
            idle();
        }

        if (isStopRequested()) {
            return;
        }

        robot = new Robot(hardwareMap);
        drive = robot.getDrive();
        flower = robot.getFlower();
        intake = robot.getIntake();
        launcher = robot.getLauncher();
        robot.configureLauncherAssist();
        robot.configureFlower();
        assist = PedroAutomationAssist.createRedAssist(hardwareMap, robot.getDrive());

        // The launcher motor defaults to a target velocity of 0.0 until told otherwise - without
        // this, pressing the "spin up" button on gamepad2 would command 0 velocity (effectively
        // off). See LauncherConstants for how to re-tune this value using Test: Launcher.
        launcher.setTargetVelocity(LauncherConstants.DEFAULT_TARGET_VELOCITY_RAD_PER_SEC);

        telemetry.addLine("RED team Pedro initialized");
        telemetry.addData("Robot tuning", robot.getHardware().getTuning().name);
        telemetry.addData("Drive backend", drive.getBackendName());
        telemetry.addData("Drive status", drive.getStatus());
        telemetry.addData("Intake status", intake.getStatus());
        telemetry.update();

        waitForStart();

        try {
        while (opModeIsActive()) {
            updateAssistButtons();
            if (drive.areBrakesEngaged()) {
                assist.getFollower().localizer.update();
            } else {
                assist.update(getRuntime());
            }
            updateLauncherControls();
            updateFlowerControls();
            updateIntakeControls();
            updateManualDrive();

            Pose pose = assist.getPose();
            Pose targetPose = assist.getTargetPose();

            telemetry.addLine("RED team Pedro");
            telemetry.addData("Assist state", assist.getState());
            telemetry.addData("Active side", assist.getActiveSide());
            telemetry.addData("Path Segment", "%d/%d",
                    Math.min(assist.getSegmentIndex() + 1, Math.max(assist.getSegmentCount(), 1)),
                    Math.max(assist.getSegmentCount(), 1));
            telemetry.addData("Path Deviation (in)", "%.2f", assist.getCurrentSegmentDeviationInches());
            telemetry.addData("Field heading (rad)", "%.3f", robot.getHardware().getHeadingRadians());
            telemetry.addData("Pose", "(%.2f, %.2f, %.3f)", pose.x(), pose.y(), pose.heading());
            telemetry.addData("Assist Target", "(%.2f, %.2f, %.3f)", targetPose.x(), targetPose.y(), targetPose.heading());
            telemetry.addData("Shoot Position Error (in)", "%.2f", assist.getPositionErrorInches());
            telemetry.addData("Shoot Heading Error (deg)", "%.1f", Math.toDegrees(assist.getHeadingErrorRadians()));
            telemetry.addData("Shooting Allowed", assist.isShootingAllowed());
            telemetry.addData("Shot Pause Reason", assist.isPausedForPoseRecovery() ? "Re-centering at shoot pose" : "none");
            telemetry.addData("Drive backend", drive.getBackendName());
            telemetry.addData("Brakes", drive.areBrakesEngaged() ? "engaged" : "released");
            telemetry.addData("Speed scale", drive.getSpeedScale());
            telemetry.addData("Launcher", launcher.getStatus());
            telemetry.addData("Launcher assist", launcher.isAssistActivated() ? "active" : "reset/waiting");
            telemetry.addData("Launcher Velocity", "%.2f / %.2f", launcher.getVelocity(), launcher.getTargetVelocity());
            telemetry.addData("G2 right stick Y / bumpers L,R", "%.2f / %b,%b",
                    gamepad2.right_stick_y, gamepad2.left_bumper, gamepad2.right_bumper);
            telemetry.addData("Launch motor mode/power", "%s / %.2f",
                    robot.getHardware().getLaunchMotor().getMode(),
                    robot.getHardware().getLaunchMotor().getPower());
            telemetry.addData("Launch motor raw ticks/s", "%.1f",
                    robot.getHardware().getLaunchMotor().getVelocity());
            telemetry.addData("Pending Shot", pendingShotRequest);
            telemetry.addData("Flower", flower.getStatus());
            telemetry.addData("Intake", intake.getStatus());
            telemetry.addData("Pedro progress", "%.2f", assist.getFollower().completion());
            telemetry.addData("Busy", assist.getFollower().isBusy());
            telemetry.update();
            idle();
        }

        } finally {
            robot.shutdown();
        }
    }

    private void updateAssistButtons() {
        AssistTriggerControls.Action action = triggerControls.update(gamepad1.left_trigger_pressed,
                gamepad1.right_trigger_pressed, getRuntime());
        boolean cancelPressed = gamepad1.x && !lastCancel;
        boolean resetHeadingPressed = gamepad1.y && !lastResetHeadingButton;

        if (action == AssistTriggerControls.Action.BRAKE) {
            if (!drive.areBrakesEngaged()) {
                stopLaunchingMechanisms();
                assist.cancel();
                drive.engageBrakes();
            }
        } else {
            drive.releaseBrakes();
        }

        // Loading-side / garden-side assists are disabled to avoid inadvertent single-trigger
        // starts; only the both-triggers BRAKE chord is active.

        if (cancelPressed) {
            triggerControls.cancelPending();
            stopLaunchingMechanisms();
            if (!drive.areBrakesEngaged()) {
                assist.cancel();
                drive.stop();
            }
        }

        if (resetHeadingPressed && !assist.isActive()) {
            assist.resetFieldHeading(robot.getHardware());
        }

        lastCancel = gamepad1.x;
        lastResetHeadingButton = gamepad1.y;
    }

    private void updateManualDrive() {
        // Driver control is active whenever the assist sequence is not following a path.
        if (assist.isActive() || drive.areBrakesEngaged()) {
            return;
        }

        if (gamepad1.left_bumper) {
            drive.setSpeedScale(0.45);
        } else {
            drive.setSpeedScale(1.0);
        }

        double axial = -gamepad1.left_stick_y;
        double lateral = gamepad1.left_stick_x;
        double yaw = gamepad1.right_stick_x;

        // Keep the same field-centric convention as the existing TeleOp.
        drive.driveFieldCentric(axial, lateral, yaw, robot.getHardware().getHeadingRadians());
    }

    private void updateLauncherControls() {
        launcherSpeedControl.update(launcher, gamepad2.left_bumper, gamepad2.right_bumper);
        boolean shootPressed = gamepad2.a && !lastShootButton;
        boolean stopLauncherPressed = gamepad2.b && !lastStopLauncherButton;
        boolean stopAllPressed = gamepad2.x && !lastStopAllButton;
        // Push the right stick forward (away from the driver) to spin up the launcher.
        // Pull the right stick back (toward the driver) to reverse the launcher wheel, e.g. to
        // clear a jammed game piece out of the gravity-fed chute.
        boolean spinUpRequested = -gamepad2.right_stick_y > GAMEPAD2_STICK_DEADZONE;
        boolean reverseRequested = -gamepad2.right_stick_y < -GAMEPAD2_STICK_DEADZONE;
        // Bumpers live-tune the launcher's target velocity: left = slower, right = faster.
        boolean decreaseVelocityPressed = gamepad2.left_bumper && !lastDecreaseVelocityButton;
        boolean increaseVelocityPressed = gamepad2.right_bumper && !lastIncreaseVelocityButton;

        boolean pausedForPoseRecovery = assist.isPausedForPoseRecovery();

        if (decreaseVelocityPressed) {
            launcher.adjustTargetVelocity(-LauncherConstants.VELOCITY_STEP_RAD_PER_SEC);
        }
        if (increaseVelocityPressed) {
            launcher.adjustTargetVelocity(LauncherConstants.VELOCITY_STEP_RAD_PER_SEC);
        }

        if (gamepad2.y && !lastResetAssistButton) {
            launcher.resetAssistServos();
        }
        lastResetAssistButton = gamepad2.y;

        // Keep the launcher available for manual use at any time.
        if (stopLauncherPressed || stopAllPressed) {
            stopLaunchingMechanisms();
        } else if (reverseRequested) {
            launcher.reverseLauncher();
        } else if (spinUpRequested) {
            launcher.startLauncher();
        } else if (launcher.getState() != LauncherSubsystem.LauncherState.OFF) {
            launcher.stopLauncher();
        }

        launcher.updateState();

        if (shootPressed) {
            pendingShotRequest = true;
        }

        // With a gravity-fed chute there is no feed motor to trigger - once the launcher is at
        // target speed and every safety gate (Pedro pose recovery, shoot-pose hold) is open, a game
        // piece already sitting against the spinning wheel will launch on its own. We still track
        // "firing" for telemetry/future sensor-gating, we just no longer call a feed method.
        if (pendingShotRequest && assist.isShootingAllowed() && !pausedForPoseRecovery) {
            if (launcher.atTargetVelocity()) {
                launcher.markFiring();
                pendingShotRequest = false;
            }
        }

        lastShootButton = gamepad2.a;
        lastStopLauncherButton = gamepad2.b;
        lastStopAllButton = gamepad2.x;
        lastDecreaseVelocityButton = gamepad2.left_bumper;
        lastIncreaseVelocityButton = gamepad2.right_bumper;
    }

    private void updateIntakeControls() {
        // Push the left stick forward (away from the driver) for intake, pull it back to reverse.
        double intakeStick = -gamepad2.left_stick_y;
        if (intakeStick > GAMEPAD2_STICK_DEADZONE) {
            intake.intake();
        } else if (intakeStick < -GAMEPAD2_STICK_DEADZONE) {
            intake.reverse();
        } else {
            intake.stop();
        }
    }

    private void updateFlowerControls() {
        boolean deployPressed = gamepad2.dpad_up && !lastFlowerDeployButton;
        boolean stowPressed = gamepad2.dpad_down && !lastFlowerStowButton;

        if (deployPressed) {
            flower.deploy();
        } else if (stowPressed) {
            flower.stow();
        }

        lastFlowerDeployButton = gamepad2.dpad_up;
        lastFlowerStowButton = gamepad2.dpad_down;
    }

    private void stopLaunchingMechanisms() {
        pendingShotRequest = false;
        launcher.stopLauncher();
    }
}
