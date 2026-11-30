
package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.hardware.camera.WebcamName;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import org.firstinspires.ftc.vision.VisionPortal;
import org.firstinspires.ftc.vision.apriltag.AprilTagDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagClusterDetection;
import org.firstinspires.ftc.vision.apriltag.AprilTagGameDatabase;
import org.firstinspires.ftc.vision.apriltag.AprilTagProcessor;

import java.util.List;

public class chatcam {

    // ==========================================
    // CAMERA
    // ==========================================

    private AprilTagProcessor aprilTag;
    private VisionPortal visionPortal;

    // ==========================================
    // CAMERA CONFIGURATION
    // ==========================================

    // Camera points 40 degrees UP from horizontal
    public double cameraAngle = 40.0;

    // MEASURE THESE IN INCHES
    public double cameraHeight = 5.0;
    public double targetHeight = 18.0;

    // ==========================================
    // ALLIANCE
    // ==========================================

    public boolean redAlliance = true;

    public void setAlliance(boolean red) {
        redAlliance = red;
        resetPID();
    }

    // ==========================================
    // HEIGHT CORRECTION
    // ==========================================

    public boolean useHeightCorrection = true;

    public void setHeightCorrection(boolean enabled) {
        useHeightCorrection = enabled;
    }

    // ==========================================
    // PID
    // ==========================================

    private PIDclass bearingPID =
            new PIDclass(0.02, 0.0, 0.0);

    public double autocorrection = 0;

    // ==========================================
    // OUTPUTS
    // ==========================================

    public double bearing = 0;

    public double horizontalDistance = 0;

    public double verticalDistance = 0;

    public double heightError = 0;

    public double tagTilt = 0;

    public boolean tagVisible = false;

    public boolean facingUp = false;

    public boolean facingDown = false;

    public String hiveDirection = "NOT DETECTED";

    public String selectedCluster = "NONE";

    public int tagsDetected = 0;

    public int percentClusterFound = 0;

    // ==========================================
    // SETTINGS
    // ==========================================

    private final double TILT_THRESHOLD = 90.0;

    private final double MAX_PID_POWER = 0.5;

    // ==========================================
    // INITIALIZATION
    // ==========================================

    public void init(HardwareMap hardwareMap) {

        aprilTag = new AprilTagProcessor.Builder()

                // Use official BioBuzz AprilTag clusters
                .setTagLibrary(
                        AprilTagGameDatabase.getBioBuzzTagLibrary()
                )

                // Distances in inches, angles in degrees
                .setOutputUnits(
                        DistanceUnit.INCH,
                        AngleUnit.DEGREES
                )

                .build();

        visionPortal = new VisionPortal.Builder()

                .setCamera(
                        hardwareMap.get(
                                WebcamName.class,
                                "Webcam 1"
                        )
                )

                .addProcessor(aprilTag)

                .build();
    }

    // ==========================================
    // CHECK ALLIANCE
    // ==========================================

    private boolean correctAlliance(String clusterName) {

        if (clusterName == null) {
            return false;
        }

        String name = clusterName.toUpperCase();

        if (redAlliance) {
            return name.startsWith("RED");
        } else {
            return name.startsWith("BLUE");
        }
    }

    // ==========================================
    // MAIN CAMERA UPDATE
    // ==========================================

