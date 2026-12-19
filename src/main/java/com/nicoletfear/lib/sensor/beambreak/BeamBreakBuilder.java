package com.nicoletfear.lib.sensor.beambreak;

import static com.nicoletfear.lib.units.DistanceUnit.Meters;

import com.ctre.phoenix6.configs.CANrangeConfiguration;
import com.ctre.phoenix6.configs.ProximityParamsConfigs;
import com.nicoletfear.lib.units.Distance;
import org.wpilib.framework.RobotBase;

/**
 * Stores the configuration for a beam break sensor.
 *
 * <p>This record contains the CAN ID and CAN bus used by the sensor along with the sensor's proximity threshold. The
 * configuration can be converted into a CTRE {@link CANrangeConfiguration} using {@link #getCanRangeConfiguration()}.
 *
 * @param device specification for the implementation of the beam break
 * @param proximityThreshold proximity threshold of the beam break
 */
public record BeamBreakBuilder(BeamBreakDevice device, Distance proximityThreshold) {

    /**
     * Creates a new beam break builder with all the values of the current one, except with a new device.
     *
     * @param device new device
     */
    public BeamBreakBuilder withDevice(BeamBreakDevice device) {
        return new BeamBreakBuilder(device, proximityThreshold);
    }

    /**
     * Creates a new beam break builder with all the values of the current one, except with a new proximity threshold.
     *
     * @param proximityThreshold new proximity threshold
     */
    public BeamBreakBuilder withProximityThreshold(Distance proximityThreshold) {
        return new BeamBreakBuilder(device, proximityThreshold);
    }

    /**
     * Creates a CTRE CANrange configuration using this record's fields.
     *
     * <p>The proximity threshold is set from {@link #proximityThreshold()}.
     *
     * @return a configured {@link CANrangeConfiguration}
     */
    public CANrangeConfiguration getCanRangeConfiguration() {
        return new CANrangeConfiguration()
                .withProximityParams(
                        new ProximityParamsConfigs().withProximityThreshold(proximityThreshold.in(Meters)));
    }

    /**
     * Creates the correct beam break based on the device type in the provided configuration and whether the robot is
     * being simulated or not.
     *
     * @param config configuration for the beam break
     * @return the correct beam break implementation
     */
    public BeamBreak build() {
        return switch (device) {
            case BeamBreakDevice.CanRange _ ->
                RobotBase.isReal() ? new CanRangeBeamBreak(this) : new SimCanRangeBeamBreak(this);
            case BeamBreakDevice.DigitalInput _ ->
                RobotBase.isReal() ? new DigitalInputBeamBreak(this) : new SimDigitalInputBeamBreak(this);
        };
    }
}
