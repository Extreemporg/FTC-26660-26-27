ROBOT CONFIGURATION NOTES — MIT-LICENSED PROJECT

PLACEHOLDER ROBOT GEOMETRY
==========================
Robot size: 18.0 x 18.0 x 18.0 inches (PLACEHOLDER)
Drive-wheel diameter: 4 inches (team-reported)
Drive motor: REV HD Hex with reported 20:1 UltraPlanetary reduction (verify any external gearing)

PLACEMENT PLACEHOLDERS
======================
Pinpoint configured device name: UNCONFIGURED
Pinpoint I2C port/bus: UNCONFIGURED
Pinpoint X pod offset: UNMEASURED inches
Pinpoint Y pod offset: UNMEASURED inches
Pinpoint X encoder direction: UNCONFIGURED
Pinpoint Y encoder direction: UNCONFIGURED
Pinpoint X/Y wheel diameter: UNMEASURED inches
Camera configuration name: UNCONFIGURED
Camera mount location: UNMEASURED X/Y/Z inches
Camera yaw/pitch/roll: UNMEASURED degrees

CONFIRMED GAMEPAD CONTROLS
==========================
Left trigger:  select LEFT goal side
Right trigger: select RIGHT goal side
Left bumper:   hold for robot-relative manual drive
Right bumper:  hold to stop; reserved for Pedro follower cancellation
Otherwise:     field-relative manual drive
A:             outtake
B:             intake 1
Y:             intake 2
X:             reset IMU yaw
Left stick:    translation
Right stick X: rotation

PEDRO POSITION MODEL
====================
The Pedro/Pinpoint system will maintain the robot's field position and heading continuously.
No permanent starting-pose dependency is intended. The installed localizer must still receive
an initial heading/pose and be calibrated through Pedro tuning on the physical robot.
Left/right trigger selection identifies a target side but is not a substitute for measured target poses.

LICENSE
=======
Copyright (c) 2026 Extreemporg

MIT License. A complete license is included at LICENSE. Copyright and permission notice text
must remain in all copies or substantial portions of the Software.