    public void operate() {

        if (aprilTag == null) {
            return;
        }

        List<AprilTagDetection> detections =
                aprilTag.getDetections();

        AprilTagClusterDetection bestCluster = null;

        tagsDetected = 0;

        boolean foundUprightCluster = false;

        // ======================================
        // FIND BEST MULTI-TAG CLUSTER
        // ======================================

        for (AprilTagDetection detection : detections) {

            // We specifically want multi-tag clusters.
            // Ignore individual AprilTag detections.

            if (!(detection instanceof AprilTagClusterDetection)) {
                continue;
            }

            AprilTagClusterDetection cluster =
                    (AprilTagClusterDetection) detection;

            // Filter by selected alliance
            if (!correctAlliance(cluster.metadata.name)) {
                continue;
            }

            if (detection.ftcPose == null) {
                continue;
            }

            tagsDetected++;

            double roll = detection.ftcPose.roll;

            boolean upright = Math.abs(roll) < TILT_THRESHOLD;

            // Prefer upright/scorable hive cells
            if (upright && !foundUprightCluster) {

                bestCluster = cluster;
                foundUprightCluster = true;

            } else if (!upright && foundUprightCluster) {

                // Keep the upright cluster

            } else if (bestCluster == null) {

                bestCluster = cluster;

            } else {

                // Prefer the cluster with more visible tags
                // If equal, prefer the closer cluster

                AprilTagClusterDetection previous = bestCluster;

                boolean betterVisibility =
                        cluster.percentClusterFound >
                                previous.percentClusterFound;

                boolean equalVisibility =
                        cluster.percentClusterFound ==
                                previous.percentClusterFound;

                boolean closer =
                        detection.ftcPose.range <
                                previous.ftcPose.range;

                if (upright && !foundUprightCluster) {

                    bestCluster = cluster;

                } else if (betterVisibility ||
                        (equalVisibility && closer)) {

                    bestCluster = cluster;
                }
            }

            // If this cluster is upright, mark it preferred
            if (upright) {
                foundUprightCluster = true;
            }
        }

        // ======================================
        // NO VALID CLUSTER
        // ======================================

        if (bestCluster == null) {

            tagVisible = false;

            bearing = 0;
            horizontalDistance = 0;
            verticalDistance = 0;

            heightError = 0;
            tagTilt = 0;

            autocorrection = 0;

            facingUp = false;
            facingDown = false;

            selectedCluster = "NONE";

            hiveDirection = "NOT DETECTED";

            return;
        }

        // ======================================
        // SELECTED CLUSTER
        // ======================================

        tagVisible = true;

        selectedCluster = bestCluster.metadata.name;

        percentClusterFound =
                bestCluster.percentClusterFound;

        // ======================================
        // READ COMBINED MULTI-TAG POSE
        // ======================================

        double cameraX = bestCluster.ftcPose.x;
        double cameraY = bestCluster.ftcPose.y;
        double cameraZ = bestCluster.ftcPose.z;

        tagTilt = bestCluster.ftcPose.roll;

        // ======================================
        // CAMERA ANGLE CORRECTION
        // CAMERA IS 40 DEGREES UP
        // ======================================

        double angle = Math.toRadians(cameraAngle);

        // FTC coordinates:
        // X = right
        // Y = forward
        // Z = up

        double robotX = cameraX;

        double forward =
                cameraY * Math.cos(angle)
                        - cameraZ * Math.sin(angle);

        double vertical =
                cameraY * Math.sin(angle)
                        + cameraZ * Math.cos(angle);

        // ======================================
        // BEARING
        // ======================================

        bearing = Math.toDegrees(
                Math.atan2(robotX, forward)
        );

        // ======================================
        // DISTANCE
        // ======================================

        double horizontal = Math.sqrt(
                robotX * robotX +
                        forward * forward
        );

        // ======================================
        // FIXED HEIGHT CORRECTION
        // ======================================

        double expectedVertical =
                targetHeight - cameraHeight;

        heightError = expectedVertical - vertical;

        if (useHeightCorrection) {

            if (Math.abs(vertical) > 0.5 &&
                    vertical * expectedVertical > 0) {

                double scale =
                        expectedVertical / vertical;

                // Prevent extreme corrections
                scale = Math.max(
                        0.5,
                        Math.min(2.0, scale)
                );

                horizontal *= scale;
                vertical *= scale;
            }
        }

        horizontalDistance = horizontal;

        verticalDistance = vertical;

        // ======================================
        // HIVE ORIENTATION
        // ======================================

        // Official BioBuzz rule:
        // |roll| < 90 = upright
        // |roll| > 90 = upside down

        facingUp = Math.abs(tagTilt) < TILT_THRESHOLD;

        facingDown = Math.abs(tagTilt) > TILT_THRESHOLD;

        if (facingUp) {

            hiveDirection = "FACING UP";

        } else if (facingDown) {

            hiveDirection = "FACING DOWN";

        } else {

            hiveDirection = "UNKNOWN";
        }

        // ======================================
        // BEARING PID
        // ======================================

        autocorrection = bearingPID.calculate(
                0,
                bearing
        );

        // Limit motor correction

        autocorrection = Math.max(
                -MAX_PID_POWER,
                Math.min(MAX_PID_POWER, autocorrection)
        );
    }

    // ==========================================
    // RESET PID
    // ==========================================

    public void resetPID() {
        bearingPID.reset();
    }

    // ==========================================
    // CLOSE CAMERA
    // ==========================================

    public void close() {

        if (visionPortal != null) {
            visionPortal.close();
        }
    }
}

