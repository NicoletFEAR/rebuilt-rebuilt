package com.nicoletfear.lib.module;

import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderBuilder;
import com.nicoletfear.lib.units.Angle;
import org.wpilib.math.geometry.Rotation2d;

/**
 * A module that controls and measures the angular position of a mechanism.
 *
 * <p>This module extends {@link Module} and provides functionality for setting and retrieving the mechanism's angular
 * position.
 */
public class AngularPositionModule extends Module {

    private Angle desiredPosition = Angle.ZERO;

    /**
     * Creates an angular position module.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param followers builders for the follower motors
     */
    public AngularPositionModule(String name, MotorBuilder leader, MotorBuilder... followers) {
        super(name, leader, followers);
    }

    /**
     * Creates an angular position module with an absolute encoder.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param absoluteEncoder builder for the absolute encoder associated with the leader motor
     * @param followers builders for the follower motors
     */
    public AngularPositionModule(
            String name, MotorBuilder leader, AbsoluteEncoderBuilder absoluteEncoder, MotorBuilder... followers) {
        super(name, leader, absoluteEncoder, followers);
    }

    /**
     * Sets the desired angular position of the mechanism for a known static setpoint.
     *
     * <p>The motor may follow a motion profile to reach the setpoint. Use {@code setDynamicPosition} for setpoints that
     * change continuously.
     *
     * @param position desired mechanism position
     */
    public void setPositionSetpoint(Angle position) {
        desiredPosition = position;
        leader.setPositionSetpoint(desiredPosition);
    }

    /**
     * Sets the desired angular position of the mechanism for a continuously changing setpoint.
     *
     * <p>This variant is intended for setpoints that change over time; the motor adjusts without the delay of a motion
     * profile. Use {@code setPositionSetpoint} for known static setpoints.
     *
     * @param position desired mechanism position
     */
    public void setDynamicPosition(Angle position) {
        desiredPosition = position;
        leader.setDynamicPosition(desiredPosition);
    }

    /**
     * Gets the current angular position of the mechanism.
     *
     * <p>The position is acquired from the absolute encoder if it exists; otherwise the motor's built-in encoder.
     *
     * @return current mechanism position as an {@link Angle}
     */
    public Angle getPosition() {
        return inputs.position;
    }

    /**
     * Gets the current angular position of the mechanism as a {@link Rotation2d}.
     *
     * @return current mechanism rotation
     */
    public Rotation2d getRotation() {
        return getPosition().toRotation();
    }

    /** Logs the position and desired position of the module to AdvantageScope. */
    @Override
    public void log() {
        getPosition().log(name + "/Position");
        desiredPosition.log(name + "/Desired Position");
    }
}
