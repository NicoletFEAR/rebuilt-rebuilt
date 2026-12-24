package com.nicoletfear.robot.subsystems;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;

import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.system.Subsystem;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.Distance;
import com.nicoletfear.robot.RobotState;
import com.nicoletfear.robot.subsystems.drivebase.DriveParameters;
import com.nicoletfear.robot.subsystems.drivebase.Drivebase;
import com.nicoletfear.robot.subsystems.drivebase.Drivebase.DrivebaseState;
import com.nicoletfear.robot.subsystems.intake.Intake;
import com.nicoletfear.robot.subsystems.intake.Intake.IntakeState;
import com.nicoletfear.robot.subsystems.launcher.Launcher;
import com.nicoletfear.robot.subsystems.launcher.Launcher.LauncherState;

/**
 * Top-level state machine that coordinates the drive, launcher, and intake subsystems.
 *
 * <p>Each superstructure state maps to a set of subsystem states; see {@link #applyState()} for the current mapping.
 * Subsystems are updated in the order drive, intake, launcher.
 */
public final class Superstructure extends Subsystem<Superstructure.SuperState> {
    private final Drivebase drivebase;
    private final Intake intake;
    private final Launcher launcher;

    /**
     * Creates the superstructure.
     *
     * @param robotState shared robot state
     * @param simulationManager shared simulation manager
     */
    public Superstructure(RobotState robotState, SimulationManager simulationManager) {
        Drivebase drivebase = new Drivebase(robotState, simulationManager);
        Intake intake = new Intake(simulationManager);
        Launcher launcher = new Launcher(simulationManager);
        super("Superstructure", SuperState.STOPPED, drivebase, intake, launcher);
        this.drivebase = drivebase;
        this.intake = intake;
        this.launcher = launcher;
    }

    /** States of the superstructure. */
    public sealed interface SuperState extends State
            permits SuperState.Stopped,
                    SuperState.Operate,
                    SuperState.Intake,
                    SuperState.Launch,
                    SuperState.LaunchAndIntake,
                    SuperState.Extake,
                    SuperState.Tune {

        /** Robot is disabled; drive and launcher are off, intake arm is deployed. */
        public record Stopped() implements SuperState {}

        /** Drive teleop with the intake deployed and the launcher idle. */
        public record Operate(DriveParameters driveParameters) implements SuperState {}

        /** Drive teleop with the intake running and the launcher idle. */
        public record Intake(DriveParameters driveParameters) implements SuperState {}

        /** Drive teleop and fire the launcher (spinning up first until ready). */
        public record Launch(DriveParameters driveParameters) implements SuperState {}

        /** Drive teleop, run the intake, and fire the launcher (spinning up first until ready). */
        public record LaunchAndIntake(DriveParameters driveParameters) implements SuperState {}

        /** Drive teleop and run the intake and launcher in reverse (extake). */
        public record Extake(DriveParameters driveParameters) implements SuperState {}

        /**
         * Drive every swerve module on the drivebase to the given velocity (as a proportion of maximum velocity) and
         * angle, set the velocity of the intake wheels and the distance at which the intake arm is deployed, set the
         * launcher flywheels and indexer velocities, and set the hood angle. Leave every other subsystem off.
         */
        public record Tune(
                double driveVelocity,
                Angle turnAngle,
                Distance intakeArmDistance,
                double intakeWheelVelocity,
                double launcherFlywheelVelocity,
                Angle launcherHoodAngle,
                double launcherIntakeVelocity)
                implements SuperState {}

        /** Shared constant for the {@link Stopped} record. */
        public static final Stopped STOPPED = new Stopped();
    }

    /** Chooses the state for the subsystems based on the superstructure state. */
    @Override
    protected void applyState() {
        switch (state) {
            case SuperState.Stopped() -> {
                drivebase.setState(DrivebaseState.OFF);
                intake.setState(IntakeState.RETRACT);
                launcher.setState(LauncherState.OFF);
            }

            case SuperState.Operate(DriveParameters driveParameters) -> {
                drivebase.setState(new DrivebaseState.Drive(driveParameters));
                intake.setState(IntakeState.RETRACT);
                launcher.setState(LauncherState.IDLE);
            }

            case SuperState.Intake(DriveParameters driveParameters) -> {
                drivebase.setState(new DrivebaseState.Drive(driveParameters));
                intake.setState(IntakeState.DEPLOY);
                launcher.setState(LauncherState.IDLE);
            }

            case SuperState.Launch(DriveParameters driveParameters) -> {
                drivebase.setState(new DrivebaseState.Drive(driveParameters));
                intake.setState(IntakeState.JOSTLE);
                // We use a hardcoded value of 600 rad/s launcher velocity and 2.5 rad hood angle
                // Soon I'll implement auto-aim so that these become dynamic
                launcher.setState(new LauncherState.Launch(RadiansPerSecond.of(600.0), Radians.of(2.5)));
            }

            case SuperState.LaunchAndIntake(DriveParameters driveParameters) -> {
                drivebase.setState(new DrivebaseState.Drive(driveParameters));
                intake.setState(IntakeState.DEPLOY);
                launcher.setState(new LauncherState.Launch(RadiansPerSecond.of(600.0), Radians.of(2.5)));
            }

            case SuperState.Extake(DriveParameters driveParameters) -> {
                drivebase.setState(new DrivebaseState.Drive(driveParameters));
                intake.setState(IntakeState.EXTAKE);
                launcher.setState(LauncherState.EXTAKE);
            }

            case SuperState.Tune(
                    double driveVelocity,
                    Angle turnAngle,
                    Distance intakeArmDistance,
                    double intakeWheelVelocity,
                    double launcherFlywheelVelocity,
                    Angle launcherHoodAngle,
                    double launcherIndexerVelocity) -> {
                drivebase.setState(new DrivebaseState.Tune(driveVelocity, turnAngle));
                intake.setState(new IntakeState.Tune(intakeArmDistance, intakeWheelVelocity));
                launcher.setState(
                        new LauncherState.Tune(launcherFlywheelVelocity, launcherHoodAngle, launcherIndexerVelocity));
            }
        }

        super.applyState();
    }
}
