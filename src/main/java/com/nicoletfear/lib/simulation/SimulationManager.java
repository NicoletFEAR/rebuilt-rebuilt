package com.nicoletfear.lib.simulation;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static com.nicoletfear.lib.units.MomentOfInertiaUnit.KilogramSquareMeters;
import static com.nicoletfear.lib.units.TimeUnit.Seconds;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.lib.units.Time;
import com.nicoletfear.lib.units.Voltage;
import java.util.HashMap;
import java.util.Optional;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.simulation.DCMotorSim;

/**
 * Manages simulated motor models so that they can be accessed by both the motor and an associated absolute encoder.
 * Also will be useful in the future for managing things like fault injection in a centralized place.
 */
public final class SimulationManager {
    private HashMap<CanId, Double> sensorToMechanismRatios = new HashMap<>();
    private HashMap<CanId, Double> rotorToMechanismRatios = new HashMap<>();
    private HashMap<CanId, DCMotorSim> motorModels = new HashMap<>();

    /**
     * Adds a motor to the simulation manager to be modeled.
     *
     * @param builder builder with configuration for the motor
     */
    public void addMotor(MotorBuilder builder) {
        double rotorToMechanismRatio = builder.rotorToSensorRatio() * builder.sensorToMechanismRatio();
        sensorToMechanismRatios.put(builder.id(), builder.sensorToMechanismRatio());
        rotorToMechanismRatios.put(builder.id(), rotorToMechanismRatio);
        motorModels.put(
                builder.id(),
                new DCMotorSim(
                        Models.singleJointedArmFromPhysicalConstants(
                                DCMotor.getKrakenX60(1), KilogramSquareMeters.raw(0.004), rotorToMechanismRatio),
                        DCMotor.getKrakenX60(1)));
    }

    /**
     * Sets the input voltage for the motor model, which, for a {@link com.ctre.phoenix6.hardware.TalonFX}, should be
     * determined using {@link com.ctre.phoenix6.sim.TalonFXSimState#getMotorVoltage()}.
     *
     * @param id CAN ID of the motor whose input voltage to set
     * @param voltage the input voltage
     */
    public void setInputVoltage(CanId id, Voltage voltage) {
        Optional.ofNullable(motorModels.get(id)).ifPresent(m -> m.setInputVoltage(voltage.in(Volts)));
    }

    /**
     * Updates the motor model to get the most recent position and velocity values.
     *
     * @param id CAN ID of the motor to update
     * @param dt time since the last update
     */
    public void update(CanId id, Time dt) {
        Optional.ofNullable(motorModels.get(id)).ifPresent(m -> m.update(dt.in(Seconds)));
    }

    /**
     * Gets the angle of the motor as of the last update. Note that this angle is of the rotor rather than the
     * mechanism, which is compatible with the CTRE API.
     *
     * @param id CAN ID of the motor whose angle to get
     * @return the angle of the rotor
     */
    public Angle getRotorAngle(CanId id) {
        return Radians.of(Optional.ofNullable(motorModels.get(id))
                        .map(DCMotorSim::getAngularPosition)
                        .orElse(0.0))
                .times(rotorToMechanismRatios.getOrDefault(id, 1.0));
    }

    /**
     * Gets the angular velocity of the motor as of the last update. Note that this angle is of the rotor rather than
     * the mechanism, which is compatible with the CTRE API.
     *
     * @param id CAN ID of the motor whose anglular velocity to get
     * @return the angular velocity of the rotor
     */
    public AngularVelocity getRotorAngularVelocity(CanId id) {
        return RadiansPerSecond.of(Optional.ofNullable(motorModels.get(id))
                        .map(DCMotorSim::getAngularVelocity)
                        .orElse(0.0))
                .times(rotorToMechanismRatios.getOrDefault(id, 1.0));
    }

    /**
     * Gets the angle of the motor as of the last update. Note that this angle is of the sensor rather than the
     * mechanism, which is useful for simulating the sensor.
     *
     * @param id CAN ID of the motor whose angle to get
     * @return the angle of the sensor
     */
    public Angle getSensorAngle(CanId id) {
        return Radians.of(Optional.ofNullable(motorModels.get(id))
                        .map(DCMotorSim::getAngularPosition)
                        .orElse(0.0))
                .times(sensorToMechanismRatios.getOrDefault(id, 1.0));
    }

    /**
     * Gets the angular velocity of the motor as of the last update. Note that this angle is of the sensor rather than
     * the mechanism, which is useful for simulating the sensor.
     *
     * @param id CAN ID of the motor whose anglular velocity to get
     * @return the angular velocity of the sensor
     */
    public AngularVelocity getSensorAngularVelocity(CanId id) {
        return RadiansPerSecond.of(Optional.ofNullable(motorModels.get(id))
                        .map(DCMotorSim::getAngularVelocity)
                        .orElse(0.0))
                .times(sensorToMechanismRatios.getOrDefault(id, 1.0));
    }
}
