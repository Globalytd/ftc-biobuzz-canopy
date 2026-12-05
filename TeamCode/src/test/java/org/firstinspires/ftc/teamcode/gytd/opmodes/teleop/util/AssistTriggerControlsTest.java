package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class AssistTriggerControlsTest {
    @Test
    public void chordSuppressesSingleAssistUntilBothReleased() {
        AssistTriggerControls controls = new AssistTriggerControls();
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(true, false, 0));
        assertEquals(AssistTriggerControls.Action.BRAKE, controls.update(true, true, 0.1));
        assertEquals(AssistTriggerControls.Action.BRAKE, controls.update(true, true, 0.3));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(false, true, 0.4));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(false, true, 1));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(false, false, 1.1));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(false, true, 1.2));
        assertEquals(AssistTriggerControls.Action.GARDEN, controls.update(false, true, 1.5));
    }

    @Test
    public void singleTriggerEmitsOnceAfterWindow() {
        AssistTriggerControls controls = new AssistTriggerControls();
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(true, false, 1));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(true, false, 1.24));
        assertEquals(AssistTriggerControls.Action.LOADING, controls.update(true, false, 1.25));
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(true, false, 2));
    }

    @Test
    public void cancellingPreventsDelayedAssist() {
        AssistTriggerControls controls = new AssistTriggerControls();
        controls.update(true, false, 0);
        controls.cancelPending();
        assertEquals(AssistTriggerControls.Action.NONE, controls.update(true, false, 1));
    }
}
