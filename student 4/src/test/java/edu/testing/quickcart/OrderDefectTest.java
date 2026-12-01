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

class OrderDefectTest {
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

    @Test void exactStockIsValid() {
        when(inventory.available("A")).thenReturn(10);
        when(payment.authorize("customer", quote.total())).thenReturn(true);
        assertEquals(OrderResult.Status.ACCEPTED, place(List.of(new CartItem(a, 10))).status());
    }
    @Test void approvedPaymentUsesQuotedTotalAndReservesAfterAuthorization() {
        when(inventory.available("A")).thenReturn(20);
        when(payment.authorize("customer", quote.total())).thenReturn(true);
        OrderResult result = place(List.of(new CartItem(a, 5)));
        assertEquals(OrderResult.Status.ACCEPTED, result.status());
        assertEquals(quote, result.quote());
        InOrder order = inOrder(inventory, payment);
        order.verify(inventory).available("A");
        order.verify(payment).authorize("customer", quote.total());
        order.verify(inventory).reserve("A", 5);
    }

    @Test void declinedPaymentNeverReserves() {
        when(inventory.available("A")).thenReturn(20);
        when(payment.authorize("customer", quote.total())).thenReturn(false);
        OrderResult result = place(List.of(new CartItem(a, 5)));
        assertEquals(OrderResult.Status.PAYMENT_DECLINED, result.status());
        assertEquals(quote, result.quote());
        verify(payment).authorize("customer", quote.total());
        verify(inventory, never()).reserve(anyString(), anyInt());
    }

}
