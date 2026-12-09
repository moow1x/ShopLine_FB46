package ua.kpi.tzyapz.shopline;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("ШопЛайн: бізнес-логіка кошика")
class CartTest {

    private static final String SKU = "SKU-1";
    private static final String NAME = "Combination Pliers";
    private static final BigDecimal PRICE = new BigDecimal("10.00");

    private Cart cart;

    @BeforeEach
    void setUp() {
        cart = new Cart();
    }

    @DisplayName("BL-05, BL-10: додавання в межах 1–99 та округлення ціни HALF_UP")
    @ParameterizedTest(name = "кількість {0}, ціна {1} → {2}")
    @CsvSource({"1, 10.005, 10.01, 10.01", "2, 0.01, 0.01, 0.02",
            "98, 10.00, 10.00, 980.00", "99, 10.00, 10.00, 990.00"})
    void addItemAcceptsValidValues(int qty, String price, String storedPrice, String subtotal) {
        Cart.CartItem expected = new Cart.CartItem(SKU, NAME, new BigDecimal(storedPrice), qty);

        cart.addItem(SKU, NAME, new BigDecimal(price), qty);

        assertAll(
                () -> assertEquals(List.of(expected), List.copyOf(cart.items())),
                () -> assertEquals(new BigDecimal(subtotal), cart.subtotal())
        );
    }

    // Issue #2: у v1 addItem приймає кількість 100.
    @DisplayName("BL-10: недопустиме додавання відхилено, стан кошика збережено")
    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidAddArguments")
    void addItemRejectsInvalidArguments(String scenario, String sku, BigDecimal price, int qty) {
        cart.addItem("KEEP-1", "Existing item", PRICE, 2);
        List<Cart.CartItem> before = List.copyOf(cart.items());

        assertThrows(IllegalArgumentException.class, () -> cart.addItem(sku, NAME, price, qty));

        assertEquals(before, List.copyOf(cart.items()));
    }

    private static Stream<Arguments> invalidAddArguments() {
        return Stream.of(
                Arguments.of("кількість 0", SKU, PRICE, 0),
                Arguments.of("кількість 100", SKU, PRICE, 100),
                Arguments.of("нульова ціна", SKU, BigDecimal.ZERO, 1),
                Arguments.of("від’ємна ціна", SKU, new BigDecimal("-0.01"), 1),
                Arguments.of("ціна null", SKU, null, 1),
                Arguments.of("порожній артикул", "", PRICE, 1),
                Arguments.of("артикул із пробілів", "   ", PRICE, 1),
                Arguments.of("артикул null", null, PRICE, 1)
        );
    }

    // Issue #3: у v1 повторне додавання замінює кількість у рядку.
    @Test
    @DisplayName("BL-20: повторне додавання одного SKU об’єднує 2 і 3 одиниці в один рядок")
    void sameSkuIncreasesQuantity() {
        cart.addItem(SKU, NAME, PRICE, 2);

        cart.addItem(SKU, NAME, PRICE, 3);

        assertAll(
                () -> assertEquals(1, cart.items().size()),
                () -> assertEquals(5, cart.qtyOf(SKU))
        );
    }

    // Issue #3: у v1 кількості не додаються, а сумарний ліміт не перевіряється.
    @DisplayName("BL-20: гранична сумарна кількість одного SKU")
    @ParameterizedTest(name = "{0} + {1}: кінцева кількість {2}, очікуємо виняток={3}")
    @CsvSource({"97, 1, 98, false", "98, 1, 99, false", "98, 2, 98, true"})
    void sameSkuOverLimitIsRejected(int initialQty, int addedQty, int expectedQty, boolean rejected) {
        cart.addItem(SKU, NAME, PRICE, initialQty);
        List<Cart.CartItem> before = List.copyOf(cart.items());

        if (rejected) {
            assertThrows(IllegalArgumentException.class, () -> cart.addItem(SKU, NAME, PRICE, addedQty));
            assertEquals(before, List.copyOf(cart.items()));
        } else {
            cart.addItem(SKU, NAME, PRICE, addedQty);
            assertAll(
                    () -> assertEquals(1, cart.items().size()),
                    () -> assertEquals(expectedQty, cart.qtyOf(SKU))
            );
        }
    }

