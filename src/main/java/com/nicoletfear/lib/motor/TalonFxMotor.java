package com.nicoletfear.lib.motor;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngleUnit.Rotations;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RotationsPerSecond;
import static com.nicoletfear.lib.units.FrequencyUnit.Hertz;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.ctre.phoenix6.StatusSignal;
import com.ctre.phoenix6.StatusSignalCollection;
import com.ctre.phoenix6.controls.Follower;
import com.ctre.phoenix6.controls.MotionMagicVelocityVoltage;
import com.ctre.phoenix6.controls.MotionMagicVoltage;
import com.ctre.phoenix6.controls.PositionVoltage;
import com.ctre.phoenix6.controls.VelocityVoltage;
import com.ctre.phoenix6.controls.VoltageOut;
import com.ctre.phoenix6.hardware.TalonFX;
import com.ctre.phoenix6.signals.MotorAlignmentValue;
import com.nicoletfear.lib.CanId;
import com.nicoletfear.lib.Configurator;
import com.nicoletfear.lib.DeviceConstants;
import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngleUnit;
import com.nicoletfear.lib.units.AngularAccelerationUnit;
import com.nicoletfear.lib.units.AngularVelocity;
import com.nicoletfear.lib.units.AngularVelocityUnit;
import com.nicoletfear.lib.units.CurrentUnit;
import com.nicoletfear.lib.units.TemperatureUnit;
import com.nicoletfear.lib.units.Voltage;
import com.nicoletfear.lib.units.VoltageUnit;
import org.jspecify.annotations.Nullable;
import org.wpilib.units.measure.AngularAcceleration;
import org.wpilib.units.measure.Current;
import org.wpilib.units.measure.Temperature;

/**
 * Real hardware implementation of {@link Motor} for a CTRE TalonFX motor controller.
 *
 * <p>This class provides an interface between the library's motor abstraction and a physical TalonFX. It handles
 * retrieving motor status information, configuring follower motors, and controlling the motor using position, velocity,
 * and voltage control modes.
 *
 * <p>Motor status signals are updated at 100 Hz and are optimized for reduced CAN bus utilization.
 */
public class TalonFxMotor implements Motor {

    /** Physical TalonFX motor controller. */
    final TalonFX motor;

    private final CanId id;

    private final @Nullable MotorAlignmentValue alignment;

    /** Collection of status signals used to retrieve motor inputs. */
    final StatusSignalCollection signals = new StatusSignalCollection(6);

    /** Rotor position status signal. */
    final StatusSignal<org.wpilib.units.measure.Angle> positionSignal;

    /** Rotor angular velocity status signal. */
    final StatusSignal<org.wpilib.units.measure.AngularVelocity> velocitySignal;

    /** Rotor angular acceleration status signal. */
    final StatusSignal<AngularAcceleration> accelerationSignal;

    /** Motor voltage status signal. */
    final StatusSignal<org.wpilib.units.measure.Voltage> voltageSignal;

    /** Stator current status signal. */
    final StatusSignal<Current> statorCurrentSignal;

    /** Supply current status signal. */
    final StatusSignal<Current> supplyCurrentSignal;

    /** Motor temperature status signal. */
    final StatusSignal<Temperature> temperatureSignal;

    /** CTRE control request used to configure this motor as a follower. */
    private final Follower followerControl = new Follower(0, MotorAlignmentValue.Aligned);

    /** CTRE Motion Magic position control request. */
    private final MotionMagicVoltage motionMagicPositionControl = new MotionMagicVoltage(Radians.raw(0.0)).withSlot(0);

    /** CTRE Motion Magic velocity control request. */
    private final MotionMagicVelocityVoltage motionMagicVelocityControl =
            new MotionMagicVelocityVoltage(RadiansPerSecond.raw(0.0)).withSlot(0);

    /** CTRE voltage control request. */
    private final VoltageOut voltageControl = new VoltageOut(Volts.raw(0.0));

    /** CTRE position control request. */
    private final PositionVoltage positionControl = new PositionVoltage(Radians.raw(0.0)).withSlot(0);

    /** CTRE velocity control request. */
    private final VelocityVoltage velocityControl = new VelocityVoltage(RadiansPerSecond.raw(0.0)).withSlot(0);

