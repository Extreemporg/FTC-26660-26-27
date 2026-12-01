package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.IMU;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

@TeleOp(name = "Competition-TeleOp", group = "Robot")
public class UseThisOne2627 extends OpMode {
    private DcMotor frontLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backLeftDrive;
    private DcMotor backRightDrive;

    private DcMotor intake1;
    private DcMotor intake2;
    private DcMotorEx outtake;
    private IMU imu;

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    /* =============================================================
     * PLACEHOLDER USE-CASE DATA - replace during camera calibration
     * ============================================================= */

    // Camera name configured in the Driver Hub Robot Configuration.
    private static final String CAMERA_NAME = "Webcam 1";

    // Replace these placeholders with the official 2026-2027 field AprilTag IDs.
    private static final int BLUE_GOAL_TAG_ID = 20;
    private static final int RED_GOAL_TAG_ID = 24;

    // Camera mounting position, in inches, relative to the robot center.
    // Positive X is forward, positive Y is left, positive Z is upward.
    private static final double CAMERA_X_INCHES_FROM_ROBOT_CENTER = 0.0;
    private static final double CAMERA_Y_INCHES_FROM_ROBOT_CENTER = 0.0;
    private static final double CAMERA_Z_INCHES_FROM_ROBOT_CENTER = 12.0;

    // Camera tilt and lateral mounting angle. Replace after measuring the mount.
    private static final double CAMERA_PITCH_DEGREES = 0.0;
    private static final double CAMERA_YAW_DEGREES = 0.0;

    // Desired shot position in centimeters and camera deadbands.
    private static final double GOAL_STANDOFF_CM = 45.0;
    private static final double AIM_BEARING_DEADBAND_DEGREES = 2.0;

    // PLACEHOLDER Pedro/Pedro field coordinates in inches.
    // Replace with your Pedro field configuration and measured goal coordinates.
    private static final double BLUE_GOAL_X_INCHES = 144.0;
    private static final double BLUE_GOAL_Y_INCHES = 72.0;
    private static final double RED_GOAL_X_INCHES = 0.0;
    private static final double RED_GOAL_Y_INCHES = 72.0;

    // PLACEHOLDER launcher data.
    private static final double LAUNCHER_VELOCITY_TICKS_PER_SECOND = 1400.0;
    private static final double LAUNCHER_READY_FRACTION = 0.95;
    private static final double FEED_SECONDS = 0.8;
    private static final double SPINUP_TIMEOUT_SECONDS = 4.0;

    private static final double MAX_APPROACH_POWER = 0.30;
    private static final double MIN_APPROACH_POWER = 0.12;

    private enum Alliance { RED, BLUE }
    private enum AutoState { IDLE, LOCATE_GOAL, APPROACH, SPIN_UP, FEED, DONE, ERROR }

    private Alliance alliance = Alliance.RED;
    private AutoState autoState = AutoState.IDLE;

    private boolean previousAutoButton;
    private boolean previousRedButton;
    private boolean previousBlueButton;

    private double stateStartedAt;
    private double goalRangeCm = -1.0;
    private double goalBearingDegrees = 0.0;
    private String detectedGoalPosition = "Not checked";
    private String autoMessage = "";

