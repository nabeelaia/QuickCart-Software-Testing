package edu.testing.quickcart;
import edu.testing.quickcart.infra.InMemoryInventory;
import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.*;
import net.jqwik.api.*;
import net.jqwik.api.constraints.IntRange;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class OrderPropertyTest {
    @Property(tries = 200, seed = "4313")
    void validReservationsConserveStock(@ForAll @IntRange(min=1,max=1000) int quantity,
                                        @ForAll @IntRange(min=0,max=1000) int remaining) {
        var inventory = new InMemoryInventory(Map.of("A", quantity + remaining, "B", 7));
        inventory.reserve("A", quantity);
        assertEquals(remaining, inventory.available("A"));
        assertEquals(7, inventory.available("B"));
    }
}
