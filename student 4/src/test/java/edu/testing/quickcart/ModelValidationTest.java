package edu.testing.quickcart;
import edu.testing.quickcart.model.Coupon;
import edu.testing.quickcart.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelValidationTest {

    private final LocalDate startDate = LocalDate.of(2026, 11, 29);
    private final LocalDate endDate = startDate.plusDays(10);

    @Test
    void blankCouponCodeTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new Coupon("", new BigDecimal("10.00"),
                        startDate, endDate)
        );
    }

    @Test
    void negativeCouponAmountTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new Coupon("SAVE10", new BigDecimal("-10.00"),
                        startDate, endDate)
        );
    }

    @Test
    void invalidCouponDateRangeTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new Coupon("SAVE10", new BigDecimal("10.00"),
                        endDate, startDate)
        );
    }

    @ParameterizedTest
    @CsvSource({
            "'', Cable",
            "P1, ''"
    })
    void blankProductDetailsTest(String id, String name) {
        assertThrows(IllegalArgumentException.class, () ->
                new Product(id, name, new BigDecimal("10.00"))
        );
    }
}