    // ---------------------------------------------------------------------------------
    // BL-40: removeItem, changeQty, subtotal, itemCount. Автор: Сидоров О. (задача №7)
    // ---------------------------------------------------------------------------------

    @DisplayName("BL-40: changeQty встановлює нову кількість у межах 1–99")
    @ParameterizedTest(name = "BL-40: changeQty(5 → {0}) → qty {0}, subtotal {1}")
    @CsvSource({"1, 10.00", "2, 20.00", "98, 980.00", "99, 990.00"})
    void changeQtyWithinRangeIsApplied(int newQty, String expectedSubtotal) {
        // Arrange
        cart.addItem(SKU, NAME, PRICE, 5);

        // Act
        cart.changeQty(SKU, newQty);

        // Assert
        assertAll("changeQty " + newQty,
                () -> assertEquals(newQty, cart.qtyOf(SKU)),
                () -> assertEquals(newQty, cart.itemCount()),
                () -> assertEquals(1, cart.items().size()),
                () -> assertEquals(new BigDecimal(expectedSubtotal), cart.subtotal())
        );
    }

    /*
     * Межа BL-40 з обох боків: 0 і 100 мають відхилятися, кількість лишається 5.
     * Набір "100" падає на v1: Cart.MAX_QTY = 100, тому 100 приймається.
     * Той самий дефект, що й у BL-10 (кількість 100) — один звіт: Issue #2.
     */
    @DisplayName("BL-40: changeQty поза межами 1–99 — IllegalArgumentException, кількість не змінюється")
    @ParameterizedTest(name = "BL-40: changeQty({0}) відхилено")
    @ValueSource(ints = {-1, 0, 100})
    void changeQtyOutOfRangeIsRejected(int invalidQty) {
        // Arrange
        cart.addItem(SKU, NAME, PRICE, 5);

        // Act + Assert
        assertThrows(IllegalArgumentException.class, () -> cart.changeQty(SKU, invalidQty));
        assertEquals(5, cart.qtyOf(SKU));
    }

    @Test
    @DisplayName("BL-40: removeItem і changeQty для відсутнього SKU — NoSuchElementException")
    void operationsOnMissingSkuThrowNoSuchElement() {
        // Arrange
        cart.addItem(SKU, NAME, PRICE, 1);

        // Act + Assert
        assertAll("Відсутній SKU",
                () -> assertThrows(NoSuchElementException.class, () -> cart.removeItem("NO-SUCH")),
                () -> assertThrows(NoSuchElementException.class, () -> cart.changeQty("NO-SUCH", 1)),
                () -> assertEquals(1, cart.qtyOf(SKU), "Наявний рядок не мав змінитися")
        );
    }

    @Test
    @DisplayName("BL-40: після видалення єдиного рядка кошик порожній — subtotal 0.00, itemCount 0")
    void removingLastItemLeavesEmptyCart() {
        // Arrange
        cart.addItem(SKU, NAME, PRICE, 3);

        // Act
        cart.removeItem(SKU);

        // Assert
        assertAll("Порожній кошик",
                () -> assertTrue(cart.items().isEmpty()),
                () -> assertEquals(new BigDecimal("0.00"), cart.subtotal()),
                () -> assertEquals(0, cart.itemCount())
        );
    }

    @Test
    @DisplayName("BL-40, BL-05: subtotal — сума «ціна × кількість» з округленням HALF_UP, itemCount — сума кількостей")
    void subtotalAndItemCountSumAllLines() {
        // Arrange: 10.005 → 10.01 × 3 = 30.03; 0.01 × 99 = 0.99; 1499.99 × 1 = 1499.99
        cart.addItem("SKU-1", "Pliers", new BigDecimal("10.005"), 3);
        cart.addItem("SKU-2", "Screw", new BigDecimal("0.01"), 99);
        cart.addItem("SKU-3", "Drill", new BigDecimal("1499.99"), 1);

        // Act
        BigDecimal subtotal = cart.subtotal();
        int count = cart.itemCount();

        // Assert
        assertAll("Підсумки кошика",
                () -> assertEquals(new BigDecimal("1531.01"), subtotal),
                () -> assertEquals(103, count)
        );
    }
}
