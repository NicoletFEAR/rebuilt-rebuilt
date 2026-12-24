package com.nicoletfear.robot.subsystems.launcher;

import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;

import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.nicoletfear.lib.ToleranceConstants;
import com.nicoletfear.lib.device.motor.FeedforwardValues;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.module.AngularVelocityModule;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Mechanism;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.robot.subsystems.DeviceIds;
import org.littletonrobotics.junction.Logger;

/**
 * Launcher flywheels.
 *
 * <p>A leader motor drives the flywheels; one or follower motor is configured to follow it. Each state maps to either
 * zero voltage, the idle velocity, or a commanded launch velocity.
 */
final class Flywheels extends Mechanism<Flywheels.FlywheelState, AngularVelocityModule> {

    /**
     * Creates the flywheels.
     *
     * @param simulationManager shared simulation manager
     */
    Flywheels(SimulationManager simulationManager) {
        String name = "Launcher/Flywheels";
        super(
                name,
                FlywheelState.OFF,
                new AngularVelocityModule(
                        name,
                        new MotorBuilder(
                                        DeviceIds.LEFT_LAUNCHER,
                                        simulationManager,
                                        FlywheelConstants.FEEDFORWARD_VALUES)
                                .withSensorToMechanismRatio(FlywheelConstants.SENSOR_TO_MECHANISM_RATIO),
                        new MotorBuilder(
                                        DeviceIds.LEFT_LAUNCHER,
                                        simulationManager,
                                        FlywheelConstants.FEEDFORWARD_VALUES)
                                .withSensorToMechanismRatio(FlywheelConstants.SENSOR_TO_MECHANISM_RATIO)
                                .withAlignment(MotorAlignmentValue.Opposed)));
    }

    /** States of the flywheels. */
    static sealed interface FlywheelState extends State
            permits FlywheelState.Off, FlywheelState.Idle, FlywheelState.Launch, FlywheelState.Tune {
        /** Flywheels are off (zero voltage). */
        static record Off() implements FlywheelState {}

        /** Flywheels are spinning at the idle velocity. */
        static record Idle() implements FlywheelState {}

        /** Flywheels are commanded to a launch velocity. */
        static record Launch(AngularVelocity velocity) implements FlywheelState {}

        /** Flywheels spin at a proportion of their maximum velocity, for tuning purposes. */
        static record Tune(double velocity) implements FlywheelState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();

        /** Shared constant for the {@link Idle} record to avoid unnecessary allocations. */
        static final Idle IDLE = new Idle();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        super.execute();

        switch (state) {
            case FlywheelState.Off() -> module.off();
            case FlywheelState.Idle() -> module.setVelocitySetpoint(FlywheelConstants.IDLE_VELOCITY);
            case FlywheelState.Launch(AngularVelocity velocity) -> module.setDynamicVelocity(velocity);
            case FlywheelState.Tune(double velocity) ->
                module.setDynamicVelocity(FlywheelConstants.MAX_VELOCITY.times(velocity));
        }
    }

    /** Logs any desired outputs from the flywheels. */
    @Override
    protected void logOutputs() {
        Logger.recordOutput(name + "/At Launch Velocity", atLaunchVelocity());
        super.logOutputs();
    }

    /**
     * Returns whether the flywheels are in the {@link FlywheelState.Launch} state and the measured velocity is within
     * the launch tolerance of the commanded velocity.
     *
     * <p>The tolerance is the commanded velocity times
     * {@link ToleranceConstants#VELOCITY_SETPOINT_TOLERANCE_MULTIPLIER}.
     */
    boolean atLaunchVelocity() {
        return switch (state) {
            case FlywheelState.Launch(AngularVelocity velocity) ->
                velocity.equal(
                        module.getVelocity(),
                        velocity.times(ToleranceConstants.VELOCITY_SETPOINT_TOLERANCE_MULTIPLIER));
            default -> false;
        };
    }

    /** Constants for the launcher flywheels. */
    private static final class FlywheelConstants {

        /** Feedforward and feedback gains for the flywheel motors. */
        private static final FeedforwardValues FEEDFORWARD_VALUES =
                new FeedforwardValues().withP(2.0).withV(0.1);

        /** Sensor-to-mechanism ratio for the flywheels. */
        private static final double SENSOR_TO_MECHANISM_RATIO = 0.8;

        /** Maximum velocity at which the flywheels can spin. */
        private static final AngularVelocity MAX_VELOCITY = RotationsPerSecond.of(120);

        /** Velocity commanded in the {@link FlywheelState#IDLE} state. */
        private static final AngularVelocity IDLE_VELOCITY = RotationsPerSecond.of(50);

        private FlywheelConstants() {
            throw new UnsupportedOperationException(
                    "FlywheelConstants is a constants class and should not be instantiated.");
        }
    }
}
