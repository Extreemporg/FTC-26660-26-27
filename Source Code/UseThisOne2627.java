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
import com.qualcomm.robotcore.hardware.Servo;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Competition-TeleOp", group = "Robot")
public class UseThisOne2627 extends OpMode {
    // Set from tuner measurements before enabling the outtake in this OpMode.
    private static final double OUTTAKE_WHEEL_DIAMETER_INCHES = 3.0;
    private static final double OUTTAKE_MOTOR_REVS_PER_WHEEL_REV = 1.0;
    private static final double OUTTAKE_TARGET_SURFACE_SPEED_INCHES_PER_SECOND = 0.0;
    private static final double OUTTAKE_READY_TOLERANCE = 0.03;
    private static final double OUTTAKE_READY_SECONDS = 0.20;

    // Keep disabled until every value is measured and the wheel-to-ball speed ratio is calibrated.
    private static final boolean BALLISTIC_TARGETING_ENABLED = false;
    private static final double SHOT_DISTANCE_INCHES = 0.0;
    private static final double LAUNCHER_EXIT_HEIGHT_INCHES = 0.0;
    private static final double GOAL_TARGET_HEIGHT_INCHES = 0.0;
    private static final double LAUNCH_ANGLE_DEGREES = 0.0;
    private static final double BALL_SPEED_PER_WHEEL_SURFACE_SPEED = 0.0;
    private static final double GRAVITY_INCHES_PER_SECOND_SQUARED = 386.09;

    // Calibrate these positions with the ball path clear before operating the launcher.
    private static final double LEFT_GATE_CLOSED = 0.0;
    private static final double LEFT_GATE_OPEN = 1.0;
    private static final double RIGHT_GATE_CLOSED = 1.0;
    private static final double RIGHT_GATE_OPEN = 0.0;

    DcMotor frontLeftDrive;
    DcMotor frontRightDrive;
    DcMotor backLeftDrive;
    DcMotor backRightDrive;

    private DcMotor intake1 = null;
    private DcMotor intake2 = null;
    private DcMotorEx outtake = null;
    private Servo leftGate = null;
    private Servo rightGate = null;
    private double outtakeTicksPerRevolution;
    private double outtakeReadySince = -1.0;

    IMU imu;

