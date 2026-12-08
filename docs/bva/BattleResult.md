# BattleResult BVA

### Method under test: `BattleResult(int attackerLosses, int defenderLosses)`

|              | State of the System | Expected output | Implemented?              |
|--------------|---------------------|-----------------|---------------------------|
| TC1_constructor_setsLossCounts  | Valid attacker and defender losses (2, 1) | constructor succeeds | :white_check_mark: |
| TC2_constructor_rejectsNegativeAttackerLosses  | attacker losses is -1, defender losses is 0 | throws IllegalArgumentException | :white_check_mark: |
| TC3_constructor_rejectsNegativeDefenderLosses  | attacker losses is 0, defender losses is -1 | throws IllegalArgumentException | :white_check_mark: |

### Method under test: `getAttackerLosses()`

|              | State of the System | Expected output | Implemented?              |
|--------------|---------------------|-----------------|---------------------------|
| TC4_getAttackerLosses_returnsConstructorValue  | BattleResult created with attacker losses 3 | returns 3 | :white_check_mark: |

### Method under test: `getDefenderLosses()`

|              | State of the System | Expected output | Implemented?              |
|--------------|---------------------|-----------------|---------------------------|
| TC5_getDefenderLosses_returnsConstructorValue  | BattleResult created with defender losses 2 | returns 2 | :white_check_mark: |

