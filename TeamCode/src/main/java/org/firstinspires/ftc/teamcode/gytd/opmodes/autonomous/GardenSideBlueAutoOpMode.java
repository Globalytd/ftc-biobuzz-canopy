package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.TagGate;

/**
 * Blue Garden: at D6, read the tag and shoot (or give up after 15 s), then park at F2 via F4.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
@Autonomous(name = "Garden side Blue Autonomous", group = "Blue Auto")
public class GardenSideBlueAutoOpMode extends GardenSideAutoOpMode {
    @Override
    protected Pose getStartPose() {
        return GardenAutoConstants.BLUE_START;
    }

    @Override
    protected double getForwardHeadingRad() {
        return GardenAutoConstants.BLUE_FORWARD_HEADING_RAD;
    }

    @Override
    protected Pose getParkWaypoint() {
        return GardenAutoConstants.BLUE_PARK_WAYPOINT;
    }

    @Override
    protected Pose getParkPose() {
        return GardenAutoConstants.BLUE_PARK;
    }

    @Override
    protected String getRouteDescription() {
        return "Blue Garden: D6; read tag, shoot (15 s max), park F2";
    }

    @Override
    protected String getParkLocation() {
        return "F2";
    }

    @Override
    protected boolean acceptsGardenTag(int id) {
        return TagGate.acceptsId(id, GardenAutoConstants.BLUE_GARDEN_FIRST_TAG_ID,
                GardenAutoConstants.BLUE_GARDEN_LAST_TAG_ID);
    }
}
