package com.nicoletfear.robot.subsystems.drivebase;

import static com.nicoletfear.lib.units.AngleUnit.Rotations;

import com.nicoletfear.lib.device.motor.FeedforwardValues;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderBuilder;
import com.nicoletfear.lib.module.AngularPositionModule;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Mechanism;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.units.Angle;
import java.util.HashMap;
import org.wpilib.math.geometry.Rotation2d;

/**
 * Turn (azimuth) motor component of a swerve module.
 *
 * <p>Wraps an {@link AngularPositionModule} in a state machine that either holds zero voltage or commands an angular
 * position setpoint. Position feedback comes from the absolute encoder when it is connected, falling back to the
 * motor's relative position otherwise.
 */
final class TurnMotor extends Mechanism<TurnMotor.TurnMotorState, AngularPositionModule> {
    /**
     * Creates the turn motor component.
     *
     * @param moduleName which swerve module this turn motor is associated with
     * @param simulationManager shared simulation manager
     */
    TurnMotor(SwerveModuleName moduleName, SimulationManager simulationManager) {
        String name = "Drivebase/" + moduleName + "/Turn";
        super(
                name,
                TurnMotorState.OFF,
                new AngularPositionModule(
                        name,
                        new MotorBuilder(moduleName.turn(), simulationManager, TurnMotorConstants.FEEDFORWARD_VALUES)
                                .withRotorToSensorRatio(TurnMotorConstants.ROTOR_TO_SENSOR_RATIO),
                        new AbsoluteEncoderBuilder(
                                moduleName.absEncoder(), simulationManager, moduleName.offset(), moduleName.turn())));
    }

    /** States of the turn motor. */
    static sealed interface TurnMotorState extends State permits TurnMotorState.Off, TurnMotorState.Turn {
        /** Turn motor is off (zero voltage). */
        static record Off() implements TurnMotorState {}

        /** Turn motor is commanded to an angular position setpoint. */
        static record Turn(Angle position) implements TurnMotorState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        super.execute();

        switch (state) {
            case TurnMotorState.Off() -> module.off();
            case TurnMotorState.Turn(Angle position) -> module.setDynamicPosition(position);
        }
    }

    /** Returns the current rotation of the turn mechanism. */
    Rotation2d getRotation() {
        return module.getRotation();
    }

    /** Constants for the swerve module turn motors. */
    static final class TurnMotorConstants {
        /** Rotor-to-sensor ratio for the turn motors. */
        private static final double ROTOR_TO_SENSOR_RATIO = 150.0 / 7.0;

        /** Feedforward and feedback gains for the turn motors. */
        private static final FeedforwardValues FEEDFORWARD_VALUES =
                new FeedforwardValues().withP(5.5).withD(0.01);

        /**
         * Absolute encoder offset for each turn mechanism. Use {@link SwerveModuleName#offset()} instead of referencing
         * this directly.
         */
        static final HashMap<SwerveModuleName, Angle> OFFSET = new HashMap<>();

        static {
            OFFSET.put(SwerveModuleName.FRONT_LEFT, Rotations.of(-0.8896484375));
            OFFSET.put(SwerveModuleName.FRONT_RIGHT, Rotations.of(-0.09716796875));
            OFFSET.put(SwerveModuleName.BACK_LEFT, Rotations.of(-0.721923828125));
            OFFSET.put(SwerveModuleName.BACK_RIGHT, Rotations.of(-0.37841796875));
        }

        private TurnMotorConstants() {
            throw new UnsupportedOperationException(
                    "TurnMotorConstants is a constants class and should not be instantiated.");
        }
    }
}
