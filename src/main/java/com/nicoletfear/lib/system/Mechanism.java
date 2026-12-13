package com.nicoletfear.lib.system;

import com.nicoletfear.lib.module.Module;

/**
 * Represents an elementary system on the robot that cannot be decomposed into smaller systems.
 *
 * @param <S> the type of state this mechanism holds
 * @param <M> the type of module this mechanism controls
 */
public abstract class Mechanism<S extends State, M extends Module> extends Subsystem<S> {

    /** The module that this mechanism controls. */
    protected final M module;

    /**
     * Creates a new mechanism using the specified module.
     *
     * @param name name used to identify and log this mechanism
     * @param initialState the state to start in
     * @param module the module the mechanism should control
     */
    public Mechanism(String name, S initialState, M module) {
        super(name, initialState);
        this.module = module;
    }

    /** Updates the inputs from the module associated with this mechanism. */
    @Override
    protected void updateInputs() {
        module.updateInputs();
    }

    /**
     * Applies a state transition to the mechanism if necessary.
     *
     * <p>Typically, mechanisms will not need transitional states, so this method defaults to empty. However, if one
     * does, this method can be overridden.
     */
    @Override
    protected void applyState() {}

    /** Logs information from the state machine and information from the associated module. */
    @Override
    protected void logOutputs() {
        super.logOutputs();
        module.log();
    }
}
