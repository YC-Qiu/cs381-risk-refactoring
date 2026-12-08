# SetupSimulationService BVA

### Method under test: `SetupSimulationService()`
|                                              | State of the System                                      | Expected output                                      | Implemented?       |
|----------------------------------------------|----------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1: Default constructor creates service    | No injected `Random` is provided                          | Service constructs successfully and can create the default game | :white_check_mark: |

### Method under test: `createDefaultTwoPlayerGame()`
|                                              | State of the System                                      | Expected output                                      | Implemented?       |
|----------------------------------------------|----------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1: Creates default two-player game         | Service is created with a seeded `Random`                | GameState contains players Ada and Bob in that order | :white_check_mark: |

### Method under test: `simulateTerritorySelection(GameState gameState)`
|                                              | State of the System                                                   | Expected output                                               | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|---------------------------------------------------------------|--------------------|
| TC1: Assigns every territory                 | GameState is in `TERRITORY_SELECTION` with unclaimed territories      | Every territory has an owner                                  | :white_check_mark: |
| TC2: Places one army on every territory      | GameState is in `TERRITORY_SELECTION` with unclaimed territories      | Every territory has army count 1                              | :white_check_mark: |
| TC3: Balances territory counts              | GameState is in `TERRITORY_SELECTION` with 2 players                  | Controlled territory counts differ by at most 1               | :white_check_mark: |
| TC4: Enters initial army placement phase    | GameState is in `TERRITORY_SELECTION` with a valid draft to complete  | Setup stage becomes `INITIAL_ARMY_PLACEMENT` and phase remains `SETUP` | :white_check_mark: |
| TC5: Rejects invalid setup stage            | GameState setup stage is `INITIAL_ARMY_PLACEMENT`                     | IllegalStateException                                         | :white_check_mark: |
| TC6: Uses shuffled draft order              | GameState has 42 unclaimed territories and 2 players                  | Ownership follows the seeded shuffled order                    | :white_check_mark: |

### Method under test: `simulateInitialArmyPlacement(GameState gameState)`
|                                              | State of the System                                                        | Expected output                                                                 | Implemented?       |
|----------------------------------------------|----------------------------------------------------------------------------|---------------------------------------------------------------------------------|--------------------|
| TC1: Starts first reinforcement turn         | GameState is in `INITIAL_ARMY_PLACEMENT` after territory selection        | Current player receives calculated reinforcements; other player armies stay 0   | :white_check_mark: |
| TC2: Uses only owned territories             | GameState is in `INITIAL_ARMY_PLACEMENT` with territories assigned        | Initial armies are placed only on territories owned by each player              | :white_check_mark: |
| TC3: Enters reinforcement phase              | GameState is in `INITIAL_ARMY_PLACEMENT` and setup is complete            | Game phase becomes `REINFORCEMENT`; setup stage becomes `COMPLETE`              | :white_check_mark: |
| TC4: Rejects wrong setup stage               | GameState setup stage is `TERRITORY_SELECTION`                            | IllegalStateException                                                           | :white_check_mark: |
| TC5: Rejects player with no territories      | GameState is in `INITIAL_ARMY_PLACEMENT` and current player owns none     | IllegalStateException                                                           | :white_check_mark: |

### Method under test: `simulateReinforcementPlacement(GameState gameState)`
|                                              | State of the System                                                   | Expected output                                                   | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|-------------------------------------------------------------------|--------------------|
| TC1: Places every reinforcement army         | GameState is in `REINFORCEMENT` with current player having reinforcements | Current player's controlled territories gain all remaining armies | :white_check_mark: |
| TC2: Uses only owned territories             | GameState is in `REINFORCEMENT` with two players                     | Other player's territories are unchanged                         | :white_check_mark: |
| TC3: Enters attack phase                      | GameState is in `REINFORCEMENT` with all reinforcements placed       | Game phase becomes `ATTACK`                                       | :white_check_mark: |
| TC4: Rejects wrong phase                     | GameState phase is `SETUP`                                           | IllegalStateException                                             | :white_check_mark: |
| TC5: Rejects player with no territories      | GameState is in `REINFORCEMENT` and current player owns none         | IllegalStateException                                             | :white_check_mark: |

### End-to-end setup flow
|                                              | State of the System                                                   | Expected output                                                   | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|-------------------------------------------------------------------|--------------------|
| TC1: Seeded simulation is deterministic      | Two full setup runs use the same `Random` seed                        | Owner names and army counts match across both runs                | :white_check_mark: |

