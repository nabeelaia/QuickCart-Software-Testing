# QuickCart — AI-assisted testing: relevant generated output

Tool: ChatGPT, November 30, 2026. This file preserves selected user-visible response excerpts and the original generated Java source files from `QuickCart_order_testing_draft.zip`. It is a curated record, not a complete transcript. The code below is copied directly from the generated ZIP, not recreated after testing.

## Test design and risk analysis (response excerpts)

> Your tests should verify not only the returned result but also the sequence of operations and whether inventory changes correctly.

> Additional edge cases worth investigating against the specification include negative quantities, zero quantities, unknown product IDs, duplicate items and empty orders.

## Specification-based testing and validation limits (response excerpts)

> Both are in `OrderService.java`, and the starter code explicitly identifies them in its comments.

> We should not fix the production code. The professor specifically instructs students to leave production behaviour unchanged unless modifications are justified for testing purposes.

> Maven is unavailable in my execution environment, and external dependency downloads are blocked. Therefore, the generated testing suite still needs to be compiled and executed on your Mac. I have not fabricated any coverage percentages or mutation scores.

> These defect tests are deliberately designed to fail against incorrect production behaviour. This is why I've separated them from the baseline suite used for mutation testing.

## Generated test cases and reproduction code

### `src/test/java/edu/testing/quickcart/InMemoryInventoryTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderDefectTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderIntegrationDefectTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderIntegrationTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderPropertyDefectTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderPropertyTest.java`

```java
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
```

### `src/test/java/edu/testing/quickcart/OrderResultTest.java`

```java
package edu.testing.quickcart;
import edu.testing.quickcart.model.OrderQuote;
import edu.testing.quickcart.service.OrderResult;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class OrderResultTest {
    @ParameterizedTest @EnumSource(OrderResult.Status.class)
    void recordPreservesOutcome(OrderResult.Status status) {
        var quote = new OrderQuote(BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ONE, new BigDecimal("11"));
        var result = new OrderResult(status, quote, "test message");
        assertAll(() -> assertEquals(status, result.status()), () -> assertEquals(quote, result.quote()),
                () -> assertEquals("test message", result.message()));
    }
}
```

### `src/test/java/edu/testing/quickcart/OrderServiceTest.java`

```java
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
```

### `tools/OrderProbe.java`

```java
import edu.testing.quickcart.infra.InMemoryInventory;
import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
public class OrderProbe {
    static final Product A = new Product("A", "Cable", BigDecimal.TEN);
    static OrderResult place(InMemoryInventory i, int q, PaymentGateway p) {
        return new OrderService(new PricingService(), i, p).placeOrder("customer", List.of(new CartItem(A,q)), CustomerTier.STANDARD,null,"ON",LocalDate.of(2026,11,30));
    }
    public static void main(String[] args) {
        for (int q : new int[]{9,10,11}) {
            var i = new InMemoryInventory(Map.of("A",10));
            int[] calls = {0};
            var r = place(i,q,(id,amount)->{calls[0]++; return true;});
            System.out.printf("stock=10 request=%d status=%s remaining=%d paymentCalls=%d%n",q,r.status(),i.available("A"),calls[0]);
        }
        var i = new InMemoryInventory(Map.of("A",20));
        var r = place(i,5,(id,amount)->{System.out.println("stock at authorization="+i.available("A")); return false;});
        System.out.printf("declined: status=%s remaining=%d (expected 20)%n",r.status(),i.available("A"));
    }
}
```

## Original generated experiment plan

The following is the original draft, before local execution.

# AI-assisted testing draft and experiment plan
Tool: ChatGPT. User supplied the QuickCart project instructions, starter ZIP, and teammate's requested scenarios (successful orders, insufficient and exact stock, multi-item, payments, interactions, quoted total, JUnit/Mockito/jqwik/PIT).
Relevant generated output: the new Order*Test.java and InMemoryInventoryTest.java files, tools/OrderProbe.java and ORDER_TESTING.md. The assistant generated these after reading the source and specification. This is AI-assisted work, not a completed controlled experiment.

Suggested experiment: before adopting the generated tests, write and run your own baseline on the chosen component; preserve baseline tests and reports. Add selected AI-generated tests, rerun the same coverage/PIT configuration and compare. If your teammate already ran an experiment, coordinate to avoid duplicating it.

Preliminary evaluation to verify yourself: useful cases include checking interaction order and preserving inventory for a later unavailable item. Mocked pricing isolates order defects; an independent integration total avoids relying entirely on the implementation as oracle. The initial AI draft mixed known-failing and passing tests, which would block a clean PIT baseline; the delivered draft separates them. The AI did not establish concurrency or duplicate-line semantics. The provided source already labels the two seeded order defects, so the AI did not independently discover them. A plain Java probe reproduced both; the JUnit suite, jqwik and PIT could not be run in the assistant environment because Maven/dependencies were unavailable. Do not invent coverage or mutation results. Retain your own human review and actual experiment results here.


## Subsequent AI interpretation (response excerpts)

> Our passing baseline tests deliberately excluded the exact-stock defect-detection test, which is why the mutation survived.

> We should not artificially increase the mutation score to 100% by writing a test that expects defective behaviour.

> These six failed tests provide evidence of two underlying defects, not six separate defects.

> We'll compare the original starter `SmokeTest` against the AI-assisted order testing suite, using the same production code and coverage tool. This is a retrospective comparison, not a claim that you independently wrote a baseline before using AI.

## Verification context (editorial summary, not a verbatim response)

The student ran the tests locally. Java 27 initially produced seven Mockito errors; switching to Java 17 resolved them. The selected baseline suite passed 21 test executions, including a jqwik property with 200 checks. Six separately selected specification-based tests failed as expected. PIT killed 13 of 14 mutants in the selected order and inventory implementations; the surviving boundary mutant corrects a seeded defect. The starter-only versus starter-plus-assisted-suite comparison covered 213 versus 389 of 522 instructions, 12 versus 25 of 52 branches, and 38 versus 62 of 77 lines. These are observed local results, not claims of independent defect discovery or a measured before/after mutation improvement. The evaluation is documented separately in `order-experiment.md`.
