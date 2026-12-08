# Game Setup BVA

### Method under test: validatePlayerCount
|                                  | State of the System    | Expected output             | Implemented?             |
|----------------------------------|------------------------|-----------------------------|--------------------------|
| TC1_ValidateMinimumSizeGame      | playerCount is 2       | The playerCount is accepted | :white_check_mark:        |
| TC2_ValidateBelowMinimumSizeGame | playerCount is 1       | The playerCount is rejected | :white_check_mark:        |
| TC3_ValidateMaximumSizeGame      | playerCount is 6       | The playerCount is accepted | :white_check_mark:        |
| TC4_ValidateAboveMaximumSizeGame | playerCount is 7       | The playerCount is rejected | :white_check_mark:        |
| TC5_ValidateINT_MAX              | playerCount is INT_MAX | The playerCount is rejected | :white_check_mark:        |
| TC6_ValidateINT_MIN              | playerCount is INT_MIN | The playerCount is rejected | :white_check_mark: |
| TC7_ValidateInRangeOfValidGame   | playerCount is 4       | The playerCount is accepted | :white_check_mark: |

### Method under test: createPlayers
|                                                 | State of the System                                                                                 | Expected output                                                                                           | Implemented? |
|-------------------------------------------------|-----------------------------------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------|-------------|
| TC1_CreatePlayersBasic                          | Standard list of names and colors of matching length are used.                                      | createPlayer should initilize the private field Players successfully with a list of Player instances.     | :white_check_mark:          |
| TC2_CreatePlayersUnequalListLengthSmallerNames  | Names list is shorter than the color list (names has fewer elements, index mismatch).               | createPlayer should throw an error. It is not possible to create valid Players list.                      | :white_check_mark:          |
| TC3_CreatePlayersUnequalListLengthSmallerColors | Colors list is shorter than the names list (colors has fewer elements, index mismatch).             | createPlayer should throw an error. It is not possible to create valid Players list.                      | :white_check_mark:          |
| TC4_CreatePlayersBothListsEmpty                 | Both lists, colors and names, are empty.                                                            | createPlayer should throw an error. This should propogate up from the validatePlayerCount method.         | :white_check_mark:          |
| TC5_CreatePlayersBothListsOversized             | Both lists, colors and names, have an equal number of elements greater than the maximum allowed, 6. | createPlayer should throw an error. This should propogate up from the validatePlayerCount method.         | :white_check_mark:          |
| TC6_CreatePlayersBasicRepeatNames               | Standard list of names and colors of matching length are used, but some names are repeated.         | createPlayer should throw an error. It is not permitted to include duplicate names.                       | :white_check_mark:          |
| TC7_CreatePlayersBasicRepeatColors              | Standard list of names and colors of matching length are used, but some colors are repeated.        | createPlayers should throw an error because validateUniqueColors rejects repeated colors.                | :white_check_mark:          |
| TC8_CreatePlayersBasicMaxLen                    | Standard list of names and colors of matching length are used. Maximum number of players.           | createPlayer should initilize the private field Players successfully with a list of Player instances.     | :white_check_mark:          |
| TC9_CreatePlayersBasicMinLen                    | Standard list of names and colors of matching length are used. Minimum number of players.           | createPlayer should initilize the private field Players successfully with a list of Player instances.     | :white_check_mark:          |
| TC10_CreatePlayersReplacesExistingPlayersOnSecondCall | Same service instance receives a second valid createPlayers call with different names and colors | second call replaces prior players instead of appending them | :white_check_mark:          |

### Method under test: validateUniqueColors
|                                   | State of the System                                                                           | Expected output                                                            | Implemented? |
|-----------------------------------|-----------------------------------------------------------------------------------------------|----------------------------------------------------------------------------|-------------|
| TC1_ValidateUniqueColorsNoRepeats | List colors, of type PlayerColors, contains a list of non-repeating, valid, colors.           | This is unique, so no error should be thrown. List accepted.               | :white_check_mark:          |
| TC2_ValidateUniqueColorsRepeats   | List colors, of type PlayerColors, contains a list of repeating, but otherwise valid, colors. | This is a non-unique list, so an error should be thrown. List rejected.    | :white_check_mark:          |
| TC3_ValidateUniqueColorsEmpty | List colors, of type PlayerColors, contains an empty list.                                    | This is unique, albeit empty, so no error should be thrown. List accepted. | :white_check_mark:          |
| TC4_ValidateUniqueColorsManyRepeats   | List colors, of type PlayerColors, contains a list of repeating, but otherwise valid, colors. | This is a non-unique list, so an error should be thrown. List rejected.    | :white_check_mark:          |

### Method under test: createNewGame
|                                       | State of the System                           | Expected output                                                          | Implemented?       |
|---------------------------------------|-----------------------------------------------|--------------------------------------------------------------------------|--------------------|
| TC1_Create_Game_Function_Requirements | List colors, List of PlayerColors, all valid, | Should return created GameState with valid players and territories added | :white_check_mark: |

### Method under test: initializeTurnOrder
|                                              | State of the System                                                   | Expected output                                      | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1_initializeTurnOrder_containsEveryPlayerExactlyOnce | GameState has 4 players and no turn order set                   | Turn order contains each player exactly once         | :white_check_mark: |
| TC2_initializeTurnOrder_usesInjectedRandomOrder | GameState has 4 players and seeded Random is provided             | Turn order matches seeded shuffle order              | :white_check_mark: |
| TC3_initializeTurnOrder_keepsExistingTurnOrder | GameState already has turn order set                              | Existing turn order remains unchanged                | :white_check_mark: |

