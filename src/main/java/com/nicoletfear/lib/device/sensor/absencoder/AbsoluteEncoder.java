package com.nicoletfear.lib.device.sensor.absencoder;

import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngularVelocity;
import org.littletonrobotics.junction.AutoLog;

/**
 * Provides an interface for communicating with an absolute encoder.
 *
 * <p>Can be used to create a real or simulated absolute encoder.
 */
public interface AbsoluteEncoder {

    /**
     * Stores the inputs and sensor readings of the absolute encoder.
     *
     * <p>Automatically logs the values to AdvantageKit through the {@link AutoLog} annotation.
     */
    @AutoLog
    static class AbsoluteEncoderInputs {

        /** Whether the absolute encoder is currently connected. */
        public boolean connected = false;

        /** The angular position of the absolute encoder. */
        public Angle position = Angle.ZERO;

        /** The angular velocity of the absolute encoder. */
        public AngularVelocity velocity = AngularVelocity.ZERO;
    }

    /**
     * Updates the provided inputs with the latest absolute encoder data.
     *
     * <p>This is done instead of simply returning a new inputs object so that we can reuse inputs objects, and don't
     * have to waste time each loop period allocating a bunch of new inputs objects.
     *
     * @param inputs the input object whose data will be updated
     */
    void updateInputs(AbsoluteEncoderInputs inputs);

    /** Sets the current position as its zero/home position. */
    void setZeroPoint();
}
