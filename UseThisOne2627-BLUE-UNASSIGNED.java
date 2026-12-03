/*
 * MIT License
 *
 * Copyright (c) 2026 Extreemporg
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in
 * all copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 *
 * The authors and maintainers are not responsible for damage, injury, or other
 * consequences resulting from use, modification, operation, or testing of this
 * software. Test safely and follow all applicable FIRST, field, venue, and team
 * safety rules.
 */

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

@TeleOp(name = "Competition - BLUE", group = "Robot")
public class UseThisOne2627_BLUE extends OpMode {
    private DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    private DcMotor intake1, intake2;
    private DcMotorEx outtake;
    private IMU imu;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    // PLACEHOLDER: change CAMERA_NAME to the exact name in Robot Configuration.
    private static final String CAMERA_NAME = "Webcam 1";

    // PLACEHOLDER: verify this is the official 2026-2027 BLUE goal AprilTag ID.
    private static final int GOAL_TAG_ID = 20;

    // PLACEHOLDER: measure the camera yaw relative to the robot; positive/negative sign must be verified.
    private static final double CAMERA_YAW_DEGREES = 0.0;

    // PLACEHOLDER: replace with the BLUE goal coordinate from the measured Pedro field configuration.
    private static final double BLUE_GOAL_X_INCHES = 144.0;
    private static final double BLUE_GOAL_Y_INCHES = 72.0;

    // PLACEHOLDER: tune this firing distance on the physical field.
    private static final double GOAL_STANDOFF_CM = 45.0;

    // PLACEHOLDER: tune this camera alignment tolerance after testing.
    private static final double AIM_DEADBAND_DEGREES = 2.0;

    // PLACEHOLDER: measure the launcher velocity for the real gearbox and motor.
    private static final double LAUNCHER_VELOCITY = 1400.0;

    // PLACEHOLDER: tune the launcher-ready threshold during testing.
    private static final double LAUNCHER_READY_FRACTION = 0.95;

    // PLACEHOLDER: tune the feed duration for the real mechanism.
    private static final double FEED_SECONDS = 0.8;

    // PLACEHOLDER: tune launcher timeout for the real battery and mechanism.
    private static final double SPINUP_TIMEOUT_SECONDS = 4.0;

    /*
     * PLACEHOLDER: PEDRO PATHING IS NOT CONFIGURED BELOW.
     * This file currently performs direct AprilTag range/bearing drive.
     */

    private enum AutoState { IDLE, LOCATE, APPROACH, SPIN_UP, FEED, DONE, ERROR }
    private AutoState autoState = AutoState.IDLE;
    private boolean previousAutoStart;
    private boolean previousAutoCancel;
    private double stateStartedAt;
    private double goalRangeCm = -1.0;
    private double goalBearingDegrees = 0.0;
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

        for (DcMotor motor : new DcMotor[] {frontLeftDrive, frontRightDrive,
                backLeftDrive, backRightDrive}) {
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
        builder.addProcessor(aprilTag);
        visionPortal = builder.build();
    }

    @Override
    public void loop() {
        // TEMPORARY SINGLE-CONTROLLER CONTROL: right trigger starts, left trigger cancels.
        boolean autoStart = gamepad1.right_trigger > 0.50;
        boolean autoCancel = gamepad1.left_trigger > 0.50;

        if (autoStart && !previousAutoStart && autoState == AutoState.IDLE) {
            enterState(AutoState.LOCATE);
            status = "Searching for blue goal AprilTag";
        }
        previousAutoStart = autoStart;

        if (autoCancel && !previousAutoCancel && autoState != AutoState.IDLE) {
            stopMechanisms();
            drive(0, 0, 0);
            status = "Canceled/reset";
            enterState(AutoState.IDLE);
        }
        previousAutoCancel = autoCancel;

        if (autoState == AutoState.IDLE) {
            runManualControls();
        } else {
            runAutoSequence();
        }

        telemetry.addData("Alliance", "BLUE");
        telemetry.addData("Blue goal tag ID", GOAL_TAG_ID);
        telemetry.addData("Goal range (cm)", goalRangeCm);
        telemetry.addData("Goal bearing (deg)", goalBearingDegrees);
        telemetry.addData("Pedro goal (in)", "X=%.1f Y=%.1f", BLUE_GOAL_X_INCHES, BLUE_GOAL_Y_INCHES);
        telemetry.addData("Auto state", autoState);
        telemetry.addData("Status", status);
        telemetry.addLine("Gamepad 1: right trigger starts auto; left trigger cancels/reset");
        telemetry.update();
    }

