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

class OrderPropertyDefectTest {
    @Property(tries = 100, seed = "4314")
    void decliningPaymentNeverChangesStock(@ForAll @IntRange(min=1,max=100) int quantity,
                                           @ForAll @IntRange(min=1,max=100) int spare) {
        int initial = quantity + spare;
        var inventory = new InMemoryInventory(Map.of("A", initial));
        var item = new CartItem(new Product("A", "Cable", BigDecimal.TEN), quantity);
        var result = new OrderService(new PricingService(), inventory, (id, amount) -> false)
                .placeOrder("customer", List.of(item), CustomerTier.STANDARD, null, "ON", LocalDate.of(2026,11,30));
        assertEquals(OrderResult.Status.PAYMENT_DECLINED, result.status());
        assertEquals(initial, inventory.available("A"));
    }
}
