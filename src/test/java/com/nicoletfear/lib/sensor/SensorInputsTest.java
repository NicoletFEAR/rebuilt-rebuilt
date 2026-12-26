package com.nicoletfear.lib.sensor;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static com.nicoletfear.lib.units.DistanceUnit.Meters;
import static com.nicoletfear.lib.units.TemperatureUnit.Kelvin;
import static com.nicoletfear.lib.units.VoltageUnit.Volts;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.nicoletfear.lib.ToleranceConstants;
import com.nicoletfear.lib.device.led.Led;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoder;
import com.nicoletfear.lib.device.sensor.beambreak.BeamBreak;
import com.nicoletfear.lib.device.sensor.tof.TimeOfFlight;
import com.nicoletfear.lib.device.sensor.vision.Vision;
import org.junit.jupiter.api.Test;
import org.wpilib.math.geometry.Pose2d;

class SensorInputsTest {
    @Test
    void beamBreakInputsHaveExpectedDefaults() {
        BeamBreak.BeamBreakIOInputs inputs = new BeamBreak.BeamBreakIOInputs();

        assertFalse(inputs.connected);
        assertFalse(inputs.tripped);
    }

    @Test
    void tofInputsHaveExpectedDefaults() {
        TimeOfFlight.TimeOfFlightInputs inputs = new TimeOfFlight.TimeOfFlightInputs();

        assertFalse(inputs.connected);
        assertEquals(0.0, inputs.distance.in(Meters), ToleranceConstants.EPSILON);
    }

    @Test
    void visionInputsHaveExpectedDefaults() {
        Vision.VisionInputs inputs = new Vision.VisionInputs();

        assertFalse(inputs.connected);
        assertFalse(inputs.hasValidPose);
        assertEquals(Pose2d.ZERO, inputs.estimatedPose.pose);
        assertNotNull(inputs.estimatedPose);
    }

    @Test
    void ledInputsHaveExpectedDefaults() {
        Led.LedInputs inputs = new Led.LedInputs();

        assertFalse(inputs.connected);
        assertEquals(0.0, inputs.voltage.in(Volts), ToleranceConstants.EPSILON);
        assertEquals(294.0, inputs.temperature.in(Kelvin), ToleranceConstants.EPSILON);
    }

    @Test
    void absEncoderInputsHaveExpectedDefaults() {
        AbsoluteEncoder.AbsoluteEncoderInputs inputs = new AbsoluteEncoder.AbsoluteEncoderInputs();

        assertFalse(inputs.connected);
        assertEquals(0.0, inputs.position.in(Radians), ToleranceConstants.EPSILON);
        assertEquals(0.0, inputs.velocity.in(RadiansPerSecond), ToleranceConstants.EPSILON);
    }
}
