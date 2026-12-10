package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

import com.pedropathing.math.Pose;

/**
 * Initial values to verify and tune on the field before using this autonomous in a match.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class GardenAutoConstants {
    public static final int RED_GARDEN_FIRST_TAG_ID = 34;
    public static final int RED_GARDEN_LAST_TAG_ID = 37;
    public static final int BLUE_GARDEN_FIRST_TAG_ID = 42;
    public static final int BLUE_GARDEN_LAST_TAG_ID = 45;

    public static final Pose RED_START = new Pose(60.0, 12.0, 0.0);
    public static final Pose BLUE_START = new Pose(84.0, 132.0, Math.toRadians(180.0));
    public static final double SEARCH_DISTANCE_IN = 12.0;
    public static final double SEARCH_DISTANCE_TOLERANCE_IN = 0.25;
    public static final double FORWARD_HEADING_RAD = Math.toRadians(90.0);
    public static final double BLUE_FORWARD_HEADING_RAD = Math.toRadians(270.0);
    public static final double TURN_HEADING_TOLERANCE_RAD = Math.toRadians(9.0);
    public static final Pose RED_PARK_WAYPOINT = new Pose(12.0, 60.0, Math.toRadians(90.0));
    public static final Pose RED_PARK = new Pose(12.0, 108.0, Math.toRadians(90.0));
    public static final Pose BLUE_PARK_WAYPOINT = new Pose(132.0, 84.0, BLUE_FORWARD_HEADING_RAD);
    public static final Pose BLUE_PARK = new Pose(132.0, 36.0, BLUE_FORWARD_HEADING_RAD);

    public static final double TURN_TIMEOUT_S = 10.0;
    public static final double SEARCH_TIMEOUT_S = 10.0;
    public static final double START_FORWARD_TIMEOUT_S = 3.0;
    public static final double PARK_LEG_TIMEOUT_S = 10.0;
    public static final double SHOOT_WAIT_TIMEOUT_S = 15.0;
    public static final double FIRE_DURATION_S = 2.0;
    public static final double TAG_MAX_AGE_S = 0.3;

    public static final double STUCK_WINDOW_S = 2.0;
    public static final double STUCK_MIN_PROGRESS_IN = 0.75;
    public static final double STUCK_MIN_MOTOR_POWER = 0.12;
    public static final double RECOVERY_BACKUP_IN = 2.0;
    public static final double RECOVERY_LEFT_IN = 2.0;
    public static final double RECOVERY_POSITION_TOLERANCE_IN = 0.5;
    public static final double RECOVERY_LEG_TIMEOUT_S = 5.0;
    public static final double RECOVERY_FIELD_MARGIN_IN = 14.0;
    public static final double FIELD_SIZE_IN = 144.0;

    private GardenAutoConstants() {
    }
}
