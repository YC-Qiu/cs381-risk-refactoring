# Attack Service BVA

### Method under test: `AttackService()`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| defaultConstructor_initializesService | A new `AttackService` is created with the default constructor. | Service is created successfully. | :white_check_mark: |

### Method under test: `canAttack(Player attacker, Territory from, Territory to)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| T1_shouldAllowAttackIfTerritoriesAdjacentAndOwnedByDifferentPlayers | Two adjacent territories owned by different players where the attacker has more than 1 army on their territory. | Valid Attack (True) | :white_check_mark: |
| TC16_shouldAllowAttackWhenAttackingTerritoryHasExactlyTwoArmies | Two adjacent territories owned by different players where the attacker has exactly 2 armies on their territory. | Valid Attack (True) | :white_check_mark: |
| T2_shouldRejectAttackIfAttackingTerritoryIsNotOwnedByCurrentPlayer | Attacking territory is owned by a player other than the attacker. Otherwise normal state. | Failed Attack (False) | :white_check_mark: |
| T3_shouldRejectAttackIfDefendingTerritoryIsOwnedByCurrentPlayer | Defending territory is owned by the attacker. Otherwise normal state. | Failed Attack (False) | :white_check_mark: |
| T4_shouldRejectAttackIfTerritoriesAreNotAdjacent | Attacking and defending territories are not adjacent. Otherwise normal state. | Failed Attack (False) | :white_check_mark: |
| T5_shouldRejectAttackIfAttackingTerritoryHasOnlyOneArmy | Attacking player has only one army available on the territory they are attacking from. Otherwise normal state. | Failed Attack (False) | :white_check_mark: |

### Method under test: `findAttackableTargets(GameState gameState)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| findAttackableTargets_returnsOnlyReachableEnemyTerritories | The current player has at least one attackable enemy territory and one unreachable enemy territory. | Only reachable enemy territories are returned. | :white_check_mark: |
| findAttackableTargets_skipsUnownedTerritories | The current player has an unowned territory and an attackable enemy territory in `gameState.getTerritories()`. | Unowned territories are skipped and not returned. | :white_check_mark: |
| findAttackableTargets_rejectsWrongPhase | The game is not in ATTACK phase when `findAttackableTargets` is called. | Failed Attack (False) and throw exception. | :white_check_mark: |

### Method under test: `findValidAttackingTerritories(GameState gameState, Territory defendingTerritory)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| findValidAttackingTerritories_returnsAdjacentOwnedSources | The current player owns adjacent and non-adjacent source territories for the target. | Only adjacent owned sources are returned. | :white_check_mark: |
| findValidAttackingTerritories_rejectsWrongPhase | The game is not in ATTACK phase when `findValidAttackingTerritories` is called. | Failed Attack (False) and throw exception. | :white_check_mark: |

### Method under test: `maximumAttackerDice(Territory territory)` / `maximumDefenderDice(Territory territory)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| maximumDice_respectsArmyAndRiskLimits | Attacking territory has 5 armies and defending territory has 4 armies. | Maximum attacker dice is 3 and maximum defender dice is 2. | :white_check_mark: |
| maximumAttackerDice_rejectsTerritoryWithOneArmy | Attacking territory has 1 army. | Failed Attack (False) and throw exception. | :white_check_mark: |
| maximumAttackerDice_returnsOneForTwoArmies | Attacking territory has exactly 2 armies. | Maximum attacker dice is 1. | :white_check_mark: |
| maximumDefenderDice_rejectsTerritoryWithNoArmies | Defending territory has 0 armies. | Failed Attack (False) and throw exception. | :white_check_mark: |
| maximumDefenderDice_returnsOneForOneArmy | Defending territory has exactly 1 army. | Maximum defender dice is 1. | :white_check_mark: |

### Method under test: `resolveBattleRound(Player attacker, Territory from, Territory to, int attackerDice, int defenderDice)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| T6_shouldAllowAttackerToRollUpToThreeDiceWhenEnoughArmiesExist | Attacker's territory is adjacent to the defender's. The attacker has 4 or more armies. The defender is a different player than the attacker. | Attack permitted. | :white_check_mark: |
| T7_shouldLimitAttackerDiceBasedOnAvailableArmies | Attacker's territory is adjacent to the defender's. The attacker has 2 armies, but requests to attack with 2. The defender is a different player than the attacker. | Attack is not permitted, throw exception. The attacker needs n+1 armies to attack. | :white_check_mark: |
| T8_shouldLimitDefenderDiceToTwoOrOneBasedOnArmyCount | Attacker's territory is adjacent to the defender's. The defender requests to defend with 3 armies and has 4 armies. The defender is a different player than the attacker. | Attack is not permitted, throw exception. The defender can at most defend with 2 armies. | :white_check_mark: |
| T9_shouldCompareHighestDiceFirst | Dice rolls are compared from highest to lowest. | Attack permitted following highest roll first logic. | :white_check_mark: |
| T10_shouldCompareHighestDiceFirstOnlyOneDefend | Dice rolls are compared from highest to lowest with only one defender die. | Attack permitted following highest roll first logic. | :white_check_mark: |
| T11_shouldApplyDefenderWinsTieRule | Attacker and defender roll equal values. | Attack permitted, but attacker fails following tie break logic. | :white_check_mark: |
| T12_defenderTrysToRollMoreDiceThanArmies | Defender attempts to roll more dice than armies available. | Attack is not permitted, throw exception. | :white_check_mark: |
| T13_shouldRejectResolveBattleRoundWhenCanAttackIsFalse | Attacker's territory is not owned by the attacker, so `canAttack` returns false before dice validation. | Attack is not permitted, throw exception. | :white_check_mark: |
| T14_shouldRejectAttackerDiceAboveMaximumAllowed | Attacker has 5 armies, attacker requests 4 dice, and the defender is a different player on an adjacent territory. | Attack is not permitted, throw exception. The attacker can roll at most 3 dice. | :white_check_mark: |

