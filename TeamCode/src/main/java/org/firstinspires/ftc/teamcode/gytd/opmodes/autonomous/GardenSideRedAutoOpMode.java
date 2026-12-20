package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenAutoConstants;
import org.firstinspires.ftc.teamcode.gytd.vision.HiveAprilTags;

/**
 * Red Garden: at C1, read the tag and shoot (or time out), then park at A5 via A3.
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
        return "Red Garden: C1; read tag, shoot, park A5";
    }

    @Override
    protected String getParkLocation() {
        return "A5";
    }

    @Override
    protected HiveAprilTags.Hive getGardenHive() {
        return HiveAprilTags.Hive.RED_GARDEN_AUDIENCE;
    }
}