    // Hardware assignments: frontL, frontR, backL, backR, intake1, intake2,
    // outtake, leftGate, and rightGate.
    @Override
    public void init() {
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontL");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontR");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backL");
        backRightDrive = hardwareMap.get(DcMotor.class, "backR");
        intake1 = hardwareMap.get(DcMotor.class, "intake1");
        intake2 = hardwareMap.get(DcMotor.class, "intake2");
        outtake = hardwareMap.get(DcMotorEx.class, "outtake");
        leftGate = hardwareMap.tryGet(Servo.class, "leftGate");
        rightGate = hardwareMap.tryGet(Servo.class, "rightGate");
        closeGates();
        outtakeTicksPerRevolution = outtake.getMotorType().getTicksPerRev();
        if (outtakeTicksPerRevolution <= 0.0) {
            throw new IllegalStateException("Outtake motor must have a valid encoder configuration");
        }

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        // Configure the control hub's IMU orientation.
        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD;
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.UP;

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
    }

    // Display driver instructions and control information on the telemetry screen.
    @Override
    public void loop() {
        // Reset the IMU yaw used for field-relative driving.
        if (gamepad1.x) {
            imu.resetYaw();
        }

        intake1.setPower(intakePower(gamepad1.b, gamepad1.dpad_left));
        intake2.setPower(intakePower(gamepad1.y, gamepad1.dpad_right));

        double targetSurfaceSpeed = OUTTAKE_TARGET_SURFACE_SPEED_INCHES_PER_SECOND;
        String ballisticStatus = targetSurfaceSpeed > 0.0
                ? "Disabled; using configured fixed target"
                : "Set target from tuner; launcher stopped";
        boolean ballisticInputsValid = true;
        if (BALLISTIC_TARGETING_ENABLED) {
            if (hasValidBallisticInputs()) {
                targetSurfaceSpeed = calculateBallisticWheelSurfaceSpeed();
                ballisticInputsValid = Double.isFinite(targetSurfaceSpeed)
                        && targetSurfaceSpeed > 0.0;
                ballisticStatus = ballisticInputsValid
                        ? "Using fixed-distance trajectory"
                        : "Trajectory impossible; launcher stopped";
            } else {
                ballisticInputsValid = false;
                ballisticStatus = "Invalid/unmeasured ballistic settings; launcher stopped";
            }
        }
        boolean targetAvailable = ballisticInputsValid
                && Double.isFinite(targetSurfaceSpeed)
                && targetSurfaceSpeed > 0.0;

        double wheelCircumferenceInches = Math.PI * OUTTAKE_WHEEL_DIAMETER_INCHES;
        double targetWheelRpm = targetSurfaceSpeed / wheelCircumferenceInches * 60.0;
        double targetMotorRpm = targetWheelRpm * OUTTAKE_MOTOR_REVS_PER_WHEEL_REV;
        double targetTicksPerSecond = targetMotorRpm * outtakeTicksPerRevolution / 60.0;
        if (gamepad1.a && targetAvailable) {
            // FTC's velocity API takes encoder ticks/second; target is specified as wheel speed.
            outtake.setVelocity(targetTicksPerSecond);
        } else {
            outtake.setVelocity(0.0);
            outtakeReadySince = -1.0;
        }

        double actualMotorRpm = Math.abs(outtake.getVelocity())
                * 60.0 / outtakeTicksPerRevolution;
        double actualWheelRpm = actualMotorRpm / OUTTAKE_MOTOR_REVS_PER_WHEEL_REV;
        double actualSurfaceSpeedInchesPerSecond =
                actualWheelRpm * wheelCircumferenceInches / 60.0;
        boolean atTarget = gamepad1.a && targetAvailable
                && Math.abs(actualSurfaceSpeedInchesPerSecond - targetSurfaceSpeed)
                <= targetSurfaceSpeed * OUTTAKE_READY_TOLERANCE;
        if (atTarget) {
            if (outtakeReadySince < 0.0) {
                outtakeReadySince = getRuntime();
            }
        } else {
            outtakeReadySince = -1.0;
        }

        boolean launcherReady = atTarget
                && getRuntime() - outtakeReadySince >= OUTTAKE_READY_SECONDS;
        boolean launchRequested = gamepad1.right_trigger > 0.5;
        boolean gatesInstalled = leftGate != null && rightGate != null;
        if (launcherReady && launchRequested && gatesInstalled) {
            leftGate.setPosition(LEFT_GATE_OPEN);
            rightGate.setPosition(RIGHT_GATE_OPEN);
        } else {
            closeGates();
        }

        // Use field-relative drive when the left bumper is held; otherwise use robot-relative drive.
        if (gamepad1.left_bumper) {
            driveFieldRelative(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        } else {
            drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);
        }

        telemetry.addLine("X: reset yaw; hold LB for field-relative drive");
        telemetry.addLine("Hold A: spin up; hold RT to open gates when speed is ready");
        telemetry.addLine("B/Y: intake 1/2 forward; D-pad left/right: reverse");
        telemetry.addData("Outtake target surface speed (in/s)",
                "%.1f", targetSurfaceSpeed);
        telemetry.addData("Outtake actual surface speed (in/s)",
                "%.1f", actualSurfaceSpeedInchesPerSecond);
        telemetry.addData("Outtake wheel speed (RPM)", "%.0f", actualWheelRpm);
        telemetry.addData("Ballistic targeting", ballisticStatus);
        telemetry.addData("Launcher ready", launcherReady);
        telemetry.addData("Both gates installed", gatesInstalled);
        if (!gatesInstalled) {
            telemetry.addLine("Outtake runs without gates; gate release is unavailable");
        }
        telemetry.addData("Launch requested", launchRequested);
        telemetry.update();
    }

    private boolean hasValidBallisticInputs() {
        return Double.isFinite(SHOT_DISTANCE_INCHES)
                && Double.isFinite(LAUNCHER_EXIT_HEIGHT_INCHES)
                && Double.isFinite(GOAL_TARGET_HEIGHT_INCHES)
                && Double.isFinite(LAUNCH_ANGLE_DEGREES)
                && Double.isFinite(BALL_SPEED_PER_WHEEL_SURFACE_SPEED)
                && Double.isFinite(OUTTAKE_WHEEL_DIAMETER_INCHES)
                && Double.isFinite(OUTTAKE_MOTOR_REVS_PER_WHEEL_REV)
                && Double.isFinite(GRAVITY_INCHES_PER_SECOND_SQUARED)
                && SHOT_DISTANCE_INCHES > 0.0
                && LAUNCHER_EXIT_HEIGHT_INCHES >= 0.0
                && GOAL_TARGET_HEIGHT_INCHES >= 0.0
                && LAUNCH_ANGLE_DEGREES >= 0.0
                && LAUNCH_ANGLE_DEGREES < 90.0
                && BALL_SPEED_PER_WHEEL_SURFACE_SPEED > 0.0
                && OUTTAKE_WHEEL_DIAMETER_INCHES > 0.0
                && OUTTAKE_MOTOR_REVS_PER_WHEEL_REV > 0.0
                && GRAVITY_INCHES_PER_SECOND_SQUARED > 0.0;
    }

    private double calculateBallisticWheelSurfaceSpeed() {
        double distance = SHOT_DISTANCE_INCHES;
        double heightDifference = GOAL_TARGET_HEIGHT_INCHES - LAUNCHER_EXIT_HEIGHT_INCHES;
        double angleRadians = Math.toRadians(LAUNCH_ANGLE_DEGREES);
        double cosAngle = Math.cos(angleRadians);
        double denominator = 2.0 * cosAngle * cosAngle
                * (distance * Math.tan(angleRadians) - heightDifference);
        if (!Double.isFinite(denominator) || denominator <= 0.0) {
            return Double.NaN;
        }

        double requiredBallSpeed = Math.sqrt(
                GRAVITY_INCHES_PER_SECOND_SQUARED * distance * distance / denominator);
        double requiredWheelSpeed =
                requiredBallSpeed / BALL_SPEED_PER_WHEEL_SURFACE_SPEED;
        if (!Double.isFinite(requiredWheelSpeed) || requiredWheelSpeed <= 0.0) {
            return Double.NaN;
        }
        return requiredWheelSpeed;
    }

    private double intakePower(boolean forward, boolean reverse) {
        if (forward == reverse) {
            return 0.0;
        }
        return forward ? 1.0 : -1.0;
    }

    private void closeGates() {
        if (leftGate != null) {
            leftGate.setPosition(LEFT_GATE_CLOSED);
        }
        if (rightGate != null) {
            rightGate.setPosition(RIGHT_GATE_CLOSED);
        }
    }

    @Override
    public void stop() {
        if (frontLeftDrive != null) frontLeftDrive.setPower(0.0);
        if (frontRightDrive != null) frontRightDrive.setPower(0.0);
        if (backLeftDrive != null) backLeftDrive.setPower(0.0);
        if (backRightDrive != null) backRightDrive.setPower(0.0);
        if (intake1 != null) intake1.setPower(0.0);
        if (intake2 != null) intake2.setPower(0.0);
        if (outtake != null) outtake.setPower(0.0);
        closeGates();
    }

    // Convert field-relative movement inputs into robot-relative movement inputs.
    private void driveFieldRelative(double forward, double right, double rotate) {
        double theta = Math.atan2(forward, right);
        double r = Math.hypot(right, forward);

        theta = AngleUnit.normalizeRadians(theta -
                imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS));

        double newForward = r * Math.sin(theta);
        double newRight = r * Math.cos(theta);

        drive(newForward, newRight, rotate);
    }

    public void drive(double forward, double right, double rotate) {
        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backRightPower = forward + right - rotate;
        double backLeftPower = forward - right + rotate;

        double maxPower = 1;
        double maxSpeed = 1;

        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));

        frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
        frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
        backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
        backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));
    }
}
