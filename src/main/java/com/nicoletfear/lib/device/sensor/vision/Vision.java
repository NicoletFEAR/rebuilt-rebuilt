package com.nicoletfear.lib.device.sensor.vision;

import com.nicoletfear.lib.estimate.LoggablePoseEstimate;
import org.littletonrobotics.junction.AutoLog;

/** Provides an interface for communicating with a camera, like a Limelight or a PhotonVision Camera. */
public interface Vision {

    /** Stores the information reported by a camera. */
    @AutoLog
    static class VisionInputs {

        /** Whether the camera is connected. */
        public boolean connected = false;

        /** Whether the pose sent by the camera can be trusted and if the pose exists at all. */
        public boolean hasValidPose = false;

        /** The pose the camera thinks the robot is at. */
        public LoggablePoseEstimate estimatedPose = new LoggablePoseEstimate();
    }

    /**
     * Updates the provided inputs with the camera's current status.
     *
     * <p>This is done instead of simply returning a new inputs object so that we can reuse inputs objects, and don't
     * have to waste time each loop period allocating a bunch of new inputs objects.
     *
     * @param inputs object that should be populated with the camera's current inputs
     */
    void updateInputs(VisionInputs inputs);
}
