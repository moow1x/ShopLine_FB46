package ua.kpi.tzyapz.shopline;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Locale;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
@DisplayName("PromoCodeValidator — BL-80")
class PromoCodeApplyTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 11, 20);
    private PromoCodeValidator validator;

    @BeforeEach
    void setUp() {
        validator = new PromoCodeValidator();
    }

    @ParameterizedTest(name = "subtotal={0}, percent={1}, expected={2}")
    @DisplayName("M17 | BL-05, BL-80: PERCENT та округлення HALF_UP")
    @CsvSource({"2333.33, 5, 116.67", "100.05, 10, 10.01"})
    void applyPercentWithHalfUp(String subtotal, String percent, String expected) {
        PromoCode promo = new PromoCode("SALE10", PromoCode.Type.PERCENT,
                new BigDecimal(percent), TODAY.plusDays(1), false, false);

        BigDecimal actual = validator.apply(promo, TODAY, new BigDecimal(subtotal));

        assertEquals(new BigDecimal(expected), actual);
    }

    @Test
    @DisplayName("M18 | BL-80: фіксована знижка")
    void applyFixedDiscount() {
        PromoCode promo = new PromoCode("FIX120", PromoCode.Type.FIXED,
                new BigDecimal("120.00"), TODAY.plusDays(1), false, false);
        BigDecimal subtotal = new BigDecimal("500.00");

        BigDecimal actual = validator.apply(promo, TODAY, subtotal);

        assertEquals(new BigDecimal("120.00"), actual);
    }

    // Issue #7: v1 не відхиляє повторне використання одноразового промокоду.
    @ParameterizedTest(name = "expiry offset={0}, singleUse={1}, used={2}")
    @DisplayName("M19 | BL-80: непридатний код відхиляється з причиною")
    @CsvSource({"-1, false, false, термін дії", "1, true, true, використ"})
    void applyRejectsInvalidPromoWithReason(int expiryOffset, boolean singleUse,
                                          boolean used, String expectedReason) {
        PromoCode promo = new PromoCode("SALE10", PromoCode.Type.PERCENT,
                new BigDecimal("10"), TODAY.plusDays(expiryOffset), singleUse, used);
        BigDecimal subtotal = new BigDecimal("500.00");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> validator.apply(promo, TODAY, subtotal));

        assertNotNull(ex.getMessage());
        assertTrue(ex.getMessage().toLowerCase(Locale.ROOT).contains(expectedReason),
                "Причина відмови: " + ex.getMessage());
    }

    @ParameterizedTest(name = "invalid argument: {0}")
    @DisplayName("M20 | BL-70, BL-80: некоректні аргументи")
    @MethodSource("invalidApplyArguments")
    void applyRejectsInvalidArguments(String description, PromoCode promo,
                                      LocalDate today, BigDecimal subtotal,
                                      Class<? extends Exception> expectedException) {
        assertThrows(expectedException,
                () -> validator.apply(promo, today, subtotal));
    }

    static Stream<Arguments> invalidApplyArguments() {
        PromoCode promo = new PromoCode("SALE10", PromoCode.Type.PERCENT,
                new BigDecimal("10"), TODAY.plusDays(1), false, false);
        BigDecimal subtotal = new BigDecimal("500.00");

        return Stream.of(
                Arguments.of("promo=null", null, TODAY, subtotal, IllegalArgumentException.class),
                Arguments.of("today=null", promo, null, subtotal, IllegalArgumentException.class),
                Arguments.of("subtotal=null", promo, TODAY, null, IllegalArgumentException.class),
                Arguments.of("subtotal=-0.01", promo, TODAY, new BigDecimal("-0.01"), IllegalArgumentException.class)
        );
    }
}
