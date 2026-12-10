package org.firstinspires.ftc.teamcode.gytd.opmodes.teleop.util;

/**
 * Resolves the two-trigger brake chord before dispatching individual assist requests.
 * @author Daniel Musigire
 * @author Katriel Nakiberu
 */
public final class AssistTriggerControls {
    public enum Action { NONE, BRAKE, LOADING, GARDEN }
    private static final double CHORD_WINDOW_S = 0.25;
    private boolean blockedUntilReleased;
    private boolean previousLeft;
    private boolean previousRight;
    private Action pending = Action.NONE;
    private double pendingSince;

    public void cancelPending() {
        pending = Action.NONE;
    }

    public Action update(boolean left, boolean right, double now) {
        Action action = Action.NONE;
        if (left && right) {
            blockedUntilReleased = true;
            pending = Action.NONE;
            action = Action.BRAKE;
        } else if (blockedUntilReleased) {
            if (!left && !right) {
                blockedUntilReleased = false;
            }
        } else {
            if (left && !previousLeft) {
                pending = Action.LOADING;
                pendingSince = now;
            } else if (right && !previousRight) {
                pending = Action.GARDEN;
                pendingSince = now;
            }
            if (pending != Action.NONE && now - pendingSince >= CHORD_WINDOW_S) {
                action = pending;
                pending = Action.NONE;
            }
        }
        previousLeft = left;
        previousRight = right;
        return action;
    }
}
