package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous;

import static org.junit.Assert.assertEquals;

import org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util.GardenSearch;
import org.junit.Test;

public class GardenSearchTest {
    @Test
    public void stopsImmediatelyWhenTagAppears() {
        assertEquals(GardenSearch.Result.TAG_FOUND, GardenSearch.evaluate(true, 0, 12, 0.25));
        assertEquals(GardenSearch.Result.TAG_FOUND, GardenSearch.evaluate(true, 6, 12, 0.25));
        assertEquals(GardenSearch.Result.TAG_FOUND, GardenSearch.evaluate(true, 12, 12, 0.25));
    }

    @Test
    public void stopsWithinQuarterInchOfDistanceWithoutTag() {
        assertEquals(GardenSearch.Result.CONTINUE, GardenSearch.evaluate(false, 0, 12, 0.25));
        assertEquals(GardenSearch.Result.CONTINUE, GardenSearch.evaluate(false, 11.74, 12, 0.25));
        assertEquals(GardenSearch.Result.DISTANCE_REACHED,
                GardenSearch.evaluate(false, 11.75, 12, 0.25));
        assertEquals(GardenSearch.Result.DISTANCE_REACHED,
                GardenSearch.evaluate(false, 12, 12, 0.25));
    }
}
