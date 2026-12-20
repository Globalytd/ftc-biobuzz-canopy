package org.firstinspires.ftc.teamcode.gytd.test;

import com.qualcomm.hardware.limelightvision.LLResult;
import com.qualcomm.hardware.limelightvision.LLResultTypes;
import com.qualcomm.hardware.limelightvision.LLStatus;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.gytd.hardware.HardwareConstants;
import org.firstinspires.ftc.teamcode.gytd.subsystems.VisionSubsystem;
import org.firstinspires.ftc.teamcode.gytd.vision.HiveAprilTags;

/**
 * Limelight bring-up test. Configure the camera and its pipelines before running.
 * D-pad left/right selects a slot; A requests the selected pipeline.
 * This OpMode does not initialize or move any robot mechanisms.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
@TeleOp(name = "Test: Vision", group = "Test")
public class TestVision extends LinearOpMode {
    @Override
    public void runOpMode() {
        VisionSubsystem vision = new VisionSubsystem(hardwareMap);
        int selectedPipeline = 0;
        boolean lastLeft = false;
        boolean lastRight = false;
        boolean lastA = false;
        String switchResult = "No request sent";

        try {
            vision.enable();
            while (opModeInInit() || opModeIsActive()) {
                if (gamepad1.dpad_left && !lastLeft) {
                    selectedPipeline = Math.max(0, selectedPipeline - 1);
                }
                if (gamepad1.dpad_right && !lastRight) {
                    selectedPipeline = Math.min(9, selectedPipeline + 1);
                }
                if (gamepad1.a && !lastA) {
                    switchResult = vision.switchPipeline(selectedPipeline)
                            ? "Request accepted; check active pipeline"
                            : "Request failed; check connection";
                }
                lastLeft = gamepad1.dpad_left;
                lastRight = gamepad1.dpad_right;
                lastA = gamepad1.a;

                telemetry.addData("Camera", HardwareConstants.LIMELIGHT_NAME);
                telemetry.addData("Vision", vision.getStatus());
                telemetry.addLine("D-pad left/right: select pipeline; A: request switch");
                telemetry.addData("Selected pipeline", selectedPipeline);
                telemetry.addData("Switch", switchResult);

                LLStatus status = vision.getLimelightStatus();
                if (vision.isConnected() && status != null) {
                    telemetry.addData("Active pipeline", "%d (%s)",
                            status.getPipelineIndex(), status.getPipelineType());
                    telemetry.addData("Camera FPS", "%.1f", status.getFps());
                }

                LLResult result = vision.getLatestResult();
                if (result != null && result.isValid() && vision.isConnected()) {
                    telemetry.addData("Result age (ms)", result.getStaleness());
                    telemetry.addData("Target offset (deg)", "X %.2f, Y %.2f",
                            result.getTx(), result.getTy());
                    telemetry.addData("Target area (%)", "%.2f", result.getTa());
                    for (LLResultTypes.FiducialResult tag : result.getFiducialResults()) {
                        HiveAprilTags.Hive hive = vision.getHiveForTag(tag.getFiducialId());
                        telemetry.addData("AprilTag " + tag.getFiducialId(),
                                "%s; X %.2f, Y %.2f deg",
                                hive == null ? "Unknown hive" : hive.getLabel(),
                                tag.getTargetXDegrees(), tag.getTargetYDegrees());
                    }
                } else {
                    telemetry.addLine("No valid target result (or camera disconnected)");
                }
                telemetry.update();
                idle();
            }
        } finally {
            vision.shutdown();
        }
    }
}
