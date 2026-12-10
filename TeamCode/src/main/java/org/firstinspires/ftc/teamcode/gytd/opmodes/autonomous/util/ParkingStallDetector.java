package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

/**
 * Detects lack of progress, not collision; wheel slip can mask a physical obstruction.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class ParkingStallDetector {
    private double windowStart = -1;
    private double startDistance;
    private double bestDistance;

    public void reset() {
        windowStart = -1;
    }

    public boolean update(double now, double distance, double motorPower) {
        if (motorPower < GardenAutoConstants.STUCK_MIN_MOTOR_POWER) {
            reset();
            return false;
        }
        if (windowStart < 0) {
            windowStart = now;
            startDistance = distance;
            bestDistance = distance;
            return false;
        }
        bestDistance = Math.min(bestDistance, distance);
        if (now - windowStart < GardenAutoConstants.STUCK_WINDOW_S) {
            return false;
        }
        boolean stuck = startDistance - bestDistance < GardenAutoConstants.STUCK_MIN_PROGRESS_IN;
        windowStart = now;
        startDistance = distance;
        bestDistance = distance;
        return stuck;
    }
}
