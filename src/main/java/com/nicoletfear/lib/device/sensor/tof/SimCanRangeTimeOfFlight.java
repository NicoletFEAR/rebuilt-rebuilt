package com.nicoletfear.lib.device.sensor.tof;

/**
 * Simulation implementation of {@link CanRangeTimeOfFlight} for a CANrange time-of-flight sensor.
 *
 * <p>This class extends {@link CanRangeTimeOfFlight} so that it can be used anywhere a CANrange time-of-flight sensor
 * is expected. During simulation, the sensor is reported as disconnected because there is no physical CANrange sensor
 * connected.
 */
public final class SimCanRangeTimeOfFlight extends CanRangeTimeOfFlight {
    /**
     * Creates a simulated CANrange time-of-flight sensor.
     *
     * @param builder builder with configuration for the simulated CANrange sensor
     */
    public SimCanRangeTimeOfFlight(TimeOfFlightBuilder builder) {
        super(builder);
    }

    /**
     * Updates the simulated time-of-flight sensor inputs.
     *
     * <p>The simulated sensor is reported as disconnected because no physical CANrange sensor is present during
     * simulation.
     *
     * @param inputs object that should be populated with the sensor's current inputs
     */
    @Override
    public void updateInputs(TimeOfFlightInputs inputs) {
        inputs.connected = false;
    }
}
