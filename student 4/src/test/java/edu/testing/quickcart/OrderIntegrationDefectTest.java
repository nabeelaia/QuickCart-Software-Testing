package edu.testing.quickcart;
import edu.testing.quickcart.infra.InMemoryInventory;
import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import static org.junit.jupiter.api.Assertions.*;

class OrderIntegrationDefectTest {
    private final Product a = new Product("A", "Cable", new BigDecimal("30.00"));
    private final Product b = new Product("B", "Adapter", new BigDecimal("40.00"));
    private final LocalDate date = LocalDate.of(2026, 11, 30);
    private OrderResult place(InMemoryInventory inventory, PaymentGateway gateway, List<CartItem> items) {
        return new OrderService(new PricingService(), inventory, gateway)
            .placeOrder("customer", items, CustomerTier.STANDARD, null, "ON", date);
    }
    @Test void declinedOrderPreservesRealInventory() {
        var inventory = new InMemoryInventory(Map.of("A", 20, "B", 10));
        var result = place(inventory, (id, amount) -> false, List.of(new CartItem(a, 5), new CartItem(b, 2)));
        assertEquals(OrderResult.Status.PAYMENT_DECLINED, result.status());
        assertAll(() -> assertEquals(20, inventory.available("A")), () -> assertEquals(10, inventory.available("B")));
    }
    @Test void exactStockOrderConsumesRemainingStock() {
        var inventory = new InMemoryInventory(Map.of("A", 5));
        var result = place(inventory, (id, amount) -> true, List.of(new CartItem(a, 5)));
        assertEquals(OrderResult.Status.ACCEPTED, result.status());
        assertEquals(0, inventory.available("A"));
    }
}
