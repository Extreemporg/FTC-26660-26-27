# FTC Team 26660 — 2026–2027

This repository contains source and development notes for FIRST Tech Challenge Team 26660's 2026–2027 robot.

## Repository status

The active RED and BLUE competition OpModes are manual-drive programs. `EncoderForwardAuto.java` is a separate, short encoder-based straight-drive example. AprilTag detection and Pedro Pathing are not being used to move or fire the robot automatically yet.

## Active programs

- **`UseThisOne2627_RED.java`** — RED alliance manual drive and goal-side selection
- **`UseThisOne2627_BLUE.java`** — BLUE alliance manual drive and goal-side selection
- **`EncoderForwardAuto.java`** — short encoder-based forward autonomous for a reported 20:1 REV HD Hex setup and 4-inch drive wheel; verify actual travel
- **`AprilTagViewer.java`** — camera-only AprilTag diagnostic; no motors are controlled
- **`ROBOT_CONFIGURATION_PLACEHOLDERS.md`** — hardware and measurement placeholders
- **`ROBOT_CONFIGURATION_PLACEHOLDERS.txt`** — compact configuration and control summary
- **`CONTROL_MAPPING.md`** — confirmed Gamepad 1 layout
- **`DEVELOPMENT_NOTES.md`** — development and physical-test checklist

Older and archived source files remain in the repository for reference.

## Confirmed gamepad controls

| Input | Function |
| --- | --- |
| Left stick | Robot translation |
| Right stick X | Robot rotation |
| Left trigger | Select LEFT goal side |
| Right trigger | Select RIGHT goal side |
| Left bumper held | Robot-relative manual drive |
| No left bumper | Field-relative manual drive |
| Right bumper held | Stop drivetrain / reserved for Pedro follower cancellation |
| X | Reset IMU yaw |
| A | Run outtake while held |
| B | Run intake 1 while held |
| Y | Run intake 2 while held |

Goal-side selection is currently telemetry/state only. The triggers do not follow a Pedro path or activate mechanisms.

## Confirmed and placeholder hardware status

### Confirmed

- Drive motor names: `frontL`, `frontR`, `backL`, `backR`
- Mechanism names: `intake1`, `intake2`, `outtake`
- IMU name: `imu`
- IMU orientation: `LogoFacingDirection.BACKWARD`, `UsbFacingDirection.UP`
- Drive motor directions are represented in the RED and BLUE source files
- Team-reported drive motors: REV HD Hex with a 20:1 UltraPlanetary reduction
- goBILDA Pinpoint is intended for continuous Pedro field localization
- Team-reported 4-inch drive-wheel diameter
- Initial placeholder robot dimensions: `18 × 18 × 18 inches`

### Not yet confirmed

- Pinpoint configured device name
- Pinpoint I2C port or bus
- Pinpoint pod locations and offsets
- Pinpoint encoder directions and pod-wheel sizes
- Left and right field target poses and headings
- Pedro localization tuning
- Pedro path tuning
- Measured robot width and length
- Camera configuration and mount position, if a camera is used

Do not copy a specific starting pose into the code as a permanent requirement. After Pinpoint setup and calibration, Pedro should report the robot's field position and heading continuously.

## Active development state

- Field-relative manual drive uses the IMU as the default mode
- Holding the left bumper temporarily changes manual drive to robot-relative
- Holding the right bumper stops drivetrain output
- Red and blue source files do not run an autonomous AprilTag approach or firing sequence
- AprilTags remain separate from the active competition control flow
- `AprilTagViewer.java` can be used to verify camera and tag detection without controlling motors
- A 2-second feed value, launcher tuning, and goal-down detection have not been validated and should not be enabled yet

## AprilTag status

Team-provided tag ranges currently in source:

- RED: IDs `31–37`
- BLUE: IDs `38–45`

These values must be checked against the official 2026–2027 field materials before competition use. AprilTag visibility alone does not determine whether a goal is up or down.

## Before enabling Pedro paths

1. Confirm the Pinpoint name and I2C connection in the FTC Robot Configuration.
2. Measure and configure X/Y pod offsets, wheel diameter, encoder directions, and mounting orientation.
3. Build and sync the actual FTC Android Studio project with the official/current Pedro Pathing Quickstart.
4. Run Pedro localization and pose diagnostic OpModes.
5. Tune localization and path following on the physical robot.
6. Measure the LEFT and RIGHT goal-side target poses and final headings.
7. Verify all movement at low speed in a clear, controlled area.
8. Add right-bumper cancellation and a separate launcher/intake confirmation before firing automation.

## Safety

- Keep the robot restrained or with wheels elevated for initial hardware tests.
- Remove game pieces while testing drivetrain or localization.
- Disable launcher and intake hardware during path testing until independently verified.
- Keep an operator ready to stop the robot.
- Do not enable autonomous movement or firing from placeholders or assumptions.

## License

Licensed under the MIT License. Copyright (c) 2026 Extreemporg. See [LICENSE](LICENSE).
