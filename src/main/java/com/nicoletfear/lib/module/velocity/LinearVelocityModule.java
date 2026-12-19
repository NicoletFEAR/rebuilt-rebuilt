package com.nicoletfear.lib.module.velocity;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static com.nicoletfear.lib.units.DistanceUnit.Meters;
import static com.nicoletfear.lib.units.VelocityUnit.MetersPerSecond;

import com.nicoletfear.lib.module.Module;
import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.units.Distance;
import com.nicoletfear.lib.units.Velocity;

/**
 * A module that controls and measures the linear velocity of a mechanism.
 *
 * <p>This module extends {@link Module} and provides functionality for setting and retrieving the mechanism's linear
 * velocity.
 */
public final class LinearVelocityModule extends Module {

    private Velocity desiredVelocity = Velocity.ZERO;
    private final double radianToMeterRatio;

    /**
     * Creates a linear velocity module.
     *
     * @param name name used to identify and log this module
     * @param leader interface used to communicate with the leader
     * @param followers interfaces used to communicate with the followers
     */
    public LinearVelocityModule(String name, MotorIO leader, MotorIO... followers) {
        super(name, leader, followers);
        radianToMeterRatio = this.leader.getConfig().radianToMeterRatio();
    }

    /**
     * Sets the desired linear velocity of the mechanism for a known, static velocity.
     *
     * <p>The motor may follow a motion profile to reach the velocity. Use {@code setDynamicVelocity} for velocities
     * that change continuously.
     *
     * <p>The requested mechanism velocity is converted from meters per second to sensor angular velocity before being
     * sent to the motor.
     *
     * @param velocity desired mechanism linear velocity
     */
    public void setVelocitySetpoint(Velocity velocity) {
        desiredVelocity = velocity;
        leader.setVelocitySetpoint(RadiansPerSecond.of(desiredVelocity.in(MetersPerSecond) * radianToMeterRatio));
    }

    /**
     * Sets the desired linear velocity of the mechanism for a continuously changing velocity.
     *
     * <p>This variant is intended for velocity setpoints that change over time; the motor adjusts without the delay of
     * a motion profile. Use {@code setVelocitySetpoint} for known static velocities.
     *
     * <p>The requested mechanism velocity is converted from meters per second to sensor angular velocity before being
     * sent to the motor.
     *
     * @param velocity desired mechanism linear velocity
     */
    public void setDynamicVelocity(Velocity velocity) {
        desiredVelocity = velocity;
        leader.setDynamicVelocity(RadiansPerSecond.of(desiredVelocity.in(MetersPerSecond) * radianToMeterRatio));
    }

    /** Sets the voltage output of the motor to zero. */
    @Override
    public void off() {
        desiredVelocity = Velocity.ZERO;
        super.off();
    }

    /**
     * Gets the current linear position of the mechanism.
     *
     * <p>The motor's rotor position is converted to meters.
     *
     * @return current mechanism position as a {@link Distance}
     */
    public Distance getPosition() {
        return Meters.of(inputs.position.in(Radians) / radianToMeterRatio);
    }

    /**
     * Gets the current linear velocity of the mechanism.
     *
     * <p>The motor's rotor angular velocity is converted to meters per second.
     *
     * @return current mechanism linear velocity
     */
    public Velocity getVelocity() {
        return MetersPerSecond.of(inputs.velocity.in(RadiansPerSecond) / radianToMeterRatio);
    }

    /** Logs the velocity and desired velocity of the module to AdvantageScope. */
    @Override
    public void log() {
        getVelocity().log(name + "/Velocity");
        desiredVelocity.log(name + "/Desired Velocity");
    }
}
