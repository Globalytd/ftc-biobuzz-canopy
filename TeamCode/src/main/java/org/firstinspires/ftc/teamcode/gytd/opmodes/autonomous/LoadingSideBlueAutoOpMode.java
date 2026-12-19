package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.LoadingAutoConstants;

/** Moves from the center of E1 to the center of F2 without operating the launcher. */
@Autonomous(name = "Blue Loading side", group = "Blue Auto")
public class LoadingSideBlueAutoOpMode extends LoadingSideAutoOpMode {
    @Override
    protected Pose getStartPose() {
        return LoadingAutoConstants.BLUE_START;
    }

    @Override
    protected Pose getTargetPose() {
        return LoadingAutoConstants.BLUE_TARGET;
    }

    @Override
    protected String getStartLocation() {
        return "E1";
    }

    @Override
    protected String getTargetLocation() {
        return "F2";
    }
}
