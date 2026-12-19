package com.nicoletfear.robot;

import org.wpilib.framework.RobotBase;

/**
 * Entry point of the robot program.
 *
 * <p>Modifying this file should never be necessary.
 */
public final class Main {

    /** Starts the robot by constructing a {@link Robot} and passing it to {@link RobotBase}. */
    public static void main(String... args) {
        RobotBase.startRobot(Robot::new);
    }

    private Main() {
        throw new UnsupportedOperationException("Main should not be instantiated.");
    }
}
