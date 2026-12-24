package com.nicoletfear.lib.device.sensor.absencoder;

import static com.nicoletfear.lib.units.AngleUnit.Rotations;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;

import com.ctre.phoenix6.sim.CANcoderSimState;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.units.AngleUnit;
import com.nicoletfear.lib.units.AngularVelocityUnit;
import org.wpilib.system.RobotController;

/** Creates a simulation CANcoder for when we are simulating the robot. */
public final class SimCanCoder extends CanCoder {

    private final CanId motorId;
    private final SimulationManager simulationManager;
    private final CANcoderSimState absoluteEncoderSim;

    /**
     * Sets up the simulated CANcoder the same way a real CANcoder would be set up.
     *
     * @param builder the configuration for the CANcoder
     */
    public SimCanCoder(AbsoluteEncoderBuilder builder) {
        super(builder);
        motorId = builder.motorId();
        simulationManager = builder.simulationManager();
        absoluteEncoderSim = absoluteEncoder.getSimState();
    }

    /**
     * Updates the provided inputs with values from this CANcoder.
     *
     * <p>This method does not update the simulation of the associated motor, so it must be called after updating inputs
     * from that motor.
     *
     * @param inputs object to populate with the CANcoder's current inputs
     */
    @Override
    public void updateInputs(AbsoluteEncoderInputs inputs) {
        absoluteEncoderSim.setSupplyVoltage(RobotController.getBatteryVoltage());
        absoluteEncoderSim.setRawPosition(
                simulationManager.getSensorAngle(motorId).in(Rotations));
        absoluteEncoderSim.setVelocity(
                simulationManager.getSensorAngularVelocity(motorId).in(RotationsPerSecond));

        signals.refreshAll();
        inputs.connected = signals.isAllGood();
        inputs.position = AngleUnit.ofWpi(positionSignal.getValue());
        inputs.velocity = AngularVelocityUnit.ofWpi(velocitySignal.getValue());
    }
}