    /**
     * Creates a real TalonFX motor using the provided configuration.
     *
     * <p>The TalonFX is initialized using the CAN ID, CAN bus, neutral mode, and Slot 0 configuration specified by the
     * {@link MotorBuilder}.
     *
     * <p>The motor's status signals are configured to update at 100 Hz.
     *
     * @param config configuration for the motor
     */
    public TalonFxMotor(MotorBuilder config) {
        id = config.id();
        motor = new TalonFX(id.id(), id.bus());
        alignment = config.alignment();
        Configurator.applyTalonFxConfiguration(motor, config.getTalonFXConfiguration());

        positionSignal = motor.getPosition();
        velocitySignal = motor.getVelocity();
        accelerationSignal = motor.getAcceleration();
        voltageSignal = motor.getMotorVoltage();
        statorCurrentSignal = motor.getStatorCurrent();
        supplyCurrentSignal = motor.getSupplyCurrent();
        temperatureSignal = motor.getDeviceTemp();

        signals.addSignals(
                positionSignal,
                velocitySignal,
                accelerationSignal,
                voltageSignal,
                statorCurrentSignal,
                supplyCurrentSignal,
                temperatureSignal);
        signals.setUpdateFrequencyForAll(DeviceConstants.STATUS_SIGNAL_UPDATE_FREQUENCY.in(Hertz));
        motor.optimizeBusUtilization();
    }

    /**
     * Updates the provided inputs with the motor's current status.
     *
     * <p>The motor's status signals are refreshed and their values are copied into the provided {@link MotorInputs}
     * object.
     *
     * @param inputs object to populate with the motor's current inputs
     */
    @Override
    public void updateInputs(MotorInputs inputs) {
        signals.refreshAll();
        inputs.connected = signals.isAllGood();
        inputs.position = AngleUnit.ofWpi(positionSignal.getValue());
        inputs.velocity = AngularVelocityUnit.ofWpi(velocitySignal.getValue());
        inputs.acceleration = AngularAccelerationUnit.ofWpi(accelerationSignal.getValue());
        inputs.voltage = VoltageUnit.ofWpi(voltageSignal.getValue());
        inputs.statorCurrent = CurrentUnit.ofWpi(statorCurrentSignal.getValue());
        inputs.supplyCurrent = CurrentUnit.ofWpi(supplyCurrentSignal.getValue());
        inputs.temperature = TemperatureUnit.ofWpi(temperatureSignal.getValue());
    }

    /**
     * Configures this motor to follow another TalonFX.
     *
     * @param leader the motor to follow
     * @param alignment alignment of this motor relative to the leader
     */
    @Override
    public void follow(Motor leader, MotorAlignmentValue alignment) {
        motor.setControl(followerControl.withLeaderID(leader.getId().id()).withMotorAlignment(alignment));
    }

    /**
     * Sets the desired rotor position using CTRE Motion Magic position control. This is best for optimizing the path to
     * a known, static setpoint.
     *
     * @param position desired rotor position
     */
    @Override
    public void setPositionSetpoint(Angle position) {
        motor.setControl(motionMagicPositionControl.withPosition(position.in(Rotations)));
    }

    /**
     * Sets the desired rotor position using a simple PositionVoltage control. This is better for moving setpoints
     * because the position will adjust without the delay of a Motion Magic profile.
     *
     * @param position desired rotor position
     */
    @Override
    public void setDynamicPosition(Angle position) {
        motor.setControl(positionControl.withPosition(position.in(Rotations)));
    }

    /**
     * Sets the desired rotor angular velocity using CTRE Motion Magic velocity control. This is best for optimizing the
     * path to a known, static velocity.
     *
     * @param velocity desired rotor angular velocity
     */
    @Override
    public void setVelocitySetpoint(AngularVelocity velocity) {
        motor.setControl(motionMagicVelocityControl.withVelocity(velocity.in(RotationsPerSecond)));
    }

    /**
     * Sets the desired rotor angular velocity using a simple VelocityVoltage control. This is better for moving
     * setpoints because the position will adjust without the delay of a Motion Magic profile.
     *
     * @param velocity desired rotor angular velocity
     */
    @Override
    public void setDynamicVelocity(AngularVelocity velocity) {
        motor.setControl(velocityControl.withVelocity(velocity.in(RotationsPerSecond)));
    }

    /**
     * Sets the voltage output of the motor, and then clamps it to be between within the voltage limits of
     * {@link DeviceConstants}.
     *
     * @param voltage voltage to apply to the motor
     */
    @Override
    public void setVoltage(Voltage voltage) {
        motor.setControl(
                voltageControl.withOutput(voltage.clamp(DeviceConstants.MIN_VOLTAGE, DeviceConstants.MAX_VOLTAGE)
                        .in(Volts)));
    }

    /**
     * Sets the motor's built-in relative encoder to the position, typically used on start-up to match an absolute
     * encoder.
     *
     * @param position position to which to set the relative encoder
     */
    @Override
    public void setEncoderPosition(Angle position) {
        motor.setPosition(position.in(Rotations));
    }

    /**
     * Gets the CAN ID of the motor; useful for setting up leaders and followers.
     *
     * @return ID of this motor
     */
    @Override
    public CanId getId() {
        return id;
    }
}
