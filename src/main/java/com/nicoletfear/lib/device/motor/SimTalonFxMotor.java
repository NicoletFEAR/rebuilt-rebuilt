package com.nicoletfear.lib.device.motor;

import static com.nicoletfear.lib.units.AngleUnit.Rotations;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;
import static com.nicoletfear.lib.units.TimeUnit.Seconds;

import com.ctre.phoenix6.sim.TalonFXSimState;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.units.AngleUnit;
import com.nicoletfear.lib.units.AngularVelocityUnit;
import com.nicoletfear.lib.units.CurrentUnit;
import com.nicoletfear.lib.units.TemperatureUnit;
import com.nicoletfear.lib.units.Timestamp;
import com.nicoletfear.lib.units.VoltageUnit;
import org.wpilib.math.system.DCMotor;
import org.wpilib.system.RobotController;
import org.wpilib.system.Timer;

/**
 * Simulation implementation of {@link Motor} that models a TalonFX motor.
 *
 * <p>This class extends {@link TalonFxMotor} so that the simulated motor uses the same TalonFX interface and control
 * methods as a real motor. The motor's physical behavior is simulated using the Kraken X60's {@link DCMotor} model.
 *
 * <p>The simulation uses the configured feedforward values and the robot's current battery voltage to calculate the
 * motor's simulated position, velocity, and acceleration.
 */
public final class SimTalonFxMotor extends TalonFxMotor {

    private final CanId id;
    private final SimulationManager simulationManager;
    private final TalonFXSimState motorSim;
    private Timestamp lastUpdateTimestamp = Seconds.timestamp(Timer.getTimestamp());

    /**
     * Creates a simulated TalonFX motor using the provided configuration, in the same way a real motor would be
     * created.
     *
     * @param builder builder with configuration for the motor
     */
    public SimTalonFxMotor(MotorBuilder builder) {
        super(builder);
        id = builder.id();
        simulationManager = builder.simulationManager();
        simulationManager.addMotor(builder);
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
    public void updateInputs(MotorInputs inputs) {
        motorSim.setSupplyVoltage(RobotController.getBatteryVoltage());
        simulationManager.setInputVoltage(id, VoltageUnit.ofWpi(motorSim.getMotorVoltageMeasure()));

        Timestamp timestamp = Seconds.timestamp(Timer.getTimestamp());
        simulationManager.update(id, timestamp.since(lastUpdateTimestamp));
        lastUpdateTimestamp = timestamp;

        motorSim.setRawRotorPosition(simulationManager.getRotorAngle(id).in(Rotations));
        motorSim.setRotorVelocity(simulationManager.getRotorAngularVelocity(id).in(RotationsPerSecond));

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
