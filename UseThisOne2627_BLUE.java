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
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

@TeleOp(name = "Competition - BLUE", group = "Robot")
public class UseThisOne2627_BLUE extends OpMode {
    private DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    private DcMotor intake1, intake2;
    private DcMotorEx outtake;
    private IMU imu;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    private static final String CAMERA_NAME = "Webcam 1";

    // Official team-provided BLUE goal tag ID set.
    private static final int[] BLUE_GOAL_TAG_IDS = {38, 39, 40, 41, 42, 43, 44, 45};

    // PLACEHOLDER: Measure camera yaw relative to the robot forward direction.
    private static final double CAMERA_YAW_DEGREES = 0.0;

    // PLACEHOLDER: Pedro field pose and standoff are not yet configured.
    private static final double BLUE_GOAL_X_INCHES = 144.0;
    private static final double BLUE_GOAL_Y_INCHES = 72.0;
    private static final double GOAL_STANDOFF_INCHES = 18.0;
    private static final double AIM_DEADBAND_DEGREES = 2.0;

    // PLACEHOLDER: Calibrate launcher target velocity against real hardware.
    private static final double LAUNCHER_VELOCITY_TICKS_PER_SECOND = 1400.0;
    private static final double LAUNCHER_READY_FRACTION = 0.95;
    private static final double FEED_SECONDS = 2.0;
    private static final double SPINUP_TIMEOUT_SECONDS = 4.0;
    private static final double APPROACH_TIMEOUT_SECONDS = 8.0;

    private enum AutoState { IDLE, LOCATE, APPROACH, SPIN_UP, FEED, DONE, ERROR }
    private AutoState autoState = AutoState.IDLE;
    private boolean previousAutoStart;
    private boolean previousAutoCancel;
    private double stateStartedAt;
    private double goalRangeInches = -1.0;
    private double goalBearingDegrees;
    private String status = "";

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

