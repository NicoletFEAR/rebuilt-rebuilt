package com.nicoletfear.robot.subsystems.intake;

import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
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
 * Intake wheels.
 *
 * <p>The wheels are driven by an {@link AngularVelocityModule}; each state maps to either zero voltage or a velocity
 * setpoint defined in {@link WheelConstants}.
 */
final class Wheels extends StateMachine<Wheels.WheelState> {
    private final AngularVelocityModule module;

    /** Creates the wheels. */
    Wheels() {
        super("Intake/Wheels", WheelState.OFF);
        module = new AngularVelocityModule(
                name,
                MotorIO.buildMotor(new MotorConfig(
                        DeviceIds.INTAKE_WHEELS,
                        WheelConstants.ROTOR_TO_MECHANISM_RATIO,
                        WheelConstants.FEEDFORWARD_VALUES)));
    }

    /** States of the wheels. */
    static sealed interface WheelState extends State
            permits WheelState.Off, WheelState.Jostle, WheelState.Intake, WheelState.Extake, WheelState.Tune {
        /** Wheels are off. */
        static record Off() implements WheelState {}

        /** Wheels are going at the right speed to jostle the balls while launching. */
        static record Jostle() implements WheelState {}

        /** Wheels are spinning to intake balls. */
        static record Intake() implements WheelState {}

        /** Wheels are spinning to extake balls. */
        static record Extake() implements WheelState {}

        /** Wheels spin at the given velocity (as a proportion of maximum velocity) for tuning purposes. */
        static record Tune(double velocity) implements WheelState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();

        /** Shared constant for the {@link Jostle} record to avoid unnecessary allocations. */
        static final Jostle JOSTLE = new Jostle();

        /** Shared constant for the {@link Intake} record to avoid unnecessary allocations. */
        static final Intake INTAKE = new Intake();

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
            case WheelState.Off() -> module.setVoltage(Volts.of(0.0));
            case WheelState.Jostle() -> module.setVelocitySetpoint(WheelConstants.JOSTLE_VELOCITY);
            case WheelState.Intake() -> module.setVelocitySetpoint(WheelConstants.INTAKE_VELOCITY);
            case WheelState.Extake() -> module.setVelocitySetpoint(WheelConstants.EXTAKE_VELOCITY);
            case WheelState.Tune(double velocity) ->
                module.setDynamicVelocity(WheelConstants.MAX_VELOCITY.times(velocity));
        }
    }

    /** Logs any desired outputs from the wheels. */
    @Override
    protected void logOutputs() {
        logState();
        module.log();
    }

    /** Constants for the intake wheels. */
    private static final class WheelConstants {

        /** Feedforward and feedback gains for the wheel motor. */
        private static final FeedforwardValues FEEDFORWARD_VALUES = new FeedforwardValues(0.0, 0.0, 0.0, 0.0, 2.5, 0.0);

        /** Sensor-to-mechanism ratio for the wheels. */
        private static final double ROTOR_TO_MECHANISM_RATIO = 0.6;

        /** Maximum angular velocity of the wheels. */
        private static final AngularVelocity MAX_VELOCITY = RadiansPerSecond.of(Math.PI * 100.0);

        /** Velocity commanded in the {@link WheelState#JOSTLE} state. */
        private static final AngularVelocity JOSTLE_VELOCITY = RadiansPerSecond.of(Math.PI * 15.0);

        /** Velocity commanded in the {@link WheelState#INTAKE} state. */
        private static final AngularVelocity INTAKE_VELOCITY = RadiansPerSecond.of(Math.PI * 100.0);

        /** Velocity commanded in the {@link WheelState#EXTAKE} state. */
        private static final AngularVelocity EXTAKE_VELOCITY = RadiansPerSecond.of(Math.PI * -100.0);

        private WheelConstants() {
            /* Keep this constructor empty */
        }
    }
}
