package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

 * @author Daniel Musigire
 * @author Katriel Nakiberu
/** Search distance is the estimated field-forward displacement from the start of the search. */
final class GardenSearch {
    enum Result { CONTINUE, TAG_FOUND, DISTANCE_REACHED }

    static Result evaluate(boolean tagVisible, double forwardDistanceIn, double maxDistanceIn,
                           double toleranceIn) {
        if (tagVisible) {
            return Result.TAG_FOUND;
        }
        return forwardDistanceIn >= maxDistanceIn - toleranceIn
                ? Result.DISTANCE_REACHED : Result.CONTINUE;
    }

    private GardenSearch() {
    }
}
