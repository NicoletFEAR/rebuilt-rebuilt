package com.nicoletfear.lib.device.led;

import com.nicoletfear.lib.CanId;

/**
 * Stores the configuration values used to configure an LED controller.
 *
 * <p>This record contains the LED controller's ID, as well as the number of LEDs connected to it. Note that this count
 * should not include built-in LEDs, like the 8 that the CANdle has.
 *
 * @param id ID of the LED controller
 * @param ledCount number of connected LEDs
 */
public record LedBuilder(CanId id, int ledCount) {

    /**
     * Creates an LED builder with a default connected LED count of 0.
     *
     * @param id ID of the LED controller
     */
    public LedBuilder(CanId id) {
        this(id, 0);
    }

    /**
     * Creates a new LED builder with all the values of the current one, except with a new ID.
     *
     * @param id new ID
     */
    public LedBuilder withId(CanId id) {
        return new LedBuilder(id, ledCount);
    }

    /**
     * Creates a new LED builder with all the values of the current one, except with a new LED count.
     *
     * @param ledCount new LED count
     */
    public LedBuilder withLedCount(int ledCount) {
        return new LedBuilder(id, ledCount);
    }

    /**
     * Creates a CANdle.
     *
     * @return the correct LED implementation
     */
    public Led build() {
        return new Candle(this);
    }
}
