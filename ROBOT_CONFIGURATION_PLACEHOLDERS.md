# Robot configuration and measurement checklist

Values labeled **team-reported** or **placeholder** must be checked on the physical robot before competition use.

Source files are in `Source Code/`. `Source Code/UseThisOne2627.java` is the selected TeleOp; the RED/BLUE files are older manual alternatives, and the encoder auto is a separate unverified example.

## Selected TeleOp hardware map

| Device | Robot Configuration name | Status |
| --- | --- | --- |
| Front-left drive motor | `frontL` | Required |
| Front-right drive motor | `frontR` | Required |
| Back-left drive motor | `backL` | Required |
| Back-right drive motor | `backR` | Required |
| Intake 1 motor | `intake1` | Required |
| Intake 2 motor | `intake2` | Required |
| Outtake motor with encoder | `outtake` | Required; configure motor type/encoder correctly |
| Control Hub IMU | `imu` | Required |
| Left gate servo | `leftGate` | Optional until installed |
| Right gate servo | `rightGate` | Optional until installed |

The selected TeleOp can initialize without either gate servo. Gate release is unavailable unless both are configured. Set and test gate positions with the ball path clear.

## Drive and launcher measurements

| Measurement | Current value | Verification needed |
| --- | --- | --- |
| Drive-wheel diameter | Team-reported 4 inches | Measure loaded wheel diameter |
| Drive motor | Team-reported REV HD Hex | Confirm exact motor/encoder configuration |
| Drive reduction | Team-reported 20:1 UltraPlanetary | Verify all external gearing |
| Outtake wheel diameter | Team-reported 3 inches | Measure actual contact wheel |
| Outtake motor-to-wheel ratio | Assumed 1:1 direct drive | Verify gearing |
| Outtake target | 0 in source | Set to a measured positive wheel surface speed from `Source Code/UseThisOne2627OuttakeTuner.java` before the outtake will run |
| Outtake encoder ticks/revolution | From configured motor type | Confirm against the actual motor/controller |
| Gate closed/open positions | Left 0.0/1.0; right 1.0/0.0 | Placeholder; calibrate carefully |
| Launcher exit height / goal height | Unmeasured | Measure from a common reference |
| Fixed shot distance | Unmeasured | Measure for intended test position |
| Launch angle | Unmeasured | Measure relative to horizontal |
| Ball speed / wheel surface speed ratio | Unmeasured | Calibrate from controlled shots |

The tuner (`Source Code/UseThisOne2627OuttakeTuner.java`) is a separate open-loop power test: it starts at 10%, measures encoder speed, and changes power with A/B (10%) and Y/X (1%). It does not feed game pieces or operate gates. Secure the robot and clear the ball path during speed measurement.

## Pinpoint placeholders

- Pinpoint configured device name: **unconfigured**
- Pinpoint I2C port/bus: **unconfigured**
- X/Y pod locations and offsets: **unmeasured**
- Pod wheel diameter, encoder direction, and resolution: **unverified**
- Mounting orientation and coordinate convention: **unverified**

Pedro Pathing and Pinpoint localization are not integrated into the selected TeleOp. No camera or AprilTag code is retained.

## Driver controls in selected TeleOp

- Left stick: translate; right stick X: rotate.
- Hold left bumper: field-relative; release: robot-relative.
- X: reset IMU yaw.
- Hold A: run outtake at the configured velocity target.
- Hold right trigger: request release through both gates when installed and the outtake speed is ready.
- B / D-pad left: intake 1 forward/reverse.
- Y / D-pad right: intake 2 forward/reverse.
