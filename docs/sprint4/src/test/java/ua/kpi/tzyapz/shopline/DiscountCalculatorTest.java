package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("ШопЛайн - знижки та доставка (BL-50, BL-60)")
class DiscountCalculatorTest {

    private DiscountCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new DiscountCalculator();
    }

    // Issue #4: у v1 для subtotal=5000.00 повертається 5% замість очікуваних 10%.
    @ParameterizedTest(name = "M09 [{index}] BL-50: {0} грн -> {1}%")
    @DisplayName("M09 | BL-50: порогові значення об'ємної знижки")
    @CsvSource({
            "1999.99, 0",
            "2000.00, 5",
            "2000.01, 5",
            "4999.99, 5",
            "5000.00, 10",
            "5000.01, 10",
            "9999.99, 10",
            "10000.00, 15",
            "10000.01, 15"
    })
    void volumeDiscountPercentAtBoundaries(String subtotal, int expectedPercent) {
        // Arrange
        BigDecimal amount = new BigDecimal(subtotal);

        // Act
        int actualPercent = calculator.volumeDiscountPercent(amount);

        // Assert
        assertEquals(expectedPercent, actualPercent);
    }

    // Issue #5: у v1 116.6665 округлюється до 116.66 замість 116.67 за HALF_UP.
    @ParameterizedTest(name = "M10 [{index}] BL-50: знижка для {0} грн = {1} грн")
    @DisplayName("M10 | BL-05, BL-50: найвищий рівень знижки та округлення HALF_UP")
    @CsvSource({
            "2333.33, 116.67",
            "10000.00, 1500.00"
    })
    void volumeDiscountUsesHighestTierAndHalfUp(String subtotal, String expectedDiscount) {
        // Arrange
        BigDecimal amount = new BigDecimal(subtotal);
        BigDecimal expected = new BigDecimal(expectedDiscount);

        // Act
        BigDecimal actualDiscount = calculator.volumeDiscount(amount);

        // Assert
        assertEquals(expected, actualDiscount);
    }

    @ParameterizedTest(name = "M11 [{index}] BL-60: доставка для {0} грн = {1} грн")
    @DisplayName("M11 | BL-60: поріг безкоштовної доставки після знижки")
    @CsvSource({
            "1499.99, 120.00",
            "1500.00, 0.00",
            "1500.01, 0.00"
    })
    void shippingFeeAtThreshold(String subtotalAfterDiscount, String expectedFee) {
        // Arrange
        BigDecimal amount = new BigDecimal(subtotalAfterDiscount);
        BigDecimal expected = new BigDecimal(expectedFee);

        // Act
        BigDecimal actualFee = calculator.shippingFee(amount);

        // Assert
        assertEquals(expected, actualFee);
    }

    @Test
    @DisplayName("M12 | BL-50, BL-60: від'ємні суми викликають IllegalArgumentException")
    void calculatorRejectsInvalidSubtotal() {
        // Arrange
        BigDecimal negativeSubtotal = new BigDecimal("-0.01");
        BigDecimal negativeShippingAmount = new BigDecimal("-1.00");

        // Act + Assert
        assertAll(
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.volumeDiscountPercent(negativeSubtotal)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.volumeDiscount(negativeSubtotal)),
                () -> assertThrows(IllegalArgumentException.class,
                        () -> calculator.shippingFee(negativeShippingAmount))
        );
    }
}
