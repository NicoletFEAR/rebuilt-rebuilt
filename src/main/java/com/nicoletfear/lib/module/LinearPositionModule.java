package com.nicoletfear.lib.module;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.DistanceUnit.Meters;

import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderBuilder;
import com.nicoletfear.lib.units.Distance;

/**
 * A module that controls and measures the linear position of a mechanism.
 *
 * <p>This module extends {@link Module} and provides functionality for setting and retrieving the mechanism's linear
 * position.
 */
public class LinearPositionModule extends Module {

    private Distance desiredPosition = Distance.ZERO;
    private final double radianToMeterRatio;

    /**
     * Creates a linear position module.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param followers builders for the follower motors
     */
    public LinearPositionModule(String name, MotorBuilder leader, MotorBuilder... followers) {
        super(name, leader);
        radianToMeterRatio = leader.radianToMeterRatio();
    }

    /**
     * Creates a linear position module with an absolute encoder.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param absoluteEncoder builder for the absolute encoder associated with the leader motor
     * @param followers builders for the follower motors
     */
    public LinearPositionModule(
            String name, MotorBuilder leader, AbsoluteEncoderBuilder absoluteEncoder, MotorBuilder... followers) {
        super(name, leader, absoluteEncoder, followers);
        radianToMeterRatio = leader.radianToMeterRatio();
    }

    /**
     * Sets the desired linear position of the mechanism for a known static setpoint.
     *
     * <p>The motor may follow a motion profile to reach the setpoint. Use {@code setDynamicPosition} for setpoints that
     * change continuously.
     *
     * <p>The requested mechanism position is converted from meters to sensor position before being sent to the motor.
     *
     * @param position desired mechanism position
     */
    public void setPositionSetpoint(Distance position) {
        desiredPosition = position;
        leader.setPositionSetpoint(Radians.of(desiredPosition.in(Meters) * radianToMeterRatio));
    }

    /**
     * Sets the desired linear position of the mechanism for a continuously changing setpoint.
     *
     * <p>This variant is intended for setpoints that change over time; the motor adjusts without the delay of a motion
     * profile. Use {@code setPositionSetpoint} for known static setpoints.
     *
     * <p>The requested mechanism position is converted from meters to sensor position before being sent to the motor.
     *
     * @param position desired mechanism position
     */
    public void setDynamicPosition(Distance position) {
        desiredPosition = position;
        leader.setDynamicPosition(Radians.of(desiredPosition.in(Meters) * radianToMeterRatio));
    }

    /**
     * Gets the current linear position of the mechanism.
     *
     * <p>The motor's sensor position is acquired from the absolute encoder if it exists; otherwise the motor's built-in
     * encoder. Then, it is converted to meters.
     *
     * @return current mechanism position as a {@link Distance}
     */
    public Distance getPosition() {
        return Meters.of(inputs.position.in(Radians) / radianToMeterRatio);
    }

    /** Logs the position and desired position of the module to AdvantageScope. */
    @Override
    public void log() {
        getPosition().log(name + "/Position");
        desiredPosition.log(name + "/Desired Position");
    }
}
