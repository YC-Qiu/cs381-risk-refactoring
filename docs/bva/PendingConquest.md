# PendingConquest BVA

### Method under test: constructor and getters

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| constructorStoresTerritoriesAndMovementBounds | `new PendingConquest(source, destination, 2, 4)` | Source and destination are stored; minimum move is 2; maximum move is 4. | :white_check_mark: |
| constructorAcceptsMinimumArmiesBoundary | `new PendingConquest(source, destination, 1, 1)` | Source and destination are stored; minimum move is 1; maximum move is 1. | :white_check_mark: |
| constructorRejectsNullTerritories | `new PendingConquest(null, destination, 2, 4)` or `new PendingConquest(source, null, 2, 4)` | NullPointerException | :white_check_mark: |
| constructorRejectsInvalidMovementBounds | `new PendingConquest(source, destination, 0, 4)` or `new PendingConquest(source, destination, 3, 2)` | IllegalArgumentException | :white_check_mark: |
