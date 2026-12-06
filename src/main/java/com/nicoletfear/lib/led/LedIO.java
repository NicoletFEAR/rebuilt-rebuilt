package com.nicoletfear.lib.led;

import static com.nicoletfear.lib.units.TemperatureUnit.Kelvin;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;

import com.nicoletfear.lib.units.Temperature;
import com.nicoletfear.lib.units.Voltage;
import org.littletonrobotics.junction.AutoLog;
import org.wpilib.util.Color;

/**
 * Interface for communicating with an LED controller.
 */
public abstract class LedIO {

    /** Configuration associated with this LED controller. */
    protected final LedConfig config;

    /**
     * Creates an LED controller IO interface using the provided configuration.
     *
     * @param config configuration for the LED controller
     */
    public LedIO(LedConfig config) {
        this.config = config;
    }

    /**
     * Get the configuration for this LED controller.
     *
     * @return the LED controller's configuration
     */
    public LedConfig getConfig() {
        return config;
    }

    /**
     * Stores the inputs and status reported by an LED controller.
     *
     * <p>This class is annotated with {@link AutoLog}, allowing AdvantageKit to automatically
     * generate an {@code LedIOInputsAutoLogged} class for logging these inputs.
     */
    @AutoLog
    public static class LedIOInputs {

        /** Whether the LED controller is currently connected. */
        public boolean connected = false;

        /** Voltage being supplied to the LED controller. */
        public Voltage voltage = Volts.of(0.0);

        /** Temperature of the LED controller. */
        public Temperature temperature = Kelvin.of(294.0);
    }

    /**
     * Updates the provided inputs with the latest LED controller data.
     *
     * <p>This is done instead of simply returning a new inputs object so that we can reuse inputs
     * objects, and don't have to waste time each loop period allocating a bunch of new inputs
     * objects.
     *
     * @param inputs the input object whose data will be updated
     */
    public abstract void updateInputs(LedIOInputs inputs);

    /**
     * Sets the color of all connected LEDs to the provided color.
     *
     * @param color color for the connected LEDs
     */
    public abstract void setColor(Color color);

    /**
     * Sets the color of a specific built-in LED, intended for displaying robot status information.
     *
     * @param index the LED to set
     * @param color color for the LED
     */
    public abstract void setStatusColor(int index, Color color);
}