    @Override
    public void init() {
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontL");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontR");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backL");
        backRightDrive = hardwareMap.get(DcMotor.class, "backR");
        intake1 = hardwareMap.get(DcMotor.class, "intake1");
        intake2 = hardwareMap.get(DcMotor.class, "intake2");
        outtake = hardwareMap.get(DcMotorEx.class, "outtake");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.UP);
        imu.initialize(new IMU.Parameters(orientationOnRobot));

        aprilTag = new AprilTagProcessor.Builder().build();
        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, CAMERA_NAME));
        builder.addProcessor(aprilTag);
        visionPortal = builder.build();
    }

    @Override
    public void loop() {
        updateAllianceSelection();

        boolean autoButton = gamepad2.a;
        if (autoButton && !previousAutoButton && autoState == AutoState.IDLE) {
            startAutoShot();
        }
        previousAutoButton = autoButton;

        if (gamepad2.b && autoState != AutoState.IDLE) {
            stopAuto("Canceled/reset by operator");
        }

        if (autoState != AutoState.IDLE) {
            runAutoShot();
        } else {
            runManualControls();
        }

        telemetry.addLine("Gamepad 2 A: auto locate/approach/fire");
        telemetry.addLine("Gamepad 2 B: cancel/reset");
        telemetry.addLine("Gamepad 2 Left: blue alliance, Right: red alliance");
        telemetry.addData("Alliance", alliance);
        telemetry.addData("Auto state", autoState);
        telemetry.addData("Goal position", detectedGoalPosition);
        telemetry.addData("Goal range (cm)", goalRangeCm);
        telemetry.addData("Goal bearing (deg)", goalBearingDegrees);
        telemetry.addData("Auto status", autoMessage);

        if (autoState == AutoState.SPIN_UP || autoState == AutoState.FEED) {
            telemetry.addData("Launcher velocity", outtake.getVelocity());
        }
        telemetry.update();
    }

    private void updateAllianceSelection() {
        boolean redButton = gamepad2.dpad_right;
        boolean blueButton = gamepad2.dpad_left;

        if (redButton && !previousRedButton) {
            alliance = Alliance.RED;
        }
        if (blueButton && !previousBlueButton) {
            alliance = Alliance.BLUE;
        }

        previousRedButton = redButton;
        previousBlueButton = blueButton;
    }

    private void runManualControls() {
        if (gamepad1.x) {
            imu.resetYaw();
        }

        intake1.setPower(gamepad1.b ? 1.0 : 0.0);
        intake2.setPower(gamepad1.y ? 1.0 : 0.0);
        outtake.setPower(gamepad1.a ? 1.0 : 0.0);

        if (gamepad1.left_bumper) {
            driveFieldRelative(-gamepad1.left_stick_y, gamepad1.left_stick_x,
                    gamepad1.right_stick_x);
        } else {
            drive(-gamepad1.left_stick_y, gamepad1.left_stick_x,
                    gamepad1.right_stick_x);
        }
    }

    private void startAutoShot() {
        detectedGoalPosition = "Locating";
        goalRangeCm = -1.0;
        autoMessage = "Looking for the alliance goal AprilTag";
        enterState(AutoState.LOCATE_GOAL);
    }

    private void runAutoShot() {
        double elapsed = getRuntime() - stateStartedAt;

        switch (autoState) {
            case LOCATE_GOAL:
                AprilTagDetection goal = findAllianceGoalTag();
                if (goal == null || goal.ftcPose == null) {
                    drive(0, 0, 0);
                    autoMessage = "No alliance goal tag visible; scan field with vision";
                    return;
                }

                goalBearingDegrees = normalizeDegrees(goal.ftcPose.bearing
                        + CAMERA_YAW_DEGREES);
                goalRangeCm = goal.ftcPose.range * 2.54;
                detectedGoalPosition = describeGoalPosition(goalBearingDegrees);
                autoMessage = "Goal tag detected; aiming and approaching";

                // One visible tag provides range/bearing from the camera.
                // Two or more visible tags should be used for stronger triangulation.
                // Pedro should replace this temporary drive calculation with a
                // follower-generated path to the measured firing pose.
                enterState(AutoState.APPROACH);
                break;

            case APPROACH:
                AprilTagDetection currentGoal = findAllianceGoalTag();
                if (currentGoal == null || currentGoal.ftcPose == null) {
                    failAuto("Goal tag lost during approach");
                    break;
                }

                goalBearingDegrees = normalizeDegrees(currentGoal.ftcPose.bearing
                        + CAMERA_YAW_DEGREES);
                goalRangeCm = currentGoal.ftcPose.range * 2.54;

                double rotate = 0.0;
                if (goalBearingDegrees > AIM_BEARING_DEADBAND_DEGREES) {
                    rotate = -0.18;
                } else if (goalBearingDegrees < -AIM_BEARING_DEADBAND_DEGREES) {
                    rotate = 0.18;
                }

                if (goalRangeCm <= GOAL_STANDOFF_CM
                        && Math.abs(goalBearingDegrees) <= AIM_BEARING_DEADBAND_DEGREES) {
                    drive(0, 0, 0);
                    autoMessage = "At camera firing position; spinning launcher";
                    enterState(AutoState.SPIN_UP);
                } else if (elapsed >= 8.0) {
                    failAuto("Goal approach timeout");
                } else {
                    double forward = 0.0;
                    if (goalRangeCm > GOAL_STANDOFF_CM) {
                        forward = Math.min(MAX_APPROACH_POWER,
                                Math.max(MIN_APPROACH_POWER,
                                        (goalRangeCm - GOAL_STANDOFF_CM) * 0.01));
                    }
                    drive(forward, 0.0, rotate);
                }
                break;

            case SPIN_UP:
                drive(0, 0, 0);
                outtake.setVelocity(calculateLauncherVelocity(goalRangeCm));

                if (outtake.getVelocity()
                        >= calculateLauncherVelocity(goalRangeCm) * LAUNCHER_READY_FRACTION) {
                    autoMessage = "Launcher at speed; feeding";
                    enterState(AutoState.FEED);
                } else if (elapsed >= SPINUP_TIMEOUT_SECONDS) {
                    failAuto("Launcher did not reach target speed");
                }
                break;

            case FEED:
                drive(0, 0, 0);
                outtake.setVelocity(calculateLauncherVelocity(goalRangeCm));
                intake1.setPower(1.0);
                intake2.setPower(1.0);

                if (elapsed >= FEED_SECONDS) {
                    stopMechanisms();
                    autoMessage = "Shot complete; press gamepad 2 B to reset";
                    enterState(AutoState.DONE);
                }
                break;

            case DONE:
            case ERROR:
                drive(0, 0, 0);
                stopMechanisms();
                break;

            case IDLE:
            default:
                break;
        }
    }

    private AprilTagDetection findAllianceGoalTag() {
        int targetId = alliance == Alliance.BLUE ? BLUE_GOAL_TAG_ID : RED_GOAL_TAG_ID;
        List<AprilTagDetection> detections = aprilTag.getDetections();

        AprilTagDetection closest = null;
        double closestRange = Double.POSITIVE_INFINITY;

        if (detections == null) {
            return null;
        }

        for (AprilTagDetection detection : detections) {
            if (detection.metadata == null || detection.ftcPose == null) {
                continue;
            }
            if (detection.id == targetId && detection.ftcPose.range < closestRange) {
                closest = detection;
                closestRange = detection.ftcPose.range;
            }
        }
        return closest;
    }

    private String describeGoalPosition(double bearingDegrees) {
        if (bearingDegrees > AIM_BEARING_DEADBAND_DEGREES) {
            return "UP/RIGHT? Camera bearing positive - verify camera sign";
        }
        if (bearingDegrees < -AIM_BEARING_DEADBAND_DEGREES) {
            return "DOWN/LEFT? Camera bearing negative - verify camera sign";
        }
        return "CENTERED";
    }

    private double calculateLauncherVelocity(double rangeCm) {
        // PLACEHOLDER: replace with the measured launcher calibration curve.
        // This keeps the placeholder usable and distance-responsive.
        if (rangeCm < 0) {
            return LAUNCHER_VELOCITY_TICKS_PER_SECOND;
        }
        double minimumRangeCm = 30.0;
        double maximumRangeCm = 300.0;
        double normalized = (rangeCm - minimumRangeCm)
                / (maximumRangeCm - minimumRangeCm);
        normalized = Math.max(0.0, Math.min(1.0, normalized));
        return LAUNCHER_VELOCITY_TICKS_PER_SECOND * (0.95 + (0.10 * normalized));
    }

    private void enterState(AutoState nextState) {
        autoState = nextState;
        stateStartedAt = getRuntime();
    }

    private void failAuto(String message) {
        stopMechanisms();
        autoMessage = message + "; press gamepad 2 B to reset";
        enterState(AutoState.ERROR);
    }

    private void stopAuto(String message) {
        stopMechanisms();
        drive(0, 0, 0);
        autoMessage = message;
        detectedGoalPosition = "Not checked";
        goalRangeCm = -1.0;
        enterState(AutoState.IDLE);
    }

    private void stopMechanisms() {
        outtake.setPower(0);
        intake1.setPower(0);
        intake2.setPower(0);
    }

    private double normalizeDegrees(double degrees) {
        while (degrees > 180.0) degrees -= 360.0;
        while (degrees < -180.0) degrees += 360.0;
        return degrees;
    }

    @Override
    public void stop() {
        stopMechanisms();
        drive(0, 0, 0);
        if (visionPortal != null) {
            visionPortal.close();
        }
    }

    private void driveFieldRelative(double forward, double right, double rotate) {
        double theta = Math.atan2(forward, right);
        double magnitude = Math.hypot(right, forward);
        theta = AngleUnit.normalizeRadians(theta
                - imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));
        drive(magnitude * Math.sin(theta), magnitude * Math.cos(theta), rotate);
    }

    private void drive(double forward, double right, double rotate) {
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backRightPower = forward + right - rotate;
        double backLeftPower = forward - right + rotate;

        double maxPower = Math.max(1.0, Math.max(Math.max(Math.abs(frontLeftPower),
                Math.abs(frontRightPower)), Math.max(Math.abs(backLeftPower),
                Math.abs(backRightPower))));

        frontLeftDrive.setPower(frontLeftPower / maxPower);
        frontRightDrive.setPower(frontRightPower / maxPower);
        backLeftDrive.setPower(backLeftPower / maxPower);
        backRightDrive.setPower(backRightPower / maxPower);
    }
}
