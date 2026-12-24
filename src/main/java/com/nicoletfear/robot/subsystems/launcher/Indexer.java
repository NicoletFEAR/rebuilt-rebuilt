package com.nicoletfear.robot.subsystems.launcher;

import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;

import com.nicoletfear.lib.device.motor.FeedforwardValues;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.module.AngularVelocityModule;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Mechanism;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.robot.subsystems.DeviceIds;

/**
 * Launcher indexer that feeds game pieces into the flywheels.
 *
 * <p>The indexer is driven by an {@link AngularVelocityModule}; each state maps to either zero voltage or a velocity
 * setpoint defined in {@link IndexerConstants}.
 */
final class Indexer extends Mechanism<Indexer.IndexerState, AngularVelocityModule> {

    /**
     * Creates the indexer.
     * 
     * @param simulationManager shared simulation manager
     */
    Indexer(SimulationManager simulationManager) {
        String name = "Launcher/Indexer";
        super(
                name,
                IndexerState.OFF,
                new AngularVelocityModule(
                        name,
                        new MotorBuilder(DeviceIds.INDEXER, simulationManager, IndexerConstants.FEEDFORWARD_VALUES)
                                .withSensorToMechanismRatio(IndexerConstants.SENSOR_TO_MECHANISM_RATIO)));
    }

    /** States of the indexer. */
    static sealed interface IndexerState extends State
            permits IndexerState.Off, IndexerState.Index, IndexerState.Extake, IndexerState.Tune {
        /** Indexer is off. */
        static record Off() implements IndexerState {}

        /** Indexer is sending balls up to the launcher. */
        static record Index() implements IndexerState {}

        /** Indexer is sending balls back to the intake to be extaked. */
        static record Extake() implements IndexerState {}

        /** Indexer runs at given velocity (as a proportion of maximum velocity), for tuning purposes. */
        static record Tune(double velocity) implements IndexerState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();

        /** Shared constant for the {@link Index} record to avoid unnecessary allocations. */
        static final Index INDEX = new Index();

        /** Shared constant for the {@link Extake} record to avoid unnecessary allocations. */
        static final Extake EXTAKE = new Extake();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        super.execute();

        switch (state) {
            case IndexerState.Off() -> module.off();
            case IndexerState.Index() -> module.setVelocitySetpoint(IndexerConstants.INDEX_VELOCITY);
            case IndexerState.Extake() -> module.setVelocitySetpoint(IndexerConstants.EXTAKE_VELOCITY);
            case IndexerState.Tune(double velocity) ->
                module.setDynamicVelocity(IndexerConstants.MAX_VELOCITY.times(velocity));
        }
    }

    /** Constants for the indexer. */
    private static final class IndexerConstants {

        /** Feedforward and feedback gains for the indexer motor. */
        private static final FeedforwardValues FEEDFORWARD_VALUES =
                new FeedforwardValues().withP(1.0).withV(0.12);

        /** Sensor-to-mechanism ratio for the indexer. */
        private static final double SENSOR_TO_MECHANISM_RATIO = 1.0;

        /** Maximum velocity at which the indexer can run. */
        private static final AngularVelocity MAX_VELOCITY = RotationsPerSecond.of(100.0);

        /** Velocity commanded in the {@link IndexerState#INDEX} state. */
        private static final AngularVelocity INDEX_VELOCITY = RotationsPerSecond.of(50.0);

        /** Velocity commanded in the {@link IndexerState#EXTAKE} state. */
        private static final AngularVelocity EXTAKE_VELOCITY = RotationsPerSecond.of(-50.0);

        private IndexerConstants() {
            throw new UnsupportedOperationException(
                    "IndexerConstants is a constants class and should not be instantiated.");
        }
    }
}
