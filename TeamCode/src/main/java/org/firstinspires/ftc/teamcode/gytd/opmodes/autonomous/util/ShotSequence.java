package org.firstinspires.ftc.teamcode.gytd.opmodes.autonomous.util;

/**
 * Times a shot without allowing the launcher to run without the pose and vision gates.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class ShotSequence {
    public enum State { WAITING, SPINNING_UP, FIRING, COMPLETE, TIMED_OUT }

    private final double startTime;
    private final double timeout;
    private final double fireDuration;
    private State state = State.WAITING;
    private double fireStart;

    public ShotSequence(double startTime, double timeout, double fireDuration) {
        this.startTime = startTime;
        this.timeout = timeout;
        this.fireDuration = fireDuration;
    }

    public State getState() {
        return state;
    }

    public State update(double now, boolean poseReady, boolean tagVisible, boolean atSpeed) {
        if (state == State.COMPLETE || state == State.TIMED_OUT) {
            return state;
        }
        if (now - startTime >= timeout) {
            state = State.TIMED_OUT;
        } else if (!poseReady || !tagVisible) {
            state = State.WAITING;
        } else if (state == State.FIRING) {
            if (now - fireStart >= fireDuration) {
                state = State.COMPLETE;
            }
        } else if (state == State.SPINNING_UP && atSpeed) {
            fireStart = now;
            state = State.FIRING;
        } else {
            state = State.SPINNING_UP;
        }
        return state;
    }
}
