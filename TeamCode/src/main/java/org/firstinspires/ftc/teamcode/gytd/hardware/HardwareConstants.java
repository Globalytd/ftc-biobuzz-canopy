package org.firstinspires.ftc.teamcode.gytd.hardware;

/**
 * Hardware device names and configuration constants.
 * Update these to match your robot's hardware configuration.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public class HardwareConstants {
    // Drive motor names
    public static final String FRONT_LEFT_DRIVE = "front_left_drive";
    public static final String FRONT_RIGHT_DRIVE = "front_right_drive";
    public static final String BACK_LEFT_DRIVE = "back_left_drive";
    public static final String BACK_RIGHT_DRIVE = "back_right_drive";

    // Intake device names (placeholders)
    public static final String INTAKE_MOTOR = "intake_motor";
    public static final String LAUNCH_MOTOR = "launch_motor";

    public static final String LEFT_POLLEN_SERVO = "left_pollen_servo";
    public static final String RIGHT_NECTAR_SERVO = "right_nectar_servo";
    public static final String RIGHT_FLOWER_SERVO = "right_flower_servo";

    // Camera names in Robot Configuration. The garden autonomous still uses the webcam.
    public static final String WEBCAM_NAME = "Webcam1";
    public static final String LIMELIGHT_NAME = "limelight";

    private HardwareConstants() {
        // Utility class - no instantiation
    }
}
