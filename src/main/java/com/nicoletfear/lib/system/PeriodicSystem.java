package com.nicoletfear.lib.system;

/** Represents a system with functionality that should be run periodically, potentially comprising component systems. */
public abstract class PeriodicSystem {

    /** Name used to identify and log this system. */
    protected String name;

    private final PeriodicSystem[] components;

    /**
     * Creates a periodic system comprising the specified components.
     *
     * @param name name used to identify and log this system
     * @param components components of this system
     */
    public PeriodicSystem(String name, PeriodicSystem... components) {
        this.name = name;
        this.components = components;
    }

    /** Refreshes the inputs for all component devices of the system. */
    protected void updateInputs() {
        for (PeriodicSystem component : components) {
            component.updateInputs();
        }
    }

    /** Applies the correct state to any component systems that are state machines. */
    protected void applyState() {
        for (PeriodicSystem component : components) {
            component.applyState();
        }
    }

    /** Applies outputs to any component devices of the system. */
    protected void execute() {
        for (PeriodicSystem component : components) {
            component.execute();
        }
    }

    /** Logs useful information from this system to AdvantageScope. */
    protected void logOutputs() {
        for (PeriodicSystem component : components) {
            component.logOutputs();
        }
    }

    /**
     * Runs the periodic loop once.
     *
     * <p>Should only ever be called on the top-level periodic system, which will almost always be
     * {@link RobotContainer}.
     */
    public void loop() {
        updateInputs();
        applyState();
        execute();
        logOutputs();
    }
}
