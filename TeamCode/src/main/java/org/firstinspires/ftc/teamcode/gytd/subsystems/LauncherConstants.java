package org.firstinspires.ftc.teamcode.gytd.subsystems;

/**
 * Tunable defaults for {@link LauncherSubsystem}.
 *
 * DEFAULT_TARGET_VELOCITY_RAD_PER_SEC is a conservative placeholder, NOT a measured value.
 * Before trusting this on the field:
 *   1. Run `Test: Launcher`.
 *   2. Use D-pad up/down to find the velocity that gives a good, repeatable shot.
 *   3. Put that measured value here so every TeleOp starts the launcher at the right speed.
 *
 * Why this file exists: previously nothing in the real TeleOp ever called
 * {@link LauncherSubsystem#setTargetVelocity(double)}, so the launcher's target velocity stayed at
 * its built-in default of 0.0 forever - meaning pressing the "spin up" button commanded the motor
 * to hold 0 velocity (effectively off) instead of actually launching. Applying this constant once
 * at OpMode init fixes that.
 *
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class LauncherConstants {
    private LauncherConstants() {
        // Utility class - no instantiation
    }

    // TODO: Replace with the real tuned value from Test: Launcher before competition use.
    public static final double DEFAULT_TARGET_VELOCITY_RAD_PER_SEC = 305.0;

    // Amount the target velocity changes per bumper press when live-tuning from the gamepad
    // (see RedTeamPedroTeleOp: gamepad2 left bumper decreases, right bumper increases).
    public static final double VELOCITY_STEP_RAD_PER_SEC = 25.0;

    public static final double ASSIST_DELAY_SECONDS = 2.5;
    public static final double ASSIST_ACTIVE_SECONDS = 5.0;
    // Both positions are placeholders; tune them carefully on the robot.
    public static final double LEFT_ASSIST_RESET_POSITION = 0.515;
    public static final double LEFT_ASSIST_ACTIVE_POSITION = 1.0;
    public static final double RIGHT_ASSIST_RESET_POSITION = 0.4;
    public static final double RIGHT_ASSIST_ACTIVE_POSITION = 1.0;
}
