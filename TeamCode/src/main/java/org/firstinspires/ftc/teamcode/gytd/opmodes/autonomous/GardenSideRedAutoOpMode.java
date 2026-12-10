package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.TagGate;

/**
 * Red Garden: turn at C1, search forward for a tag, then park at A5 via A3.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
@Autonomous(name = "Garden side Red Autonomous", group = "Red Auto")
public class GardenSideRedAutoOpMode extends GardenSideAutoOpMode {
    @Override
    protected Pose getStartPose() {
        return GardenAutoConstants.RED_START;
    }

    @Override
    protected double getForwardHeadingRad() {
        return GardenAutoConstants.FORWARD_HEADING_RAD;
    }

    @Override
    protected Pose getParkWaypoint() {
        return GardenAutoConstants.RED_PARK_WAYPOINT;
    }

    @Override
    protected Pose getParkPose() {
        return GardenAutoConstants.RED_PARK;
    }

    @Override
    protected String getRouteDescription() {
        return "Red Garden: C1 facing F; turn, search 12 in, park A5";
    }

    @Override
    protected String getParkLocation() {
        return "A5";
    }

    @Override
    protected boolean acceptsGardenTag(int id) {
        return TagGate.acceptsId(id);
    }
}