### Method under test: initializeTerritoryDraft
|                                              | State of the System                                                   | Expected output                                      | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1_initializeTerritoryDraft_createsFortyTwoUnownedTerritories | GameState has initialized turn order and setup begins        | 42 unowned territories are created                   | :white_check_mark: |
| TC2_initializeTerritoryDraft_selectsFirstPlayerInTurnOrder | GameState has initialized turn order and setup begins          | Current player is the first player in turn order     | :white_check_mark: |
| TC3_initializeTerritoryDraft_setsTerritorySelectionStage | GameState has initialized turn order and setup begins          | Setup stage becomes `TERRITORY_SELECTION`           | :white_check_mark: |
| TC4_initializeTerritoryDraft_rejectsMissingTurnOrder | GameState has no turn order                                    | IllegalStateException                                | :white_check_mark: |
| TC5_initializeTerritoryDraft_setsGamePhaseToSetup | GameState starts in a different phase with valid turn order     | Game phase becomes `SETUP`                           | :white_check_mark: |

### Method under test: `canPlaceInitialArmies(GameState gameState, Player player, Territory territory, int armies)`
|                                              | State of the System                                                   | Expected output                                      | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------|--------------------|
| TC6_canPlaceInitialArmies_validPlacement     | Game is in `SETUP`, setup stage is `INITIAL_ARMY_PLACEMENT`, current player matches, territory is owned by player, and armies are within range | true | :white_check_mark: |
| TC7_canPlaceInitialArmies_rejectsWrongPhase  | Game is not in `SETUP`, other inputs are valid                         | false                                                | :white_check_mark: |
| TC8_canPlaceInitialArmies_rejectsWrongSetupStage | Game is in `SETUP` but setup stage is not `INITIAL_ARMY_PLACEMENT`  | false                                                | :white_check_mark: |
| TC9_canPlaceInitialArmies_rejectsMissingTerritory | Territory is not present in `gameState.getTerritories()`           | false                                                | :white_check_mark: |

### Method under test: findNextSetupPlayer
|                                              | State of the System                                                   | Expected output                                      | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1_findNextSetupPlayer_rejectsMissingCurrentPlayer | Current player is not present in the turn order                | IllegalStateException                                | :white_check_mark: |
| TC2_findNextSetupPlayer_wrapsBackToCurrentPlayer | Only the current player has remaining setup armies           | Returns the current player after wrapping through turn order | :white_check_mark: |

### Method under test: completeSetup
|                                              | State of the System                                                   | Expected output                                      | Implemented?       |
|----------------------------------------------|-----------------------------------------------------------------------|------------------------------------------------------|--------------------|
| TC1_completeSetup_rejectsNoActivePlayerInTurnOrder | Setup is ready to complete, but no active player appears in the turn order | IllegalStateException                                | :white_check_mark: |
| TC2_completeSetup_rejectsWrongGamePhase | Game is in `ATTACK`, setup stage is ready, and setup is otherwise complete | IllegalStateException | :white_check_mark: |
| TC3_completeSetup_rejectsWrongSetupStage | Game is in `SETUP`, but setup stage is not `INITIAL_ARMY_PLACEMENT` | IllegalStateException | :white_check_mark: |
| TC4_completeSetup_completesWhenReady | Game is in `SETUP`, setup stage is `INITIAL_ARMY_PLACEMENT`, and all territories are owned | Game advances to `REINFORCEMENT` with setup marked complete | :white_check_mark: |

### Method under test: setupOrchestration
|                                                         | State of the System                                                           | Expected output                                                                                                                             | Implemented? |
|---------------------------------------------------------|-------------------------------------------------------------------------------|---------------------------------------------------------------------------------------------------------------------------------------------|-------------|
| TC1_shouldInitializeTurnOrderAfterSetup                 | Lists of unique and valid PlayerColors and names, allows for valid creation.  | GameState is properly orchestrated, TurnOrder is not null.                                                                                  | :white_check_mark:          |
| TC2_shouldSetCurrentPlayerToFirstPlayerInTurnOrder      | Lists of unique and valid PlayerColors and names, allows for valid creation.  | GameState is properly orchestrated, First Player is not null, and is a player object.                                                       | :white_check_mark:          |
| TC3_shouldSetGamePhaseToReinforcementWhenSetupCompletes | Lists of unique and valid PlayerColors and names, allows for valid creation.  | GameState is properly orchestrated. GamePhase is correctly set to GamePhase.Reinforcement                                                   | :white_check_mark:          |
| TC4_shouldReturnFullyInitializedGameState               | Lists of unique and valid PlayerColors and names, allows for valid creation.  | GameState is properly orchestrated, Territories and Player numbers are correct, as well as other requirements for game State initialization | :white_check_mark:          |

### Method under test: validateNameProperties
|                       | State of the System                                                                                                 | Expected output                                      | Implemented? |
|-----------------------|---------------------------------------------------------------------------------------------------------------------|------------------------------------------------------|-------------|
| TC1_UniqueNameTooLong | One of multiple names is too long to be accepted by the system. No repeated names. Valid number of names.           | The system throws and error and rejects the name.    | :white_check_mark:          |
| TC2_UniqueNameMaxLen  | One of multiple names is the maximum length to be accepted by the system. No repeated names. Valid number of names. | The system works normally and generates a name list. | :white_check_mark:          |

### Method under test: validateUniqueNames
|                                         | State of the System                                                       | Expected output                                    | Implemented? |
|-----------------------------------------|---------------------------------------------------------------------------|----------------------------------------------------|-------------|
| TC1_multipleOtherwiseValidRepeatedNames | Two normally valid names are entered as repeats. A third+ name is unqiue. | The system throws and error and rejects the names. | :white_check_mark:          |
| TC2_multipleOtherwiseValidNoRepeatedNames | All three names are entered as unique. Otherwise valid.                   | The system works normally and generates a name list. | :white_check_mark:          |


