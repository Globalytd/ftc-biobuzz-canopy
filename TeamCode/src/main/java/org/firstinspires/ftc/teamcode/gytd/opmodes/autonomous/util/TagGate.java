package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

/**
 * Validates the age of a camera observation without using tag pose metadata.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class TagGate {
    private TagGate() {
    }

    public static boolean isFresh(long frameNanos, long nowNanos, boolean streaming) {
        long age = nowNanos - frameNanos;
        return streaming && frameNanos > 0 && age >= 0
                && age <= GardenAutoConstants.TAG_MAX_AGE_S * 1_000_000_000.0;
    }
}
