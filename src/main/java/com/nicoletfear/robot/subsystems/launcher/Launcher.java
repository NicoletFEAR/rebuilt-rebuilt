package com.nicoletfear.robot.subsystems.launcher;

import com.nicoletfear.lib.statemachine.State;
import com.nicoletfear.lib.statemachine.StateMachine;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.robot.subsystems.launcher.Flywheels.FlywheelState;
import com.nicoletfear.robot.subsystems.launcher.Hood.HoodState;
import com.nicoletfear.robot.subsystems.launcher.Indexer.IndexerState;

/**
 * Launcher subsystem: two flywheel motors, a hood, and an indexer.
 *
 * <p>Each launcher state maps to a set of flywheel, hood, and indexer states; see {@link #execute()} for the current
 * mapping. The right flywheel motor is configured as a follower of the left flywheel motor (with the alignment taken
 * from the follower's configuration).
 */
public final class Launcher extends StateMachine<Launcher.LauncherState> {
    private final Flywheels flywheels = new Flywheels();
    private final Hood hood = new Hood();
    private final Indexer indexer = new Indexer();

    /** Creates the launcher. */
    public Launcher() {
        super("Launcher", LauncherState.OFF);
    }

    /** States of the launcher. */
    public static sealed interface LauncherState extends State
            permits LauncherState.Off,
                    LauncherState.Idle,
                    LauncherState.Launch,
                    LauncherState.Extake,
                    LauncherState.Tune,
                    TransitionalLauncherState {

        /** Launcher is off; flywheels, hood, and indexer receive zero voltage. */
        static record Off() implements LauncherState {}

        /** Flywheels are spinning at the idle velocity; hood and indexer are off. */
        static record Idle() implements LauncherState {}

        /** Flywheels and hood are set up to launch, and the indexer feeds game pieces. */
        static record Launch(AngularVelocity flywheelVelocity, Angle hoodAngle) implements LauncherState {}

        /** Flywheels idle, the hood is off, and the indexer runs in reverse. */
        static record Extake() implements LauncherState {}

        /**
         * Sets flywheels and indexer to the given velocities (as a proportion of their maximum velocities) and sets the
         * hood to the given angle, for tuning purposes.
         */
        static record Tune(double flywheelVelocity, Angle hoodPosition, double indexerVelocity)
                implements LauncherState {}

        /** Shared constant for the {@link Off} record to avoid unnecessary allocations. */
        static final Off OFF = new Off();

        /** Shared constant for the {@link Idle} record to avoid unnecessary allocations. */
        static final Idle IDLE = new Idle();

        /** Shared constant for the {@link Extake} record to avoid unnecessary allocations. */
        static final Extake EXTAKE = new Extake();
    }

    /** Internal transitional states of the launcher. */
    private static sealed interface TransitionalLauncherState extends LauncherState
            permits TransitionalLauncherState.SpinUp {
        /** Flywheels and hood are set to launch, and the indexer waits for them to be ready. */
        static record SpinUp(AngularVelocity flywheelVelocity, Angle hoodAngle) implements TransitionalLauncherState {}
    }

    /** Updates the inputs from the devices associated with the launcher. */
    public void updateInputs() {
        flywheels.updateInputs();
        hood.updateInputs();
        indexer.updateInputs();
    }

    /** Determines actual launcher state, then sets the states of the flywheels, hood, and indexer. */
    public void applyState() {
        if (state instanceof LauncherState.Launch(AngularVelocity flywheelVelocity, Angle hoodAngle)
                && !isReadyToLaunch()) {
            state = new TransitionalLauncherState.SpinUp(flywheelVelocity, hoodAngle);
        }

        switch (state) {
            case LauncherState.Off() -> {
                flywheels.setState(FlywheelState.OFF);
                hood.setState(HoodState.OFF);
                indexer.setState(IndexerState.OFF);
            }

            case LauncherState.Idle() -> {
                flywheels.setState(FlywheelState.IDLE);
                hood.setState(HoodState.OFF);
                indexer.setState(IndexerState.OFF);
            }

            case LauncherState.Launch(AngularVelocity flywheelVelocity, Angle hoodAngle) -> {
                flywheels.setState(new FlywheelState.Launch(flywheelVelocity));
                hood.setState(new HoodState.HoldPosition(hoodAngle));
                indexer.setState(IndexerState.INDEX);
            }

            case LauncherState.Extake() -> {
                flywheels.setState(FlywheelState.IDLE);
                hood.setState(HoodState.OFF);
                indexer.setState(IndexerState.EXTAKE);
            }

            case LauncherState.Tune(double flywheelVelocity, Angle hoodAngle, double indexerVelocity) -> {
                flywheels.setState(new FlywheelState.Tune(flywheelVelocity));
                hood.setState(new HoodState.HoldPosition(hoodAngle));
                indexer.setState(new IndexerState.Tune(indexerVelocity));
            }

            case TransitionalLauncherState.SpinUp(AngularVelocity flywheelVelocity, Angle hoodAngle) -> {
                flywheels.setState(new FlywheelState.Launch(flywheelVelocity));
                hood.setState(new HoodState.HoldPosition(hoodAngle));
                indexer.setState(IndexerState.OFF);
            }
        }
    }

    /** Applies the current state to the flywheels, hood, and indexer. */
    public void execute() {
        flywheels.execute();
        hood.execute();
        indexer.execute();
    }

    /** Logs any desired outputs from the launcher. */
    public void logOutputs() {
        logState();
        flywheels.logOutputs();
        hood.logOutputs();
        indexer.logOutputs();
    }

    /** Returns whether the flywheels are at the launch velocity and the hood is at the launch position. */
    private boolean isReadyToLaunch() {
        return flywheels.isAtLaunchVelocity() && hood.isAtLaunchPosition();
    }
}