        for (DcMotor motor : new DcMotor[] {frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive}) {
            motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        }
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu = hardwareMap.get(IMU.class, "imu");
        imu.initialize(new IMU.Parameters(new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.UP)));

        aprilTag = new AprilTagProcessor.Builder().build();
        VisionPortal.Builder builder = new VisionPortal.Builder();
        builder.setCamera(hardwareMap.get(WebcamName.class, CAMERA_NAME));
        builder.enableLiveView(true);
        builder.setStreamFormat(VisionPortal.StreamFormat.MJPEG);
        builder.addProcessor(aprilTag);
        visionPortal = builder.build();
    }

    @Override
    public void loop() {
        boolean autoStart = gamepad1.right_trigger > 0.50;
        boolean autoCancel = gamepad1.left_trigger > 0.50;

        if (autoStart && !previousAutoStart && autoState == AutoState.IDLE) {
            enterState(AutoState.LOCATE);
            status = "Searching for BLUE goal AprilTag";
        }
        previousAutoStart = autoStart;

        if (autoCancel && !previousAutoCancel && autoState != AutoState.IDLE) {
            stopMechanisms();
            drive(0, 0, 0);
            status = "Canceled/reset";
            enterState(AutoState.IDLE);
        }
        previousAutoCancel = autoCancel;

        if (autoState == AutoState.IDLE) runManualControls();
        else runAutoSequence();

        telemetry.addData("Alliance", "BLUE");
        telemetry.addData("Configured BLUE tag IDs", "38, 39, 40, 41, 42, 43, 44, 45");
        telemetry.addData("Visible goal tag", getVisibleGoalTagId());
        telemetry.addData("Tag range (in)", goalRangeInches);
        telemetry.addData("Tag bearing (deg)", goalBearingDegrees);
        telemetry.addData("Placeholder BLUE goal field pose (in)", "X=%.1f Y=%.1f", BLUE_GOAL_X_INCHES, BLUE_GOAL_Y_INCHES);
        telemetry.addData("Auto state", autoState);
        telemetry.addData("Status", status);
        telemetry.addLine("Gamepad 1: right trigger auto start; left trigger cancel/reset");
        telemetry.update();
    }

    private void runManualControls() {
        if (gamepad1.x) imu.resetYaw();
        intake1.setPower(gamepad1.b ? 1.0 : 0.0);
        intake2.setPower(gamepad1.y ? 1.0 : 0.0);
        outtake.setPower(gamepad1.a ? 1.0 : 0.0);

        if (gamepad1.left_bumper) {
            driveFieldRelative(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        } else {
            drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        }
    }

    private void runAutoSequence() {
        double elapsed = getRuntime() - stateStartedAt;
        switch (autoState) {
            case LOCATE:
                AprilTagSingleDetection goal = findGoalTag();
                if (goal == null) {
                    drive(0, 0, 0);
                    status = "BLUE goal tag not visible; robot stopped";
                } else {
                    updateGoalData(goal);
                    status = "BLUE goal detected; approaching";
                    enterState(AutoState.APPROACH);
                }
                break;

            case APPROACH:
                AprilTagSingleDetection current = findGoalTag();
                if (current == null) {
                    failAuto("BLUE goal tag lost");
                    break;
                }

                updateGoalData(current);
                double rotate = goalBearingDegrees > AIM_DEADBAND_DEGREES ? -0.18
                        : goalBearingDegrees < -AIM_DEADBAND_DEGREES ? 0.18 : 0.0;

                if (goalRangeInches <= GOAL_STANDOFF_INCHES
                        && Math.abs(goalBearingDegrees) <= AIM_DEADBAND_DEGREES) {
                    drive(0, 0, 0);
                    status = "At provisional BLUE firing position";
                    enterState(AutoState.SPIN_UP);
                } else if (elapsed >= APPROACH_TIMEOUT_SECONDS) {
                    failAuto("BLUE goal approach timeout");
                } else {
                    double forward = goalRangeInches > GOAL_STANDOFF_INCHES
                            ? Math.max(0.12, Math.min(0.30, (goalRangeInches - GOAL_STANDOFF_INCHES) * 0.01)) : 0.0;
                    drive(forward, 0.0, rotate);
                }
                break;

            case SPIN_UP:
                drive(0, 0, 0);
                double targetVelocity = calculateLauncherVelocity();
                outtake.setVelocity(targetVelocity);
                if (outtake.getVelocity() >= targetVelocity * LAUNCHER_READY_FRACTION) {
                    status = "Launcher ready; feeding";
                    enterState(AutoState.FEED);
                } else if (elapsed >= SPINUP_TIMEOUT_SECONDS) {
                    failAuto("Launcher did not reach speed");
                }
                break;

            case FEED:
                drive(0, 0, 0);
                outtake.setVelocity(calculateLauncherVelocity());
                intake1.setPower(1.0);
                intake2.setPower(1.0);
                if (elapsed >= FEED_SECONDS) {
                    stopMechanisms();
                    status = "BLUE shot complete";
                    enterState(AutoState.DONE);
                }
                break;

            case DONE:
            case ERROR:
                drive(0, 0, 0);
                stopMechanisms();
                break;

            case IDLE:
                break;
        }
    }

    private boolean isBlueGoalTag(int id) {
        for (int goalId : BLUE_GOAL_TAG_IDS) {
            if (id == goalId) return true;
        }
        return false;
    }

    private AprilTagSingleDetection findGoalTag() {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections == null) return null;

        AprilTagSingleDetection closest = null;
        double closestRange = Double.POSITIVE_INFINITY;

        for (AprilTagDetection detection : detections) {
            if (!(detection instanceof AprilTagSingleDetection)) continue;
            AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
            if (isBlueGoalTag(single.id) && single.metadata != null && single.ftcPose != null
                    && single.ftcPose.range < closestRange) {
                closest = single;
                closestRange = single.ftcPose.range;
            }
        }
        return closest;
    }

    private String getVisibleGoalTagId() {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections == null) return "None";
        for (AprilTagDetection detection : detections) {
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
                if (isBlueGoalTag(single.id)) return String.valueOf(single.id);
            }
        }
        return "None";
    }

    private void updateGoalData(AprilTagSingleDetection goal) {
        goalBearingDegrees = normalizeDegrees(goal.ftcPose.bearing + CAMERA_YAW_DEGREES);
        goalRangeInches = goal.ftcPose.range;
    }

    private double calculateLauncherVelocity() {
        if (goalRangeInches < 0) return LAUNCHER_VELOCITY_TICKS_PER_SECOND;
        double normalized = Math.max(0.0, Math.min(1.0, (goalRangeInches - 12.0) / 108.0));
        return LAUNCHER_VELOCITY_TICKS_PER_SECOND * (0.95 + 0.10 * normalized);
    }

    private void enterState(AutoState nextState) {
        autoState = nextState;
        stateStartedAt = getRuntime();
    }

    private void failAuto(String message) {
        stopMechanisms();
        status = message + "; use left trigger to reset";
        enterState(AutoState.ERROR);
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

    private void driveFieldRelative(double forward, double right, double rotate) {
        double theta = Math.atan2(forward, right)
                - imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        double magnitude = Math.hypot(right, forward);
        drive(magnitude * Math.sin(theta), magnitude * Math.cos(theta), rotate);
    }

    private void drive(double forward, double right, double rotate) {
        double fl = forward + right + rotate;
        double fr = forward - right - rotate;
        double bl = forward - right + rotate;
        double br = forward + right - rotate;
        double max = Math.max(1.0, Math.max(Math.max(Math.abs(fl), Math.abs(fr)),
                Math.max(Math.abs(bl), Math.abs(br))));
        frontLeftDrive.setPower(fl / max);
        frontRightDrive.setPower(fr / max);
        backLeftDrive.setPower(bl / max);
        backRightDrive.setPower(br / max);
    }

    @Override
    public void stop() {
        stopMechanisms();
        drive(0, 0, 0);
        if (visionPortal != null) visionPortal.close();
    }
}
