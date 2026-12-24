package com.nicoletfear.lib.device.motor;

import static com.nicoletfear.lib.units.AngularAccelerationUnit.RotationsPerSecondSquared;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;

import com.ctre.phoenix6.configs.FeedbackConfigs;
import com.ctre.phoenix6.configs.MotionMagicConfigs;
import com.ctre.phoenix6.configs.MotorOutputConfigs;
import com.ctre.phoenix6.configs.TalonFXConfiguration;
import com.ctre.phoenix6.signals.FeedbackSensorSourceValue;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.ctre.phoenix6.signals.NeutralModeValue;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.simulation.SimulationManager;
import org.jspecify.annotations.Nullable;
import org.wpilib.framework.RobotBase;

/**
 * Stores the configuration values used to configure a motor.
 *
 * <p>This record contains the motor's CAN ID, neutral mode, sensor-to-mechanism ratio, rotor-to-sensor ratio, feedback
 * and feedforward gains, and optional follower alignment. The configuration can be converted into a CTRE Phoenix 6
 * {@link TalonFXConfiguration} using {@link #getTalonFXConfiguration()}.
 *
 * @param id CAN ID and CAN bus of the motor
 * @param simulationManager simulation manager to use
 * @param sensorToMechanismRatio number of radians of sensor rotation associated with 1 radian of mechanism rotation or
 *     1 meter of mechanism movement
 * @param rotorToSensorRatio number of radians of rotor rotation associated with 1 radian of sensor rotation
 * @param radianToMeterRatio number of radians of mechanism rotation associated with 1 meter of movement; for linear
 *     modules
 * @param neutralMode neutral behavior of the motor when no output is applied
 * @param feedforwardValues PID and feedforward gains for the motor
 * @param alignment optional alignment used when configuring the motor as a follower
 */
public record MotorBuilder(
        CanId id,
        SimulationManager simulationManager,
        double sensorToMechanismRatio,
        double rotorToSensorRatio,
        double radianToMeterRatio,
        NeutralModeValue neutralMode,
        FeedforwardValues feedforwardValues,
        @Nullable MotorAlignmentValue alignment,
        @Nullable CanId remoteCanCoderId) {

    /**
     * Creates a motor configuration using all default values.
     *
     * <p>Default ratios are all 1, the default neutral mode is brake, default feedforward values are all 0, and the
     * default follower alignment is null.
     *
     * @param id CAN ID and CAN bus of the motor
     * @param simulationManager simulation manager to use
     * @param feedforwardValues PID and feedforward gains for the motor
     */
    public MotorBuilder(CanId id, SimulationManager simulationManager, FeedforwardValues feedforwardValues) {
        this(id, simulationManager, 1.0, 1.0, 1.0, NeutralModeValue.Brake, feedforwardValues, null, null);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different ID.
     *
     * @param id new ID
     */
    public MotorBuilder withId(CanId id) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different simulation
     * manager.
     *
     * @param simulationManager new simulation manager
     */
    public MotorBuilder withSimulationManager(SimulationManager simulationManager) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different
     * sensor-to-mechanism ratio.
     *
     * @param sensorToMechanismRatio new sensor-to-mechanism ratio
     */
    public MotorBuilder withSensorToMechanismRatio(double sensorToMechanismRatio) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different rotor-to-sensor
     * ratio.
     *
     * @param rotorToSensorRatio new rotor-to-sensor ratio
     */
    public MotorBuilder withRotorToSensorRatio(double rotorToSensorRatio) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different radian-to-meter
     * ratio.
     *
     * @param radianToMeterRatio new radian-to-meter ratio
     */
    public MotorBuilder withRadianToMeterRatio(double radianToMeterRatio) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different neutral mode.
     *
     * @param neutralMode new neutral mode
     */
    public MotorBuilder withNeutralMode(NeutralModeValue neutralMode) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for different feedforward values.
     *
     * @param feedforwardValues new feedforward values
     */
    public MotorBuilder withFeedforwardValues(FeedforwardValues feedforwardValues) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different alignment.
     *
     * @param alignment new alignment to use
     */
    public MotorBuilder withAlignment(MotorAlignmentValue alignment) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /** Creates a new motor configuration with all the values of the current one, except with no alignment. */
    public MotorBuilder withoutAlignment() {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                null,
                remoteCanCoderId);
    }

    /**
     * Creates a new motor configuration with all the values of the current one except for a different remote CANcoder
     * ID.
     *
     * @param remoteCanCoderId new remote encoder ID to use
     */
    public MotorBuilder withRemoteCanCoderId(CanId remoteCanCoderId) {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                remoteCanCoderId);
    }

    /** Creates a new motor configuration with all the values of the current one, except with no remote CANcoder ID. */
    public MotorBuilder withoutRemoteCanCoderId() {
        return new MotorBuilder(
                id,
                simulationManager,
                sensorToMechanismRatio,
                rotorToSensorRatio,
                radianToMeterRatio,
                neutralMode,
                feedforwardValues,
                alignment,
                null);
    }

    /**
     * Creates a CTRE Phoenix 6 configuration using the values stored in this motor configuration.
     *
     * <p>The returned configuration sets the motor's neutral mode, sensor to mechanism ratio, rotor to sensor ratio,
     * Slot 0 PID and feedforward gains, and Motion Magic cruise velocity and acceleration (hardcoded to 100 rotations
     * per second and 100 rotations per second squared).
     *
     * @return a configured {@link TalonFXConfiguration}
     */
    public TalonFXConfiguration getTalonFXConfiguration() {
        TalonFXConfiguration result = new TalonFXConfiguration()
                .withFeedback(new FeedbackConfigs()
                        .withSensorToMechanismRatio(sensorToMechanismRatio)
                        .withRotorToSensorRatio(rotorToSensorRatio))
                .withMotorOutput(new MotorOutputConfigs().withNeutralMode(neutralMode))
                .withSlot0(feedforwardValues.getSlot0Configs())
                .withMotionMagic(new MotionMagicConfigs()
                        .withMotionMagicAcceleration(RotationsPerSecondSquared.raw(100.0))
                        .withMotionMagicCruiseVelocity(RotationsPerSecond.raw(100.0)));

        if (remoteCanCoderId != null) {
            result.Feedback.FeedbackRemoteSensorID = remoteCanCoderId.id();
            result.Feedback.FeedbackSensorSource = FeedbackSensorSourceValue.RemoteCANcoder;
        }

        return result;
    }

    /**
     * Creates a real TalonFX or a simulated TalonFX depending on whether the robot is being simulated or not.
     *
     * @return the correct motor implementation
     */
    public Motor build() {
        return RobotBase.isReal() ? new TalonFxMotor(this) : new SimTalonFxMotor(this);
    }
}
