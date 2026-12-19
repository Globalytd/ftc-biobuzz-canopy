# Custom FTC Motor Profiles: A Guide for Students and Coaches

## What is a motor profile?

Think of a motor profile as a **conversion chart** for the Robot Controller. It tells the FTC
software how to translate the encoder's counts into motor shaft rotations and speed.

An encoder is a sensor that counts small steps, called **ticks**, as a motor turns. If the software
knows how many ticks make one complete output-shaft turn, it can calculate speed:

```text
revolutions per second = ticks per second / ticks per revolution
RPM = revolutions per second x 60
rad/s = revolutions per second x 2 x pi
```

RPM means revolutions per minute. A radian is another way to measure an angle; one full turn is
about 6.28 radians. You do not need to memorize radians to drive, but the code uses rad/s when it
sets and displays launcher speed.

The profile is **not** the motor's hardware name. A profile describes the kind of motor and
gearbox. A name such as `launch_motor` tells the code which device to use. Several motors with the
same motor and gearbox can use the same profile but must have different hardware names.

## What went wrong with our launcher?

Our launcher uses a REV HD Hex motor, model REV-41-1291, with a reported **1:1 output**. REV lists
28 encoder counts per motor revolution and a bare-motor no-load speed of 6,000 RPM. With a 1:1
output, that is also 28 counts per output-shaft revolution.

The built-in **REV UltraPlanetary HD Hex** profile in our FTC SDK assumes a 20:1 gearbox and
**560 ticks per output revolution**. That is a useful profile for its assumed gearing, but it does
not describe our reported 1:1 setup. Imagine counting 28 steps around a track while your conversion
chart says a lap takes 560 steps: the chart reports only 1/20 of a lap.

Our observed launcher readings were approximately **1,680 raw ticks/s** and **18.4 rad/s**. Those
readings were not necessarily captured at the exact same instant, but they suggest a scale close to
560 ticks per turn:

```text
1,680 ticks/s x 6.28 / 18.4 rad/s = about 574 ticks/turn
```

Using 560 ticks/turn gives about 18.85 rad/s at 1,680 ticks/s. Using the correct 28 ticks/turn for
the 1:1 output gives about **377 rad/s**, or **3,600 RPM**. These numbers describe the same
approximate encoder reading; the conversion chart changes, not the physical motor.

The launcher code requested 300 rad/s using the old profile. That corresponds to about
26,738 ticks/s, while the bare motor's 6,000 RPM no-load rating corresponds to about 2,800 ticks/s.
An unreachable request can make the controller keep asking for maximum effort. Reducing the
requested value by 25 rad/s per tap from 300 to 225 still leaves it much too high on the old
scale, so there may be little visible speed change.

This is a strong explanation of the speed problem, **not a completed fix**: confirm the actual
gearbox and installed profile on the robot. The earlier continuous-running problem was separately
traced to the gamepad's right-stick input; changing a motor profile does not fix a drifting
controller.

## Check the motor and gearbox first

With the robot powered off, ask a coach to help inspect the motor and its gearbox. Record:

1. The motor manufacturer and model, and the encoder counts per **motor** revolution.
2. The actual gearbox reduction. A 1:1 output makes one output turn per motor turn. For a 5:1
   reduction, the motor turns about five times for one gearbox-output turn. Multiply the ratios
   of stacked cartridges, and use the manufacturer's actual ratios when available.
3. Whether a belt, chain, or other gears connect the gearbox output to the wheel. The motor profile
   describes the **gearbox output**, not a separately geared launcher or drive wheel. Account for
   external gearing separately in mechanism calculations.
4. The Control Hub or Expansion Hub and motor port, the device name, and the encoder connection.

For an encoder mounted on the motor before the gearbox:

```text
ticks per gearbox-output revolution = motor ticks per revolution x actual gearbox reduction
gearbox-output no-load RPM = motor no-load RPM / actual gearbox reduction
```

For example, with 28 motor ticks/revolution and an actual 5.23:1 reduction, the output has about
146.44 ticks/revolution and a theoretical no-load speed of about 1,147 RPM. Use the motor and
gearbox manufacturer's specifications, not this example, for a different setup.

If a built-in FTC profile already matches the motor **and its actual gearbox**, use it instead of
creating a duplicate. Different motors or gearbox ratios need different matching profiles; do not
give every motor the 1:1 launcher profile just because it has an UltraPlanetary gearbox.

## Create the 1:1 profile

This example is for the reported REV-41-1291 **1:1** launcher only. It is an example to add to an
Android Studio FTC project; this document does not install or activate it for you.

1. In Android Studio, find the `TeamCode` source package where your team keeps its hardware code.
   In this project it is `org.firstinspires.ftc.teamcode.gytd.hardware`.
