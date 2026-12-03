package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;
import org.firstinspires.ftc.vision.apriltag.AprilTagSingleDetection;

import java.util.List;

/**
 * Camera-only AprilTag diagnostic. This OpMode does not map or control robot motors.
 * Use it to verify tag IDs, camera streaming, and available relative pose estimates.
 */
@TeleOp(name = "AprilTag Viewer (Camera Only)", group = "Vision")
public class AprilTagViewer extends LinearOpMode {
    private static final String CAMERA_NAME = "Webcam 1";

    @Override
    public void runOpMode() {
        AprilTagProcessor aprilTag = new AprilTagProcessor.Builder()
                .setDrawTagOutline(true)
                .build();

        VisionPortal visionPortal = new VisionPortal.Builder()
                .setCamera(hardwareMap.get(WebcamName.class, CAMERA_NAME))
                .enableLiveView(true)
                .setStreamFormat(VisionPortal.StreamFormat.MJPEG)
                .addProcessor(aprilTag)
                .build();

        try {
            telemetry.addLine("Camera-only AprilTag test; no motors are controlled.");
            telemetry.addData("Camera", CAMERA_NAME);
            telemetry.addLine("Start the OpMode, then Driver Station ⋮ > Camera Stream.");
            telemetry.update();

            waitForStart();

            while (opModeIsActive()) {
                List<AprilTagDetection> detections = aprilTag.getDetections();
                telemetry.addData("Detection count", detections == null ? 0 : detections.size());

                if (detections == null || detections.isEmpty()) {
                    telemetry.addLine("No tags detected.");
                } else {
                    for (AprilTagDetection detection : detections) {
                        if (detection instanceof AprilTagSingleDetection) {
                            AprilTagSingleDetection single = (AprilTagSingleDetection) detection;
                            telemetry.addLine(String.format("Tag ID %d: %s", single.id,
                                    single.metadata == null ? "not in SDK tag library" : single.metadata.name));
                            if (single.ftcPose != null) {
                                telemetry.addLine(String.format(
                                        "  Range %.1f in | Bearing %.1f deg | XYZ %.1f, %.1f, %.1f in",
                                        single.ftcPose.range,
                                        single.ftcPose.bearing,
                                        single.ftcPose.x,
                                        single.ftcPose.y,
                                        single.ftcPose.z));
                                telemetry.addLine(String.format(
                                        "  Pitch %.1f | Roll %.1f | Yaw %.1f deg",
                                        single.ftcPose.pitch,
                                        single.ftcPose.roll,
                                        single.ftcPose.yaw));
                            } else {
                                telemetry.addLine("  Pose unavailable; check tag size and camera calibration.");
                            }
                        } else if (detection instanceof AprilTagClusterDetection) {
                            AprilTagClusterDetection cluster = (AprilTagClusterDetection) detection;
                            telemetry.addLine("AprilTag cluster detected: "
                                    + (cluster.metadata == null ? "unknown" : cluster.metadata.name));
                            telemetry.addData("Cluster tags found (%)", cluster.percentClusterFound);
                        } else {
                            telemetry.addLine("Unrecognized AprilTag detection type.");
                        }
                    }
                }

                telemetry.update();
                sleep(50);
            }
        } finally {
            visionPortal.close();
        }
    }
}
