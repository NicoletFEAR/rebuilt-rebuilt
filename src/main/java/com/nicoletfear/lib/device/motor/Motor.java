package com.nicoletfear.lib.device.motor;

import static com.nicoletfear.lib.units.TemperatureUnit.Kelvin;

import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngularAcceleration;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.lib.units.Current;
import com.nicoletfear.lib.units.Temperature;
import com.nicoletfear.lib.units.Voltage;
import org.littletonrobotics.junction.AutoLog;

/**
 * Provides an interface for communicating with a motor controller.
 *
 * <p>{@code Motor} abstracts the hardware-specific implementation of a motor controller. This allows the rest of the
 * robot code to interact with motors without depending on a specific motor controller implementation.
 *
 * <p>Implementations of this class are responsible for updating motor inputs, configuring follower motors, setting
 * motor control modes, and applying position, velocity, and voltage commands.
 */
public interface Motor {

    /**
     * Stores the inputs and status information reported by a motor.
     *
     * <p>This class is annotated with {@link AutoLog}, allowing AdvantageKit to automatically generate an
     * {@code MotorInputsAutoLogged} class for logging these inputs.
     */
    @AutoLog
    static class MotorInputs {

        /** Whether the motor controller is currently connected. */
        public boolean connected = false;

        /** Current motor rotor position. */
        public Angle position = Angle.ZERO;

        /** Current motor rotor angular velocity. */
        public AngularVelocity velocity = AngularVelocity.ZERO;

        /** Current motor rotor angular acceleration. */
        public AngularAcceleration acceleration = AngularAcceleration.ZERO;

        /** Current voltage being applied to the motor. */
        public Voltage voltage = Voltage.ZERO;

        /** Current being drawn by the motor stator. */
        public Current statorCurrent = Current.ZERO;

        /** Current being supplied to the motor controller. */
        public Current supplyCurrent = Current.ZERO;

        /** Current motor temperature. */
        public Temperature temperature = Kelvin.of(294.0);
    }

    /**
     * Updates the provided inputs with the motor's current status.
     *
     * <p>This is done instead of simply returning a new inputs object so that we can reuse inputs objects, and don't
     * have to waste time each loop period allocating a bunch of new inputs objects.
     *
     * @param inputs object that should be populated with the motor's current inputs
     */
    void updateInputs(MotorInputs inputs);

    /**
     * Configures this motor to follow another motor.
     *
     * @param leader the motor to follow
     * @param alignment alignment of this motor relative to the leader
     */
    void follow(Motor leader, MotorAlignmentValue alignment);

    /**
     * Sets the desired angular position of the motor rotor.
     *
     * <p>This should be used when the desired position is a known setpoint so that the motor can run a motion profile
     * effectively.
     *
     * @param position desired rotor position
     */
    default void setPositionSetpoint(Angle position) {
        setDynamicPosition(position);
    }

    /**
     * Sets the desired angular position of the motor rotor.
     *
     * <p>This should be used when the desired position changes over time (like in an auto-aiming launcher hood) to
     * avoid the delay of a motion profile.
     *
     * @param position desired rotor position
     */
    void setDynamicPosition(Angle position);

    /**
     * Sets the desired angular velocity of the motor rotor.
     *
     * <p>This should be used when the desired velocity is a known setpoint so that the motor can run a motion profile
     * effectively.
     *
     * @param velocity desired rotor angular velocity
     */
    default void setVelocitySetpoint(AngularVelocity velocity) {
        setDynamicVelocity(velocity);
    }

    /**
     * Sets the desired angular velocity of the motor rotor.
     *
     * <p>This should be used when the desired velocity changes over time (like with a swerve module drive motor) to
     * avoid the delay of a motion profile.
     *
     * @param velocity desired rotor angular velocity
     */
    void setDynamicVelocity(AngularVelocity velocity);

    /**
     * Sets the voltage output of the motor.
     *
     * @param voltage voltage to apply to the motor
     */
    void setVoltage(Voltage voltage);

    /**
     * Sets the motor relative encoder to be at the desired position. This should be used when mapping a relative
     * encoder to an absolute encoder at start-up, but not anywhere else.
     *
     * @param position position to which to set the relative encoder
     */
    void setEncoderPosition(Angle position);

    /**
     * Gets the CAN ID of the motor; useful for setting up leaders and followers.
     *
     * @return ID of this motor
     */
    CanId getId();
}
