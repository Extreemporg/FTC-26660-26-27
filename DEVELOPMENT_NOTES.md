# Offline development and robot-access checklist

This repository currently stores Java source files at the repository root; it is not a complete FTC Android Studio project (there is no Gradle wrapper, `TeamCode` module, or FTC SDK configuration here). Keep editing and reviewing these files on GitHub if desired, then copy them into the matching package in your FTC SDK project in Android Studio.

## Camera-only AprilTag test

`AprilTagViewer.java` is a diagnostic OpMode that maps only `Webcam 1` and an AprilTag processor. It does not map or command drive, intake, or launcher motors.

To use it after bringing the code into a valid FTC SDK project:

1. Copy `AprilTagViewer.java` into `TeamCode/src/main/java/org/firstinspires/ftc/teamcode/`.
2. Confirm the Robot Configuration has a webcam named exactly `Webcam 1`.
3. Build and install the app.
4. Select **AprilTag Viewer (Camera Only)**, press Init and Start.
5. In Driver Station, open **⋮ > Camera Stream**. Telemetry reports the recognized IDs and pose when available.

The viewer uses the FTC SDK's configured/default AprilTag library. A tag can be detected by its ID while its pose/name is unavailable if the installed SDK tag library does not contain its metadata. Confirm that the actual game tags and the season's SDK library agree before using their pose for navigation.

## Current competition OpMode status

- RED goal IDs in source: `31–37` (seven IDs, based on the team-provided list; verify against the official field artwork because the team previously expected eight red tags).
- BLUE goal IDs in source: `38–45`.
- Feed duration in source: `2.0` seconds; this is a requested initial value, not hardware-tested.
- Pedro Pathing is **not integrated**.
- Camera yaw, tag placements, field coordinates, stand-off, launcher velocity, wheel/odometry constants, goal-down detection, and actual mechanism behavior are **not calibrated**.
- A tag being visible does not establish that the goal is down.

**Do not run the automatic drive/shoot sequence on a robot until the goal IDs are verified, automatic motion is deliberately enabled, and the drive, localization, camera, launcher, and feed behavior have been tested in a clear, controlled area.** Keep the robot restrained or wheels elevated for initial motor-direction checks; remove game pieces and disable the launcher during drive testing.

## Safe work possible without the robot

- Review and organize the code and constants.
- Verify official AprilTag PDFs/field layout and correct the red-ID count if needed.
- Prepare the Android Studio FTC SDK project and ensure the source package matches `org.firstinspires.ftc.teamcode`.
- Add pure logic tests for tag-set membership and state transitions once a test/build project exists.
- Record the hardware configuration names and, when access returns, measure the camera mount, robot dimensions, drive geometry, and chosen localization hardware.
- Integrate Pedro Pathing only after the actual localization hardware and measurements are known.

## Before first robot test

- Check out the current GitHub `main` branch and confirm the files copied are the latest versions.
- Verify FTC SDK version/API compatibility by building in the actual FTC project. This source-only repository cannot run a real Gradle build.
- Verify every configured device name and motor direction.
- Verify camera stream and tag detection with `AprilTagViewer` before running competition code.
- Confirm tag ID and pose measurements against official field data.
- Test drive directions at low power with no game pieces and an operator ready to stop.
- Calibrate localization and run Pedro tuning OpModes before attempting autonomous paths.
- Test launcher and feed separately, with appropriate physical safeguards, before enabling automated firing.
