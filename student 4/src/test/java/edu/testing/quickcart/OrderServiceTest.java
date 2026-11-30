package edu.testing.quickcart;

import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InOrder;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OrderServiceTest {
    private final PricingService pricing = mock(PricingService.class);
    private final InventoryService inventory = mock(InventoryService.class);
    private final PaymentGateway payment = mock(PaymentGateway.class);
    private final OrderService service = new OrderService(pricing, inventory, payment);
    private final LocalDate date = LocalDate.of(2026, 11, 30);
    private final Product a = new Product("A", "Cable", new BigDecimal("12.00"));
    private final Product b = new Product("B", "Adapter", new BigDecimal("25.00"));
    private final OrderQuote quote = new OrderQuote(new BigDecimal("60.00"), new BigDecimal("8.99"), new BigDecimal("8.97"), new BigDecimal("77.96"));

    private OrderResult place(List<CartItem> items) {
        when(pricing.quote(items, CustomerTier.STANDARD, null, "ON", date)).thenReturn(quote);
        return service.placeOrder("customer", items, CustomerTier.STANDARD, null, "ON", date);
    }

    @ParameterizedTest
    @CsvSource({"9,ACCEPTED", "11,OUT_OF_STOCK"})
    void stockBoundary(int quantity, OrderResult.Status expected) {
        when(inventory.available("A")).thenReturn(10);
        when(payment.authorize("customer", quote.total())).thenReturn(true);
        OrderResult result = place(List.of(new CartItem(a, quantity)));
        assertEquals(expected, result.status());
        assertEquals(quote, result.quote());
        if (expected == OrderResult.Status.ACCEPTED) {
            verify(payment).authorize("customer", quote.total());
            verify(inventory).reserve("A", quantity);
        } else {
            verifyNoInteractions(payment);
            verify(inventory, never()).reserve(anyString(), anyInt());
        }
    }

    @Test void acceptedOrderUsesQuotedTotal() {
        when(inventory.available("A")).thenReturn(20);
        when(payment.authorize("customer", quote.total())).thenReturn(true);
        var result = place(List.of(new CartItem(a, 5)));
        assertEquals(OrderResult.Status.ACCEPTED, result.status());
        assertEquals(quote, result.quote());
        verify(payment).authorize("customer", quote.total());
        verify(inventory).reserve("A", 5);
    }
    @Test void declinedOrderReturnsDeclinedStatus() {
        when(inventory.available("A")).thenReturn(20);
        when(payment.authorize("customer", quote.total())).thenReturn(false);
        var result = place(List.of(new CartItem(a, 5)));
        assertEquals(OrderResult.Status.PAYMENT_DECLINED, result.status());
        assertEquals(quote, result.quote());
        verify(payment).authorize("customer", quote.total());
    }

    @Test void laterUnavailableItemPreventsAllSideEffects() {
        when(inventory.available("A")).thenReturn(20);
        when(inventory.available("B")).thenReturn(0);
        OrderResult result = place(List.of(new CartItem(a, 5), new CartItem(b, 1)));
        assertEquals(OrderResult.Status.OUT_OF_STOCK, result.status());
        assertEquals(quote, result.quote());
        verify(inventory).available("A");
        verify(inventory).available("B");
        verifyNoInteractions(payment);
        verify(inventory, never()).reserve(anyString(), anyInt());
    }

    @Test void allAvailableItemsAreReservedOnce() {
        when(inventory.available("A")).thenReturn(20);
        when(inventory.available("B")).thenReturn(10);
        when(payment.authorize("customer", quote.total())).thenReturn(true);
        assertEquals(OrderResult.Status.ACCEPTED, place(List.of(new CartItem(a, 5), new CartItem(b, 2))).status());
        verify(inventory).reserve("A", 5);
        verify(inventory).reserve("B", 2);
        verify(payment).authorize("customer", quote.total());
    }

    @Test void constructorRejectsMissingDependencies() {
        assertAll(() -> assertThrows(NullPointerException.class, () -> new OrderService(null, inventory, payment)),
                () -> assertThrows(NullPointerException.class, () -> new OrderService(pricing, null, payment)),
                () -> assertThrows(NullPointerException.class, () -> new OrderService(pricing, inventory, null)));
    }
}
