package com.nicoletfear.lib.device.sensor.vision;

import org.wpilib.framework.RobotBase;

/**
 * Provides a builder for configuring and constructing a {@link Vision} implementation.
 *
 * <p>Allows configuration of the camera's name and positional and rotational offsets relative to the robot. Uses
 * default offsets of zero unless otherwise specified.
 *
 * <p>The {@link #build()} method automatically selects the appropriate vision implementation based on whether the robot
 * is running on real hardware or in simulation.
 *
 * @param name the name assigned to the vision camera
 * @param forwardOffset the camera's forward positional offset relative to the robot, in meters
 * @param leftOffset the camera's left positional offset relative to the robot, in meters
 * @param upOffset the camera's vertical positional offset relative to the robot, in meters
 * @param rollOffset the camera's roll offset relative to the robot, in radians
 * @param yawOffset the camera's yaw offset relative to the robot, in radians
 * @param pitchOffset the camera's pitch offset relative to the robot, in radians
 */
public record VisionBuilder(
        String name,
        double forwardOffset,
        double leftOffset,
        double upOffset,
        double rollOffset,
        double yawOffset,
        double pitchOffset) {

    /**
     * Constructs a VisionBuilder with the specified camera name and default zero offsets.
     *
     * @param name the name assigned to the vision camera
     */
    public VisionBuilder(String name) {
        this(name, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    /**
     * Returns a new VisionBuilder with the specified forward positional offset.
     *
     * @param forwardOffset the forward offset in meters
     * @return a new VisionBuilder with the updated forward offset
     */
    public VisionBuilder withForwardOffset(double forwardOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Returns a new VisionBuilder with the specified left positional offset.
     *
     * @param leftOffset the left offset in meters
     * @return a new VisionBuilder with the updated left offset
     */
    public VisionBuilder withLeftOffset(double leftOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Returns a new VisionBuilder with the specified vertical positional offset.
     *
     * @param upOffset the vertical offset in meters
     * @return a new VisionBuilder with the updated vertical offset
     */
    public VisionBuilder withUpOffset(double upOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Returns a new VisionBuilder with the specified roll rotational offset.
     *
     * @param rollOffset the roll offset in radians
     * @return a new VisionBuilder with the updated roll offset
     */
    public VisionBuilder withRollOffset(double rollOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Returns a new VisionBuilder with the specified yaw rotational offset.
     *
     * @param yawOffset the yaw offset in radians
     * @return a new VisionBuilder with the updated yaw offset
     */
    public VisionBuilder withYawOffset(double yawOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Returns a new VisionBuilder with the specified pitch rotational offset.
     *
     * @param pitchOffset the pitch offset in radians
     * @return a new VisionBuilder with the updated pitch offset
     */
    public VisionBuilder withPitchOffset(double pitchOffset) {
        return new VisionBuilder(name, forwardOffset, leftOffset, upOffset, rollOffset, yawOffset, pitchOffset);
    }

    /**
     * Constructs and returns the appropriate Vision implementation for the current environment.
     *
     * <p>Creates a {@link LimelightCamera} when running on real robot hardware or a {@link SimLimelightCamera} when
     * running in simulation.
     *
     * @return the appropriate {@link Vision} implementation
     */
    public Vision build() {
        return RobotBase.isReal() ? new LimelightCamera(this) : new SimLimelightCamera(this);
    }
}
