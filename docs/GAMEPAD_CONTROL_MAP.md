# BioBuzz Gamepad Control Map (for diagramming)

Source root: `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/gytd/`
Scope: only two OpModes
- TeleOp: **RED team Pedro** (`opmodes/teleop/RedTeamPedroTeleOp.java`), field-centric drive
- Autonomous: **Garden side Autonomous** (`opmodes/autonomous/GardenSideAutoOpMode.java`)

Helpers referenced: `opmodes/teleop/util/AssistTriggerControls`, `opmodes/teleop/util/LauncherSpeedControl`, `subsystems/DriveSubsystem`.

Suggested diagram: one swimlane per OpMode, three phases per lane (INIT -> START -> RUNNING), gamepad1 and gamepad2 as sub-lanes.

---

## 1. TeleOp: RED team Pedro (`@TeleOp`, group "TeleOp")

### INIT (loop `while (!isStarted() && !isStopRequested())`)
- No gamepad reads.
- `PathingConfig.setUsePedroPathing(true)` (code, not a gamepad).
- Telemetry only: "Hold both triggers = brakes; X = cancel (assists disabled)", "Left stick = drive, right stick = rotate", "Gamepad 2 bumpers: launcher speed -/+".

### START (after init loop, up to `waitForStart()`)
- No gamepad reads.
- Creates `Robot`, drive/intake/launcher/flower, configures launcher and flower servos, creates
  `PedroAutomationAssist.createRedAssist`, sets launcher default target velocity, telemetry
  "initialized", `waitForStart()`.

### RUNNING (`while (opModeIsActive())`)
Loop order: `updateAssistButtons` -> (braked ? `localizer.update` : `assist.update`) ->
`updateLauncherControls` -> `updateFlowerControls` -> `updateIntakeControls` ->
`updateManualDrive` -> telemetry. `robot.shutdown()` in `finally`.

**Gamepad 1 (driver)**

| Control | Function |
|---|---|
| left_stick_y / left_stick_x | Axial / lateral, `drive.driveFieldCentric` (only when assist inactive and brakes off) |
| right_stick_x | Yaw (rotate) |
| left_bumper (held) | Speed scale 0.45; otherwise 1.0 |
| left_trigger_pressed (alone) | Disabled (loading-side assist removed) |
| right_trigger_pressed (alone) | Disabled (garden-side assist removed) |
| left + right trigger together | BRAKE (see section 3) |
| X (edge) | Cancel: `triggerControls.cancelPending`, stop launcher; if not braked also `assist.cancel` + `drive.stop` |
| Y (edge) | Reset IMU yaw and Pedro heading to field-forward while retaining current estimated position; ignored during an active assist |

**Gamepad 2 (operator)**

| Control | Function |
|---|---|
| right_stick_y forward (> 0.2) | `launcher.startLauncher()` (spin up) |
| right_stick_y back (< -0.2) | `launcher.reverseLauncher()` (clear jam) |
| right stick centered | `launcher.stopLauncher()` if not OFF |
| left_stick_y forward / back (0.2 deadzone) | `intake.intake()` / `intake.reverse()`; centered = `intake.stop()` |
| left_bumper (edge) | Launcher target velocity down (`-VELOCITY_STEP_RAD_PER_SEC`) |
| right_bumper (edge) | Launcher target velocity up (`+VELOCITY_STEP_RAD_PER_SEC`) |
| A (edge) | Request shot (`pendingShotRequest`); fires when assist allows, no pose recovery pause, launcher at target velocity (`markFiring`) |
| B (edge) | Stop launcher |
| X (edge) | Stop all (launcher) |
| Y (edge) | `launcher.resetAssistServos()` |
| D-pad up (edge) | Deploy flower to position `1.0` (`FlowerState.DEPLOYED`) |
| D-pad down (edge) | Stow flower to position `0.0` (`FlowerState.STOWED`) |

`Test: Flower` uses the same gamepad 2 D-pad controls. `FlowerState.SCORING` is reserved for
future scoring behavior.

Possible bug (unrelated to brakes): each gamepad2 bumper press steps launcher velocity **twice** - once in `LauncherSpeedControl.update(launcher, gamepad2.left_bumper, gamepad2.right_bumper)` (first line of `updateLauncherControls`) and again in the explicit `decreaseVelocityPressed` / `increaseVelocityPressed` handling below it.

---

## 2. Autonomous: Garden side Autonomous (`@Autonomous`, group "Red Auto")

No gamepad is read anywhere in this OpMode; gamepads cannot influence it.

### INIT
- `PathingConfig.setUsePedroPathing(true)`, create `Robot`, `configureLauncherAssist()`, set launcher default target velocity.
- Create Pedro two-wheel follower, `follower.setPose(GardenAutoConstants.RED_START)`.
- Build AprilTag `VisionPortal` with webcam.
- Telemetry: "Red Garden: C1 facing F; turn, search 12 in, park A5".

### START
- `waitForStart()`; return if stop requested.
- `follower.hold(turnTarget)`; state = TURN.

### RUNNING (`while (opModeIsActive() && state != DONE && state != ABORTED)`)
- Each loop: if brakes engaged -> `follower.localizer.update()` else `follower.update()`; read AprilTag detections.
- State machine: TURN -> SEARCH -> WAIT_FOR_SHOT -> TO_WAYPOINT -> TO_PARK (+ RECOVERY_BACKUP / RECOVERY_LEFT) -> DONE / ABORTED.
- Automatic brakes (no gamepad): `engageBrakes()` when pose ready and valid tag; `releaseBrakes()` when either is lost, on state exits, and at the end. `ShotSequence` fires the launcher while braked.
- Telemetry shows Brakes engaged/released.

---

## 3. Both triggers pressed = BRAKE (RED team Pedro only)

1. `updateAssistButtons()` passes `gamepad1.left_trigger_pressed` and `gamepad1.right_trigger_pressed` to `AssistTriggerControls.update(left, right, now)`.
2. If `left && right`: `blockedUntilReleased = true`, pending assist cleared, returns `Action.BRAKE`.
3. `Action.BRAKE` -> if not already braked: `stopLaunchingMechanisms()` (clears pending shot, stops launcher), `assist.cancel()`, `drive.engageBrakes()`. Any other action -> `drive.releaseBrakes()`.
4. While braked: `assist.update()` is skipped (only `localizer.update()`); `updateManualDrive()` returns early so sticks do nothing; `DriveSubsystem.driveFieldCentric` calls `requireBrakesReleased()` and **throws `IllegalStateException("Release drive brakes before commanding movement")`** if anything drives while braked.
5. Release: after both triggers are up, `blockedUntilReleased` clears and brakes release on the next loop. Releasing only one trigger keeps the lock.
6. Single trigger: no longer starts an assist (loading-side/garden-side start calls removed from `updateAssistButtons`); it only releases brakes. `AssistTriggerControls` still returns LOADING/GARDEN after `CHORD_WINDOW_S = 0.25` s, but `RedTeamPedroTeleOp` ignores them.
7. Gamepad1 X while braked: stops launcher, but does not release brakes.
