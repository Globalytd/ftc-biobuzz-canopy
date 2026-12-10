package org.firstinspires.ftc.teamcode.gytd.subsystems;

 * @author Daniel Musigire
 * @author Katriel Nakiberu
 * @author Daniel Musigire
 * @author Katriel Nakiberu
/** Tracks the delayed assist independently of the OpMode loop and hardware. */
final class LauncherAssistControl {
    enum Action { NONE, ACTIVATE, RESET }

    private double startedAt;
    private double activatedAt;
    private boolean running;
    private boolean activated;
    private boolean resetUntilStopped;

    Action update(double now, boolean forward) {
        if (!forward) {
            running = false;
            resetUntilStopped = false;
            if (activated) {
                activated = false;
                return Action.RESET;
            }
            return Action.NONE;
        }
        if (resetUntilStopped) {
            return Action.NONE;
        }
        if (!running) {
            running = true;
            startedAt = now;
        }
        if (activated && now - activatedAt >= LauncherConstants.ASSIST_ACTIVE_SECONDS) {
            activated = false;
            resetUntilStopped = true;
            return Action.RESET;
        }
        if (!activated && now - startedAt >= LauncherConstants.ASSIST_DELAY_SECONDS) {
            activated = true;
            activatedAt = now;
            return Action.ACTIVATE;
        }
        return Action.NONE;
    }

    Action reset() {
        activated = false;
        resetUntilStopped = running;
        return Action.RESET;
    }

    boolean isActivated() {
        return activated;
    }
}
