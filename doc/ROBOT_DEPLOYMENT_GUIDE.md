# FTC BioBuzz Robot Deployment Guide

Date: 2026-09-16
Purpose: Standardized steps to build, install, and validate the BioBuzz robot code on the competition robot.

---

## 1) Project status

The project is currently set up as an FTC Android Studio project and has been verified to compile successfully.

Build command used successfully:

```powershell
Set-Location "C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz"
.\gradlew.bat :TeamCode:assembleDebug --console=plain
```

The generated APK is here:

```text
C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz\TeamCode\build\outputs\apk\debug\TeamCode-debug.apk
```

---

## 2) Required tools

- Android Studio (Narwhal 3 Feature Drop or later recommended)
- USB cable to the robot controller device, or ADB over Wi-Fi if already configured
- Robot Controller device (Control Hub or Android phone)
- Driver Station device
- FTC Robot Controller app installed and working on the robot controller device

---

## 3) Build the project

From the project root:

```powershell
Set-Location "C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz"
.\gradlew.bat :TeamCode:assembleDebug --console=plain
```

Expected result:
- Gradle finishes with `BUILD SUCCESSFUL`
- APK created under `TeamCode/build/outputs/apk/debug/`

If the build fails:
- check the Android SDK is installed in Android Studio
- confirm the project has not been opened with an outdated Gradle/AGP version
- re-run `gradlew` from the project root

---

## 4) Install to the robot controller

### Option A: Install from Android Studio (recommended)

1. Connect the robot controller device to the laptop with USB.
2. Enable Developer Options and USB debugging on the controller device.
3. Open the project in Android Studio.
4. Make sure the robot controller device appears in the device selector.
5. Select the target device and click Run / Debug.
6. Choose the `TeamCode` app module as the deployment target.
7. Wait for Gradle to finish building and Android Studio to push the APK.

This is the easiest and most reliable method for everyday deployment.

### Option B: Install directly with ADB

If the controller is connected and recognized by ADB:

```powershell
adb devices
adb install -r "C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz\TeamCode\build\outputs\apk\debug\TeamCode-debug.apk"
```

If the device is not detected:
- confirm USB debugging is enabled
- reconnect the cable
- confirm the device trusts the computer
- check `adb devices` again

---

## 5) Start the robot controller and driver station

1. Power on the Control Hub / robot controller device.
2. Wait for the FTC Robot Controller app to finish starting.
3. Open the Driver Station app on the driver station phone/tablet.
4. Confirm the robot controller and driver station are connected to the same team number.
5. Ensure the correct robot configuration is configured in the FTC settings.
6. Verify the device sees the motors, servos, IMU, and sensors under the configured hardware map.

### Robot-specific tuning

Name the configured IMU `imu_fixed` on the fixed-launch robot or `imu_turret` on the
turret-launch robot. Configure exactly one of these names; OpModes that initialize the robot
will fail rather than guess if neither or both are present. The old name `imu` must be changed.

The two profiles are in `TeamCode\src\main\java\org\firstinspires\ftc\teamcode\gytd\config\RobotTuning.java`.
They initially contain the same pre-existing values, not independently measured calibrations.
Update the appropriate profile's motor directions, IMU mounting, Pedro gains, velocity and
deceleration limits, and autonomous settings for each physical robot. Check the displayed
`Robot tuning` in `Test: Hardware` before running; verify motor directions and IMU mounting
with the robot safely supported, and tune Pedro before using autonomous paths. Other localizer
calibration constants remain shared and must also be verified for each robot.

Selecting the turret profile does not implement turret control or automatic aiming.

---

## 6) Verify the robot code before match use

Run the test OpModes in this order:

- `TestMecanumDrive`
- `TestIntake`
- `TestMagazine`
- `TestShooter`
- `TestVision`
- `TestFlower`

Check the following:
- all motors spin in the correct direction
- no motor names are mismatched in the Robot Controller config
- all sensors respond normally
- the robot does not drift unexpectedly
- no OpMode crashes on init or start

### Limelight 3A vision bring-up

1. Connect the Limelight 3A to a computer with a USB data cable. Open the Limelight
   Hardware Manager or `http://limelight.local:5801`. Set the team number in Settings,
   restart the vision client, and configure a pipeline (for example, an AprilTag
   pipeline in slot 0 with the correct tag family). See the
   [Limelight 3A quick-start](https://docs.limelightvision.io/docs/docs-limelight/getting-started/limelight-3a).
2. Connect the Limelight to a blue USB 3.0 port on the Control Hub. In the Driver Station's
   Robot Configuration, scan for the Ethernet device, name it `limelight`, and save and
   activate the configuration. The name must match `LIMELIGHT_NAME` in `HardwareConstants`.
3. Select `Test: Vision` and press INIT. This test needs only the configured Limelight;
   it does not initialize or move the drive, intake, or launcher. Telemetry is available
   in INIT and after START. A missing configured device causes initialization to fail.
4. Confirm the status is connected and the FPS and active pipeline appear. Use gamepad 1
   D-pad left/right to select a pipeline slot and A to request it. Verify the *active*
   pipeline changes; an accepted request does not guarantee that the switch is complete.
   Pipeline contents must be configured in the Limelight web interface first.
5. Point the camera at a suitable target. Check the target offsets and, for an AprilTag
   pipeline, the detected IDs and hive labels. IDs outside the four BioBuzz hive groups
   are labeled `Unknown hive`. Cover or remove the target and confirm it is no longer
   reported. Watch the result age: valid results can still be stale, so do not use this
   diagnostic telemetry as a control or safety signal without a freshness check.

The subsystem exposes raw Limelight results; calibrated range, target yaw, field pose, and
automatic aiming are not implemented. Garden-side autonomous currently uses a separate
`VisionPortal` with `Webcam1`; it has **not** been migrated and still requires that webcam.
Do not run it assuming the Limelight is providing its AprilTag gate.

---

## 7) Daily deployment checklist

Before each session:

- [ ] Project still builds with `:TeamCode:assembleDebug`
- [ ] Robot controller is connected to the laptop or ADB
- [ ] Team number is correct
- [ ] Robot config names match the actual hardware map
- [ ] Test OpModes are run before teleop/autonomous use
- [ ] Battery is healthy and connected

---

## 8) Troubleshooting

### Build errors
- Re-run the Gradle command from project root
- Make sure Android Studio is using the correct JDK/SDK setup
- Try a Gradle sync if the IDE is showing stale project state

### Device not detected
- Enable USB debugging
- Check cable/port
- Run `adb kill-server` then `adb start-server`
- Reconnect the device

### App installs but robot still behaves incorrectly
- Confirm configured hardware names match real robot config
- Re-check motor direction and servo ranges
- Ensure the correct OpMode is selected in the Driver Station

---

## 9) Recommended future workflow

1. Build in the project root with Gradle
2. Install to robot controller via Android Studio or ADB
3. Run the hardware test OpModes
4. Only then move to teleop or autonomous validation
5. Keep each subsystem change incremental and re-test after major edits

This keeps the robot stable and reduces the chance of deploying an untested change.

---

## 10) Quick command summary

```powershell
Set-Location "C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz"
.\gradlew.bat :TeamCode:assembleDebug --console=plain
adb devices
adb install -r "C:\Users\DanielMusigire\AndroidStudioProjects\FTC\BioBuzz\TeamCode\build\outputs\apk\debug\TeamCode-debug.apk"
```
