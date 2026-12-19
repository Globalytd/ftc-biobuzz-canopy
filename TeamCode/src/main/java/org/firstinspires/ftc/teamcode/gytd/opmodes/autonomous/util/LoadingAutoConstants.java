package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

import com.pedropathing.math.Pose;

/** Loading-side route poses and timing; verify these on the field. */
public final class LoadingAutoConstants {
    public static final Pose BLUE_START = new Pose(108.0, 12.0, Math.toRadians(90.0));
    public static final Pose BLUE_TARGET = new Pose(132.0, 36.0, Math.toRadians(90.0));
    public static final Pose RED_START = new Pose(36.0, 132.0, Math.toRadians(270.0));
    public static final Pose RED_TARGET = new Pose(12.0, 108.0, Math.toRadians(270.0));
    public static final double MOVE_TIMEOUT_S = 10.0;

    private LoadingAutoConstants() {
    }
}
