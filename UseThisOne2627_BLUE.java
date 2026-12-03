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
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/**
 * BLUE manual-drive and vision diagnostic OpMode.
 * Bumpers select a desired goal side for future Pedro Pathing integration.
 * Side selection currently displays telemetry only; it does not initiate navigation.
 */
@TeleOp(name = "Competition - BLUE", group = "Robot")
public class UseThisOne2627_BLUE extends OpMode {
    private enum GoalSide { NOT_SELECTED, LEFT, RIGHT }

    private static final String CAMERA_NAME = "Webcam 1";
    // Team-provided IDs; verify the official season field artwork before competition use.
    private static final int[] BLUE_GOAL_TAG_IDS = {38, 39, 40, 41, 42, 43, 44, 45};

    private DcMotor frontLeftDrive, frontRightDrive, backLeftDrive, backRightDrive;
    private DcMotor intake1, intake2;
    private DcMotorEx outtake;
    private IMU imu;
    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    private GoalSide selectedGoalSide = GoalSide.NOT_SELECTED;
    private boolean previousLeftBumper;
    private boolean previousRightBumper;
    private boolean previousStart;
    private boolean fieldRelativeMode;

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
        visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, CAMERA_NAME))
                .enableLiveView(true)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(aprilTag)
                .build();
    }

    @Override
    public void loop() {
        boolean leftBumper = gamepad1.left_bumper;
        boolean rightBumper = gamepad1.right_bumper;
        boolean startButton = gamepad1.start;

        // Select a goal side only on a fresh, unambiguous bumper press.
        if (leftBumper && !previousLeftBumper && !rightBumper) {
            selectedGoalSide = GoalSide.LEFT;
        } else if (rightBumper && !previousRightBumper && !leftBumper) {
            selectedGoalSide = GoalSide.RIGHT;
        }
        previousLeftBumper = leftBumper;
        previousRightBumper = rightBumper;

        // START toggles field-relative manual drive so bumpers remain available for side selection.
        if (startButton && !previousStart) {
            fieldRelativeMode = !fieldRelativeMode;
        }
        previousStart = startButton;

        if (gamepad1.x) imu.resetYaw();
        intake1.setPower(gamepad1.b ? 1.0 : 0.0);
        intake2.setPower(gamepad1.y ? 1.0 : 0.0);
        outtake.setPower(gamepad1.a ? 1.0 : 0.0);

        double forward = -gamepad1.left_stick_y;
        double right = gamepad1.left_stick_x;
        double rotate = gamepad1.right_stick_x;
        if (fieldRelativeMode) {
            driveFieldRelative(forward, right, rotate);
        } else {
            drive(forward, right, rotate);
        }

        reportAprilTags();
        telemetry.addData("Alliance", "BLUE");
        telemetry.addData("Selected goal side", selectedGoalSide);
        telemetry.addData("Navigation", "Not connected; Pedro Pathing not integrated");
        telemetry.addData("Drive mode", fieldRelativeMode ? "Field-relative" : "Robot-relative");
        telemetry.addLine("LB/RB select LEFT/RIGHT goal side (selection only)");
        telemetry.addLine("START toggles field-relative drive; X resets yaw");
        telemetry.addLine("Sticks drive; A=outtake, B/Y=intakes. No automatic navigation.");
        telemetry.update();
    }

    private void reportAprilTags() {
        List<AprilTagDetection> detections = aprilTag.getDetections();
        telemetry.addData("AprilTag detections", detections == null ? 0 : detections.size());
        if (detections == null || detections.isEmpty()) {
            telemetry.addLine("No tags detected");
            return;
        }

        for (AprilTagDetection detection : detections) {
            if (detection instanceof AprilTagSingleDetection) {
                AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
                telemetry.addLine("Tag ID " + single.id + (isBlueGoalTag(single.id) ? " (BLUE set)" : ""));
                if (single.ftcPose != null) {
                    telemetry.addLine(String.format("  Range %.1f in | Bearing %.1f deg | Pitch/Roll/Yaw %.1f/%.1f/%.1f deg",
                            single.ftcPose.range, single.ftcPose.bearing,
                            single.ftcPose.pitch, single.ftcPose.roll, single.ftcPose.yaw));
                } else {
                    telemetry.addLine("  Pose unavailable (tag metadata/calibration may be needed)");
                }
            } else if (detection instanceof AprilTagClusterDetection) {
                AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                telemetry.addLine("AprilTag cluster detected");
                telemetry.addData("Cluster tags found (%)", cluster.percentClusterFound);
            }
        }
    }

    private boolean isBlueGoalTag(int id) {
        for (int goalId : BLUE_GOAL_TAG_IDS) {
            if (id == goalId) return true;
        }
        return false;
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
        if (visionPortal != null) visionPortal.close();
    }
}
