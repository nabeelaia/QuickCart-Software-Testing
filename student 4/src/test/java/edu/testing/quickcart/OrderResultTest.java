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
