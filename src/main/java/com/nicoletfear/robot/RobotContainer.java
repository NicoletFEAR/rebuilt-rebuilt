package com.nicoletfear.robot;

import static com.nicoletfear.lib.units.AngleUnit.Radians;
import static com.nicoletfear.lib.units.DistanceUnit.Meters;

import com.nicoletfear.lib.simulation.SimulationManager;
import com.nicoletfear.lib.system.Component;
import com.nicoletfear.robot.operator.OperatorConstants;
import com.nicoletfear.robot.subsystems.Superstructure;
import com.nicoletfear.robot.subsystems.Superstructure.SuperState;
import com.nicoletfear.robot.subsystems.drivebase.DriveParameters;
import org.wpilib.driverstation.Gamepad;
import org.wpilib.tunable.TunableBoolean;
import org.wpilib.tunable.TunableDouble;
import org.wpilib.tunable.Tunables;

/** Constructs and wires together the robot's subsystems and translates driver input into superstructure states. */
public final class RobotContainer extends Component {
    private final RobotState robotState;
    private final Superstructure superstructure;
    private final Gamepad driverController = new Gamepad(0);

    private final TunableBoolean tuningEnabled = Tunables.addBoolean("Tuning/Enabled", false);
    private final TunableDouble tunedDriveVelocity = Tunables.addDouble("Tuning/Drivebase/Velocity (proportion)", 0.0);
    private final TunableDouble tunedTurnRadians = Tunables.addDouble("Tuning/Drivebase/Angle (rad)", 0.0);
    private final TunableDouble tunedIntakeArmMeters = Tunables.addDouble("Tuning/Intake/Arm/Distance (m)", 0.0);
    private final TunableDouble tunedIntakeWheelVelocity =
            Tunables.addDouble("Tuning/Intake/Wheels/Velocity (proportion)", 0.0);
    private final TunableDouble tunedLauncherFlywheelVelocity =
            Tunables.addDouble("Tuning/Launcher/Flywheels/Velocity (proportion)", 0.0);
    private final TunableDouble tunedLauncherHoodRadians = Tunables.addDouble("Tuning/Launcher/Hood/Angle (rad)", 0.0);
    private final TunableDouble tunedLauncherIndexerVelocity =
            Tunables.addDouble("Tuning/Launcher/Indexer/Velocity (proportion)", 0.0);

    /** Applies deadbands to the driver controller. */
    public RobotContainer() {
        RobotState robotState = new RobotState();
        Superstructure superstructure = new Superstructure(robotState, new SimulationManager());
        super("Robot Container", superstructure);
        this.robotState = robotState;
        this.superstructure = superstructure;
        driverController.setLeftXDeadband(OperatorConstants.DEADBAND);
        driverController.setLeftYDeadband(OperatorConstants.DEADBAND);
        driverController.setLeftTriggerDeadband(OperatorConstants.DEADBAND);
        driverController.setRightXDeadband(OperatorConstants.DEADBAND);
        driverController.setRightYDeadband(OperatorConstants.DEADBAND);
        driverController.setRightTriggerDeadband(OperatorConstants.DEADBAND);
    }

    /**
     * Decides the superstructure's desired state from the driver controller, runs the superstructure's periodic logic,
     * and logs the robot state.
     *
     * <p>Left and right triggers above {@link OperatorConstants#TRIGGER_THRESHOLD} command the intake and launcher
     * respectively: left trigger intakes (and also spins up the launcher when the right trigger is also held), right
     * trigger launches, and the right bumper extakes. With no trigger held, the robot drives with the launcher idle.
     */
    @Override
    protected void execute() {
        if (tuningEnabled.get()) {
            superstructure.setState(new SuperState.Tune(
                    tunedDriveVelocity.get(),
                    Radians.of(tunedTurnRadians.get()),
                    Meters.of(tunedIntakeArmMeters.get()),
                    tunedIntakeWheelVelocity.get(),
                    tunedLauncherFlywheelVelocity.get(),
                    Radians.of(tunedLauncherHoodRadians.get()),
                    tunedLauncherIndexerVelocity.get()));
        } else {
            DriveParameters driveParameters = new DriveParameters(
                    -driverController.getLeftY(), -driverController.getLeftX(), driverController.getRightX());

            if (driverController.getLeftTrigger() > OperatorConstants.TRIGGER_THRESHOLD) {
                if (driverController.getRightTrigger() > OperatorConstants.TRIGGER_THRESHOLD) {
                    superstructure.setState(new SuperState.LaunchAndIntake(driveParameters));
                } else {
                    superstructure.setState(new SuperState.Intake(driveParameters));
                }
            } else if (driverController.getRightTrigger() > OperatorConstants.TRIGGER_THRESHOLD) {
                superstructure.setState(new SuperState.Launch(driveParameters));
            } else if (driverController.getRightBumperButton()) {
                superstructure.setState(new SuperState.Extake(driveParameters));
            } else {
                superstructure.setState(new SuperState.Operate(driveParameters));
            }
        }

        super.execute();
    }

    /** Logs any desired outputs from the whole robot. */
    @Override
    protected void logOutputs() {
        robotState.log(name + "/Robot State");
        super.logOutputs();
    }
}
