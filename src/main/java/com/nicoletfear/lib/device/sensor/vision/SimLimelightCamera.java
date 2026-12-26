package com.nicoletfear.lib.device.sensor.vision;

/**
 * Provides a simulated implementation of a Limelight camera.
 *
 * <p>Extends {@link LimelightCamera} but overrides its input updates to report the camera as disconnected and provide
 * no pose estimate while running in simulation.
 */
public class SimLimelightCamera extends LimelightCamera {

    /**
     * Constructs a simulated LimelightCamera using the provided configuration.
     *
     * @param builder the builder containing the camera name and positional and rotational offsets
     */
    public SimLimelightCamera(VisionBuilder builder) {
        super(builder);
    }

    /**
     * Updates the provided inputs to reflect the simulated camera state.
     *
     * <p>Since no simulated vision data is currently provided, the camera is reported as disconnected, with no
     * available or valid pose estimate.
     *
     * @param inputs the {@link VisionInputs} object to populate with the simulated camera status
     */
    @Override
    public void updateInputs(VisionInputs inputs) {
        inputs.connected = false;
        inputs.estimatedPose = null;
        inputs.hasValidPose = false;
    }
}
