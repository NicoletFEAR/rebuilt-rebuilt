# Development guide

This guide covers local setup, the everyday development loop, simulation, replay,
the units generator, and the checks that must pass before a pull request.

## 1. Install the toolchain

1. Install **WPILib 2027.1-1.0-beta** with the official installer.
2. Use the bundled **Java 25** JDK.
3. Confirm Gradle can see the toolchain:

   ```sh
   ./gradlew javaToolchains
   ```

   The output should list a Java 25 installation.

> The GradleRIO plugin version and the local WPILib install can differ during the
> alpha cycle. The build resolves dependencies from the remote WPILib Maven
> repositories when a local artifact is missing.

## 2. Everyday loop

```sh
# Format first. This is fast and keeps diffs clean.
./gradlew spotlessApply

# Compile and run the fast test suite.
./gradlew test

# Run every verification gate before pushing.
./gradlew check
```

`check` includes Spotless, Error Prone, NullAway, ArchUnit, unit tests, and both
JaCoCo coverage ratchets.

## 3. Simulation

```sh
./gradlew simulateJava
```

The simulation GUI is enabled unless `REPLAY` is set. The robot code uses
`DriverStationSim` to set a simulated alliance and team number.

## 4. Replay

AdvantageKit writes `.wpilog` files on the robot and in simulation. Replay a log
with:

```sh
./gradlew replayWatch
```

Use the AdvantageScope / ReplayWatch UI to open the log. Because every hardware
interaction goes through an IO interface, replay exercises the same control code
that ran on the robot.

## 5. Units generator

`src/main/resources/units.json` defines every quantity and unit. To add or change a
unit, edit that file and rebuild.

Never edit files under `build/generated/sources/units/java`; they are overwritten.
See [tools/units-generator/README.md](../tools/units-generator/README.md) for the
spec format.

## 6. Testing and coverage

```sh
./gradlew test
./gradlew jacocoTestReport
./gradlew jacocoTestCoverageVerification
./gradlew jacocoLibCoverageVerification
```

Reports:

- HTML: `build/reports/tests/test/index.html`
- JUnit XML: `build/test-results/test`
- JaCoCo HTML: `build/reports/jacoco/test/html/index.html`
- JaCoCo XML: `build/reports/jacoco/test/jacocoTestReport.xml`

Coverage thresholds are ratchets. Raise them when you add tests; do not lower them
without an explicit review decision.

## 7. Mutation testing

```sh
./gradlew mutationTest
```

PIT mutates the library and robot packages, runs the test suite against each
mutant, and writes:

- HTML: `build/reports/pitest/index.html`
- XML: `build/reports/pitest/mutations.xml`

Mutation testing is intentionally not part of `check` because it takes minutes. CI
runs it weekly and on demand. To scope a local run:

```sh
./gradlew mutationTest -PmutationTargetClasses=com.nicoletfear.lib.units.*
```

The mutation threshold is a ratchet (`-PmutationThreshold`, default `15`). Raise it
as test strength improves.

## 8. Build changes

- Put third-party versions in `gradle/libs.versions.toml`.
- Put build logic in the appropriate `gradle/*.gradle` script:
  - `versioning.gradle` — generated build metadata
  - `units.gradle` — units generation
  - `deploy.gradle` — WPILib deploy, simulation, fat jar
  - `testing.gradle` — tests, coverage, mutation testing
  - `quality.gradle` — formatting and static analysis
- Keep `build.gradle` focused on project identity, dependency declarations, and
  script order.
- Run `./gradlew check` after every build change.

## 9. Git hooks (optional)

If you use [pre-commit](https://pre-commit.com/), install the hooks once:

```sh
pre-commit install
```

The hooks run basic file hygiene checks and `./gradlew spotlessApply` before
every commit, so you don't have to worry about committing unformatted code.

## 10. Troubleshooting strange errors

| Symptom | Likely cause | Fix |
| --- | --- | --- |
| `wpiutiljni could not be loaded` | Missing native library path | Run through Gradle (`test`, `simulateJava`); do not invoke tests from a bare IDE classpath. |
| `spotlessCheck` fails | Unformatted file | Run `./gradlew spotlessApply` in the terminal. |
| Coverage verification fails | New code without tests | Add tests or discuss a threshold change in the PR. |
| PIT minion fails with native library errors | PIT did not inherit `java.library.path` | Use the Gradle `mutationTest` task, which forwards the WPILib native path. |
