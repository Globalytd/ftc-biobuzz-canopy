package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.gytd.pathing.PathingConfig;
import org.firstinspires.ftc.teamcode.gytd.robot.Robot;
import org.firstinspires.ftc.teamcode.gytd.subsystems.DriveSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.IntakeSubsystem;
import org.firstinspires.ftc.teamcode.gytd.subsystems.VisionSubsystem;

/**
 * Robot-centric manual drive TeleOp with intake and vision telemetry.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */

//@TeleOp(name = "Robot-Centric TeleOp", group = "TeleOp")
public class RobotCentricTeleOp extends LinearOpMode {
    private Robot robot;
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
        drive = robot.getDrive();
        intake = robot.getIntake();
        vision = robot.getVision();

        telemetry.addLine("Robot-Centric TeleOp initialized");
        telemetry.addData("Robot tuning", robot.getHardware().getTuning().name);
        telemetry.addData("Drive Backend", drive.getBackendName());
        telemetry.addData("Drive", drive.getStatus());
        telemetry.addData("Intake", intake.getStatus());
        telemetry.addData("Vision", vision.getStatus());
        telemetry.update();

        waitForStart();

        while (opModeIsActive()) {
            double axial = -gamepad1.left_stick_y;
            double lateral = gamepad1.left_stick_x;
            double yaw = gamepad1.right_stick_x;

            if (gamepad1.left_bumper) {
                drive.setSpeedScale(0.45);
            } else if (gamepad1.right_bumper) {
                drive.setSpeedScale(1.0);
            }

            drive.driveRobotCentric(axial, lateral, yaw);

            telemetry.addLine("Mecanum drive active");
            telemetry.addData("Drive Backend", drive.getBackendName());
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
