package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DigitalChannel;
import com.qualcomm.robotcore.hardware.DistanceSensor;
import com.qualcomm.robotcore.hardware.IMU;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

@TeleOp(name = "Competition-TeleOp", group = "Robot")
public class UseThisOne2627 extends OpMode {
    private DcMotor frontLeftDrive;
    private DcMotor frontRightDrive;
    private DcMotor backLeftDrive;
    private DcMotor backRightDrive;

    private DcMotor intake1;
    private DcMotor intake2;
    private DcMotorEx outtake;
    private DistanceSensor goalDistance;
    private DigitalChannel goalUpSwitch;
    private IMU imu;

    // Tune these values for the robot, launcher, and field before operating.
    private static final double GOAL_STANDOFF_CM = 45.0;
    private static final double MAX_APPROACH_POWER = 0.30;
    private static final double MIN_APPROACH_POWER = 0.12;
    private static final double LAUNCHER_VELOCITY_TICKS_PER_SECOND = 1400.0;
    private static final double LAUNCHER_READY_FRACTION = 0.95;
    private static final double APPROACH_TIMEOUT_SECONDS = 6.0;
    private static final double SPINUP_TIMEOUT_SECONDS = 4.0;
    private static final double FEED_SECONDS = 0.8;
    // Change to false if the goal-up switch is active-low.
    private static final boolean GOAL_UP_WHEN_SWITCH_HIGH = true;

    private enum AutoState { IDLE, APPROACH, SPIN_UP, FEED, DONE, ERROR }
    private AutoState autoState = AutoState.IDLE;
    private boolean previousAutoButton;
    private double stateStartedAt;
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

        // Configure these optional devices in the Robot Configuration for auto-shot.
        goalDistance = hardwareMap.tryGet(DistanceSensor.class, "goalDistance");
        goalUpSwitch = hardwareMap.tryGet(DigitalChannel.class, "goalUpSwitch");

        frontLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        frontRightDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.FORWARD);
        backRightDrive.setDirection(DcMotor.Direction.REVERSE);

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        outtake.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        if (goalUpSwitch != null) {
            goalUpSwitch.setMode(DigitalChannel.Mode.INPUT);
        }

        imu = hardwareMap.get(IMU.class, "imu");
        RevHubOrientationOnRobot orientationOnRobot = new RevHubOrientationOnRobot(
                RevHubOrientationOnRobot.LogoFacingDirection.BACKWARD,
                RevHubOrientationOnRobot.UsbFacingDirection.UP);
        imu.initialize(new IMU.Parameters(orientationOnRobot));
    }

    @Override
    public void loop() {
        boolean autoButton = gamepad2.a;
        if (autoButton && !previousAutoButton && autoState == AutoState.IDLE) {
            startAutoShot();
        }
        previousAutoButton = autoButton;

        // Operator cancel also resets a completed or failed sequence.
        if (gamepad2.b && autoState != AutoState.IDLE) {
            stopAuto("Canceled/reset by operator");
        }

        if (autoState != AutoState.IDLE) {
            runAutoShot();
        } else {
            runManualControls();
        }

        telemetry.addLine("Gamepad 2 A: detect goal and auto-approach/fire; B: cancel/reset");
        telemetry.addLine("Gamepad 1: manual drive, intake, and outtake controls");
        telemetry.addData("Auto state", autoState);
        telemetry.addData("Goal position", detectedGoalPosition);
        telemetry.addData("Auto status", autoMessage);
        if (goalDistance != null) {
            telemetry.addData("Goal distance (cm)", goalDistance.getDistance(DistanceUnit.CM));
        }
        if (autoState == AutoState.SPIN_UP || autoState == AutoState.FEED) {
            telemetry.addData("Launcher velocity", outtake.getVelocity());
        }
        telemetry.update();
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
        if (goalDistance == null || goalUpSwitch == null) {
            autoMessage = "Auto unavailable: configure goalDistance and goalUpSwitch";
            enterState(AutoState.ERROR);
            stopMechanisms();
            return;
        }

        double rangeCm = goalDistance.getDistance(DistanceUnit.CM);
        if (Double.isNaN(rangeCm) || Double.isInfinite(rangeCm) || rangeCm <= 0) {
            autoMessage = "Invalid goal range; check the distance sensor";
            enterState(AutoState.ERROR);
            stopMechanisms();
            return;
        }

        boolean switchHigh = goalUpSwitch.getState();
        boolean goalIsUp = (switchHigh == GOAL_UP_WHEN_SWITCH_HIGH);
        detectedGoalPosition = goalIsUp ? "UP" : "DOWN";
        autoMessage = "Goal detected; approaching straight ahead";
        enterState(AutoState.APPROACH);
    }

    private void runAutoShot() {
        double elapsed = getRuntime() - stateStartedAt;
        switch (autoState) {
            case APPROACH:
                double rangeCm = goalDistance.getDistance(DistanceUnit.CM);
                if (Double.isNaN(rangeCm) || Double.isInfinite(rangeCm) || rangeCm <= 0) {
                    failAuto("Invalid range reading during approach");
                } else if (rangeCm <= GOAL_STANDOFF_CM) {
                    drive(0, 0, 0);
                    autoMessage = "At firing distance; spinning up launcher";
                    enterState(AutoState.SPIN_UP);
                } else if (elapsed >= APPROACH_TIMEOUT_SECONDS) {
                    failAuto("Approach timeout");
                } else {
                    double approachPower = Math.min(MAX_APPROACH_POWER,
                            Math.max(MIN_APPROACH_POWER, (rangeCm - GOAL_STANDOFF_CM) * 0.01));
                    drive(approachPower, 0, 0);
                }
                break;

            case SPIN_UP:
                drive(0, 0, 0);
                outtake.setVelocity(LAUNCHER_VELOCITY_TICKS_PER_SECOND);
                if (outtake.getVelocity() >= LAUNCHER_VELOCITY_TICKS_PER_SECOND
                        * LAUNCHER_READY_FRACTION) {
                    autoMessage = "Launcher at speed; feeding";
                    enterState(AutoState.FEED);
                } else if (elapsed >= SPINUP_TIMEOUT_SECONDS) {
                    failAuto("Launcher did not reach target speed");
                }
                break;

            case FEED:
                drive(0, 0, 0);
                outtake.setVelocity(LAUNCHER_VELOCITY_TICKS_PER_SECOND);
                intake1.setPower(1.0);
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
        enterState(AutoState.IDLE);
    }

    private void stopMechanisms() {
        if (outtake != null) {
            outtake.setPower(0);
        }
        if (intake1 != null) {
            intake1.setPower(0);
        }
        if (intake2 != null) {
            intake2.setPower(0);
        }
    }

    @Override
    public void stop() {
        stopMechanisms();
        drive(0, 0, 0);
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
