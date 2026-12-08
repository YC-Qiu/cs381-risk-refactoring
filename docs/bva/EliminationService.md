# Elimination BVA

### Method under test: `eliminatePlayerIfNecessary(Player player, GameState gameState)`
| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| TC1_eliminatePlayerIfNecessary_removesPlayerWithNoTerritories | Player controls zero territories; player is present in activePlayers and turnOrder lists. | Returns true and player is removed from activePlayers list. | :white_check_mark: |
| TC2_eliminatePlayerIfNecessary_keepsPlayerWithTerritory | Player controls at least one territory; player is present in activePlayers and turnOrder. | Player remains in activePlayers list. | :white_check_mark: |
| TC3_eliminatePlayerIfNecessary_removesPlayerFromTurnOrder | Player controls zero territories and is present in turnOrder. | Player is removed from turnOrder list. | :white_check_mark: |
| TC4_shouldUpdateActivePlayerListAfterElimination | Player controls zero territories and is present in activePlayers list. | activePlayers.size() decreases by exactly one. | :white_check_mark: |
