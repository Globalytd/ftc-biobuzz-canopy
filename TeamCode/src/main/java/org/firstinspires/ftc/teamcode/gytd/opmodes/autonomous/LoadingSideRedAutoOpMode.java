package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.LoadingAutoConstants;

/** Moves from the center of B6 to the center of A5 without operating the launcher. */
@Autonomous(name = "Red Loading side", group = "Red Auto")
public class LoadingSideRedAutoOpMode extends LoadingSideAutoOpMode {
    @Override
    protected Pose getStartPose() {
        return LoadingAutoConstants.RED_START;
    }

    @Override
    protected Pose getTargetPose() {
        return LoadingAutoConstants.RED_TARGET;
    }

    @Override
    protected String getStartLocation() {
        return "B6";
    }

    @Override
    protected String getTargetLocation() {
        return "A5";
    }
}
