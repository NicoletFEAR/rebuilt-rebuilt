package com.nicoletfear.robot.subsystems.drivebase;

import static com.nicoletfear.lib.units.DistanceUnit.Meters;
import static com.nicoletfear.lib.units.VelocityUnit.MetersPerSecond;

import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.system.Subsystem;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngleUnit;
import com.nicoletfear.robot.subsystems.drivebase.DriveMotor.DriveMotorState;
import com.nicoletfear.robot.subsystems.drivebase.TurnMotor.TurnMotorState;
import org.wpilib.math.geometry.Rotation2d;
import org.wpilib.math.kinematics.SwerveModulePosition;
import org.wpilib.math.kinematics.SwerveModuleVelocity;

/**
 * One swerve module: a drive motor and a turn (azimuth) motor with an absolute encoder.
 *
 * <p>In the {@link SwerveModuleState.Drive} state, the commanded module velocity is optimized against the current turn
 * angle (including cosine scaling) before being applied to the drive and turn motors.
 */
final class SwerveModule extends Subsystem<SwerveModule.SwerveModuleState> {
    private final DriveMotor drive;
    private final TurnMotor turn;

    /**
     * Creates the swerve module.
     *
     * @param name which swerve module this is
     * @param simulationManager shared simulation manager
     */
    SwerveModule(SwerveModuleName name, SimulationManager simulationManager) {
        DriveMotor drive = new DriveMotor(name, simulationManager);
        TurnMotor turn = new TurnMotor(name, simulationManager);
        super("Drivebase/" + name, SwerveModuleState.OFF, drive, turn);
        this.drive = drive;
        this.turn = turn;
    }

    /** States of the swerve module. */
    static sealed interface SwerveModuleState extends State
            permits SwerveModuleState.Off, SwerveModuleState.Drive, SwerveModuleState.Tune {
        /** Module is off; both motors receive zero voltage. */
        static record Off() implements SwerveModuleState {}

        /** Module is commanded to the given kinematic module velocity. */
        static record Drive(SwerveModuleVelocity state) implements SwerveModuleState {}

        /** Spins drive at requested velocity proportion and turns to requested angle for tuning purposes. */
        static record Tune(double driveVelocity, Angle turnAngle) implements SwerveModuleState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();
    }

    /**
     * Chooses the state for the drive and turn motors.
     *
     * <p>In the {@link SwerveModuleState.Drive} state, the commanded velocity is optimized and cosine-scaled against
     * the current turn angle before being sent to the motors.
     *
     * <p>In the {@link SwerveModuleState.Tune} state, the requested velocity and angle are simply sent to the motors.
     */
    @Override
    protected void applyState() {
        switch (state) {
            case SwerveModuleState.Off() -> {
                drive.setState(DriveMotorState.OFF);
                turn.setState(TurnMotorState.OFF);
            }

            case SwerveModuleState.Drive(SwerveModuleVelocity state) -> {
                Rotation2d currentRotation = turn.getRotation();
                state = state.optimize(currentRotation).cosineScale(currentRotation);
                drive.setState(new DriveMotorState.Drive(MetersPerSecond.of(state.velocity)));
                turn.setState(new TurnMotorState.Turn(AngleUnit.ofRotation(state.angle)));
            }

            case SwerveModuleState.Tune(double driveVelocity, Angle turnAngle) -> {
                drive.setState(new DriveMotorState.Tune(driveVelocity));
                turn.setState(new TurnMotorState.Turn(turnAngle));
            }
        }
    }

    /** Returns the module's position (drive distance and turn angle). */
    SwerveModulePosition getPosition() {
        return new SwerveModulePosition(drive.getPosition().in(Meters), turn.getRotation());
    }

    /** Returns the module's state (drive velocity and turn angle). */
    SwerveModuleVelocity getState() {
        return new SwerveModuleVelocity(drive.getVelocity().in(MetersPerSecond), turn.getRotation());
    }
}
