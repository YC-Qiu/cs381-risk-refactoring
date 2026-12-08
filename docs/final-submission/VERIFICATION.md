# Verification and walkthrough

## Recorded results

| Check | Result | Evidence |
| --- | --- | --- |
| Original baseline tests | 424/424 passed | `evidence/baseline-tests.txt` |
| Refactored tests | 438/438 passed; none skipped | `evidence/refactored-tests.txt` |
| Checkstyle main / UI / test | Passed using repository configurations | `evidence/checkstyle-*.txt` |
| Full Java module compilation | Passed, including `module-info.java` | `evidence/module-compile.txt` |
| Gradle build | Passed on GitHub Actions / Ubuntu / JDK 11 | `evidence/ci-build.txt` |
| SpotBugs / JaCoCo | Configured checks and report generation passed in CI | CI verification-reports artifact |
| PIT | 497/521 mutants killed (95% rounded); mutated-class line coverage 891/911 (98%) | `evidence/ci-build.txt` |
| Interactive JavaFX walkthrough | Pending | Checklist below |

Tests used JDK 11.0.29, JavaFX 17.0.2, JUnit Jupiter 5.10.0 / Platform 1.10.0, EasyMock 5.4.0, Objenesis 3.4, and Byte Buddy 1.14.18 from the local dependency cache. All main/test sources were compiled and the JUnit launcher selected the compiled classpath root. Checkstyle 10.23.0 used the existing main, UI, and test XML configurations separately. The later change to PIT target patterns adds the controller package but does not change compiled Java source.

## Commands for a normal checkout

The final code passed [GitHub Actions run 48160636866](https://github.com/YC-Qiu/cs381-risk-refactoring/actions/runs/48160636866) at commit `123269960067ccc4b0a6a2aba8d7f6bdbbe94344`. The initial CI run identified a possible null defender in the controller; explicit conquest preconditions and regression assertions resolved it. Full Gradle verification then passed without disabling any checks. PIT includes `controller.*`; its line coverage is for mutated classes only, not whole-application or GUI coverage. The local Gradle daemon limitation did not affect the successful Ubuntu build.

Use JDK 11 and allow the first Gradle dependency download. From the repository root on Windows:

```powershell
.\gradlew.bat run
.\gradlew.bat test -x pitest -x jacocoTestReport
.\gradlew.bat checkstyleMain checkstyleUi checkstyleTest
```

On macOS/Linux use `./gradlew` instead. The original `test` task finalizes with JaCoCo and PIT; exclusions above run just the JUnit suite. Run `./gradlew build` for the original full build pipeline, which also runs mutation analysis and other configured checks. Passing direct JUnit/Checkstyle checks does not imply that entire pipeline passed.

## Manual walkthrough — not yet recorded as passed

Keep all six simulation flags in `ui.Main` false.

1. Start a two-player game with distinct names/colors. Check that a selected color cannot be reused and the current player is visible.
2. Claim all 42 territories in the shown order. Check that occupied territories cannot be claimed again.
3. Place the remaining starting armies on owned territories. Check that turn rotation and automatic transition to reinforcement are correct.
4. Place all reinforcements. Check the displayed allocation and automatic transition to ATTACK.
5. Select an enemy target and adjacent owned source. Cancel once, then confirm a battle. Check the displayed dice and army changes. After a conquest, complete the required movement before ending ATTACK.
6. Enter FORTIFY. Transfer one army along an owned path and confirm that at least one stays at the source. End the phase and check that the next active player receives reinforcements.
7. Continue to elimination and victory, or use a separate controlled development fixture. Check the winner screen and that further gameplay is unavailable. Restore normal simulation settings before submission.

The deterministic controller tests already exercise conquest, elimination, victory, invalid movement, invalid dice, rejected phase transitions, and unchanged state on failed turn initialization. This checklist covers the additional visual/event-loop behavior.

## Submission checklist

- Final report follows the supplied Option 2 headings.
- `before.puml` and `after.puml` provide required class diagram source.
- Source and assets are included; generated classes and dependency caches are excluded.
- Repository link must resolve to the uploaded implementation before submission.
- Milestone 2 is waived in the supplied project introduction.
- Historical weekly work or milestone submission is not inferred from the new repository's commits.
