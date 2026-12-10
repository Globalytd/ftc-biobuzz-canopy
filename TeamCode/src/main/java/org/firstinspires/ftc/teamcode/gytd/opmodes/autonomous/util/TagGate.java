package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

/**
 * Validates the ID and age of a camera observation without using tag pose metadata.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class TagGate {
    private TagGate() {
    }

    public static boolean acceptsId(int id) {
        return acceptsId(id, GardenAutoConstants.RED_GARDEN_FIRST_TAG_ID,
                GardenAutoConstants.RED_GARDEN_LAST_TAG_ID);
    }

    public static boolean acceptsId(int id, int firstTagId, int lastTagId) {
        return id >= firstTagId && id <= lastTagId;
    }

    public static boolean isFresh(long frameNanos, long nowNanos, boolean streaming) {
        long age = nowNanos - frameNanos;
        return streaming && frameNanos > 0 && age >= 0
                && age <= GardenAutoConstants.TAG_MAX_AGE_S * 1_000_000_000.0;
    }
}
