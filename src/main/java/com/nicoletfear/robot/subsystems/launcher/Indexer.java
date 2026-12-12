package com.nicoletfear.robot.subsystems.launcher;

import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.nicoletfear.lib.module.velocity.AngularVelocityModule;
import com.nicoletfear.lib.motor.FeedforwardValues;
import com.nicoletfear.lib.motor.MotorConfig;
import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.system.StateMachine;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.robot.subsystems.DeviceIds;

/**
 * Launcher indexer that feeds game pieces into the flywheels.
 *
 * <p>The indexer is driven by an {@link AngularVelocityModule}; each state maps to either zero voltage or a velocity
 * setpoint defined in {@link IndexerConstants}.
 */
final class Indexer extends StateMachine<Indexer.IndexerState> {
    private final AngularVelocityModule module;

    /** Creates the indexer. */
    Indexer() {
        super("Launcher/Indexer", IndexerState.OFF);
        module = new AngularVelocityModule(
                name,
                MotorIO.buildMotor(new MotorConfig(
                        DeviceIds.INDEXER,
                        IndexerConstants.SENSOR_TO_MECHANISM_RATIO,
                        IndexerConstants.FEEDFORWARD_VALUES)));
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

    /** Updates the motor inputs. */
    @Override
    protected void updateInputs() {
        module.updateInputs();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        switch (state) {
            case IndexerState.Off() -> module.setVoltage(Volts.of(0.0));
            case IndexerState.Index() -> module.setVelocitySetpoint(IndexerConstants.INDEX_VELOCITY);
            case IndexerState.Extake() -> module.setVelocitySetpoint(IndexerConstants.EXTAKE_VELOCITY);
            case IndexerState.Tune(double velocity) ->
                module.setDynamicVelocity(IndexerConstants.MAX_VELOCITY.times(velocity));
        }
    }

    /** Logs any desired outputs from the indexer. */
    @Override
    protected void logOutputs() {
        logState();
        module.log();
    }

    /** Constants for the indexer. */
    private static final class IndexerConstants {

        /** Feedforward and feedback gains for the indexer motor. */
        private static final FeedforwardValues FEEDFORWARD_VALUES = new FeedforwardValues(0.0, 0.0, 0.0, 0.0, 2.5, 0.0);

        /** Sensor-to-mechanism ratio for the indexer. */
        private static final double SENSOR_TO_MECHANISM_RATIO = 1.0;

        /** Maximum velocity at which the indexer can run. */
        private static final AngularVelocity MAX_VELOCITY = RotationsPerSecond.of(100.0);

        /** Velocity commanded in the {@link IndexerState#INDEX} state. */
        private static final AngularVelocity INDEX_VELOCITY = RotationsPerSecond.of(50.0);

        /** Velocity commanded in the {@link IndexerState#EXTAKE} state. */
        private static final AngularVelocity EXTAKE_VELOCITY = RotationsPerSecond.of(-50.0);

        private IndexerConstants() {
            /* Keep this constructor empty */
        }
    }
}
