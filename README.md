# Architecture

This document describes the major parts of the robot application, how it's organized,
and how data flows through it.

## Package map

```text
com.nicoletfear
├── lib                         Reusable library; must not depend on robot
│   ├── estimate                Tools for estimating true values from sensor readings
│   ├── led                     LED IO and implementations
│   ├── logging                 Loggable output helpers
│   ├── module                  Motor-backed module abstractions
│   │   ├── position            Angular / linear position modules
│   │   └── velocity            Angular / linear velocity modules
│   ├── motor                   Motor IO and implementations
│   ├── sensor                  Sensor IO and implementations
│   │   ├── absencoder          Absolute encoder IO and implementations
│   │   ├── beambreak           Beam-break IO and implementations
│   │   ├── tof                 Time-of-flight IO and implementations
│   │   └── vision              Vision IO and implementations
│   ├── statemachine            State and StateMachine base classes
│   └── units                   Hand-written and generated type-safe units
└── robot                       Robot-specific composition
    ├── operator                Operator constants and bindings
    └── subsystems              Robot subsystems and superstructure
        ├── drivebase           Swerve drive and module control
        ├── intake              Arm and wheels
        └── launcher            Flywheels, hood, indexer
```

## Runtime data flow

```mermaid
flowchart TD
    Robot[Robot.robotPeriodic] --> Container[RobotContainer]
    Container --> Update[updateInputs]
    Container --> Apply[applyState]
    Container --> Execute[execute]
    Container --> Log[logOutputs]

    Update --> Super[Superstructure]
    Apply --> Super
    Execute --> Super
    Log --> Super

    Super --> Drive[Drivebase]
    Super --> Intake[Intake]
    Super --> Launcher[Launcher]

    Drive --> DriveIO[Drive / turn motor IO]
    Intake --> IntakeIO[Motor and sensor IO]
    Launcher --> LauncherIO[Motor and sensor IO]

    DriveIO --> Hardware[Real hardware or simulation]
    IntakeIO --> Hardware
    LauncherIO --> Hardware
```

The loop is intentionally split into four phases:

1. **`updateInputs()`** refreshes every IO implementation and pushes the results
   through AdvantageKit's `Logger.processInputs`.
2. **`applyState()`** maps the current superstructure state to subsystem states.
3. **`execute()`** runs each subsystem's control logic for the current state.
4. **`logOutputs()`** publishes state-machine and robot-level outputs.

Keeping these phases separate provides more structure, ensuring no step is
forgotten and making code easier to think about.

## State machines

`com.nicoletfear.lib.statemachine` provides a small base:

- `State` is the loggable state contract.
- `StateMachine<S>` tracks the current state, previous state, and entry timestamp.

Subsystems define sealed state hierarchies (for example
`Superstructure.SuperState`, `Drivebase.DrivebaseState`, `Launcher.LauncherState`)
so the compiler can verify that every state is handled. Transitions are logged with
the state name, entry time, and previous state.

## IO abstraction

Every hardware dependency follows the same shape:

```text
SomethingIO          interface: updateInputs(inputs), commands
SomethingIOInputs    data holder, processed by AdvantageKit
RealSomething        hardware-backed implementation
SimSomething         simulation-backed implementation
FakeSomething        deterministic test implementation
```

This lets unit tests exercise control logic without a roboRIO, SystemCore, or vendor
driver. Simulation implementations are selected in the subsystem factory methods;
test fakes live in `src/test/java/com/nicoletfear/lib/testutil`.

## Units generation

`src/main/resources/units.json` is the single source of truth for quantities and
units. The `generateUnits` Gradle task runs the standalone generator in
`tools/units-generator` and writes Java sources to
`build/generated/sources/units/java`.

```mermaid
flowchart LR
    Spec[src/main/resources/units.json] --> Generator[tools/units-generator]
    Generator --> Generated[build/generated/sources/units/java]
    Generated --> Compile[compileJava]
```

The generated package is added to the main source set. Never edit generated files;
change `units.json` and rerun the build. The generator is compiled for Java 21 so it
can run on the Gradle JVM, while the generated code targets Java 25.

## Build metadata

`gradle/versioning.gradle` generates
`com.nicoletfear.robot.constants.BuildConstants` with:

- project group, name, and version
- full and short git SHA
- git commit date and branch
- build timestamp (ISO-8601 and epoch milliseconds)
- dirty-tree status

`Robot` logs these values to AdvantageKit at startup.

## Lib/robot dichotomy

The `com.nicoletfear.lib` package is for reusable code that is not robot-specific,
while the `com.nicoletfear.robot` package is for classes that are robot-specific,
and thus wouldn't be useful for any other year except as examples.

Currently, ArchUnit enforces that:

> `com.nicoletfear.lib` must not depend on `com.nicoletfear.robot`.

This keeps the library reusable by other projects and prevents robot-specific
constants from leaking into shared code.

## Testing strategy

| Layer | Tool | Location |
| --- | --- | --- |
| Unit tests | JUnit 5 | `src/test/java` |
| Architecture rules | ArchUnit | `src/test/java/com/nicoletfear/ArchitectureTest.java` |
| Coverage | JaCoCo | `build/reports/jacoco` |
| Mutation testing | PIT | `build/reports/pitest` |
| Simulation | WPILib sim + AdvantageKit | `./gradlew simulateJava` |
| Replay | AdvantageKit ReplayWatch | `./gradlew replayWatch` |

Hardware-facing classes are covered indirectly through fake IO implementations.
Generated classes and build metadata are excluded from coverage because they are
either generated or trivial glue.

NOTE: This is the same as ARCHITECTURE.md
