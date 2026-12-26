package com.nicoletfear.lib.device.sensor.vision;

import com.nicoletfear.lib.estimate.LoggablePoseEstimate;
import org.jspecify.annotations.Nullable;
import org.wpilib.drivers.vision.limelight.Limelight;
import org.wpilib.drivers.vision.limelight.PoseEstimateType;

/**
 * Provides a {@link Vision} implementation for communicating with a Limelight camera.
 *
 * <p>Retrieves robot pose estimates from the Limelight using the MegaTag 2 centered pose estimation method and reports
 * the camera's connection status and pose validity.
 *
 * <p>Camera positional and rotational offsets are configured through a {@link VisionBuilder}.
 */
public class LimelightCamera implements Vision {

    private final Limelight camera;
    private @Nullable LoggablePoseEstimate estimatedPose;
    private boolean hasValidPose;

    /**
     * Constructs a LimelightCamera using the configuration provided by a VisionBuilder.
     *
     * <p>Initializes the Limelight camera with the specified positional and rotational offsets and retrieves an initial
     * pose estimate using {@link PoseEstimateType#MT2_CENTERED}.
     *
     * @param builder the builder containing the camera name and positional and rotational offsets
     */
    public LimelightCamera(VisionBuilder builder) {
        camera = new Limelight(
                builder.name(),
                builder.forwardOffset(),
                builder.leftOffset(),
                builder.upOffset(),
                builder.rollOffset(),
                builder.yawOffset(),
                builder.pitchOffset());

        estimatedPose = new LoggablePoseEstimate(camera.getPoseEstimate(PoseEstimateType.MT2_CENTERED));

        hasValidPose = estimatedPose.isValid();
    }

    /**
     * Updates the provided inputs with the Limelight's latest connection status and pose estimate.
     *
     * <p>If the camera is connected, retrieves the latest pose estimate, wraps it in a {@link LoggablePoseEstimate},
     * and checks its validity. If the camera is disconnected, clears the stored pose estimate and marks it as invalid.
     *
     * @param inputs the {@link VisionInputs} object to populate with the camera's current status and pose information
     */
    @Override
    public void updateInputs(VisionInputs inputs) {
        inputs.connected = camera.isConnected();

        if (inputs.connected) {
            estimatedPose = new LoggablePoseEstimate(camera.getPoseEstimate(PoseEstimateType.MT2_CENTERED));

            hasValidPose = estimatedPose.isValid();
        } else {
            estimatedPose = null;
            hasValidPose = false;
        }

        inputs.hasValidPose = hasValidPose;
        inputs.estimatedPose = estimatedPose;
    }
}
