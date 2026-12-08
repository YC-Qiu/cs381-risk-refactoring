# Verification and walkthrough

## Recorded results

| Check | Result | Evidence |
| --- | --- | --- |
| Original baseline tests | 424/424 passed | `evidence/baseline-tests.txt` |
| Refactored tests | 438/438 passed; none skipped | `evidence/refactored-tests.txt` |
| Checkstyle main / UI / test | Passed using repository configurations | `evidence/checkstyle-*.txt` |
| Full Java module compilation | Passed, including `module-info.java` | `evidence/module-compile.txt` |
| Gradle build | Not completed: daemon connection failed locally | Direct compilation and JUnit used instead |
| SpotBugs / JaCoCo / PIT | Not completed | No scores claimed |
| Interactive JavaFX walkthrough | Pending | Checklist below |

Tests used JDK 11.0.29, JavaFX 17.0.2, JUnit Jupiter 5.10.0 / Platform 1.10.0, EasyMock 5.4.0, Objenesis 3.4, and Byte Buddy 1.14.18 from the local dependency cache. All main/test sources were compiled and the JUnit launcher selected the compiled classpath root. Checkstyle 10.23.0 used the existing main, UI, and test XML configurations separately. The later change to PIT target patterns adds the controller package but does not change compiled Java source.

## Commands for a normal checkout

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
