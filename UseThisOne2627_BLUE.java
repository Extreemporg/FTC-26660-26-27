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
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

/**
 * BLUE manual-drive OpMode with goal-side selection controls prepared for Pedro Pathing.
 * Pedro Pathing is not integrated yet: triggers select a side, but do not launch a path.
 */
@TeleOp(name = "Competition - BLUE", group = "Robot")
public class UseThisOne2627_BLUE extends OpMode {
    private enum GoalSide { NOT_SELECTED, LEFT, RIGHT }

    private DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    private DcMotor intake1, intake2;
    private DcMotorEx outtake;
    private IMU imu;

    private GoalSide selectedGoalSide = GoalSide.NOT_SELECTED;
    private boolean previousLeftTrigger;
    private boolean previousRightTrigger;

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
    }

    @Override
    public void loop() {
        boolean leftTrigger = gamepad1.left_trigger > 0.5;
        boolean rightTrigger = gamepad1.right_trigger > 0.5;

        // Triggers choose the target side on a fresh press. Pressing both does not change selection.
        if (leftTrigger && !previousLeftTrigger && !rightTrigger) {
            selectedGoalSide = GoalSide.LEFT;
        } else if (rightTrigger && !previousRightTrigger && !leftTrigger) {
            selectedGoalSide = GoalSide.RIGHT;
        }
        previousLeftTrigger = leftTrigger;
        previousRightTrigger = rightTrigger;

        if (gamepad1.x) imu.resetYaw();
        intake1.setPower(gamepad1.b ? 1.0 : 0.0);
        intake2.setPower(gamepad1.y ? 1.0 : 0.0);
        outtake.setPower(gamepad1.a ? 1.0 : 0.0);

        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;

        // Field-relative is the normal mode. Hold LB for temporary robot-relative control.
        // RB stops drivetrain output now and is the reserved Pedro follower-cancel control.
        if (gamepad1.right_bumper) {
            drive(0, 0, 0);
        } else if (gamepad1.left_bumper) {
            drive(forward, right, rotate);
        } else {
            driveFieldRelative(forward, right, rotate);
        }

        telemetry.addData("Alliance", "BLUE");
        telemetry.addData("Selected goal side", selectedGoalSide);
        telemetry.addData("Pedro Pathing", "Not integrated; selection does not start movement");
        telemetry.addData("Drive mode", gamepad1.left_bumper ? "Robot-relative (LB held)" : "Field-relative");
        telemetry.addData("IMU yaw (deg)", imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.DEGREES));
        telemetry.addLine("LT=LEFT goal; RT=RIGHT goal (selection only)");
        telemetry.addLine("Hold LB=robot-relative; otherwise field-relative");
        telemetry.addLine("Hold RB=stop drivetrain / future Pedro cancel; X=reset yaw");
        telemetry.addLine("Sticks drive; A=outtake, B=intake1, Y=intake2");
        telemetry.update();
    }

    private void driveFieldRelative(double forward, double right, double rotate) {
        double heading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS);
        double theta = Math.atan2(forward, right) - heading;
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
        if (frontLeftDrive != null) frontLeftDrive.setPower(0);
        if (frontRightDrive != null) frontRightDrive.setPower(0);
        if (backLeftDrive != null) backLeftDrive.setPower(0);
        if (backRightDrive != null) backRightDrive.setPower(0);
        if (intake1 != null) intake1.setPower(0);
        if (intake2 != null) intake2.setPower(0);
        if (outtake != null) outtake.setPower(0);
    }
}
