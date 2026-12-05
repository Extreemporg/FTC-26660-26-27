# Gamepad controls and current navigation status

This note describes the current RED and BLUE competition OpModes.

## Gamepad 1

| Input | Action |
| --- | --- |
| Left trigger | Select LEFT goal side (selection only; does not start a path yet) |
| Right trigger | Select RIGHT goal side (selection only; does not start a path yet) |
| Hold left bumper | Temporarily drive robot-relative |
| No left bumper | Drive field-relative using IMU heading |
| Hold right bumper | Stop drivetrain output; reserved to cancel the Pedro follower when integrated |
| Left stick | Forward/back and strafe |
| Right stick X | Rotate |
| X | Reset IMU yaw (field-relative reference) |
| A | Manually run outtake while held |
| B | Manually run intake 1 while held |
| Y | Manually run intake 2 while held |

Triggers are treated as pressed above 0.5 and selection is edge-triggered. Pressing both triggers together leaves the current selection unchanged. Left/right means the named destination on the field; its pose/heading has not yet been measured.

Pedro Pathing and Pinpoint localization are not integrated. Trigger selection currently records and displays a destination only. Right bumper stops the manual drivetrain while held; because no path follower exists yet, it cannot cancel a Pedro path today. When a follower is added, its update/start logic must explicitly honor right-bumper cancellation.

## Known hardware information

- Drive motors: `frontL`, `frontR`, `backL`, `backR`
- Mechanisms: `intake1`, `intake2`, `outtake`
- IMU configuration name: `imu`
- IMU orientation in code: logo BACKWARD, USB UP
- Team-reported drive motors: REV HD Hex with a 20:1 UltraPlanetary reduction
- Team reports a goBILDA Pinpoint unit with X/Y odometry wheels and a Z-rotation/heading sensor, connected over I2C. The exact Robot Configuration device name and measured pod geometry are still needed.
- Team-reported drive-wheel diameter: 4 inches
- Camera use is undecided. Competition OpModes no longer require a webcam; `AprilTagViewer.java` remains a separate camera diagnostic.

## Still needed before Pedro path following

- Exact Pinpoint device name shown in the FTC Robot Configuration
- Pinpoint X/Y pod offsets and encoder directions / resolution details
- Verify the reported 20:1 reduction is the complete motor-to-wheel ratio and calibrate actual travel; measure Pinpoint odometry-wheel dimensions separately
- Robot starting pose and calibrated field coordinate convention
- Measured LEFT and RIGHT goal destination poses, including final headings
- Pedro version and FTC SDK version from the Android Studio project
- Hardware test of IMU heading zero and motor directions

No autonomous path-following or shooting action has been implemented. Verify encoder/gearing assumptions and test all movement at low speed in a clear, controlled area before relying on field-relative or automatic movement.
