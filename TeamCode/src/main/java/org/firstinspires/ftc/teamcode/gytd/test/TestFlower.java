package org.firstinspires.ftc.teamcode.gytd.test;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.gytd.robot.Robot;
import org.firstinspires.ftc.teamcode.gytd.subsystems.FlowerSubsystem;

/**
 * Flower servo test for deploy and stow commands.
 *
 * Configuration required on the Control Hub Robot Configuration:
 * - Map the flower servo as "right_flower_servo"
 *
 * Controls:
 * - gamepad2 d-pad up: deploy
 * - gamepad2 d-pad down: stow
 *
 * Notes:
 * - Servo position 0.0 is stowed; position 1.0 is deployed
 * - Scoring behavior is not implemented yet
 *
 * Safety notes:
 * - After wiring real hardware, verify travel limits before running full-range motion
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */

@TeleOp(name = "Test: Flower", group = "Test")
public class TestFlower extends LinearOpMode {
    @Override
    public void runOpMode() {
        Robot robot = new Robot(hardwareMap);
        FlowerSubsystem flower = robot.getFlower();
        robot.configureFlower();
        boolean lastDeploy = false;
        boolean lastStow = false;

        telemetry.addLine("Flower test ready");
        telemetry.addLine("Gamepad 2 D-pad up: deploy; down: stow");
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            boolean deployPressed = gamepad2.dpad_up && !lastDeploy;
            boolean stowPressed = gamepad2.dpad_down && !lastStow;
            if (deployPressed) {
                flower.deploy();
            } else if (stowPressed) {
                flower.stow();
            }
            lastDeploy = gamepad2.dpad_up;
            lastStow = gamepad2.dpad_down;

            telemetry.addData("State", flower.getState());
            telemetry.update();
            idle();
        }

        robot.shutdown();
    }
}