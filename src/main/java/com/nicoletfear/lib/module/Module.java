package com.nicoletfear.lib.module;

import com.nicoletfear.lib.device.motor.Motor;
import com.nicoletfear.lib.device.motor.MotorBuilder;
import com.nicoletfear.lib.device.motor.MotorInputsAutoLogged;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderBuilder;
import com.nicoletfear.lib.device.sensor.absencoder.AbsoluteEncoderInputsAutoLogged;
import com.nicoletfear.lib.units.Voltage;
import java.util.Optional;
import org.jspecify.annotations.Nullable;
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
    protected final Motor leader;

    /** Logged inputs containing the current state of the motor. */
    protected final MotorInputsAutoLogged inputs = new MotorInputsAutoLogged();

    /** Name used to identify and log this module. */
    protected final String name;

    /** Interface used to communicate with and retrieve data from the absolute encoder. */
    protected final @Nullable AbsoluteEncoder absoluteEncoder;

    /** Logged inputs containing the current state and position of the absolute encoder. */
    protected final AbsoluteEncoderInputsAutoLogged absoluteEncoderInputs = new AbsoluteEncoderInputsAutoLogged();

    /** Number of follower motors controlled by this module. */
    private final int numberOfFollowers;

    /** Motor IO interfaces for the follower motors. */
    private final Motor[] followers;

    /** Logged inputs for each follower motor. */
    private final MotorInputsAutoLogged[] followerInputs;

    /**
     * Creates a module using the provided leader and followers, then updates inputs so that subclass constructors can
     * depend on the motors' initial inputs.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param followers builders for the follower motors
     */
    public Module(String name, MotorBuilder leader, MotorBuilder... followers) {
        this.name = name;
        this.leader = leader.build();
        this.leader.updateInputs(inputs);

        absoluteEncoder = null;

        numberOfFollowers = followers.length;
        this.followers = new Motor[numberOfFollowers];
        followerInputs = new MotorInputsAutoLogged[numberOfFollowers];

        for (int i = 0; i < numberOfFollowers; i++) {
            this.followers[i] = followers[i].build();
            this.followers[i].follow(
                    this.leader,
                    Optional.ofNullable(followers[i].alignment())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Every follower config must have the `alignment` field set")));
            followerInputs[i] = new MotorInputsAutoLogged();
            this.followers[i].updateInputs(followerInputs[i]);
        }
    }

    /**
     * Creates a module using the provided leader and followers, as well as an absolute encoder.
     *
     * @param name name used to identify and log this module
     * @param leader builder for the leader motor
     * @param absoluteEncoder builder for the absolute encoder associated with the leader motor
     * @param followers builders for the follower motors
     */
    public Module(String name, MotorBuilder leader, AbsoluteEncoderBuilder absoluteEncoder, MotorBuilder... followers) {
        this.name = name;
        leader = leader.withRemoteCanCoderId(absoluteEncoder.id());
        this.leader = leader.build();

        this.absoluteEncoder = absoluteEncoder.build();
        this.leader.updateInputs(inputs);
        this.absoluteEncoder.updateInputs(absoluteEncoderInputs);

        numberOfFollowers = followers.length;
        this.followers = new Motor[numberOfFollowers];
        followerInputs = new MotorInputsAutoLogged[numberOfFollowers];

        for (int i = 0; i < numberOfFollowers; i++) {
            this.followers[i] = followers[i].build();
            this.followers[i].follow(
                    this.leader,
                    Optional.ofNullable(followers[i].alignment())
                            .orElseThrow(() -> new IllegalArgumentException(
                                    "Every follower config must have the `alignment` field set")));
            followerInputs[i] = new MotorInputsAutoLogged();
            this.followers[i].updateInputs(followerInputs[i]);
        }
    }

    /**
     * Updates the motor inputs and logs the current state of the module.
     *
     * <p>The motor inputs are updated through the {@link Motor} interface and then sent to the AdvantageKit logger.
     */
    public void updateInputs() {
        leader.updateInputs(inputs);
        Logger.processInputs(name, inputs);

        if (absoluteEncoder != null) {
            absoluteEncoder.updateInputs(absoluteEncoderInputs);
            Logger.processInputs(name + "/Absolute Encoder", absoluteEncoderInputs);
        }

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
