# GameLoopService Tests

### Methods under test: resolvePostConquestState and resolveEndOfTurn

| Test ID                                                             | State of the System                                                                    | Expected Output                                                                    | Implemented?          |
|---------------------------------------------------------------------|----------------------------------------------------------------------------------------|------------------------------------------------------------------------------------|------------------------|
| TC1_shouldContinueGameWhenNoPlayerIsEliminatedAndNoOneHasWon        | Player still controls territories; multiple active players remain; game not finished.  | No elimination occurs; active player count remains 2; gameFinished remains false.  | :white_check_mark:     |
| TC2_shouldEliminatePlayerAfterLastTerritoryIsLost                   | A player has 0 controlled territories after conquest; 3 active players initially.      | Player is eliminated; activePlayers reduced from 3 to 2.                           | :white_check_mark:     |
| TC3_shouldEndGameImmediatelyWhenOnlyOnePlayerRemainsPostElimination | One player has all territories; the other has 0; elimination leaves one active player. | Game ends immediately; gameFinished = true; phase set to ENDGAME.                  | :white_check_mark:     |
| TC4_shouldEndGameImmediatelyWhenOnlyOnePlayerRemainsInTurnChange    | Only one active player exists at end of turn; game not yet marked finished.            | resolveEndOfTurn triggers win condition; phase becomes ENDGAME.                    | :white_check_mark:     |
| TC5_shouldPassTurnOnlyWhenGameHasNotEnded_Ex1                       | Three active players; currentPlayer = player1; game not finished.                      | Turn passes to player2; activePlayers unchanged.                                   | :white_check_mark:     |
| TC6_shouldPassTurnOnlyWhenGameHasNotEnded_Ex2                       | Three active players; currentPlayer = player2; game not finished.                      | Turn passes to player3; activePlayers unchanged.                                   | :white_check_mark:     |
| TC7_shouldPassTurnOnlyWhenGameHasNotEnded_Ex3                       | Three active players; currentPlayer = player3; game not finished.                      | Turn wraps around to player1; activePlayers unchanged.                             | :white_check_mark:     |
| TC8_shouldSkipEmptyPlayersWhenAdvancingTurn                         | Three players in turn order, but the next player has no territories.                   | Turn skips the empty player and advances to the next occupied player.              | :white_check_mark:     |

