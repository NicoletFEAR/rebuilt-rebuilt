package com.nicoletfear.robot.subsystems.intake;

import com.nicoletfear.lib.statemachine.State;
import com.nicoletfear.lib.statemachine.StateMachine;
import com.nicoletfear.lib.units.Distance;
import com.nicoletfear.robot.subsystems.intake.Arm.ArmState;
import com.nicoletfear.robot.subsystems.intake.Wheels.WheelState;

/**
 * Intake subsystem: an extendable arm carrying intake wheels.
 *
 * <p>Each intake state maps to a set of arm and wheel states; see {@link #applyState()} for the current mapping.
 */
public final class Intake extends StateMachine<Intake.IntakeState> {
    private final Arm arm = new Arm();
    private final Wheels wheels = new Wheels();

    /** Creates the intake. */
    public Intake() {
        super("Intake", IntakeState.RETRACT);
    }

    /** States of the intake. */
    public static sealed interface IntakeState extends State
            permits IntakeState.Retract, IntakeState.Deploy, IntakeState.Jostle, IntakeState.Extake, IntakeState.Tune {
        /** Arm is in and wheels are off. */
        static record Retract() implements IntakeState {}

        /** Intaking; arm is out and wheels are intaking. */
        static record Deploy() implements IntakeState {}

        /** Jostling balls to launch better; arm is in and wheels are jostling. */
        static record Jostle() implements IntakeState {}

        /** Extaking; arm is out and wheels are extaking. */
        static record Extake() implements IntakeState {}

        /**
         * Arm moves to the given distance and wheels spin at the given velocity (as a proportion of maximum velocity)
         * for tuning purposes.
         */
        static record Tune(Distance armDistance, double wheelVelocity) implements IntakeState {}

        /** Shared constant for the {@link Deploy} record to avoid unnecessary allocations. */
        static final Deploy DEPLOY = new Deploy();

        /** Shared constant for the {@link Retract} record to avoid unnecessary allocations. */
        static final Retract RETRACT = new Retract();

        /** Shared constant for the {@link Jostle} record to avoid unnecessary allocations. */
        static final Jostle JOSTLE = new Jostle();

        /** Shared constant for the {@link Extake} record to avoid unnecessary allocations. */
        static final Extake EXTAKE = new Extake();
    }

    /** Updates the inputs from the motors. */
    public void updateInputs() {
        arm.updateInputs();
        wheels.updateInputs();
    }

    /** Sets the arm and wheels to the correct state based on the entire intake state. */
    public void applyState() {
        switch (state) {
            case IntakeState.Deploy() -> {
                arm.setState(ArmState.DEPLOY);
                wheels.setState(WheelState.INTAKE);
            }

            case IntakeState.Retract() -> {
                arm.setState(ArmState.RETRACT);
                wheels.setState(WheelState.OFF);
            }

            case IntakeState.Jostle() -> {
                arm.setState(ArmState.RETRACT);
                wheels.setState(WheelState.JOSTLE);
            }

            case IntakeState.Extake() -> {
                arm.setState(ArmState.DEPLOY);
                wheels.setState(WheelState.EXTAKE);
            }

            case IntakeState.Tune(Distance armDistance, double wheelVelocity) -> {
                arm.setState(new ArmState.Tune(armDistance));
                wheels.setState(new WheelState.Tune(wheelVelocity));
            }
        }
    }

    /** Applies the arm and wheel behavior for the current state. */
    public void execute() {
        arm.execute();
        wheels.execute();
    }

    /** Logs any desired outputs from the intake. */
    public void logOutputs() {
        logState();
        arm.logOutputs();
        wheels.logOutputs();
    }
}
