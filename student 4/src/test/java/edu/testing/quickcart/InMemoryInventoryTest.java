package edu.testing.quickcart;
import edu.testing.quickcart.infra.InMemoryInventory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class InMemoryInventoryTest {
    @Test void knownAndUnknownProducts() {
        var inventory = new InMemoryInventory(Map.of("A", 10));
        assertEquals(10, inventory.available("A"));
        assertEquals(0, inventory.available("missing"));
    }
    @ParameterizedTest @ValueSource(ints = {1, 9, 10})
    void validReservationSubtractsExactly(int quantity) {
        var inventory = new InMemoryInventory(Map.of("A", 10, "B", 7));
        inventory.reserve("A", quantity);
        assertEquals(10 - quantity, inventory.available("A"));
        assertEquals(7, inventory.available("B"));
    }
    @ParameterizedTest @ValueSource(ints = {-1, 0, 11})
    void invalidReservationDoesNotChangeStock(int quantity) {
        var inventory = new InMemoryInventory(Map.of("A", 10));
        assertThrows(IllegalArgumentException.class, () -> inventory.reserve("A", quantity));
        assertEquals(10, inventory.available("A"));
    }
    @Test void repeatedReservationsAndDepletion() {
        var inventory = new InMemoryInventory(Map.of("A", 10));
        inventory.reserve("A", 4);
        inventory.reserve("A", 6);
        assertEquals(0, inventory.available("A"));
        assertThrows(IllegalArgumentException.class, () -> inventory.reserve("A", 1));
    }
}
