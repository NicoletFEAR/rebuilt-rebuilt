package com.nicoletfear.lib.module.velocity;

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

    private AngularVelocity desiredVelocity = AngularVelocity.ZERO;

    /**
     * Creates an angular velocity module.
     *
     * @param name name used to identify and log this module
     * @param leader interface used to communicate with the leader
     * @param followers interfaces used to communicate with the followers
     */
    public AngularVelocityModule(String name, MotorIO leader, MotorIO... followers) {
        super(name, leader, followers);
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
        leader.setVelocitySetpoint(desiredVelocity);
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
        leader.setDynamicVelocity(desiredVelocity);
    }

    /** Sets the voltage output of the motor to zero. */
    @Override
    public void off() {
        desiredVelocity = AngularVelocity.ZERO;
        super.off();
    }

    /**
     * Gets the current angular velocity of the mechanism.
     *
     * @return current mechanism angular velocity
     */
    public AngularVelocity getVelocity() {
        return inputs.velocity;
    }

    /** Logs the velocity and desired velocity of the module to AdvantageScope. */
    @Override
    public void log() {
        getVelocity().log(name + "/Velocity");
        desiredVelocity.log(name + "/Desired Velocity");
    }
}
