package com.nicoletfear.robot.subsystems.drivebase;

import static com.nicoletfear.lib.units.DistanceUnit.Meters;
import static com.nicoletfear.lib.units.VelocityUnit.MetersPerSecond;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.ctre.phoenix6.signals.NeutralModeValue;
import com.nicoletfear.lib.module.velocity.LinearVelocityModule;
import com.nicoletfear.lib.motor.FeedforwardValues;
import com.nicoletfear.lib.motor.MotorConfig;
import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.system.StateMachine;
import com.nicoletfear.lib.units.Distance;
import com.nicoletfear.lib.units.Velocity;
import com.nicoletfear.robot.subsystems.drivebase.Drivebase.DrivebaseConstants;

/**
 * Drive motor component of a swerve module.
 *
 * <p>Wraps a {@link LinearVelocityModule} in a state machine that either holds zero voltage or commands a linear
 * velocity setpoint.
 */
final class DriveMotor extends StateMachine<DriveMotor.DriveMotorState> {
    private final LinearVelocityModule module;

    /**
     * Creates the drive motor component.
     *
     * @param name which swerve module this drive motor is associated with
     */
    DriveMotor(SwerveModuleName name) {
        super("Drivebase/" + name + "/Drive", DriveMotorState.OFF);
        module = new LinearVelocityModule(
                this.name,
                MotorIO.buildMotor(new MotorConfig(
                        name.drive(),
                        DriveMotorConstants.SENSOR_TO_MECHANISM_RATIO,
                        NeutralModeValue.Brake,
                        DriveMotorConstants.FEEDFORWARD_VALUES)));
    }

    /** States of the drive motor. */
    static sealed interface DriveMotorState extends State
            permits DriveMotorState.Off, DriveMotorState.Drive, DriveMotorState.Tune {
        /** Drive motor is off (zero voltage). */
        static record Off() implements DriveMotorState {}

        /** Drive motor is commanded to a linear velocity setpoint. */
        static record Drive(Velocity velocity) implements DriveMotorState {}

        /** Drive motor runs at the given proportion of its maximum velocity, for tuning purposes. */
        static record Tune(double velocity) implements DriveMotorState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();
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
            case DriveMotorState.Off() -> module.setVoltage(Volts.of(0.0));
            case DriveMotorState.Drive(Velocity velocity) -> module.setDynamicVelocity(velocity);
            case DriveMotorState.Tune(double velocity) ->
                module.setDynamicVelocity(DriveMotorConstants.MAX_VELOCITY.times(velocity));
        }
    }

    /** Logs any desired outputs from the drive motor. */
    @Override
    protected void logOutputs() {
        logState();
        module.log();
    }

    /** Returns the current position of the drive mechanism. */
    Distance getPosition() {
        return module.getPosition();
    }

    /** Returns the current linear velocity of the drive mechanism. */
    Velocity getVelocity() {
        return module.getVelocity();
    }

    /** Constants for the swerve module drive motors. */
    static final class DriveMotorConstants {
        /** Sensor-to-mechanism ratio for the drive motors. */
        private static final double SENSOR_TO_MECHANISM_RATIO =
                425.0 / 63.0 / DrivebaseConstants.WHEEL_RADIUS.in(Meters);

        /** Feedforward and feedback gains for the drive motors. */
        private static final FeedforwardValues FEEDFORWARD_VALUES = new FeedforwardValues(0.0, 0.0, 0.0, 0.0, 2.5, 0.0);

        /** Maximum translational speed of the drive base. */
        static final Velocity MAX_VELOCITY = MetersPerSecond.of(4.8);

        private DriveMotorConstants() {
            /* Keep this constructor empty. */
        }
    }
}
