# FTC Team 26660 — 2026–2027

This repository contains the competition software and archived resources for FIRST Tech Challenge Team 26660 for the 2026–2027 season.

## Programs

- **`UseThisOne2627-RED-UNASSIGNED.java`** — Red Alliance release template with placeholder values
- **`UseThisOne2627-BLUE-UNASSIGNED.java`** — Blue Alliance release template with placeholder values
- **`UseThisOne2627.java`** — Original TeleOp implementation
- **`UseThisOne2627-OLD.java`** — Archived copy of the original implementation

The RED and BLUE release templates are marked **UNASSIGNED** because they contain placeholder configuration values. They must be calibrated and assigned to the intended alliance before competition use.

## Features

The competition programs include:

- Robot-relative and field-relative drivetrain control
- Intake and launcher motor controls
- IMU yaw reset
- AprilTag goal detection
- Goal range and bearing calculations
- Launcher speed control and assisted firing logic
- State-based automatic sequence handling
- Telemetry for alliance, target status, range, bearing, and robot state

## Temporary Controller Layout

The RED and BLUE UNASSIGNED programs use one controller.

| Control | Function |
| --- | --- |
| Left joystick | Robot movement |
| Right joystick | Robot rotation |
| Left bumper | Field-relative drive |
| X | Reset IMU yaw |
| A | Outtake |
| B | Intake 1 |
| Y | Intake 2 |
| Right trigger | Start the automatic sequence |
| Left trigger | Cancel or reset the automatic sequence |

## Robot Configuration

The following hardware names must match the entries in the FTC Robot Configuration:

- `frontL`
- `frontR`
- `backL`
- `backR`
- `intake1`
- `intake2`
- `outtake`
- `imu`
- `Webcam 1`

## Placeholder and Development Status

The UNASSIGNED release programs contain placeholder values for camera configuration, alliance goal tags, field coordinates, camera offsets, goal approach distance, launcher velocity, and feed timing.

These placeholders must be calibrated and replaced before competition use. The automatic feature currently uses AprilTag range and bearing measurements for temporary direct-drive operation. Full Pedro Pathing integration remains a future development step.

Before enabling or testing an automatic sequence:

1. Verify motor and camera names.
2. Verify drive directions and IMU orientation.
3. Confirm the correct alliance AprilTag ID.
4. Calibrate camera mounting and field of view.
5. Measure launcher speed at several distances.
6. Tune feed duration and stopping thresholds.
7. Test at reduced speed in a controlled environment.

## Safety

Always test the robot in a clear area with appropriate safeguards. Keep the robot on blocks when testing drivetrain, intake, or launcher motors.

Do not enable an automatic sequence near people or equipment. Stop the robot immediately if it moves unexpectedly or loses control.

## Disclaimer

The software is provided as-is, without warranty of any kind. Team 26660 is not responsible for damage to the robot, field equipment, property, or people resulting from use, modification, or operation of this software.
