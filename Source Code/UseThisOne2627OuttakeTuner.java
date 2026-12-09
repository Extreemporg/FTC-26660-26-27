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
 */

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;

@TeleOp(name = "Outtake Velocity Tuner", group = "Tuning")
public class UseThisOne2627OuttakeTuner extends OpMode {
    private static final double WHEEL_DIAMETER_INCHES = 3.0;
    private static final double MOTOR_REVS_PER_WHEEL_REV = 1.0;
    private static final double COARSE_STEP = 0.10;
    private static final double FINE_STEP = 0.01;

    private DcMotorEx outtake;
    private double ticksPerMotorRevolution;
    private double power = 0.10;
    private boolean previousA;
    private boolean previousB;
    private boolean previousX;
    private boolean previousY;

    @Override
    public void init() {
        outtake = hardwareMap.get(DcMotorEx.class, "outtake");
        ticksPerMotorRevolution = outtake.getMotorType().getTicksPerRev();
        if (ticksPerMotorRevolution <= 0.0) {
            throw new IllegalStateException("Outtake motor must have a valid encoder configuration");
        }
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setPower(0.0);
    }

    @Override
    public void start() {
        outtake.setPower(power);
    }

    @Override
    public void loop() {
        if (gamepad1.a && !previousA) {
            adjustPower(COARSE_STEP);
        }
        if (gamepad1.b && !previousB) {
            adjustPower(-COARSE_STEP);
        }
        if (gamepad1.y && !previousY) {
            adjustPower(FINE_STEP);
        }
        if (gamepad1.x && !previousX) {
            adjustPower(-FINE_STEP);
        }
        previousA = gamepad1.a;
        previousB = gamepad1.b;
        previousX = gamepad1.x;
        previousY = gamepad1.y;

        outtake.setPower(power);

        double ticksPerSecond = Math.abs(outtake.getVelocity());
        double motorRpm = ticksPerSecond * 60.0 / ticksPerMotorRevolution;
        double wheelRpm = motorRpm / MOTOR_REVS_PER_WHEEL_REV;
        double surfaceSpeedInchesPerSecond =
                wheelRpm * Math.PI * WHEEL_DIAMETER_INCHES / 60.0;

        telemetry.addLine("Tuning only: secure robot and remove balls before testing");
        telemetry.addLine("A +10%, B -10%, Y +1%, X -1% (one step per press)");
        telemetry.addData("Motor power", "%.0f%%", power * 100.0);
        telemetry.addData("Measured encoder velocity", "%.1f ticks/s", ticksPerSecond);
        telemetry.addData("Measured wheel speed", "%.1f RPM", wheelRpm);
        telemetry.addData("Measured wheel surface speed", "%.1f in/s",
                surfaceSpeedInchesPerSecond);
        telemetry.addData("Competition target constant",
                "OUTTAKE_TARGET_SURFACE_SPEED_INCHES_PER_SECOND = %.1f",
                surfaceSpeedInchesPerSecond);
        telemetry.update();
    }

    private void adjustPower(double amount) {
        power = Math.max(0.0, Math.min(1.0, power + amount));
    }

    @Override
    public void stop() {
        if (outtake != null) {
            outtake.setPower(0.0);
        }
    }
}
