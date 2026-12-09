# Selected TeleOp controls

These controls apply to `Source Code/UseThisOne2627.java`.

| Gamepad 1 input | Action |
| --- | --- |
| Left stick | Forward/back and strafe |
| Right stick X | Rotate |
| Hold left bumper | Field-relative drive using the IMU |
| Release left bumper | Robot-relative drive |
| X | Reset IMU yaw |
| Hold A | Run outtake at the configured wheel surface-speed target |
| Hold right trigger | Request gate release; gates open only if A is held, both servos are configured, and the outtake speed has stayed within 3% of target for 0.20 seconds |
| B / D-pad left | Intake 1 forward / reverse |
| Y / D-pad right | Intake 2 forward / reverse |

Holding both directions for one intake stops that intake. The right bumper and left trigger have no special function. The outtake target defaults to 0, so A does not spin the motor until a positive measured speed is copied from the tuner into the source. Gate servos are optional until installed; after setting a target, the outtake can run without them, but gate release is unavailable unless both are configured. Configure them as `leftGate` and `rightGate` and calibrate their positions before use.

## Outtake velocity tuning OpMode

Run `Source Code/UseThisOne2627OuttakeTuner.java` separately from the competition TeleOp. It maps only the `outtake` motor, starts it at 10% power after Start, and measures encoder velocity. It assumes a 3-inch wheel directly driven by the motor; verify these values before using its calculated wheel speed.

| Gamepad 1 input | Action |
| --- | --- |
| A / B | Increase / decrease motor power by 10% |
| Y / X | Increase / decrease motor power by 1% |

Each adjustment is one step per button press. Telemetry reports motor encoder ticks/second, wheel RPM, and wheel surface speed, plus a suggested `OUTTAKE_TARGET_SURFACE_SPEED_INCHES_PER_SECOND` value to copy into `Source Code/UseThisOne2627.java`. The tuner is open-loop: it measures speed at the selected power and does not regulate a target RPM or operate intakes/gates.

## Launcher configuration

The selected TeleOp target defaults to 0 and must be set from a measured tuner value before the outtake will run. Verify actual wheel diameter, motor encoder ticks/revolution, and gearing. Ballistic targeting is disabled and requires measured fixed distance, launcher/goal heights, launch angle, and ball speed per wheel surface speed before it can be considered.

## Hardware and navigation notes

- Drive motors: `frontL`, `frontR`, `backL`, `backR`
- Mechanisms: `intake1`, `intake2`, `outtake`
- IMU configuration: `imu`, logo BACKWARD, USB UP
- Team-reported drive wheels: 4 inches; reported REV HD Hex motors with 20:1 UltraPlanetary reduction. Verify full gearing and travel.
- Team-reported outtake wheels: 3 inches and direct drive. Verify both on the actual mechanism.
- Pinpoint/Pedro localization is not integrated into the selected TeleOp.
- `Source Code/UseThisOne2627_RED.java` and `Source Code/UseThisOne2627_BLUE.java` are restored manual alternatives; their outtake controls do not use the tuner-based velocity target.
- `Source Code/EncoderForwardAuto.java` is a separate 12-inch drive example; verify its assumptions before running.
- No camera or AprilTag code is used by the retained programs.

Build and test against the actual FTC SDK. Secure the robot, keep people clear of moving mechanisms, and verify motor direction and launcher settings at low power first.
