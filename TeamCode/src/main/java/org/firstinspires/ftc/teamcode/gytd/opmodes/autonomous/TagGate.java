package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

 * @author Daniel Musigire
 * @author Katriel Nakiberu
/** Validates the ID and age of a camera observation without using tag pose metadata. */
final class TagGate {
    private TagGate() {
    }

    static boolean acceptsId(int id) {
        return id >= GardenAutoConstants.RED_GARDEN_FIRST_TAG_ID
                && id <= GardenAutoConstants.RED_GARDEN_LAST_TAG_ID;
    }

    static boolean isFresh(long frameNanos, long nowNanos, boolean streaming) {
        long age = nowNanos - frameNanos;
        return streaming && frameNanos > 0 && age >= 0
                && age <= GardenAutoConstants.TAG_MAX_AGE_S * 1_000_000_000.0;
    }
}
