package org.firstinspires.ftc.teamcode.gytd.subsystems;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

import org.junit.Test;

import java.lang.reflect.Proxy;

public class EncoderBrakesTest {
    private static final class Motor {
        DcMotor.RunMode mode;
        int position;
        int target;
        double power;
        boolean failHolding;

        DcMotorEx proxy() {
            return (DcMotorEx) Proxy.newProxyInstance(DcMotorEx.class.getClassLoader(),
                    new Class<?>[] { DcMotorEx.class }, (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "getMode": return mode;
                            case "getCurrentPosition": return position;
                            case "getTargetPosition": return target;
                            case "setMode": mode = (DcMotor.RunMode) args[0]; return null;
                            case "setTargetPosition": target = (int) args[0]; return null;
                            case "setPower":
                                if (failHolding && (double) args[0] > 0) {
                                    throw new IllegalStateException("motor failed");
                                }
                                power = (double) args[0];
                                return null;
                            default: throw new AssertionError(method.getName());
                        }
                    });
        }
    }

    @Test
    public void holdsEachEncoderAndRestoresModesAndTargets() {
        Motor first = new Motor();
        first.mode = DcMotor.RunMode.RUN_USING_ENCODER;
        first.position = 100;
        Motor second = new Motor();
        second.mode = DcMotor.RunMode.RUN_TO_POSITION;
        second.position = -80;
        second.target = 900;
        EncoderBrakes brakes = new EncoderBrakes(new DcMotorEx[] { first.proxy(), second.proxy() });
        brakes.engage();
        assertTrue(brakes.isEngaged());
        assertEquals(DcMotor.RunMode.RUN_TO_POSITION, first.mode);
        assertEquals(100, first.target);
        assertEquals(-80, second.target);
        assertEquals(0.3, first.power, 0.0001);
        first.position = 120;
        brakes.engage();
        assertEquals(100, first.target);
        brakes.release();
        assertFalse(brakes.isEngaged());
        assertEquals(DcMotor.RunMode.RUN_USING_ENCODER, first.mode);
        assertEquals(DcMotor.RunMode.RUN_TO_POSITION, second.mode);
        assertEquals(900, second.target);
        assertEquals(0, first.power, 0.0001);
        assertEquals(0, second.power, 0.0001);
        brakes.release();
    }

    @Test
    public void partialEngagementFailureStopsAndRestoresAllMotors() {
        Motor first = new Motor();
        first.mode = DcMotor.RunMode.RUN_USING_ENCODER;
        Motor second = new Motor();
        second.mode = DcMotor.RunMode.RUN_WITHOUT_ENCODER;
        second.failHolding = true;
        EncoderBrakes brakes = new EncoderBrakes(new DcMotorEx[] { first.proxy(), second.proxy() });
        try {
            brakes.engage();
            fail("Expected motor failure");
        } catch (IllegalStateException expected) {
            assertEquals("motor failed", expected.getMessage());
        }
        assertFalse(brakes.isEngaged());
        assertEquals(0, first.power, 0.0001);
        assertEquals(0, second.power, 0.0001);
        assertEquals(DcMotor.RunMode.RUN_USING_ENCODER, first.mode);
        assertEquals(DcMotor.RunMode.RUN_WITHOUT_ENCODER, second.mode);
    }
}
