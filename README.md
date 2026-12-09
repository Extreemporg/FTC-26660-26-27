# FTC Team 26660 — 2026–2027

This repository contains a `Source Code/` folder and robot-development notes. It is not a complete Android Studio FTC project: there is no Gradle wrapper, `TeamCode` module, or SDK configuration. Copy the intended Java files from `Source Code/` into the matching package of the team's FTC project and build against its installed SDK.

## Programs

- **`Source Code/UseThisOne2627.java`** — selected manual TeleOp for driving, intakes, and encoder-velocity outtake control.
- **`Source Code/UseThisOne2627OuttakeTuner.java`** — standalone, measurement-only outtake tuning OpMode. It does not feed game pieces or actuate gates.
- **`Source Code/UseThisOne2627_RED.java` and `Source Code/UseThisOne2627_BLUE.java`** — restored alliance-specific manual TeleOp alternatives.
- **`Source Code/EncoderForwardAuto.java`** — restored 12-inch encoder-drive example; verify its assumptions before running.

Unused legacy and AprilTag-based code has been removed. No retained program uses a camera or AprilTags. The alliance alternatives are older than the selected TeleOp; use `Source Code/UseThisOne2627.java` for the current launcher controls.

## Selected TeleOp controls

| Input | Action |
| --- | --- |
| Left stick / right stick X | Translate / rotate |
| Hold left bumper | Field-relative drive; otherwise drive is robot-relative |
| X | Reset IMU yaw |
| Hold A | Run outtake at the configured target wheel surface speed |
| Hold right trigger | Open both configured gates, but only while A is held and measured speed is ready |
| B / D-pad left | Intake 1 forward / reverse |
| Y / D-pad right | Intake 2 forward / reverse |

The outtake target defaults to 0, so A will not spin it until a positive measured value is copied from the tuner into the code. Gate servos are optional until installed; after the target is set, the outtake can run without them, but gate release is unavailable unless both are configured. When both forward and reverse inputs for one intake are held together, that intake stops.

## Outtake tuning and speed model

The selected TeleOp starts with a reported 3-inch, direct-drive outtake wheel model. Verify the wheel diameter, gearing, motor encoder configuration, and rotation direction on the robot. The FTC motor velocity command is converted to encoder ticks per second using the configured motor encoder ticks/revolution.

Run the tuner separately, with the robot secured and ball path clear. It starts at 10% power after Start; A/B adjust power by 10%, and Y/X adjust by 1% per press. Telemetry reports measured encoder velocity, wheel RPM, and wheel surface speed. Use the measured wheel surface speed as the competition target after controlled shot testing. The tuner is open-loop power control: it measures speed at the selected power rather than regulating RPM.

The selected TeleOp target defaults to 0 to keep the launcher stopped until a measured target is entered. Optional ballistic targeting is disabled and should remain off until shot distance, launcher/goal heights, launch angle, and ball-to-wheel-speed calibration are measured.

## Hardware names and unverified measurements

- Required for the selected TeleOp: `frontL`, `frontR`, `backL`, `backR`, `intake1`, `intake2`, `outtake`, and `imu`
- Optional gate servos: `leftGate` and `rightGate`
- IMU orientation configured in code: logo BACKWARD, USB UP
- Team-reported drive wheels: 4 inches; reported REV HD Hex motors with 20:1 UltraPlanetary reduction. Verify full external gearing.
- Team-reported outtake wheels: 3 inches and direct drive. Verify wheel size and gearing.
- Pinpoint device name, pod geometry, encoder directions, measured robot dimensions, and field poses remain unconfigured/unmeasured; Pedro localization is not integrated into this TeleOp.

See `CONTROL_MAPPING.md`, `DEVELOPMENT_NOTES.md`, and `ROBOT_CONFIGURATION_PLACEHOLDERS.md` before robot testing.

## Safety and verification

The repository cannot be built here without the actual FTC Android Studio project and SDK. Build there before use. Verify motor directions and encoder velocity at low power with the robot secured, keep people clear of the launcher, and test shots only in a controlled area with an operator ready to stop the robot. Do not rely on unmeasured speeds or geometry.

## License

Licensed under the MIT License. Copyright (c) 2026 Extreemporg. See [LICENSE](LICENSE).
