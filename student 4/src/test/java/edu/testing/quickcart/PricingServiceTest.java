
package edu.testing.quickcart;

import edu.testing.quickcart.model.*;
import edu.testing.quickcart.service.PricingService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();
    private final LocalDate orderDate = LocalDate.of(2026, 11, 29);

    @ParameterizedTest
    @CsvSource({
            "9, 90.00",
            "10, 95.00",
            "11, 104.50"
    })
    void bulkDiscountBoundaryTest(int quantity, String expected) {

        Product product = new Product("P1", "Cable",
                new BigDecimal("10.00"));

        CartItem item = new CartItem(product, quantity);

        OrderQuote quote = pricingService.quote(
                List.of(item),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal(expected), quote.merchandise());
    }


    @Test
    void singleProductSubtotalTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("20.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 3)),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("60.00"), quote.merchandise());
    }

    @Test
    void multipleProductsSubtotalTest() {
        Product product1 = new Product("P1", "Cable",
                new BigDecimal("10.00"));
        Product product2 = new Product("P2", "Adapter",
                new BigDecimal("15.00"));

        OrderQuote quote = pricingService.quote(
                List.of(
                        new CartItem(product1, 2),
                        new CartItem(product2, 3)
                ),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("65.00"), quote.merchandise());
    }

    @Test
    void goldDiscountTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("100.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.GOLD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("90.00"), quote.merchandise());
    }

    @Test
    void combinedBulkAndGoldDiscountTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("10.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 20)),
                CustomerTier.GOLD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("171.00"), quote.merchandise());
    }

    @ParameterizedTest
    @CsvSource({
            "49.99, 49.99",
            "50.00, 40.00",
            "50.01, 40.01"
    })
    void couponMinimumBoundaryTest(String price, String expected) {
        Product product = new Product("P1", "Cable",
                new BigDecimal(price));

        Coupon coupon = new Coupon("SAVE10",
                new BigDecimal("10.00"),
                orderDate.minusDays(5),
                orderDate.plusDays(5));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                coupon,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal(expected), quote.merchandise());
    }

    @ParameterizedTest
    @CsvSource({
            "-1, 80.00",
            "0, 70.00",
            "5, 70.00",
            "10, 70.00",
            "11, 80.00"
    })
    void couponValidityBoundaryTest(int dayOffset, String expected) {
        Product product = new Product("P1", "Cable",
                new BigDecimal("80.00"));

        Coupon coupon = new Coupon("SAVE10",
                new BigDecimal("10.00"),
                orderDate,
                orderDate.plusDays(10));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                coupon,
                "ON",
                orderDate.plusDays(dayOffset)
        );

        assertEquals(new BigDecimal(expected), quote.merchandise());
    }

    @Test
    void couponCannotMakeMerchandiseNegativeTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("60.00"));

        Coupon coupon = new Coupon("SAVE100",
                new BigDecimal("100.00"),
                orderDate.minusDays(5),
                orderDate.plusDays(5));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                coupon,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("0.00"), quote.merchandise());
    }

    @Test
    void couponEligibilityAfterGoldDiscountTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("55.00"));

        Coupon coupon = new Coupon("SAVE10",
                new BigDecimal("10.00"),
                orderDate.minusDays(5),
                orderDate.plusDays(5));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.GOLD,
                coupon,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("49.50"), quote.merchandise());
    }

    @Test
    void couponAfterBulkAndGoldDiscountTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("10.00"));

        Coupon coupon = new Coupon("SAVE10",
                new BigDecimal("10.00"),
                orderDate.minusDays(5),
                orderDate.plusDays(5));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 20)),
                CustomerTier.GOLD,
                coupon,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("161.00"), quote.merchandise());
    }

    @ParameterizedTest
    @CsvSource({
            "99.99, 8.99",
            "100.00, 0.00",
            "100.01, 0.00"
    })
    void freeShippingBoundaryTest(String price, String expected) {
        Product product = new Product("P1", "Cable",
                new BigDecimal(price));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal(expected), quote.shipping());
    }

    @Test
    void shippingAfterDiscountTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("110.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.GOLD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("99.00"), quote.merchandise());
        assertEquals(new BigDecimal("8.99"), quote.shipping());
    }

    @ParameterizedTest
    @CsvSource({
            "ON, 26.00",
            "BC, 24.00",
            "AB, 10.00"
    })
    void provincialTaxRateTest(String province, String expected) {
        Product product = new Product("P1", "Cable",
                new BigDecimal("200.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                province,
                orderDate
        );

        assertEquals(new BigDecimal(expected), quote.tax());
    }

    @ParameterizedTest
    @CsvSource({
            "ON, 7.67",
            "BC, 7.08",
            "AB, 2.95"
    })
    void taxIncludesShippingTest(String province, String expected) {
        Product product = new Product("P1", "Cable",
                new BigDecimal("50.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                province,
                orderDate
        );

        assertEquals(new BigDecimal(expected), quote.tax());
    }

    @Test
    void taxRoundingHalfUpTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("100.10"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                "AB",
                orderDate
        );

        assertEquals(new BigDecimal("5.01"), quote.tax());
    }

    @Test
    void finalTotalWithFreeShippingTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("200.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("226.00"), quote.total());
    }

    @Test
    void finalTotalWithPaidShippingTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("50.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("66.66"), quote.total());
    }

    @Test
    void emptyCartTest() {
        assertThrows(IllegalArgumentException.class, () ->
                pricingService.quote(
                        List.of(),
                        CustomerTier.STANDARD,
                        null,
                        "ON",
                        orderDate
                )
        );
    }

    @ParameterizedTest
    @CsvSource({"0", "-1", "-10"})
    void invalidQuantityTest(int quantity) {
        Product product = new Product("P1", "Cable",
                new BigDecimal("10.00"));

        assertThrows(IllegalArgumentException.class, () ->
                new CartItem(product, quantity)
        );
    }

    @Test
    void negativeProductPriceTest() {
        assertThrows(IllegalArgumentException.class, () ->
                new Product("P1", "Cable",
                        new BigDecimal("-10.00"))
        );
    }

    @Test
    void unsupportedProvinceTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("20.00"));

        assertThrows(IllegalArgumentException.class, () ->
                pricingService.quote(
                        List.of(new CartItem(product, 1)),
                        CustomerTier.STANDARD,
                        null,
                        "QC",
                        orderDate
                )
        );
    }

    @Test
    void zeroPriceProductTest() {
        Product product = new Product("P1", "Cable",
                new BigDecimal("0.00"));

        OrderQuote quote = pricingService.quote(
                List.of(new CartItem(product, 1)),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("0.00"), quote.merchandise());
    }

    @Test
    void bulkDiscountAppliesPerLineTest() {
        Product product1 = new Product("P1", "Cable",
                new BigDecimal("10.00"));

        Product product2 = new Product("P2", "Adapter",
                new BigDecimal("20.00"));

        OrderQuote quote = pricingService.quote(
                List.of(
                        new CartItem(product1, 11),
                        new CartItem(product2, 2)
                ),
                CustomerTier.STANDARD,
                null,
                "ON",
                orderDate
        );

        assertEquals(new BigDecimal("144.50"), quote.merchandise());
    }
}