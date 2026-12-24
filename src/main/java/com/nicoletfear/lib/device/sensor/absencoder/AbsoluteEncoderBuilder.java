package com.nicoletfear.lib.device.sensor.absencoder;

import static com.nicoletfear.lib.units.AngleUnit.Rotations;

import com.ctre.phoenix6.configs.CANcoderConfiguration;
import com.ctre.phoenix6.configs.MagnetSensorConfigs;
import com.ctre.phoenix6.signals.SensorDirectionValue;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.units.Angle;
import org.wpilib.framework.RobotBase;

/**
 * Used to represent a vendor-agnostic absolute encoder configuration.
 *
 * @param id the CAN ID of the absolute encoder
 * @param simulationManager simulation manager to use
 * @param offset the zero offset of the absolute encoder
 * @param motorId the CAN ID of the motor turning what the absolute encoder measures
 */
public record AbsoluteEncoderBuilder(CanId id, SimulationManager simulationManager, Angle offset, CanId motorId) {

    /**
     * Creates a new absolute encoder builder with all the values of the current one, except with a new ID.
     *
     * @param id new ID
     */
    public AbsoluteEncoderBuilder withId(CanId id) {
        return new AbsoluteEncoderBuilder(id, simulationManager, offset, motorId);
    }

    /**
     * Creates a new absolute encoder builder with all the values of the current one, except with a new simulation
     * manager.
     *
     * @param simulationManager new simulation manager
     */
    public AbsoluteEncoderBuilder withId(SimulationManager simulationManager) {
        return new AbsoluteEncoderBuilder(id, simulationManager, offset, motorId);
    }

    /**
     * Creates a new absolute encoder builder with all the values of the current one, except with a new offset.
     *
     * @param offset new offset
     */
    public AbsoluteEncoderBuilder withOffset(Angle offset) {
        return new AbsoluteEncoderBuilder(id, simulationManager, offset, motorId);
    }

    /**
     * Creates a new absolute encoder builder with all the values of the current one, except with a new motor ID.
     *
     * @param motorId new motor ID
     */
    public AbsoluteEncoderBuilder withMotorId(CanId motorId) {
        return new AbsoluteEncoderBuilder(id, simulationManager, offset, motorId);
    }

    /**
     * Gets the CTRE CANcoderConfiguration according to this object's fields. Sets a default discontinuity point at 1
     * rotation, meaning the interval of potential outputs is [0, 1). Additionally, sets the sensor direction to be
     * counter-clockwise positive.
     *
     * @return the configuration of the CANcoder
     */
    public CANcoderConfiguration getCanCoderConfiguration() {
        return new CANcoderConfiguration()
                .withMagnetSensor(new MagnetSensorConfigs()
                        .withAbsoluteSensorDiscontinuityPoint(Rotations.raw(1.0))
                        .withMagnetOffset(offset.in(Rotations))
                        .withSensorDirection(SensorDirectionValue.CounterClockwise_Positive));
    }

    /**
     * Creates a real CANcoder or a simulated CANcoder depending on whether the robot is being simulated or not.
     *
     * @return the correct absolute encoder implementation
     */
    public AbsoluteEncoder build() {
        return RobotBase.isReal() ? new CanCoder(this) : new SimCanCoder(this);
    }
}
