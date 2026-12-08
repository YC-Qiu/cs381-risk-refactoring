package model;

public final class PendingConquest {

    private final Territory source;
    private final Territory destination;
    private final int minimumArmiesToMove;
    private final int maximumArmiesToMove;

    public PendingConquest(
            final Territory newSource,
            final Territory newDestination,
            final int newMinimumArmiesToMove,
            final int newMaximumArmiesToMove
    ) {
        if (newSource == null || newDestination == null) {
            throw new NullPointerException(
                    "Conquest territories must not be null"
            );
        }
        if (newMinimumArmiesToMove < 1) {
            throw new IllegalArgumentException(
                    "minimumArmiesToMove must be at least 1"
            );
        }
        if (newMaximumArmiesToMove < newMinimumArmiesToMove) {
            throw new IllegalArgumentException(
                    "maximumArmiesToMove must not be less than the minimum"
            );
        }
        source = newSource;
        destination = newDestination;
        minimumArmiesToMove = newMinimumArmiesToMove;
        maximumArmiesToMove = newMaximumArmiesToMove;
    }

    public Territory getSource() {
        return source;
    }

    public Territory getDestination() {
        return destination;
    }

    public int getMinimumArmiesToMove() {
        return minimumArmiesToMove;
    }

    public int getMaximumArmiesToMove() {
        return maximumArmiesToMove;
    }
}

