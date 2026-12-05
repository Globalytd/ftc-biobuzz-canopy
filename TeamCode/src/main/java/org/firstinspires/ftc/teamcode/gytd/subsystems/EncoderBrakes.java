package org.firstinspires.ftc.teamcode.gytd.subsystems;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
/**
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */

final class EncoderBrakes {
    private static final double HOLD_POWER = 0.3;
    private final DcMotorEx[] motors;
    private final DcMotor.RunMode[] previousModes;
    private final int[] previousTargets;
    private boolean engaged;

    EncoderBrakes(DcMotorEx[] motors) {
        this.motors = motors;
        this.previousModes = new DcMotor.RunMode[motors.length];
        this.previousTargets = new int[motors.length];
    }

    void engage() {
        if (engaged) {
            return;
        }
        for (int i = 0; i < motors.length; i++) {
            previousModes[i] = motors[i].getMode();
            if (previousModes[i] == DcMotor.RunMode.STOP_AND_RESET_ENCODER) {
                throw new IllegalStateException("Cannot engage brakes while drive encoders are resetting");
            }
            if (previousModes[i] == DcMotor.RunMode.RUN_TO_POSITION) {
                previousTargets[i] = motors[i].getTargetPosition();
            }
        }
        engaged = true;
        try {
            for (DcMotorEx motor : motors) {
                motor.setPower(0);
                motor.setTargetPosition(motor.getCurrentPosition());
                motor.setMode(DcMotor.RunMode.RUN_TO_POSITION);
                motor.setPower(HOLD_POWER);
            }
        } catch (RuntimeException e) {
            try {
                release();
            } catch (RuntimeException cleanupFailure) {
                e.addSuppressed(cleanupFailure);
            }
            throw e;
        }
    }

    void release() {
        if (!engaged) {
            return;
        }
        RuntimeException failure = null;
        for (int i = 0; i < motors.length; i++) {
            try {
                motors[i].setPower(0);
                if (previousModes[i] == DcMotor.RunMode.RUN_TO_POSITION) {
                    motors[i].setTargetPosition(previousTargets[i]);
                }
                motors[i].setMode(previousModes[i]);
            } catch (RuntimeException e) {
                if (failure == null) {
                    failure = e;
                } else {
                    failure.addSuppressed(e);
                }
            }
        }
        if (failure != null) {
            throw failure;
        }
        engaged = false;
    }

    boolean isEngaged() {
        return engaged;
    }
}