### Method under test: `executeAttackRound(GameState gameState, Territory attackingTerritory, Territory defendingTerritory, int attackerDice, int defenderDice)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| executeAttackRound_rejectsNullGameState | The game state passed into `executeAttackRound` is null. | Failed Attack (False) and throw exception. | :white_check_mark: |
| executeAttackRound_rejectsFinishedGame | The game state is marked finished before `executeAttackRound` runs. | Failed Attack (False) and throw exception. | :white_check_mark: |
| executeAttackRound_rejectsEndgamePhase | The game is in `ENDGAME` phase before the round is executed. | Failed Attack (False) and throw exception. | :white_check_mark: |
| executeAttackRound_rejectsWrongPhase | The game is not in ATTACK phase before the round is executed. | Failed Attack (False) and throw exception. | :white_check_mark: |
| executeAttackRound_rejectsMissingCurrentPlayer | The game is in ATTACK phase, but the current player is null. | Failed Attack (False) and throw exception. | :white_check_mark: |
| executeAttackRound_rejectsNonCurrentPlayerTerritory | The current player does not own the attacking territory. | Attack is not permitted, throw exception. | :white_check_mark: |
| executeAttackRound_appliesAttackerLosses | Attacker rolls lower than the defender. | Defender wins the comparison and attacker loses 1 army. | :white_check_mark: |
| executeAttackRound_appliesDefenderLosses | Attacker rolls higher than the defender. | Attacker wins the comparison and defender loses 1 army. | :white_check_mark: |
| executeAttackRound_appliesLossesExactlyOnce | Two dice are rolled on each side and each comparison is applied once. | Each loss is applied once. | :white_check_mark: |
| executeAttackRound_storesPendingConquestAtZeroDefenders | Defending territory reaches 0 armies after the round. | A pending conquest is stored. | :white_check_mark: |
| executeAttackRound_blocksAdditionalAttackWhileConquestMovePending | A conquest move is pending after the first attack round. | Additional attacks are rejected until conquest is completed. | :white_check_mark: |

### Method under test: `requiresConquestMove(Territory defendingTerritory)`
|                                                                | State of the System | Expected output | Implemented? |
|----------------------------------------------------------------|---|---|---|
| requiresConquestMove_falseWhenDefendingTerritoryStillHasArmies | Defending territory has at least 1 army. | No conquest move required. | :white_check_mark: |

### Method under test: `canCompleteConquest(GameState gameState, int armiesToMove)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| canCompleteConquest_rejectsWrongPhase | The game is not in ATTACK phase when `canCompleteConquest` is called. | Returns false. | :white_check_mark: |
| canCompleteConquest_rejectsNullGameState | `gameState` is null. | Returns false. | :white_check_mark: |
| canCompleteConquest_rejectsFinishedGame | The game is already finished. | Returns false. | :white_check_mark: |
| canCompleteConquest_rejectsMissingPendingConquest | There is no pending conquest in the game state. | Returns false. | :white_check_mark: |
| canCompleteConquest_rejectsWrongCurrentPlayer | The pending conquest exists, but the current player does not own the source territory. | Returns false. | :white_check_mark: |

### Method under test: `completeConquest(GameState gameState, int armiesToMove)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| completeConquest_transfersOwnership | A pending conquest exists and valid armies are moved. | Territory ownership transfers to the attacker. | :white_check_mark: |
| completeConquest_rejectsWrongPhase | The game is not in ATTACK phase when `completeConquest` is called, even though a pending conquest exists. | Failed Attack (False) and throw exception. | :white_check_mark: |
| completeConquest_updatesBothPlayersTerritoryLists | A pending conquest is completed. | Both players' controlled territory lists are updated. | :white_check_mark: |
| completeConquest_movesRequestedArmies | A valid conquest move is completed. | The requested armies move to the conquered territory. | :white_check_mark: |
| completeConquest_requiresFinalAttackDiceMinimum | The pending conquest requires at least the armies used in the final attack. | Too few armies are rejected. | :white_check_mark: |
| completeConquest_leavesOneArmyBehind | The source territory has enough armies to leave one behind. | One army remains on the source territory. | :white_check_mark: |
| completeConquest_rejectsTooFewArmies | Requested armies to move are below the minimum. | Failed Attack (False) and throw exception. | :white_check_mark: |
| completeConquest_rejectsTooManyArmies | Requested armies to move exceed the maximum. | Failed Attack (False) and throw exception. | :white_check_mark: |
| completeConquest_rejectsTerritoryWithDefendingArmies | The destination territory still has defending armies. | Failed Attack (False) and throw exception. | :white_check_mark: |
| completeConquest_clearsPendingConquest | A valid conquest move is completed. | Pending conquest is cleared. | :white_check_mark: |

