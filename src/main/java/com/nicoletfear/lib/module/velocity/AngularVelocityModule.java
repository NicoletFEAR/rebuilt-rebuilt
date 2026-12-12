package com.nicoletfear.lib.module.velocity;

import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;

import com.nicoletfear.lib.module.Module;
import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.units.AngularVelocity;

/**
 * A module that controls and measures the angular velocity of a mechanism.
 *
 * <p>This module extends {@link Module} and provides functionality for setting and retrieving the mechanism's angular
 * velocity.
 */
public class AngularVelocityModule extends Module {

    private AngularVelocity desiredVelocity = RadiansPerSecond.of(0.0);

    /**
     * Creates an angular velocity module.
     *
     * @param name name used to identify and log this module
     * @param motor interface used to communicate with the motor
     */
    public AngularVelocityModule(String name, MotorIO motor) {
        super(name, motor);
    }

    /**
     * Sets the desired angular velocity of the mechanism for a known, static velocity.
     *
     * <p>The motor may follow a motion profile to reach the velocity. Use {@code setDynamicVelocity} for velocities
     * that change continuously.
     *
     * @param velocity desired mechanism angular velocity
     */
    public void setVelocitySetpoint(AngularVelocity velocity) {
        desiredVelocity = velocity;
        motor.setVelocitySetpoint(desiredVelocity);
    }

    /**
     * Sets the desired angular velocity of the mechanism for a continuously changing velocity.
     *
     * <p>This variant is intended for velocity setpoints that change over time; the motor adjusts without the delay of
     * a motion profile. Use {@code setVelocitySetpoint} for known static velocities.
     *
     * @param velocity desired mechanism angular velocity
     */
    public void setDynamicVelocity(AngularVelocity velocity) {
        desiredVelocity = velocity;
        motor.setDynamicVelocity(desiredVelocity);
    }

    /**
     * Gets the current angular velocity of the mechanism.
     *
     * @return current mechanism angular velocity
     */
    public AngularVelocity getVelocity() {
        return inputs.velocity;
    }

    /**
     * Logs the velocity and desired velocity of the module to AdvantageScope.
     *
     * @param key key at which to log the data
     */
    @Override
    public void log(String key) {
        getVelocity().log(key + "/Velocity");
        desiredVelocity.log(key + "/Desired Velocity");
    }
}
