package com.nicoletfear.lib.module;

import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.motor.MotorIOInputsAutoLogged;
import com.nicoletfear.lib.units.Voltage;
import org.littletonrobotics.junction.Logger;

/**
 * Base class for modules that control motors and interact with mechanisms.
 *
 * <p>This class provides common functionality for motor control and input updates.
 *
 * <p>Specific module types, such as position and velocity modules, extend this class to add functionality for
 * controlling a particular type of mechanism.
 */
public abstract class Module {

    /** The main motor of the module. */
    protected final MotorIO leader;

    /** Logged inputs containing the current state of the motor. */
    protected final MotorIOInputsAutoLogged inputs = new MotorIOInputsAutoLogged();

    /** Name used to identify and log this module. */
    protected final String name;

    /** Number of follower motors controlled by this module. */
    private final int numberOfFollowers;

    /** Motor IO interfaces for the follower motors. */
    private final MotorIO[] followers;

    /** Logged inputs for each follower motor. */
    private final MotorIOInputsAutoLogged[] followerInputs;

    /**
     * Creates a module using the provided leader and followers, then updates inputs so that subclass constructors
     * can depend on the motors' initial inputs.
     *
     * @param name name used to identify and log this module
     * @param leader interface used to communicate with the leader
     * @param followers interfaces used to communicate with the followers
     */
    public Module(String name, MotorIO leader, MotorIO... followers) {
        this.name = name;
        this.leader = leader;
        this.leader.updateInputs(inputs);
        numberOfFollowers = followers.length;
        this.followers = followers;
        followerInputs = new MotorIOInputsAutoLogged[numberOfFollowers];

        for (int i = 0; i < numberOfFollowers; i++) {
            this.followers[i].follow(
                    leader,
                    this.followers[i]
                            .getConfig()
                            .alignment()
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Every follower config must have the `alignment` field set")));
            followerInputs[i] = new MotorIOInputsAutoLogged();
            this.followers[i].updateInputs(followerInputs[i]);
        }
    }

    /**
     * Updates the motor inputs and logs the current state of the module.
     *
     * <p>The motor inputs are updated through the {@link MotorIO} interface and then sent to the AdvantageKit logger.
     */
    public void updateInputs() {
        leader.updateInputs(inputs);
        Logger.processInputs(name, inputs);

        for (int i = 0; i < numberOfFollowers; i++) {
            followers[i].updateInputs(followerInputs[i]);
            Logger.processInputs(name + "/Follower" + (numberOfFollowers == 1 ? "" : " " + (i + 1)), followerInputs[i]);
        }
    }

    /** Sets the voltage output of the motor to zero. */
    public void off() {
        leader.setVoltage(Voltage.ZERO);
    }

    /** Logs useful data from the module, like desired velocity or desired position. */
    public abstract void log();
}
