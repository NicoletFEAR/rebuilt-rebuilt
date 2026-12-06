package com.nicoletfear.lib.sensor.absencoder;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;

import com.nicoletfear.lib.units.Angle;
import com.nicoletfear.lib.units.AngularVelocity;
import org.littletonrobotics.junction.AutoLog;
import org.wpilib.framework.RobotBase;

/**
 * Provides an interface for communicating with an absolute encoder.
 *
 * <p>Can be used to create a real or simulated absolute encoder.
 */
public abstract class AbsEncoderIO {

    /** Configuration associated with thisabsolute encoder. */
    protected final AbsEncoderConfig config;

    /**
     * Creates an absolute encoder IO interface using the provided configuration.
     *
     * @param config configuration for the absolute encoder
     */
    public AbsEncoderIO(AbsEncoderConfig config) {
        this.config = config;
    }

    /**
     * Get the configuration for this absolute encoder.
     *
     * @return the absolute encoder's configuration
     */
    public AbsEncoderConfig getConfig() {
        return config;
    }

    /**
     * Creates a real CANcoder or a simulated CANcoder depending on whether the robot is being
     * simulated or not.
     *
     * @param config configuration for the absolute encoder
     * @return the correct absolute encoder implementation
     */
    public static AbsEncoderIO buildAbsEncoder(AbsEncoderConfig config) {
        return RobotBase.isReal() ? new CanCoder(config) : new SimCanCoder(config);
    }

    /**
     * Stores the inputs and sensor readings of the absolute encoder.
     *
     * <p>Automatically logs the values to AdvantageKit through the {@link AutoLog} annotation.
     */
    @AutoLog
    public static class AbsEncoderIOInputs {

        /** Whether the absolute encoder is currently connected. */
        public boolean connected = false;

        /** The angular position of the absolute encoder. */
        public Angle position = Radians.of(0.0);

        /** The angular velocity of the absolute encoder. */
        public AngularVelocity velocity = RadiansPerSecond.of(0.0);
    }

    /**
     * Updates the provided inputs with the latest absolute encoder data.
     *
     * <p>This is done instead of simply returning a new inputs object so that we can reuse inputs
     * objects, and don't have to waste time each loop period allocating a bunch of new inputs
     * objects.
     *
     * @param inputs the input object whose data will be updated
     */
    public abstract void updateInputs(AbsEncoderIOInputs inputs);

    /** Sets the current position as its zero/home position. */
    public abstract void setZeroPoint();
}
