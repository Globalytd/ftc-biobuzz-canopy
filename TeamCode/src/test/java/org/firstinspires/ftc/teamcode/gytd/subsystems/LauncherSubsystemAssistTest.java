package org.firstinspires.ftc.teamcode.gytd.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.qualcomm.robotcore.hardware.Servo;

import org.junit.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LauncherSubsystemAssistTest {
    @Test
    public void repeatedStartResetReverseAndStopControlBothServos() {
        double[] now = {0};
        List<Double> leftWrites = new ArrayList<>();
        List<Double> rightWrites = new ArrayList<>();
        LauncherSubsystem launcher = new LauncherSubsystem(null, () -> now[0]);
        launcher.configureAssistServos(servo(leftWrites), servo(rightWrites));
        assertEquals(Arrays.asList(LauncherConstants.LEFT_ASSIST_RESET_POSITION), leftWrites);
        assertEquals(Arrays.asList(LauncherConstants.RIGHT_ASSIST_RESET_POSITION), rightWrites);
        launcher.setTargetVelocity(100);
        launcher.startLauncher();
        now[0] = 2.49;
        launcher.startLauncher();
        assertFalse(launcher.isAssistActivated());
        now[0] = 2.5;
        launcher.startLauncher();
        assertTrue(launcher.isAssistActivated());
        assertEquals(LauncherConstants.LEFT_ASSIST_ACTIVE_POSITION, leftWrites.get(1), 0.0);
        assertEquals(LauncherConstants.RIGHT_ASSIST_ACTIVE_POSITION, rightWrites.get(1), 0.0);

        launcher.resetAssistServos();
        now[0] = 10;
        launcher.startLauncher();
        assertFalse(launcher.isAssistActivated());
        launcher.reverseLauncher();
        launcher.startLauncher();
        now[0] = 12.5;
        launcher.updateState();
        assertTrue(launcher.isAssistActivated());
        launcher.stopLauncher();
        assertFalse(launcher.isAssistActivated());
        assertEquals(Arrays.asList(LauncherConstants.LEFT_ASSIST_RESET_POSITION,
                LauncherConstants.LEFT_ASSIST_ACTIVE_POSITION, LauncherConstants.LEFT_ASSIST_RESET_POSITION,
                LauncherConstants.LEFT_ASSIST_ACTIVE_POSITION, LauncherConstants.LEFT_ASSIST_RESET_POSITION),
                leftWrites);
        assertEquals(Arrays.asList(LauncherConstants.RIGHT_ASSIST_RESET_POSITION,
                LauncherConstants.RIGHT_ASSIST_ACTIVE_POSITION, LauncherConstants.RIGHT_ASSIST_RESET_POSITION,
                LauncherConstants.RIGHT_ASSIST_ACTIVE_POSITION, LauncherConstants.RIGHT_ASSIST_RESET_POSITION),
                rightWrites);
    }

    @Test
    public void zeroVelocityAndFiringMarkerWithoutMotorDoNotStartAssist() {
        double[] now = {0};
        LauncherSubsystem launcher = new LauncherSubsystem(null, () -> now[0]);
        launcher.configureAssistServos(servo(new ArrayList<>()), servo(new ArrayList<>()));
        launcher.startLauncher();
        now[0] = 5;
        launcher.updateState();
        assertFalse(launcher.isAssistActivated());
        launcher.stopLauncher();
        launcher.setTargetVelocity(100);
        launcher.markFiring();
        now[0] = 10;
        launcher.updateState();
        assertFalse(launcher.isAssistActivated());
    }

    @Test
    public void automaticResetCommandsBothServosOnceAndDoesNotRepeat() {
        double[] now = {0};
        List<Double> leftWrites = new ArrayList<>();
        List<Double> rightWrites = new ArrayList<>();
        LauncherSubsystem launcher = new LauncherSubsystem(null, () -> now[0]);
        launcher.configureAssistServos(servo(leftWrites), servo(rightWrites));
        launcher.setTargetVelocity(100);
        launcher.startLauncher();
        now[0] = 2.5;
        launcher.updateState();
        now[0] = 7.499;
        launcher.updateState();
        assertTrue(launcher.isAssistActivated());
        assertEquals(2, leftWrites.size());
        assertEquals(2, rightWrites.size());
        now[0] = 7.5;
        launcher.updateState();
        assertFalse(launcher.isAssistActivated());
        assertEquals(Arrays.asList(LauncherConstants.LEFT_ASSIST_RESET_POSITION,
                LauncherConstants.LEFT_ASSIST_ACTIVE_POSITION, LauncherConstants.LEFT_ASSIST_RESET_POSITION),
                leftWrites);
        assertEquals(Arrays.asList(LauncherConstants.RIGHT_ASSIST_RESET_POSITION,
                LauncherConstants.RIGHT_ASSIST_ACTIVE_POSITION, LauncherConstants.RIGHT_ASSIST_RESET_POSITION),
                rightWrites);
        now[0] = 20;
        launcher.startLauncher();
        assertEquals(3, leftWrites.size());
        assertEquals(3, rightWrites.size());
    }

    private static Servo servo(List<Double> writes) {
        return (Servo) Proxy.newProxyInstance(Servo.class.getClassLoader(),
                new Class<?>[]{Servo.class}, (proxy, method, args) -> {
                    if (method.getName().equals("setPosition")) {
                        writes.add((Double) args[0]);
                    }
                    return null;
                });
    }
}
