package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class PendingConquestTest {

    @Test
    void constructorStoresTerritoriesAndMovementBounds() {
        Territory source = new Territory();
        Territory destination = new Territory();

        PendingConquest pendingConquest = new PendingConquest(
                source,
                destination,
                2,
                4
        );

        assertSame(source, pendingConquest.getSource());
        assertSame(destination, pendingConquest.getDestination());
        assertEquals(2, pendingConquest.getMinimumArmiesToMove());
        assertEquals(4, pendingConquest.getMaximumArmiesToMove());
    }

    @Test
    void constructorAcceptsMinimumArmiesBoundary() {
        Territory source = new Territory();
        Territory destination = new Territory();

        PendingConquest pendingConquest = new PendingConquest(
                source,
                destination,
                1,
                1
        );

        assertSame(source, pendingConquest.getSource());
        assertSame(destination, pendingConquest.getDestination());
        assertEquals(1, pendingConquest.getMinimumArmiesToMove());
        assertEquals(1, pendingConquest.getMaximumArmiesToMove());
    }

    @Test
    void constructorRejectsInvalidMovementBounds() {
        Territory source = new Territory();
        Territory destination = new Territory();

        assertThrows(
                IllegalArgumentException.class,
                () -> new PendingConquest(source, destination, 0, 4)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new PendingConquest(source, destination, 3, 2)
        );
    }

    @Test
    void constructorRejectsNullTerritories() {
        Territory source = new Territory();
        Territory destination = new Territory();

        NullPointerException sourceException = assertThrows(
                NullPointerException.class,
                () -> new PendingConquest(null, destination, 2, 4)
        );
        NullPointerException destinationException = assertThrows(
                NullPointerException.class,
                () -> new PendingConquest(source, null, 2, 4)
        );
        assertEquals(
                "Conquest territories must not be null",
                sourceException.getMessage()
        );
        assertEquals(
                "Conquest territories must not be null",
                destinationException.getMessage()
        );
    }
}

