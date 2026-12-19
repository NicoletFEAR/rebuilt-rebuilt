package com.nicoletfear.lib.module.position;

import com.nicoletfear.lib.motor.MotorIO;
import com.nicoletfear.lib.sensor.absencoder.AbsEncoderIO;
import com.nicoletfear.lib.sensor.absencoder.AbsEncoderIOInputsAutoLogged;
import com.nicoletfear.lib.units.Angle;
import org.littletonrobotics.junction.Logger;

/**
 * An angular position module that uses an absolute encoder as its primary source for mechanism position.
 *
 * <p>This module extends {@link AngularPositionModule} and uses the absolute encoder position when the encoder is
 * connected. If the absolute encoder is disconnected, the module falls back to the position provided by the parent
 * {@link AngularPositionModule}.
 */
public final class AbsEncoderAngularPositionModule extends AngularPositionModule {

    /** Interface used to communicate with and retrieve data from the absolute encoder. */
    private final AbsEncoderIO absEncoder;

    /** Logged inputs containing the current state and position of the absolute encoder. */
    private final AbsEncoderIOInputsAutoLogged absEncoderInputs = new AbsEncoderIOInputsAutoLogged();

    /**
     * Creates an angular position module using an absolute encoder for position feedback.
     *
     * @param name name used to identify and log this modul
     * @param absEncoder interface used to communicate with the absolute encoder
     * @param leader interface used to communicate with the leader
     * @param followers interfaces used to communicate with the followers
     */
    public AbsEncoderAngularPositionModule(String name, AbsEncoderIO absEncoder, MotorIO leader, MotorIO... followers) {
        super(name, leader, followers);
        this.absEncoder = absEncoder;
        this.absEncoder.updateInputs(absEncoderInputs);
        leader.setEncoderPosition(absEncoderInputs.position);
    }

    /**
     * Updates the module's inputs and logs the current absolute encoder data.
     *
     * <p>This method first updates the inputs inherited from the parent module, then retrieves the latest absolute
     * encoder data and sends it to the AdvantageKit logger.
     */
    @Override
    public void updateInputs() {
        super.updateInputs();
        absEncoder.updateInputs(absEncoderInputs);
        Logger.processInputs(name + " Abs Encoder", absEncoderInputs);
    }

    /**
     * Gets the current angular position of the mechanism.
     *
     * <p>If the absolute encoder is connected, its position is used. Otherwise, the position provided by the parent
     * {@link AngularPositionModule} is used as a fallback.
     *
     * @return the current mechanism position as an {@link Angle}
     */
    @Override
    public Angle getPosition() {
        if (absEncoderInputs.connected) {
            return absEncoderInputs.position;
        } else {
            return super.getPosition();
        }
    }
}