2. Create a Java **interface** named `RevHdHexOneToOneMotor` and give it the following contents.
   On another robot, change the package line to match that project's package.

   ```java
   package org.firstinspires.ftc.teamcode.gytd.hardware;

   import com.qualcomm.robotcore.hardware.configuration.annotations.DeviceProperties;
   import com.qualcomm.robotcore.hardware.configuration.annotations.MotorType;

   import org.firstinspires.ftc.robotcore.external.navigation.Rotation;

   @MotorType(
           ticksPerRev = 28,
           gearing = 1,
           maxRPM = 6000,
           orientation = Rotation.CW
   )
   @DeviceProperties(
           xmlTag = "RevHdHexOneToOneMotor",
           name = "REV HD Hex 1:1 Launcher"
   )
   public interface RevHdHexOneToOneMotor {
   }
   ```

3. Build and install the updated Robot Controller app on the Control Hub. Run the app before
   editing the configuration. If the profile does not appear in the menu, confirm the updated app
   was installed on the correct hub and the code compiled.
4. In the Driver Station or Robot Controller app, open **Menu (three dots) > Configure Robot**.
   Edit the active configuration. Open the correct Control Hub or Expansion Hub, then **Motors**.
5. On the existing launcher motor port, select **REV HD Hex 1:1 Launcher**. Keep the hardware name
   `launch_motor`. Tap **Done**, save the configuration, and make sure it is selected as active.
6. Restart the Robot Controller app or robot if needed, then verify the active configuration and
   test as described below.

`ticksPerRev` is the encoder scale at the gearbox output, `gearing` is the motor-to-output
reduction, and `maxRPM` is the output's **no-load rating**, not a safe target for every mechanism.
The example's `orientation` matches the SDK's built-in UltraPlanetary profile; verify direction
and encoder signs on the actual robot. Every custom profile needs a unique `xmlTag` and a clear,
distinct display `name`.

## Test safely and tune the launcher

**Coach supervision:** remove game pieces, keep hands and clothing clear, secure the robot, and be
ready to press Stop or power it off. Never rely on software alone to prevent accidental motion.
Check that the gamepad sticks are centered before starting.

1. Use **Test: Launcher** to begin at a low speed. In this project it starts with a zero target;
   D-pad up/down changes the target, `A` starts the launcher, and `B` stops it. Check the current
   step in the code before testing: it uses the shared `VELOCITY_STEP_RAD_PER_SEC` constant.
2. Run briefly at a low target. Confirm the wheel turns in the intended direction, stops when
   commanded, and the encoder cable is plugged into the port corresponding to that motor.
3. Compare raw ticks/s and actual rad/s **at the same time**. With the 28-tick profile, expect
   approximately `ticks/s = rad/s x 28 / 6.28`. A zero encoder reading while the motor is turning
   can indicate an encoder connection or configuration problem. Stop and investigate.
4. Increase the target gradually, letting the motor settle after each change. Check that the actual
   speed changes and approaches the target. Find a useful target below what the motor can reliably
   reach under load and with normal battery conditions; do not treat no-load RPM as a working
   target.
5. Update `DEFAULT_TARGET_VELOCITY_RAD_PER_SEC`, `VELOCITY_STEP_RAD_PER_SEC`, and the readiness
   tolerance to measured, suitable values. The present `300`, `25`, and `50` rad/s values are not
   verified for this setup. A smaller bumper step can make tuning easier. Check that readiness is
   false when stopped and only becomes true when the motor is genuinely close to its target.

The custom profile corrects the scale; it does not automatically tune launcher speed, controller
gains, or the readiness tolerance. Direction and speed signs must be checked too. If the actual
speed does not follow a reasonable target, stop and check the wiring, configuration and control
settings before changing more numbers.

## Can we do this for the drive and intake?

Yes, **when they need it**. Make a list of each motor's physical model, actual gearbox ratio,
encoder counts, port, name, and existing profile. Motors with the same motor/gearbox combination
can share one matching profile. Create a separate profile only for a combination that is not
already correctly represented.

Change one motor or matching group at a time. With the wheels safely supported, verify direction,
encoder signs, and low-speed response, then retest drive behavior. For an intake, remove game
pieces and keep fingers clear. A drive or intake using only open-loop power may not visibly change
speed just because the profile changed, but encoder-based speed or distance readings can change.
Review and retune any encoder-based drive, odometry, autonomous distance, and velocity settings:
old constants may have been calibrated using the old scale. Do not copy the launcher's values into
other mechanisms.

## Quick check for students

- **Why did 300 become unreachable?** The software used too many ticks for one output turn, so it
  requested far more encoder ticks per second than the motor could produce.
- **Does a custom profile change the motor's physical speed by itself?** No. It corrects how the
  software interprets the encoder and converts angular speed requests.
- **Can every motor use the same profile?** Only if the motor, encoder and gearbox match that
  profile. Names and port assignments still need to identify the individual motors.

Source: [REV HD Hex motor specifications and gearbox examples](https://docs.revrobotics.com/duo-build/motion/motors/hd-hex-motor).
