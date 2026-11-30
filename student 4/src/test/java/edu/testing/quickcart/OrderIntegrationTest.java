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

class OrderIntegrationTest {
    private final Product a = new Product("A", "Cable", new BigDecimal("30.00"));
    private final Product b = new Product("B", "Adapter", new BigDecimal("40.00"));
    private final LocalDate date = LocalDate.of(2026, 11, 30);
    private OrderResult place(InMemoryInventory inventory, PaymentGateway gateway, List<CartItem> items) {
        return new OrderService(new PricingService(), inventory, gateway)
            .placeOrder("customer", items, CustomerTier.STANDARD, null, "ON", date);
    }
    @Test void realComponentsProcessMultiItemOrder() {
        var inventory = new InMemoryInventory(Map.of("A", 20, "B", 10));
        var authorized = new AtomicReference<BigDecimal>();
        var result = place(inventory, (id, amount) -> { authorized.set(amount); return true; },
                List.of(new CartItem(a, 3), new CartItem(b, 2)));
        assertEquals(OrderResult.Status.ACCEPTED, result.status());
        // $170 merchandise, free shipping, $22.10 ON tax; avoids seeded pricing boundaries.
        assertEquals(new BigDecimal("192.10"), result.quote().total());
        assertEquals(result.quote().total(), authorized.get());
        assertEquals(17, inventory.available("A"));
        assertEquals(8, inventory.available("B"));
    }
    @Test void insufficientOrderPreservesAllStockAndSkipsPayment() {
        var inventory = new InMemoryInventory(Map.of("A", 20, "B", 1));
        var calls = new AtomicInteger();
        var result = place(inventory, (id, amount) -> { calls.incrementAndGet(); return true; },
                List.of(new CartItem(a, 5), new CartItem(b, 2)));
        assertEquals(OrderResult.Status.OUT_OF_STOCK, result.status());
        assertEquals(0, calls.get());
        assertEquals(20, inventory.available("A"));
        assertEquals(1, inventory.available("B"));
    }
}
