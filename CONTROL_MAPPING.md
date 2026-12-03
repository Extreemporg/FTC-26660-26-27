# Gamepad controls and current navigation status

This note describes the current RED and BLUE competition OpModes.

## Gamepad 1

| Input | Action |
| --- | --- |
| Left bumper | Select LEFT side of the goal (selection/telemetry only) |
| Right bumper | Select RIGHT side of the goal (selection/telemetry only) |
| START | Toggle robot-relative / field-relative manual driving |
| Left stick | Forward/back and strafe |
| Right stick X | Rotate |
| X | Reset IMU yaw |
| A | Manually run outtake while held |
| B | Manually run intake 1 while held |
| Y | Manually run intake 2 while held |

Side selection is edge-triggered and does not currently move the robot. Pedro Pathing and localization are not integrated, and no autonomous path should be assumed to run. The old trigger-based AprilTag approach/shoot sequence has been removed from these competition OpModes. AprilTag detection remains diagnostic and live camera view is enabled.

## Robot-dependent work still required

- Verify the official season goal tag IDs and field layout; the current RED list is 31–37 (seven IDs), BLUE is 38–45 (eight IDs).
- Identify and configure the localization hardware (for example Pinpoint or odometry pods), then perform Pedro tuning.
- Define measured field poses/headings for the left and right goal-side destinations.
- Confirm drive motor directions, IMU orientation, camera mounting, and safe manual controls on the real robot.
- Add navigation only after those values are measured and tested in a clear, controlled area.
- Confirm goal-down state manually before firing unless a reliable sensor-based test is later implemented.

Do not treat bumper selection as a completed pathing feature; it currently records and displays the selected side for the future Pedro integration.
