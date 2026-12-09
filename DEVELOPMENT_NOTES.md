# Development and robot-test checklist

This repository contains source in `Source Code/` and notes only; it has no Gradle wrapper, `TeamCode` module, or FTC SDK configuration. Copy the intended Java files from `Source Code/` into the matching package of the team's Android Studio FTC project.

## Retained source files

- `Source Code/UseThisOne2627.java` is the selected TeleOp.
- `Source Code/UseThisOne2627OuttakeTuner.java` is the separate outtake measurement OpMode.
- `Source Code/UseThisOne2627_RED.java` and `Source Code/UseThisOne2627_BLUE.java` are restored manual alliance alternatives. They use older open-loop outtake controls.
- `Source Code/EncoderForwardAuto.java` is an encoder-drive example with unverified gearing assumptions.

No AprilTag or camera source is retained.

## Selected TeleOp controls

- Left stick: translate; right stick X: rotate.
- Hold left bumper for field-relative drive; otherwise drive robot-relative.
- X resets IMU yaw.
- Hold A to run the encoder-velocity-controlled outtake.
- Hold right trigger to request gate opening. Both installed gates open only while A is held and measured speed stays within 3% of target for 0.20 seconds.
- B / D-pad left run intake 1 forward/reverse; Y / D-pad right run intake 2 forward/reverse. Opposite directions together stop that intake.
- Right bumper and left trigger have no special function.

The outtake target defaults to 0; set it to a measured positive value from the tuner before A will spin the motor. Gate servos are optional until installed. If either is absent, the TeleOp reports that gate release is unavailable.

## Outtake velocity tuning

Use `Source Code/UseThisOne2627OuttakeTuner.java` separately from the competition TeleOp. It only maps `outtake`, starts at 10% power after Start, and uses A/B for 10% steps and Y/X for 1% steps. It reports measured ticks/second, wheel RPM, and wheel surface speed. It does not feed game pieces or actuate gates.

The wheel model currently assumes 3-inch wheels and direct drive. Verify motor encoder ticks/revolution, actual wheel diameter and gearing, and rotation direction. The selected TeleOp target is 0 until a measured speed is entered, so the launcher remains stopped by default. Measure wheel speed with the robot secured and ball path clear; validate shot performance separately in a controlled area.

Optional ballistic targeting is disabled. To evaluate it later, measure fixed shot distance, launcher exit and target heights, launch angle, and ball speed relative to wheel surface speed. Do not enable until these values are measured and checked.

## Known hardware information

- Drive motor names: `frontL`, `frontR`, `backL`, `backR`
- Mechanism names: `intake1`, `intake2`, `outtake`
- IMU name/orientation: `imu`; logo BACKWARD, USB UP
- Team-reported drive wheels: 4-inch diameter
- Team-reported drive motor setup: REV HD Hex with 20:1 UltraPlanetary reduction; external gearing and travel need verification
- Team-reported launcher wheels: 3-inch diameter, direct drive; verify on the robot
- Pinpoint is intended for future localization, but its configured name and pod measurements are not available

## Before integrating localization or paths

1. Confirm the Pinpoint device name and I2C connection in the FTC Robot Configuration.
2. Measure pod positions, wheel sizes, encoder directions/resolution, mounting orientation, and robot dimensions.
3. Add the Pedro release matching the team's actual FTC project and follow its current Pinpoint Quickstart.
4. First run a pose-only diagnostic. Verify heading and X/Y movement with small, controlled movements.
5. Measure start pose and intended goal poses/headings before adding path following.
6. Preserve a clear cancellation path that commands zero drivetrain power. Keep launcher and intakes disabled during localization/path tests.

## Before field use

- Build against the actual Android Studio FTC project and SDK; this repository cannot verify compilation by itself.
- Confirm each motor and servo name/direction/position in Robot Configuration.
- Verify drive direction and encoder travel at low power.
- Validate the outtake target, motor temperature, gate travel, and feed behavior under controlled conditions.
- Keep an operator ready to stop the robot and follow applicable FTC and venue safety rules.
