package org.firstinspires.ftc.teamcode.gytd.subsystems;

import com.qualcomm.robotcore.hardware.Servo;

/**
 * Controls the Flower extension servo.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public class FlowerSubsystem {
    public static final double STOWED_POSITION = 0.0;
    public static final double DEPLOYED_POSITION = 1.0;

    public enum FlowerState {
        STOWED,
        DEPLOYED,
        SCORING
    }

    private Servo flowerServo;
    private FlowerState state = FlowerState.STOWED;

    public void configureServo(Servo servo) {
        if (servo == null) {
            throw new IllegalArgumentException("Flower servo cannot be null");
        }
        flowerServo = servo;
        stow();
    }

    public void deploy() {
        requireServo().setPosition(DEPLOYED_POSITION);
        state = FlowerState.DEPLOYED;
    }

    public void stow() {
        requireServo().setPosition(STOWED_POSITION);
        state = FlowerState.STOWED;
    }

    public void stop() {
        // Keep the servo at its current position.
    }

    private Servo requireServo() {
        if (flowerServo == null) {
            throw new IllegalStateException("Configure the flower servo before commanding it");
        }
        return flowerServo;
    }

    public FlowerState getState() {
        return state;
    }

    public String getStatus() {
        return state.name().toLowerCase();
    }
}
