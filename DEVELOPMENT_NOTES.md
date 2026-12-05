# Offline development and robot-access checklist

This repository stores source and notes at its root; it is not a complete FTC Android Studio project. There is no Gradle wrapper, `TeamCode` module, or FTC SDK configuration here. Review and edit the source here, then copy the files into the matching package of the actual FTC project in Android Studio.

## Current competition controls

- Left trigger selects LEFT goal side.
- Right trigger selects RIGHT goal side.
- Hold left bumper for robot-relative drive; otherwise manual drive is field-relative.
- Hold right bumper to stop drivetrain output. It is reserved to cancel a Pedro follower once one exists.
- The triggers only select/display a side. They do not currently initiate motion.
- A/B/Y continue to run outtake/intake1/intake2 while held; X resets IMU yaw.

## Known robot details from the team

- Drive names: `frontL`, `frontR`, `backL`, `backR`; directions are set in the Java source.
- Mechanism names: `intake1`, `intake2`, `outtake`.
- IMU name `imu`, configured orientation Logo BACKWARD / USB UP.
- goBILDA Pinpoint with X and Y odometry wheels and heading sensor, connected through I2C; exact configured device name and pod offsets are not yet known.
- Team-reported drive setup: 4-inch wheels and REV HD Hex motors with a 20:1 UltraPlanetary reduction; verify any external gearing and actual travel.
- Camera use is undecided. Main competition OpModes do not require the camera; `AprilTagViewer.java` remains available for camera diagnostics.

## Pedro setup after opening the project in Android Studio

1. Start from the FTC Android Studio project that matches the team's FTC SDK version.
2. Add the official Pedro Pathing dependency/version from its current Quickstart to the `TeamCode` module, then Gradle-sync and build.
3. Find the exact Pinpoint device name in the FTC Robot Configuration. Map the Pinpoint and confirm it is on the expected I2C bus.
4. Copy the Pedro Quickstart's Pinpoint/localizer configuration that matches the chosen Pedro release. Do not copy class names from old snippets without checking that release's API.
5. Measure and configure Pinpoint X/Y pod offsets, encoder directions, resolution, and the robot's coordinate convention. Verify the 20:1 motor-to-wheel reduction assumed by `EncoderForwardAuto.java` and its actual travel; measure Pinpoint pod wheels independently.
6. Add a dedicated localization diagnostic OpMode that reports pose and heading only; initially do not follow paths.
7. On the robot, verify heading and X/Y motion with small, controlled movements, then run the tuning procedures supplied for that Pedro release.
8. Record measured start pose and the LEFT/RIGHT target poses and headings. Leave them unset until the field layout and robot start positions are known.
9. Integrate follower updates into a controlled OpMode. The left/right triggers should choose the intended target; right bumper must cancel the follower and command zero drive; preserve manual field-relative drive when no path is active.
10. Test on blocks / at low speed in a clear area before increasing speed. Keep launcher and intakes disabled while testing localization and paths.
11. Before running `EncoderForwardAuto.java`, verify the full motor-to-wheel reduction and check its short travel distance at low power in a clear area.

## Safety and verification

- Tag IDs `31–37` (RED) and `38–45` (BLUE) are team-provided lists and must be checked against official season field artwork. Red currently has seven IDs.
- Seeing a tag does not establish that a goal is down.
- Launcher speed, feed timing, goal-down state, camera mount, Pinpoint offsets, field poses, wheel measurements, and path tuning are not validated.
- The competition OpModes currently do not use AprilTags or start autonomous motion. The camera viewer is a separate diagnostic.
- Build against the actual FTC SDK and Pedro versions in Android Studio; this source-only GitHub repository cannot verify compilation.
