package com.nicoletfear.lib.system;

/**
 * Represents a component of the robot with functionality that should be run periodically, potentially made up of other
 * components.
 */
public abstract class Component {

    /** Name used to identify and log this system. */
    protected String name;

    final Component[] components;

    /**
     * Creates a component made up of the specified components.
     *
     * @param name name used to identify and log this system
     * @param components components that make up this component
     */
    public Component(String name, Component... components) {
        this.name = name;
        this.components = components;
    }

    /** Refreshes the inputs for all component devices. */
    protected void updateInputs() {
        for (Component component : components) {
            component.updateInputs();
        }
    }

    /** Applies outputs to any component. */
    protected void execute() {
        for (Component component : components) {
            component.execute();
        }
    }

    /** Logs useful information from this component to AdvantageScope. */
    protected void logOutputs() {
        for (Component component : components) {
            component.logOutputs();
        }
    }

    /**
     * Runs the periodic loop once.
     *
     * <p>Should only ever be called on the top-level periodic system, which will almost always be
     * {@link com.nicoletfear.robot.RobotContainer}.
     */
    public void loop() {
        updateInputs();
        execute();
        logOutputs();
    }
}
