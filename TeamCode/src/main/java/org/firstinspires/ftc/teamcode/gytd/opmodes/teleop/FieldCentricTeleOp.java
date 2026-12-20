package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.gytd.hardware.RobotHardware;
import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.robot.Robot;
import org.firstinspires.ftc.teamcode.gytd.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.VisionSubsystem;

/**
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */

//@TeleOp(name = "Field-Centric TeleOp", group = "TeleOp")
public class FieldCentricTeleOp extends LinearOpMode {
    private Robot robot;
    private RobotHardware hardware;
    private DriveSubsystem drive;
    private IntakeSubsystem intake;
    private VisionSubsystem vision;

    @Override
    public void runOpMode() {
        while (!isStarted() && !isStopRequested()) {
            PathingConfig.applyDriverStationSelection(gamepad1);
            telemetry.addLine("Select drive mode before Start");
            telemetry.addLine(PathingConfig.getSelectionInstructions());
            telemetry.addData("Selected", PathingConfig.getActiveBackendName());
            telemetry.update();
            idle();
        }

        if (isStopRequested()) {
            return;
        }

        robot = new Robot(hardwareMap);
        hardware = robot.getHardware();
        drive = robot.getDrive();
        intake = robot.getIntake();
        vision = robot.getVision();

        telemetry.addLine("Field-Centric initialized");
        telemetry.addLine("Y = reset field heading; point robot field-forward and hold still");
        telemetry.addData("Robot tuning", robot.getHardware().getTuning().name);
        telemetry.addData("Drive Backend", drive.getBackendName());
        telemetry.update();

        waitForStart();

        boolean lastY = false;

        while (opModeIsActive()) {
            boolean yPressed = gamepad1.y;
            if (yPressed && !lastY) {
                hardware.resetYaw();
            }
            lastY = yPressed;

            double axial = -gamepad1.left_stick_y;
            double lateral = gamepad1.left_stick_x;
            double yaw = gamepad1.right_stick_x;
            double heading = hardware.getHeadingRadians();

            if (gamepad1.left_bumper) {
                drive.setSpeedScale(0.45);
            } else if (gamepad1.right_bumper) {
                drive.setSpeedScale(1.0);
            }

            drive.driveFieldCentric(axial, lateral, yaw, heading);

            telemetry.addLine("Field-centric drive active");
            telemetry.addData("Drive Backend", drive.getBackendName());
            telemetry.addData("Heading (rad)", heading);
            telemetry.addData("Drive", drive.getStatus());
            telemetry.addData("SpeedScale", drive.getSpeedScale());
            telemetry.addData("MotorPowers", drive.getMotorPowers());
            telemetry.addData("Intake", intake.getStatus());
            telemetry.addData("Vision", vision.getStatus());
            telemetry.update();
            idle();
        }

        robot.shutdown();
    }
}
