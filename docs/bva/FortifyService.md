# Game Setup BVA

### Method under test: constructors
|                                              | State of the System                         | Expected output                      | Implemented?         |
|----------------------------------------------|---------------------------------------------|--------------------------------------|----------------------|
| TC0_defaultConstructor_instantiatesSuccessfully | Service is created with the no-arg constructor | Service is constructed successfully | :white_check_mark:   |

### Method under test: canFortify
|                                                         | State of the System                                                                 | Expected output       | Implemented?         |
|---------------------------------------------------------|-------------------------------------------------------------------------------------|-----------------------|----------------------|
| T1_shouldAllowFortifyBetweenConnectedOwnedTerritories   | One Player, three adjacent territories, A - B - C, valid movement through all three | Valid Movement        | :white_check_mark:   |
| T2_shouldRejectFortifyWhenSourceIsNotOwnedByPlayer      | Three territories A - B - C Player 1 owns dest (C and B), player 2 owns src (A)     | Movement is rejected  | :white_check_mark:   |
| T3_shouldRejectFortifyWhenDestinationIsNotOwnedByPlayer | Three territories A - B - C Player 2 owns dest (C and B), player 1 owns src (A)     | Movement is rejected  | :white_check_mark:   |
| T6_shouldRejectFortifyWhenSourceHasOnlyOneArmy          | Player 1 owns dest & src, src has 1 army.                                           | Movement is rejected  | :white_check_mark:   |
| T7_shouldRejectFortifyWhenSourceHasZeroArmies            | Player 1 owns dest & src, src has 0 armies.                                         | Movement is rejected  | :white_check_mark:   |
| T8_shouldRejectFortifyWhenSourceHasOneArmyAndMoveIsZero  | Player 1 owns dest & src, src has 1 army, armiestoMove is 0                         | Movement is rejected  | :white_check_mark:   |
| T8_shouldRejectFortifyWhenMoveWouldLeaveSourceEmpty     | Player 1 owns dest & src, src has 5 armies, armiestoMove is 5                       | Movement is rejected  | :white_check_mark:   |
| T9_shouldRejectFortifyWhenSourceAndDestinationAreSameTerritory | Player 1 selects the same territory as both source and destination | Movement is rejected | :white_check_mark:   |
| T10_shouldRejectFortifyWhenPhaseIsNotFortify | Game state is in ATTACK phase, but the rest of the fortify inputs are valid | Movement is rejected | :white_check_mark:   |

### Method under test: areConnectedThroughOwnedTerritories
|                                                             | State of the System                                                                 | Expected output       | Implemented?         |
|-------------------------------------------------------------|-------------------------------------------------------------------------------------|-----------------------|----------------------|
| T1_shouldAllowFortifyBetweenConnectedOwnedTerritories       | One Player, three adjacent territories, A - B - C, valid movement through all three | Valid Movement        | :white_check_mark:   |
| T2_shouldRejectFortifyWhenSourceIsNotOwnedByPlayer          | Three territories A - B - C Player 1 owns dest (C and B), player 2 owns src (A)     | Movement is Rejected  | :white_check_mark:   |
| T3_shouldRejectFortifyWhenDestinationIsNotOwnedByPlayer     | Three territories A - B - C Player 2 owns dest (C and B), player 1 owns src (A)     | Movement is Rejected  | :white_check_mark:   |
| T4_shouldRejectFortifyWhenTerritoriesAreNotConnected1Player | SRC and DEST owned by Player 1, not connected                                       | Movement is rejected  | :white_check_mark:   |
| T4_shouldRejectFortifyWhenTerritoriesAreNotConnected2Player | Three territories A - B - C, Player 1 owns A and C, player 2 owns B                 | Movement is rejected  | :white_check_mark:   |

### Method under test: fortify
|                                                              | State of the System                                                                                            | Expected output                                                                                       | Implemented?         |
|--------------------------------------------------------------|----------------------------------------------------------------------------------------------------------------|-------------------------------------------------------------------------------------------------------|----------------------|
| TC8_shouldMoveArmiesFromSourceToDestinationAfterValidFortify | One Player, two adjacent territories, valid movement                                                           | Movement is completed, no errors thrown                                                               | :white_check_mark:   |
| TC9_shouldDecreaseSourceArmyCountAfterFortify                | Player 1 owns dest with 5 armies, owns src with 1 army, both adjacent, player moves 2 armies from src to dest  | Valid Movement, dest new armies value is 3                                                            | :white_check_mark:   |
| TC10_shouldIncreaseDestinationArmyCountAfterFortify          | Player 1 owns dest with 5 armies,  owns src with 1 army, both adjacent, player moves 2 armies from src to dest | Valid Movement, src new armies value is 3                                                             | :white_check_mark:   |
| TC11_shouldAllowPlayerToSkipFortify                          | Player 1 owns dest with 5 armies,  owns src with 1 army, both adjacent, player choose to skip fortify          | All initial conditions stay the same                                                                  | :white_check_mark:   |
| TC12_shouldPassTurnToNextPlayerAfterFortify                  | 2 Players, each own two adjacent territiories, player 1 moves 2 armies from their src to dest                  | After movement, currentPlayer in GameState is changed to Player 2                                     | :white_check_mark:   |
| TC13_shouldPassTurnToNextPlayerAfterSkipFortify              | 2 Players, each own two adjacent territiories, player elects to skip fortification                             | All initial conditions stay the same, except for GameState current player getting changed to player 2 | :white_check_mark:   |

