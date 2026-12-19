package com.nicoletfear.lib.system;

import com.nicoletfear.lib.StringHelpers;
import com.nicoletfear.lib.logging.LoggableOutputs;
import java.lang.reflect.RecordComponent;
import org.littletonrobotics.junction.Logger;
import org.wpilib.math.kinematics.SwerveModuleVelocity;

/**
 * Represents a state of a state machine.
 *
 * <p>States are typically implemented either as enums or as (sealed) records carrying state data. This interface
 * provides a {@link #log(String)} helper that logs a human-readable name for the state to AdvantageKit; record states
 * also log their values.
 */
public interface State extends LoggableOutputs {

    /**
     * Logs this state's name (and, for record states, its values) under the given key.
     *
     * @param key Logger key prefix to log under (e.g. {@code "Intake/State"})
     * @throws RuntimeException if this is a record and a field can't be accessed or doesn't implement
     *     {@code LoggableOutputs}
     */
    @Override
    default void log(String key) {
        Class<? extends State> c = getClass();

        if (this instanceof Record) {
            String stateName = StringHelpers.pascalCaseToWords(c.getSimpleName());
            Logger.recordOutput(key + "/Name", stateName);

            // Loops over all components associated with the record
            for (RecordComponent component : c.getRecordComponents()) {
                // Gets the name of the component
                String fieldName = StringHelpers.camelCaseToWords(component.getName());

                try {
                    // Gets the value of the component
                    Object value = component.getAccessor().invoke(this);

                    // Logs the value of the component based on the component's type
                    if (value instanceof LoggableOutputs loggable) {
                        loggable.log(key + "/" + fieldName + " (" + stateName + ")");
                    } else if (value instanceof SwerveModuleVelocity loggable) {
                        Logger.recordOutput(key + "/" + fieldName + " (" + stateName + ")", loggable);
                    } else if (value instanceof Double loggable) {
                        Logger.recordOutput(key + "/" + fieldName + " (" + stateName + ")", loggable);
                    } else {
                        throw new RuntimeException(
                                "Field `" + fieldName + "` of state `" + stateName + "` is not loggable");
                    }
                } catch (Exception e) {
                    throw new RuntimeException(
                            "Failed to extract field `" + fieldName + "` of state `" + stateName + "`", e);
                }
            }
        } else if (this instanceof Enum<?> e) {
            Logger.recordOutput(key + "/Name", StringHelpers.screamingSnakeCaseToWords(e.name()));
        }
    }

    /**
     * Determines if this state should be treated as the same as another state, for the purpose of determining when a
     * state has transitioned.
     *
     * <p>If both states are records, then they are considered the same if their type is the same. If they are enums,
     * they are considered the same if they have the same value. Otherwise, we don't know how to check whether the
     * states are the same, so we err on the side of caution and return false.
     *
     * @param other state which could be the same as this state
     * @return whether the states are the same
     */
    @SuppressWarnings("ReferenceEquality") // Reference equality is the correct way to compare enum variants
    default boolean isSameState(State other) {
        Class<? extends State> c = getClass();

        if (this instanceof Record) {
            return c == other.getClass();
        } else if (this instanceof Enum<?>) {
            return this == other;
        } else {
            return false;
        }
    }
}
