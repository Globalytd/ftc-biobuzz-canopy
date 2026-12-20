# BioBuzz Arena Locations Reference

This document is the field-location guide for BioBuzz opmode implementation.
Use these locations as the canonical reference when naming path targets, pose constants,
and alliance-specific shooting or parking positions.

## Hive AprilTags

| Hive | AprilTag IDs |
| --- | --- |
| Red garden / audience | 30-33 |
| Red loading / scoring | 34-37 |
| Blue garden / audience | 38-41 |
| Blue loading / scoring | 42-45 |

The shared mapping is in `vision/HiveAprilTags.java`. `Test: Vision` displays the hive for
each Limelight detection; unknown IDs are labeled explicitly. The garden autonomous routines
use this mapping with their existing webcam-based `VisionPortal`, not the Limelight.
Confirm the tags physically on the field before using vision to gate the launcher.

## Red Alliance

- Shooting position `C2` — near garden
- Shooting position `C5` — near loading zone
- Loading / parking zone `A5`
- `Red Loading side` starts centered on B6 facing row 1 (270°), then travels directly
  to the center of A5 while keeping that heading. The movement is diagonal and partly forward
  relative to the robot. It only drives and stops on arrival, a 10-second timeout, or a
  suspected stall. There is no obstacle avoidance; verify field-edge clearance and localization
  on the robot before use.
- `Garden side` autonomous starts at `C1` facing toward `F` (Pedro heading 0°) and turns
  in place to face row 6 (90°). It searches up to 12 inches forward, stopping early if a
  valid tag is visible, then uses the center of A3 as a waypoint on its way to the center of `A5`
  facing 90°. The 12-inch limit uses estimated field-forward displacement with a 0.25-inch
  stop tolerance; physical travel depends on localization accuracy and stopping distance.
  This is an initial route: verify robot footprint and clearance around the hive base on the field.
  It accepts a fresh AprilTag ID 30–33 from `Webcam1` (FTC's default 36h11 family),
  and only runs the launcher while the tag is visible and the shooting pose is stable. It
  switches from Pedro pose hold to encoder-based drive brakes before spinning the launcher;
  if the pose or tag gate is lost, it stops the launcher and resumes Pedro pose hold.
  It starts a shooting timeout after the initial move finishes or times out, and parks after two seconds
  at launcher speed or after that timeout. If the turn or search movement times out, it skips
  shooting and attempts to park immediately using the current estimated pose. If a parking
  leg times out it stops. An inaccurate pose or unsuccessful turn can make the parking path
  unsafe; test with clearance and stop the OpMode if movement is unexpected.
  Set the maximum shooting wait for both alliances with `AUTO_SHOT_WAIT_TIMEOUT_S` in
  `RobotTuning` (default 15 seconds). This is a maximum, not a fixed delay from Start: the
  waypoint route begins sooner if shooting completes. The camera name is in `HardwareConstants`;
  IDs are in `HiveAprilTags`; other timings and route poses are in `GardenAutoConstants`. Check the camera
  view and tag family, tune the launcher, and verify the full route and timings on the robot.
  The turn uses the shared Pedro heading controller; verify its tuning if the robot cannot turn.
  The initial turn accepts up to 9° of heading error; shooting still requires the existing 6°
  tolerance. On parking legs the OpMode can attempt one sensorless recovery when substantial
  motor power produces less than 0.75 inches of estimated progress in two seconds: back up
  two inches relative to the robot, strafe two inches toward column A, and retry the same
  parking target. Recovery is skipped near field edges, each recovery leg times out after
  five seconds, and a second suspected stall stops the robot. This is not collision detection:
  the drive encoders can report movement while the wheels slip against a hive leg, and a
  valid slow maneuver can appear stalled. The 14-inch field-edge margin assumes the robot
  fits within 18 by 18 inches, plus clearance; it does not account for obstacles. Verify
  clearance from every search stopping point and supervise testing near the hive.
  The gravity-fed chute can release a game piece during spin-up; no sensor confirms a shot
  or checks hive height.

  In `RED team Pedro` TeleOp, holding both gamepad 1 triggers engages the encoder brakes
  and cancels any active assist. Release either trigger to release the brakes; release both
  before requesting another assist. Single-trigger assists have a 0.25-second chord delay.
  The brakes hold wheel encoder positions with 0.3 motor power, not a physical lock: wheels
  can slip and motors can heat up under load. Test briefly under supervision. Pedro must not
  command the drivetrain while the brakes are engaged.

## Blue Alliance

- Shooting position `D2` — near loading zone
- Shooting position `D5` — garden
- Loading / parking zone `F2`
- `Blue Loading side` starts centered on E1 facing row 6 (90°), then travels directly
  to the center of F2 while keeping that heading. It only drives; it does not operate the
  launcher or use the camera. It stops on arrival, a 10-second timeout, or a suspected stall.
  The diagonal path has no obstacle avoidance and approaches the field edge: verify robot
  footprint, localization and clearance on the field before use.
- `Garden side` autonomous starts at `D6` facing `A` (Pedro heading 180°), turns in place
  to face row 1 (270°), then searches up to 12 inches forward for a fresh AprilTag ID 38–41
  from `Webcam1`. It uses the center of F4 as a waypoint on its way to the center of `F2`,
  mirroring the red garden route. Verify the camera view, hive clearance, route, and launcher
  tuning on the robot before running it in a match.

## Implementation Notes

- Keep alliance-specific constants aligned with this guide when adding or updating Pedro paths.
- Loading-side route poses and timeout are in `LoadingAutoConstants`.
- Prefer descriptive constant names in code, such as `RED_SIDE_SHOOT_POSE` or `BLUE_CLEARANCE_WAYPOINT_POSE`.
- If the field map changes, update this document first, then update the opmode constants and path logic.
- For driver-facing documentation, reference this file instead of repeating the positions in multiple places.
