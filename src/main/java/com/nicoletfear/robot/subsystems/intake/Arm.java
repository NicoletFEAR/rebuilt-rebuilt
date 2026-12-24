package com.nicoletfear.robot.subsystems.intake;

import static com.nicoletfear.lib.units.DistanceUnit.Meters;

import com.nicoletfear.lib.device.motor.FeedforwardValues;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.module.LinearPositionModule;
import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Mechanism;
import com.nicoletfear.lib.system.State;
import com.nicoletfear.lib.units.Distance;
import com.nicoletfear.robot.subsystems.DeviceIds;

/**
 * Intake arm that extends and retracts the intake.
 *
 * <p>The arm is a linear mechanism whose position is commanded with a position setpoint; see {@link #execute()} for the
 * positions commanded by each state.
 */
final class Arm extends Mechanism<Arm.ArmState, LinearPositionModule> {
    /**
     * Creates the arm.
     * 
     * @param simulationManager shared simulation manager
     */
    Arm(SimulationManager simulationManager) {
        String name = "Intake/Arm";
        super(
                name,
                ArmState.RETRACT,
                new LinearPositionModule(
                        name,
                        new MotorBuilder(DeviceIds.INTAKE_ARM, simulationManager, ArmConstants.FEEDFORWARD_VALUES)
                                .withSensorToMechanismRatio(ArmConstants.SENSOR_TO_MECHANISM_RATIO)
                                .withRadianToMeterRatio(ArmConstants.RADIAN_TO_METER_RATIO)));
    }

    /** States of the arm. */
    static sealed interface ArmState extends State permits ArmState.Retract, ArmState.Deploy, ArmState.Tune {
        /** Pull the intake back into the robot. */
        static record Retract() implements ArmState {}

        /** Send the intake out to pick up balls. */
        static record Deploy() implements ArmState {}

        /** Set the intake to the given distance, for tuning purposes. */
        static record Tune(Distance distance) implements ArmState {}

        /** Shared constant for the {@link Retract} record to avoid unnecessary allocations. */
        static final Retract RETRACT = new Retract();

        /** Shared constant for the {@link Deploy} record to avoid unnecessary allocations. */
        static final Deploy DEPLOY = new Deploy();
    }

    /** Applies the behavior for the current state. */
    @Override
    protected void execute() {
        super.execute();

        switch (state) {
            case ArmState.Retract() -> module.setPositionSetpoint(Distance.ZERO);
            case ArmState.Deploy() -> module.setPositionSetpoint(ArmConstants.DEPLOY_DISTANCE);
            case ArmState.Tune(Distance distance) -> module.setDynamicPosition(distance);
        }
    }

    /** Constants for the intake arm. */
    private static final class ArmConstants {

        /** Feedforward and feedback gains for the arm motor. */
        private static final FeedforwardValues FEEDFORWARD_VALUES =
                new FeedforwardValues().withP(25.0).withD(0.15);

        /** Sensor-to-mechanism ratio for the arm. */
        private static final double SENSOR_TO_MECHANISM_RATIO = 20.0 / 3.0;

        /** Ratio of radians of rotation of the motor to meters extended of the arm. */
        private static final double RADIAN_TO_METER_RATIO = 2.0;

        /** Extension of the deployed arm position. */
        private static final Distance DEPLOY_DISTANCE = Meters.of(0.2);

        private ArmConstants() {
            throw new UnsupportedOperationException(
                    "ArmConstants is a constants class and should not be instantiated.");
        }
    }
}
