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

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.util.ElapsedTime;

@Autonomous(name = "Encoder Forward (12 in)", group = "Robot")
public class EncoderForwardAuto extends LinearOpMode {
    private static final double MOVE_DISTANCE_INCHES = 12.0;
    private static final double MOVE_POWER = 0.25;
    private static final double MAX_RUN_SECONDS = 5.0;

    // REV HD Hex encoder: 28 counts per motor revolution; reported UltraPlanetary reduction: 20:1.
    // This assumes each wheel is driven directly by the gearbox output.
    private static final double MOTOR_TICKS_PER_REV = 28.0;
    private static final double MOTOR_REVS_PER_WHEEL_REV = 20.0;
    private static final double WHEEL_DIAMETER_INCHES = 4.0;

    private DcMotor frontLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backLeftDrive;
    private DcMotor backRightDrive;

    @Override
    public void runOpMode() {
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontL");
        frontRightDrive = hardwareMap.get(DcMotor.class, "frontR");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backL");
        backRightDrive = hardwareMap.get(DcMotor.class, "backR");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        setDriveMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        setDriveMode(DcMotor.RunMode.RUN_USING_ENCODER);

        telemetry.addLine("Ready: drive forward 12 inches using encoders.");
        telemetry.addLine("Verify wheel connection and travel distance before competition use.");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            return;
        }

        int moveTicks = (int) Math.round(
                MOVE_DISTANCE_INCHES
                        * MOTOR_TICKS_PER_REV
                        * MOTOR_REVS_PER_WHEEL_REV
                        / (Math.PI * WHEEL_DIAMETER_INCHES));

        setTarget(frontLeftDrive, moveTicks);
        setTarget(frontRightDrive, moveTicks);
        setTarget(backLeftDrive, moveTicks);
        setTarget(backRightDrive, moveTicks);
        setDriveMode(DcMotor.RunMode.RUN_TO_POSITION);
        setDrivePower(MOVE_POWER);

        ElapsedTime timer = new ElapsedTime();
        timer.reset();
        while (opModeIsActive() && timer.seconds() < MAX_RUN_SECONDS && anyDriveMotorBusy()) {
            telemetry.addData("Target (ticks)", moveTicks);
            telemetry.addData("Front left (ticks)", frontLeftDrive.getCurrentPosition());
            telemetry.addData("Front right (ticks)", frontRightDrive.getCurrentPosition());
            telemetry.addData("Time (seconds)", "%.1f", timer.seconds());
            telemetry.update();
            idle();
        }

        boolean reachedTarget = !anyDriveMotorBusy();
        setDrivePower(0.0);
        setDriveMode(DcMotor.RunMode.RUN_USING_ENCODER);
        if (!reachedTarget && opModeIsActive()) {
            telemetry.addLine("Timed out before reaching target; drivetrain stopped.");
            telemetry.update();
        }
    }

    private void setTarget(DcMotor motor, int ticks) {
        motor.setTargetPosition(motor.getCurrentPosition() + ticks);
    }

    private void setDriveMode(DcMotor.RunMode mode) {
        frontLeftDrive.setMode(mode);
        frontRightDrive.setMode(mode);
        backLeftDrive.setMode(mode);
        backRightDrive.setMode(mode);
    }

    private void setDrivePower(double power) {
        frontLeftDrive.setPower(power);
        frontRightDrive.setPower(power);
        backLeftDrive.setPower(power);
        backRightDrive.setPower(power);
    }

    private boolean anyDriveMotorBusy() {
        return frontLeftDrive.isBusy()
                || frontRightDrive.isBusy()
                || backLeftDrive.isBusy()
                || backRightDrive.isBusy();
    }
}
