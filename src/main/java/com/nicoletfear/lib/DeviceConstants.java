package com.nicoletfear.lib;

import static com.nicoletfear.lib.units.FrequencyUnit.Hertz;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.nicoletfear.lib.units.Frequency;
import com.nicoletfear.lib.units.Voltage;

/** Constants related to every device on the robot. */
public final class DeviceConstants {
    /**
     * The frequency at which status signals should update.
     *
     * <p>A faster status signal update frequency means we get to use more recent data, and this value is not limited by
     * the loop period of the robot.
     *
     * <p>This only applies to devices that use status signals; i.e, CTRE devices.
     */
    public static final Frequency STATUS_SIGNAL_UPDATE_FREQUENCY = Hertz.of(100.0);

    /** The maximum voltage we can apply to any device. */
    public static final Voltage MAX_VOLTAGE = Volts.of(12.0);

    /**
     * The minimum voltage we can apply to any device.
     *
     * <p>This value can be negative because a negative voltage represents a voltage with reversed polarity, which, for
     * example, with a motor, would make the motor spin backwards.
     */
    public static final Voltage MIN_VOLTAGE = MAX_VOLTAGE.negative();

    private DeviceConstants() {
        throw new UnsupportedOperationException("DeviceConstants is a constants class and should not be instantiated.");
    }
}
