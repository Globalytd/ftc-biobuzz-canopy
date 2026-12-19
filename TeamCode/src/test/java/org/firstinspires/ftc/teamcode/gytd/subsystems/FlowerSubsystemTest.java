package org.firstinspires.ftc.teamcode.gytd.subsystems;

import static org.junit.Assert.assertEquals;

import com.qualcomm.robotcore.hardware.Servo;

import org.junit.Test;

import java.lang.reflect.Proxy;

public class FlowerSubsystemTest {
    private static final class ServoState {
        double position = -1.0;

        Servo proxy() {
            return (Servo) Proxy.newProxyInstance(Servo.class.getClassLoader(),
                    new Class<?>[] { Servo.class }, (proxy, method, args) -> {
                        if ("setPosition".equals(method.getName())) {
                            position = (double) args[0];
                            return null;
                        }
                        throw new AssertionError(method.getName());
                    });
        }
    }

    @Test
    public void configuresRetractedAndCommandsTheTwoServoPositions() {
        ServoState servo = new ServoState();
        FlowerSubsystem flower = new FlowerSubsystem();

        flower.configureServo(servo.proxy());
        assertEquals(FlowerSubsystem.STOWED_POSITION, servo.position, 0.0);
        assertEquals(FlowerSubsystem.FlowerState.STOWED, flower.getState());

        flower.deploy();
        assertEquals(FlowerSubsystem.DEPLOYED_POSITION, servo.position, 0.0);
        assertEquals(FlowerSubsystem.FlowerState.DEPLOYED, flower.getState());

        flower.stow();
        assertEquals(FlowerSubsystem.STOWED_POSITION, servo.position, 0.0);
        assertEquals(FlowerSubsystem.FlowerState.STOWED, flower.getState());
    }
}
