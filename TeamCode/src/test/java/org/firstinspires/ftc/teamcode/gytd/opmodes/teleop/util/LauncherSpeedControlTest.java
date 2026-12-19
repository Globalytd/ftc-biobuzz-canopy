package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util;

import static org.junit.Assert.assertEquals;

import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherConstants;
import org.firstinspires.ftc.teamcode.gytd.subsystems.LauncherSubsystem;
import org.junit.Test;

import java.lang.reflect.Proxy;

public class LauncherSpeedControlTest {
    @Test
    public void bumpersAdjustOncePerPressAndClampAtZero() {
        LauncherSubsystem launcher = new LauncherSubsystem();
        LauncherSpeedControl control = new LauncherSpeedControl();
        double step = LauncherConstants.VELOCITY_STEP_RAD_PER_SEC;
        launcher.setTargetVelocity(step);

        control.update(launcher, false, true);
        control.update(launcher, false, true);
        assertEquals(2 * step, launcher.getTargetVelocity(), 0.0);
        control.update(launcher, false, false);
        control.update(launcher, false, true);
        assertEquals(3 * step, launcher.getTargetVelocity(), 0.0);
        control.update(launcher, false, false);
        control.update(launcher, true, true);
        assertEquals(3 * step, launcher.getTargetVelocity(), 0.0);
        control.update(launcher, false, false);
        for (int i = 0; i < 4; i++) {
            control.update(launcher, true, false);
            control.update(launcher, false, false);
        }
        assertEquals(0.0, launcher.getTargetVelocity(), 0.0);
        assertEquals(LauncherSubsystem.LauncherState.OFF, launcher.getState());
    }

    @Test
    public void changingTargetPreservesReverseAndUpdatesRunningSpeed() {
        double[] commandedVelocity = {0.0};
        DcMotorEx motor = (DcMotorEx) Proxy.newProxyInstance(
                DcMotorEx.class.getClassLoader(), new Class<?>[]{DcMotorEx.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("setVelocity")) {
                        commandedVelocity[0] = (double) args[0];
                    } else if (method.getName().equals("getVelocity")) {
                        return 0.0;
                    }
                    return null;
                });
        LauncherSubsystem launcher = new LauncherSubsystem(motor);
        LauncherSpeedControl control = new LauncherSpeedControl();
        launcher.setTargetVelocity(10.0);
        launcher.reverseLauncher();
        control.update(launcher, false, true);
        assertEquals(-(10.0 + LauncherConstants.VELOCITY_STEP_RAD_PER_SEC) * 0.5,
                commandedVelocity[0], 0.0);
        assertEquals(LauncherSubsystem.LauncherState.REVERSING_SPIN, launcher.getState());

        launcher.startLauncher();
        control.update(launcher, false, false);
        control.update(launcher, true, false);
        assertEquals(10.0, commandedVelocity[0], 0.0);
    }
}
