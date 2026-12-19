package com.nicoletfear.lib.system;

import static com.nicoletfear.lib.units.TimeUnit.Seconds;

import com.nicoletfear.lib.units.Timestamp;
import org.wpilib.system.Timer;

/**
 * Base class for subsystems comprising component systems that track a current state, the previous state, and the time
 * at which the current state was entered.
 *
 * @param <S> the type of state this subsystem holds
 */
public abstract class Subsystem<S extends State> extends Component {

    /** The state this subsystem is currently in. */
    protected S state;

    /** Time at which the current state was entered. */
    private Timestamp enteredTimestamp;

    /** The state this subsystem was in before the current state. */
    private S previousState;

    /**
     * Creates a subsystem in the given initial state.
     *
     * <p>The previous state is initialized to the initial state, and the entered timestamp is set to the current time.
     *
     * @param name name used to identify and log this state machine
     * @param initialState the state to start in
     */
    public Subsystem(String name, S initialState, Component... components) {
        super(name, components);
        enteredTimestamp = Seconds.timestamp(Timer.getTimestamp());
        previousState = initialState;
        state = initialState;
    }

    /**
     * Transitions to the given state.
     *
     * <p>The entered timestamp is set to the current time and the given state becomes both the current state and, on
     * the next transition, the previous state.
     *
     * @param state the state to transition to
     */
    public void setState(S state) {
        if (!state.equals(this.state)) {
            if (!state.isSameState(this.state)) {
                enteredTimestamp = Seconds.timestamp(Timer.getTimestamp());
                previousState = this.state;
            }

            this.state = state;
        }
    }

    /** Transitions between states if necessary before executing. */
    protected void applyState() {
        for (Component component : components) {
            if (component instanceof Subsystem stateMachine) {
                stateMachine.applyState();
            }
        }
    }

    /** Overrides {@link Component#execute()} to run state transitions first. */
    @Override
    protected void execute() {
        applyState();
        super.execute();
    }

    /** Logs the current state, the time at which it was entered, and the previous state to AdvantageScope. */
    @Override
    protected void logOutputs() {
        state.log(name + "/State");
        enteredTimestamp.log(name + "/Time Entered");
        previousState.log(name + "/Previous State");
        super.logOutputs();
    }
}
