package com.nicoletfear.lib.device.motor;

import com.ctre.phoenix6.configs.Slot0Configs;

/**
 * Stores the feedforward and feedback gains used to configure a motor's Phoenix 6 Slot 0 configuration.
 *
 * <p>This record contains the PID gains ({@code p}, {@code i}, and {@code d}) along with the feedforward gains
 * ({@code s}, {@code v}, {@code a}, and {@code g}). These values can be converted into a CTRE {@link Slot0Configs}
 * object using {@link #getSlot0Configs()}. *
 *
 * @param p proportional gain
 * @param i integral gain
 * @param d derivative gain
 * @param s static feedforward gain
 * @param v velocity feedforward gain
 * @param a acceleration feedforward gain
 * @param g gravity feedforward gain
 */
public record FeedforwardValues(double p, double i, double d, double s, double v, double a, double g) {

    /**
     * Creates feedforward values with every gain set to 0.
     */
    public FeedforwardValues() {
        this(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 'p' value.
     * 
     * @param p new 'p' value
     */
    public FeedforwardValues withP(double p) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 'i' value.
     * 
     * @param i new 'i' value
     */
    public FeedforwardValues withI(double i) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 'd' value.
     * 
     * @param d new 'd' value
     */
    public FeedforwardValues withD(double d) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 's' value.
     * 
     * @param s new 's' value
     */
    public FeedforwardValues withS(double s) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 'v' value.
     * 
     * @param v new 'v' value
     */
    public FeedforwardValues withV(double v) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }
    /**
     * Creates new feedforward values with all the values of the current one except for a new 'a' value.
     * 
     * @param a new 'a' value
     */
    public FeedforwardValues withA(double a) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Creates new feedforward values with all the values of the current one except for a new 'g' value.
     * 
     * @param g new 'g' value
     */
    public FeedforwardValues withG(double g) {
        return new FeedforwardValues(p, i, d, s, v, a, g);
    }

    /**
     * Converts these feedforward and feedback values into a CTRE Phoenix 6 {@link Slot0Configs} configuration.
     *
     * @return a {@link Slot0Configs} containing the configured PID and feedforward gains
     */
    public Slot0Configs getSlot0Configs() {
        return new Slot0Configs()
                .withKP(p)
                .withKI(i)
                .withKD(d)
                .withKS(s)
                .withKV(v)
                .withKA(a)
                .withKG(g);
    }
}