    private void runManualControls() {
        if (gamepad1.x) imu.resetYaw();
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

    private void runAutoSequence() {
        double elapsed = getRuntime() - stateStartedAt;
        switch (autoState) {
            case LOCATE:
                AprilTagDetection goal = findGoalTag();
                if (goal == null) {
                    drive(0, 0, 0);
                    status = "Blue goal tag not visible";
                } else {
                    updateGoalData(goal);
                    status = "Blue goal located; approaching";
                    enterState(AutoState.APPROACH);
                }
                break;

            case APPROACH:
                AprilTagDetection current = findGoalTag();
                if (current == null) {
                    failAuto("Blue goal tag lost");
                    break;
                }
                updateGoalData(current);
                double rotate = goalBearingDegrees > AIM_DEADBAND_DEGREES ? -0.18
                        : goalBearingDegrees < -AIM_DEADBAND_DEGREES ? 0.18 : 0.0;
                if (goalRangeCm <= GOAL_STANDOFF_CM
                        && Math.abs(goalBearingDegrees) <= AIM_DEADBAND_DEGREES) {
                    drive(0, 0, 0);
                    status = "At blue firing position";
                    enterState(AutoState.SPIN_UP);
                } else if (elapsed >= 8.0) {
                    failAuto("Blue goal approach timeout");
                } else {
                    double forward = goalRangeCm > GOAL_STANDOFF_CM
                            ? Math.max(0.12, Math.min(0.30,
                            (goalRangeCm - GOAL_STANDOFF_CM) * 0.01)) : 0.0;
                    drive(forward, 0.0, rotate);
                }
                break;

            case SPIN_UP:
                drive(0, 0, 0);
                double launchVelocity = calculateLauncherVelocity();
                outtake.setVelocity(launchVelocity);
                if (outtake.getVelocity() >= launchVelocity * LAUNCHER_READY_FRACTION) {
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
                    status = "Blue shot complete";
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

    private AprilTagDetection findGoalTag() {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        if (detections == null) return null;
        AprilTagDetection closest = null;
        double closestRange = Double.POSITIVE_INFINITY;
        for (AprilTagDetection detection : detections) {
            if (detection.id == GOAL_TAG_ID && detection.ftcPose != null
                    && detection.ftcPose.range < closestRange) {
                closest = detection;
                closestRange = detection.ftcPose.range;
            }
        }
        return closest;
    }

    private void updateGoalData(AprilTagDetection goal) {
        goalBearingDegrees = normalizeDegrees(goal.ftcPose.bearing + CAMERA_YAW_DEGREES);
        goalRangeCm = goal.ftcPose.range * 2.54;
    }

    private double calculateLauncherVelocity() {
        // PLACEHOLDER: replace this linear approximation with measured distance-to-velocity data.
        if (goalRangeCm < 0) return LAUNCHER_VELOCITY;
        double normalized = Math.max(0.0, Math.min(1.0,
                (goalRangeCm - 30.0) / 270.0));
        return LAUNCHER_VELOCITY * (0.95 + 0.10 * normalized);
    }

    private void enterState(AutoState nextState) {
        autoState = nextState;
        stateStartedAt = getRuntime();
    }

    private void failAuto(String message) {
        stopMechanisms();
        status = message + "; press left trigger to reset";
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
        double theta = normalizeRadians(Math.atan2(forward, right)
                - imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));
        double magnitude = Math.hypot(right, forward);
        drive(magnitude * Math.sin(theta), magnitude * Math.cos(theta), rotate);
    }

    private double normalizeRadians(double radians) {
        while (radians > Math.PI) radians -= 2.0 * Math.PI;
        while (radians < -Math.PI) radians += 2.0 * Math.PI;
        return radians;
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
