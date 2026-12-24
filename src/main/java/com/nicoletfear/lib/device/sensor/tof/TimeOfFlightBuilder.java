package com.nicoletfear.lib.device.sensor.tof;

import com.nicoletfear.lib.CanId;
import org.wpilib.framework.RobotBase;

public record TimeOfFlightBuilder(CanId id) {

    /**
     * Creates a new time-of-flight builder with all the values of the current one, except with a new ID.
     *
     * @param id new ID
     */
    public TimeOfFlightBuilder withId(CanId id) {
        return new TimeOfFlightBuilder(id);
    }

    /**
     * Creates a real CANrange time-of-flight sensor or a simulated CANrange time-of-flight sensor depending on whether
     * the robot is being simulated or not.
     *
     * @return the correct time-of-flight sensor implementation
     */
    public TimeOfFlight build() {
        return RobotBase.isReal() ? new CanRangeTimeOfFlight(this) : new SimCanRangeTimeOfFlight(this);
    }
}
