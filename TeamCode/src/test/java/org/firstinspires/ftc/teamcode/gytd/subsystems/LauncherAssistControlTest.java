package org.firstinspires.ftc.teamcode.gytd.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class LauncherAssistControlTest {
    @Test
    public void activatesOnceAfterTwoAndAHalfSeconds() {
        LauncherAssistControl control = new LauncherAssistControl();
        assertEquals(LauncherAssistControl.Action.NONE, control.update(10, true));
        assertEquals(LauncherAssistControl.Action.NONE, control.update(12.499, true));
        assertFalse(control.isActivated());
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(12.5, true));
        assertTrue(control.isActivated());
        assertEquals(LauncherAssistControl.Action.NONE, control.update(13, true));
    }

    @Test
    public void stoppingCancelsPendingAndRetractsActivatedAssist() {
        LauncherAssistControl control = new LauncherAssistControl();
        control.update(0, true);
        assertEquals(LauncherAssistControl.Action.NONE, control.update(2, false));
        control.update(3, true);
        assertEquals(LauncherAssistControl.Action.NONE, control.update(5.49, true));
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(5.5, true));
        assertEquals(LauncherAssistControl.Action.RESET, control.update(6, false));
        assertFalse(control.isActivated());
        assertEquals(LauncherAssistControl.Action.NONE, control.update(7, false));
    }

    @Test
    public void resetCancelsAndLocksOutUntilStopped() {
        LauncherAssistControl control = new LauncherAssistControl();
        control.update(0, true);
        assertEquals(LauncherAssistControl.Action.RESET, control.reset());
        assertEquals(LauncherAssistControl.Action.NONE, control.update(10, true));
        assertEquals(LauncherAssistControl.Action.NONE, control.update(11, false));
        control.update(12, true);
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(14.5, true));
        assertEquals(LauncherAssistControl.Action.RESET, control.reset());
        assertFalse(control.isActivated());
        assertEquals(LauncherAssistControl.Action.NONE, control.update(20, true));
        control.update(21, false);
        control.update(22, true);
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(24.5, true));
    }

    @Test
    public void automaticallyResetsFiveSecondsAfterActualActivationAndRearmsOnStop() {
        LauncherAssistControl control = new LauncherAssistControl();
        control.update(0, true);
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(3, true));
        assertEquals(LauncherAssistControl.Action.NONE, control.update(7.999, true));
        assertTrue(control.isActivated());
        assertEquals(LauncherAssistControl.Action.RESET, control.update(8, true));
        assertFalse(control.isActivated());
        assertEquals(LauncherAssistControl.Action.NONE, control.update(20, true));
        assertEquals(LauncherAssistControl.Action.NONE, control.update(21, false));
        control.update(22, true);
        assertEquals(LauncherAssistControl.Action.ACTIVATE, control.update(24.5, true));
    }
}
