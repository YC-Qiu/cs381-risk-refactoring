# Winner Service BVA

### Method under test: hasWon 
|                                                              | State of the System                                                                                        | Expected output                                   | Implemented?       |
|--------------------------------------------------------------|------------------------------------------------------------------------------------------------------------|---------------------------------------------------|--------------------|
| TC1_evaluateWinner_setsWinnerWhenOnePlayerOwnsAllTerritories | Player controls all 42 territories; no other players are relevant to the check.                            | hasWon returns true.                              | :white_check_mark: |
| TC2_evaluateWinner_doesNotEndGameWithMultipleOwners          | Two players each control 21 territories; no single player owns the entire map.                             | hasWon returns false for both players.            | :white_check_mark: |
| TC3_shouldSetWinnerWhenGameEnds                              | Player controls all 42 territories; gameState initially has no winner set.                                 | gameState.winner is set to the winning player.    | :white_check_mark: |
| TC4_evaluateWinner_marksGameFinished                         | Player controls all 42 territories; gameState initially marked as not finished.                            | gameState.gameFinished is set to true.            | :white_check_mark: |
