package com.nicoletfear.lib.module;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.AngularVelocityUnit.RadiansPerSecond;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.nicoletfear.lib.ToleranceConstants;
import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.motor.MotorIOInputsAutoLogged;
import com.nicoletfear.lib.testutil.FakeMotorIO;
import com.nicoletfear.lib.testutil.TestConfigs;
import org.junit.jupiter.api.Test;

class ModuleTest {
    private static final class TestModule extends Module {
        TestModule(String name, MotorIO motor) {
            super(name, motor);
        }

        MotorIOInputsAutoLogged inputs() {
            return inputs;
        }

        String name() {
            return name;
        }

        @Override
        public void log() {}
    }

    @Test
    void exposesNameAndMotorToSubclasses() {
        FakeMotorIO motor = new FakeMotorIO(TestConfigs.motorConfig(1));
        TestModule module = new TestModule("Test Module", motor);

        assertEquals("Test Module", module.name());
        assertSame(motor, module.leader);
    }

    @Test
    void updateInputsUpdatesAndReusesTheSameInputsObject() {
        FakeMotorIO motor = new FakeMotorIO(TestConfigs.motorConfig(1));
        TestModule module = new TestModule("Test Module", motor);
        motor.inputUpdater = inputs -> {
            inputs.connected = true;
            inputs.position = Radians.of(1.5);
            inputs.velocity = RadiansPerSecond.of(2.5);
        };

        module.updateInputs();
        MotorIOInputsAutoLogged firstInputs = module.inputs();
        module.updateInputs();

        assertEquals(3, motor.updateInputsCalls);
        assertSame(firstInputs, motor.lastInputs);
        assertSame(firstInputs, module.inputs());
        assertEquals(1.5, module.inputs().position.in(Radians), ToleranceConstants.EPSILON);
        assertEquals(2.5, module.inputs().velocity.in(RadiansPerSecond), ToleranceConstants.EPSILON);
    }
}
