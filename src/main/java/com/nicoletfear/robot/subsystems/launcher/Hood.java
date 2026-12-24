package com.nicoletfear.robot.subsystems.launcher;

import static com.nicoletfear.lib.units.AngleUnit.Rotations;

import com.nicoletfear.lib.ToleranceConstants;
import com.nicoletfear.lib.device.motor.FeedforwardValues;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderBuilder;
import com.nicoletfear.lib.module.AngularPositionModule;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Mechanism;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.robot.subsystems.DeviceIds;
import org.littletonrobotics.junction.Logger;

/**
 * Launcher hood that adjusts the launch angle.
 *
 * <p>The hood angle is controlled by an angular position module whose feedback comes from an absolute encoder (falling
 * back to the motor's relative position when the encoder is disconnected).
 */
final class Hood extends Mechanism<Hood.HoodState, AngularPositionModule> {

    /**
     * Creates the hood.
     *
     * @param simulationManager shared simulation manager
     */
    Hood(SimulationManager simulationManager) {
        String name = "Launcher/Hood";
        super(
                name,
                HoodState.OFF,
                new AngularPositionModule(
                        name,
                        new MotorBuilder(DeviceIds.HOOD, simulationManager, HoodConstants.FEEDFORWARD_VALUES)
                                .withSensorToMechanismRatio(HoodConstants.SENSOR_TO_MECHANISM_RATIO),
                        new AbsoluteEncoderBuilder(
                                DeviceIds.HOOD_ENCODER, simulationManager, HoodConstants.HOOD_OFFSET, DeviceIds.HOOD)));
    }

    /** States of the hood. */
    static sealed interface HoodState extends State permits HoodState.Off, HoodState.HoldPosition {
        /** Hood is off (zero voltage). */
        static record Off() implements HoodState {}

        /** Hood is commanded to hold the given angle. */
        static record HoldPosition(Angle position) implements HoodState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        super.execute();

        switch (state) {
            case HoodState.Off() -> module.off();
            case HoodState.HoldPosition(Angle position) -> module.setDynamicPosition(position);
        }
    }

    /** Logs any desired outputs from the launcher. */
    @Override
    protected void logOutputs() {
        Logger.recordOutput(name + "/At Launch Position", atLaunchPosition());
        super.logOutputs();
    }

    /**
     * Returns whether the hood is in the {@link HoodState.HoldPosition} state and the measured angle is within
     * {@link ToleranceConstants#ANGULAR_POSITION_SETPOINT_TOLERANCE} of the commanded angle.
     */
    boolean atLaunchPosition() {
        return switch (state) {
            case HoodState.HoldPosition(Angle position) ->
                position.equal(module.getPosition(), ToleranceConstants.ANGULAR_POSITION_SETPOINT_TOLERANCE);
            default -> false;
        };
    }

    /** Constants for the hood. */
    private static final class HoodConstants {

        /** Absolute encoder offset for the hood, in rotations. */
        private static final Angle HOOD_OFFSET = Rotations.of(-0.25439453125);

        /** Feedforward and feedback gains for the hood motor. */
        private static final FeedforwardValues FEEDFORWARD_VALUES = new FeedforwardValues().withP(6.0);

        /** Sensor-to-mechanism ratio for the hood. */
        private static final double SENSOR_TO_MECHANISM_RATIO = 30.0;

        private HoodConstants() {
            throw new UnsupportedOperationException(
                    "HoodConstants is a constants class and should not be instantiated.");
        }
    }
}
