package com.nicoletfear.lib.motor;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngleUnit.Rotations;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;
import static com.nicoletfear.lib.units.MomentOfInertiaUnit.KilogramSquareMeters;
import static com.nicoletfear.lib.units.TimeUnit.Seconds;
import static org.wpilib.units.Units.Volts;

import com.ctre.phoenix6.sim.TalonFXSimState;
import com.nicoletfear.lib.units.AngleUnit;
import com.nicoletfear.lib.units.AngularVelocityUnit;
import com.nicoletfear.lib.units.CurrentUnit;
import com.nicoletfear.lib.units.TemperatureUnit;
import com.nicoletfear.lib.units.Timestamp;
import com.nicoletfear.lib.units.VoltageUnit;
import org.wpilib.math.system.DCMotor;
import org.wpilib.math.system.Models;
import org.wpilib.simulation.DCMotorSim;
import org.wpilib.system.RobotController;
import org.wpilib.system.Timer;

/**
 * Simulation implementation of {@link MotorIO} that models a TalonFX motor using WPILib's {@link DCMotorSim}.
 *
 * <p>This class extends {@link TalonFxMotor} so that the simulated motor uses the same TalonFX interface and control
 * methods as a real motor. The motor's physical behavior is simulated using the Kraken X60's {@link DCMotor} model.
 *
 * <p>The simulation uses the configured feedforward values and the robot's current battery voltage to calculate the
 * motor's simulated position, velocity, and acceleration.
 */
public final class SimTalonFxMotor extends TalonFxMotor {

    private final DCMotorSim motorModel;
    private final double rotorToMechanismRatio;
    private final TalonFXSimState motorSim;
    private Timestamp lastUpdateTimestamp = Seconds.timestamp(Timer.getTimestamp());

    /**
     * Creates a simulated TalonFX motor using the provided configuration, in the same way a real motor would be
     * created.
     *
     * @param config configuration for the motor
     */
    public SimTalonFxMotor(MotorConfig config) {
        super(config);
        rotorToMechanismRatio = this.config.rotorToSensorRatio() * this.config.sensorToMechanismRatio();
        motorModel = new DCMotorSim(
                Models.singleJointedArmFromPhysicalConstants(
                        DCMotor.getKrakenX60(1), KilogramSquareMeters.raw(0.004), rotorToMechanismRatio),
                DCMotor.getKrakenX60(1));
        motorSim = motor.getSimState();
    }

    /**
     * * Updates the simulated motor and the provided motor inputs.
     *
     * <p>The simulation uses the robot battery voltage and the voltage being commanded by the TalonFX to update the
     * motor's position and velocity.The resulting simulated values are then written back to the TalonFX simulation
     * state before the motor inputs are updated.
     *
     * @param inputs object to populate with the motor's current simulated inputs
     */
    @Override
    public void updateInputs(MotorIOInputs inputs) {
        motorSim.setSupplyVoltage(RobotController.getBatteryVoltage());
        motorModel.setInputVoltage(motorSim.getMotorVoltageMeasure().in(Volts));

        Timestamp timestamp = Seconds.timestamp(Timer.getTimestamp());
        motorModel.update(timestamp.since(lastUpdateTimestamp).in(Seconds));
        lastUpdateTimestamp = timestamp;

        motorSim.setRawRotorPosition(Rotations.from(motorModel.getAngularPosition() * rotorToMechanismRatio, Radians));
        motorSim.setRotorVelocity(
                RotationsPerSecond.from(motorModel.getAngularVelocity() * rotorToMechanismRatio, RadiansPerSecond));

        signals.refreshAll();
        inputs.connected = signals.isAllGood();
        inputs.position = AngleUnit.ofWpi(positionSignal.getValue());
        inputs.velocity = AngularVelocityUnit.ofWpi(velocitySignal.getValue());
        inputs.voltage = VoltageUnit.ofWpi(voltageSignal.getValue());
        inputs.statorCurrent = CurrentUnit.ofWpi(statorCurrentSignal.getValue());
        inputs.supplyCurrent = CurrentUnit.ofWpi(supplyCurrentSignal.getValue());
        inputs.temperature = TemperatureUnit.ofWpi(temperatureSignal.getValue());
    }
}
