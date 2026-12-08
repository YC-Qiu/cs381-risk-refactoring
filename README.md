# Risk Game Refactoring — CS381 Final Project

Individual refactoring by Yucheng Qiu, based on Team 13’s Software Quality Engineering Risk project.

Original repository: https://github.com/nu-cs-sqe/course-project-20252603-team-13-20252603

Baseline: 8b081cdbbea0bd10b669f559608678cb08d214f8. Original team authorship is retained; the CS381 changes introduce a gameplay controller, grouped state transitions, a dice interface, and 14 regression tests.

- [Final report](docs/final-submission/Final_Report.md)
- [Submission PDF](docs/final-submission/Final_Report.pdf)
- [Initial PlantUML](docs/final-submission/before.puml) and [refactored PlantUML](docs/final-submission/after.puml)
- [Verification and manual walkthrough](docs/final-submission/VERIFICATION.md)

## Current Features

- Supports games with 2 to 6 players and unique player colors.
- Randomizes the player order once when a new game starts.
- Creates the standard 42-territory board and lets players claim unowned
  territories in the fixed turn order.
- Supports initial army placement after every territory has been claimed.
- Implements the reinforcement, attack, and fortify phases.
- Calculates territory and continent reinforcement bonuses.
- Resolves dice-based attacks, territory conquest, player elimination, and the
  win condition.
- Provides a JavaFX map, phase controls, player roster, message log, help
  dialog, and confirmation popups.

## Requirements

- JDK 11
- An internet connection for the first Gradle dependency download

The repository includes the Gradle 8.10 wrapper, so a separate Gradle
installation is not required. JavaFX 17.0.2 and the test dependencies are
resolved by Gradle.

Confirm that Java 11 is available:

```powershell
java -version
```

## Run the Application

From the repository root on Windows:

```powershell
.\gradlew.bat run
```

On macOS or Linux:

```bash
./gradlew run
```

The application opens at a fixed minimum window size of 1280 by 720.

### Development Simulation Switches

All setup and phase simulation switches in `src/main/java/ui/Main.java` are
disabled by default. Start Game opens manual player setup, followed by territory
selection, initial placement, reinforcement, attack, and fortification. The
`PLAYER_*_SIMULATION_FOR_TEST` and `PLAYER_AUTO_SKIPPED_*_FOR_TEST` constants
are development aids; leave them `false` for the submission walkthrough.

The switches are defined at the top of
[`src/main/java/ui/Main.java`](src/main/java/ui/Main.java). Set the
`PLAYER_*_SIMULATION_FOR_TEST` and `PLAYER_AUTO_SKIPPED_*_FOR_TEST` constants to
`false` to exercise the corresponding manual flow.

## Gameplay Flow

1. **Player setup:** Choose 2 to 6 players with unique colors.
2. **Territory selection:** Players claim one unowned territory at a time in
   the randomized turn order. Each claimed territory starts with one army.
3. **Initial army placement:** Players take turns placing their remaining
   starting armies on territories they own.
4. **Reinforcement:** Place all available reinforcements before continuing.
5. **Attack:** Select an enemy territory and then an adjacent owned territory
   from which to attack. End the phase with the phase button.
6. **Fortify:** Move armies between connected territories you own, or end the
   phase without moving armies.
7. **Endgame:** A player wins after controlling all territories.

Territory markers show army count and ownership color. The in-game **Help**
button provides a summary of the controls for the current build.

## Build and Verification

Run the complete configured build:

```powershell
.\gradlew.bat build
```

Run the test suite:

```powershell
.\gradlew.bat test
```

The `test` task also generates JaCoCo coverage and PIT mutation-testing reports,
so it can take longer than a normal unit-test run.

Useful verification tasks:

```powershell
.\gradlew.bat check
.\gradlew.bat checkstyleMain
.\gradlew.bat checkstyleTest
.\gradlew.bat checkstyleUi
.\gradlew.bat spotbugsMain
.\gradlew.bat pitest
```

Generated reports are written to:

- Unit tests: `build/reports/tests/test/index.html`
- JaCoCo coverage: `build/reports/jacoco/index.html`
- PIT mutation testing: `build/reports/pitest/index.html`
- Checkstyle: `build/reports/checkstyle/`
- SpotBugs: `build/reports/spotbugs/spotbugs.html`

## Runtime Image

Create a self-contained runtime image with `jlink`:

```powershell
.\gradlew.bat jlink
```

On Windows, launch the generated image with:

```powershell
.\build\image\bin\Risk.bat
```

The generated runtime is platform-specific and is stored under `build/image/`.

## Project Structure

```text
src/main/java/
|-- domain/    Board constants and territory catalog data
|-- controller/ Gameplay use-case boundary, independent of JavaFX
|-- model/     Game state, players, territories, phases, and battle results
|-- service/   Setup, reinforcement, attack, fortify, game-flow, and win logic
`-- ui/        JavaFX application, screens, popups, and board layout

src/main/resources/ui/   Images and CSS used by the JavaFX interface
src/test/java/           JUnit tests organized by production package
config/                  Checkstyle configuration and report styles
docs/                    Requirements, design notes, BVA tables, and reports
```

## Documentation

- [Assignment Risk rulebook](docs/requirements/a3-risk-rulebook.pdf)
- [Boundary-value analysis tables](docs/bva/)
- [Implementation backlog](docs/design/user_story/github-issues-backlog.md)

## Technology

- Java 11
- JavaFX 17
- Gradle 8.10 with Kotlin build scripts
- JUnit 5 and EasyMock
- Checkstyle, SpotBugs, JaCoCo, and PIT
- GitHub Actions

## Contributors

- Samuel Grayson
- Connor King
- Luke Wejman
- Yucheng Qiu

## Project Note

This is a coursework project focused on applying software quality practices to
an actively developed game implementation. It is not affiliated with or
endorsed by the publishers of Risk.

## Original SQE Project Notes/Exceptions
- UI and Tests have their own unique (looser) checkstyle rules that better fit their code. Please see the config folder for details
- Emphasis was not put into UI for mutation testing or code coverage during testing, as it was out of scope
- This project was extended to be due 2 days after the due date so that all code could be completed to our standards
