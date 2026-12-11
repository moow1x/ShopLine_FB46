package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

@Tag("ui")
class CatalogTest {

    private static final String BASE_URL = "https://practicesoftwaretesting.com/";
    private static final By PRODUCT_NAMES = By.cssSelector("[data-test='product-name']");
    private static final By HAND_TOOLS = By.xpath("//label[contains(normalize-space(.), 'Hand Tools')]");
    private static final By POWER_TOOLS = By.xpath("//label[contains(normalize-space(.), 'Power Tools')]");
    private static final By OTHER = By.xpath("//label[contains(normalize-space(.), 'Other')]");

    private WebDriver driver;
    private WebDriverWait wait;

    @BeforeEach
    void setUp() {
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--headless=new", "--window-size=1280,900");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.ignoring(StaleElementReferenceException.class);
        driver.get(BASE_URL);
        wait.until(ExpectedConditions.visibilityOfElementLocated(PRODUCT_NAMES));
    }

    @AfterEach
    void tearDown() {
        if (driver != null) {
            driver.quit();
        }
    }

    @Test
    @DisplayName("TC-009 / F-50: фільтрація Hand Tools залишає Combination Pliers і прибирає інші категорії")
    void filterProductsByHandToolsCategory() {
        WebElement initialDocument = driver.findElement(By.tagName("html"));
        List<String> initialCatalog = visibleProductNames();

        // Беремо контрольні товари з двох інших категорій.
        List<String> powerToolsProducts = captureProductsForCategory(POWER_TOOLS, initialCatalog);
        clearCategoryFilter(POWER_TOOLS, initialCatalog);

        List<String> otherProducts = captureProductsForCategory(OTHER, initialCatalog);
        clearCategoryFilter(OTHER, initialCatalog);

        List<String> productsFromOtherCategories = new ArrayList<>();
        productsFromOtherCategories.addAll(powerToolsProducts);
        productsFromOtherCategories.addAll(otherProducts);

        assertFalse(productsFromOtherCategories.isEmpty(),
                "Не знайдено контрольних товарів у категоріях Power Tools та Other");

        // Дії за TC-009: вибрати Hand Tools і дочекатися оновлення видачі.
        wait.until(ExpectedConditions.elementToBeClickable(HAND_TOOLS)).click();
        wait.until(d -> categoryCheckbox(HAND_TOOLS).isSelected());

        List<String> results = wait.until(d -> {
            List<String> names = visibleProductNames();
            boolean containsRequiredProduct = names.contains("Combination Pliers");
            boolean excludesOtherCategories = productsFromOtherCategories.stream()
                    .noneMatch(names::contains);
            return containsRequiredProduct && excludesOtherCategories ? names : null;
        });

        assertAll("TC-009: фільтрація Hand Tools",
                () -> assertTrue(categoryCheckbox(HAND_TOOLS).isSelected(),
                        "Категорія Hand Tools не вибрана"),
                () -> assertTrue(results.contains("Combination Pliers"),
                        "Після фільтрації немає Combination Pliers"),
                () -> assertTrue(productsFromOtherCategories.stream().noneMatch(results::contains),
                        "У видачі залишився товар із Power Tools або Other"),
                () -> assertDoesNotThrow(initialDocument::getTagName,
                        "Під час фільтрації відбулося повне перезавантаження сторінки")
        );
    }

    @Test
    @DisplayName("TC-010 / F-60: пошук PliErs без урахування регістру та очищення пошуку")
    void searchProductsCaseInsensitively() {
        List<String> initialCatalog = visibleProductNames();
        By searchQuery = By.cssSelector("[data-test='search-query']");
        By searchCaption = By.cssSelector("[data-test='search-caption']");

        WebElement search = wait.until(ExpectedConditions.visibilityOfElementLocated(searchQuery));
        search.clear();
        search.sendKeys("PliErs");
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-test='search-submit']"))).click();

        wait.until(ExpectedConditions.textToBePresentInElementLocated(
                searchCaption, "Searched for: PliErs"));
        List<String> results = wait.until(d -> {
            List<String> names = visibleProductNames();
            return !names.isEmpty()
                    && names.stream().allMatch(name -> name.toLowerCase(Locale.ROOT).contains("pliers"))
                    ? names : null;
        });

        assertAll("TC-010: пошук PliErs",
                () -> assertTrue(results.contains("Combination Pliers"),
                        "Пошук не повернув Combination Pliers"),
                () -> assertTrue(results.stream().allMatch(
                        name -> name.toLowerCase(Locale.ROOT).contains("pliers")),
                        "У результатах є товар без pliers у назві")
        );

        // Крок 5 кейсу С3: натиснути X і перевірити відновлення каталогу.
        wait.until(ExpectedConditions.elementToBeClickable(
                By.cssSelector("[data-test='search-reset']"))).click();
        wait.until(ExpectedConditions.invisibilityOfElementLocated(searchCaption));
        List<String> restoredCatalog = wait.until(d -> {
            String query = d.findElement(searchQuery).getAttribute("value");
            List<String> names = visibleProductNames();
            return "".equals(query) && names.equals(initialCatalog) ? names : null;
        });

        assertAll("TC-010: очищення пошуку",
                () -> assertEquals("", driver.findElement(searchQuery).getAttribute("value"),
                        "Поле пошуку не очищено"),
                () -> assertEquals(initialCatalog, restoredCatalog,
                        "Після очищення не відновився початковий каталог")
        );
    }

    private List<String> captureProductsForCategory(By categoryLabel, List<String> initialCatalog) {
        wait.until(ExpectedConditions.elementToBeClickable(categoryLabel)).click();
        wait.until(d -> categoryCheckbox(categoryLabel).isSelected());

        List<String> products = wait.until(d -> {
            List<String> names = visibleProductNames();
            return !names.isEmpty() && !names.equals(initialCatalog) ? names : null;
        });

        assertFalse(products.isEmpty(), "Категорія не повернула товарів: " + categoryLabel);
        return products;
    }

    private void clearCategoryFilter(By categoryLabel, List<String> initialCatalog) {
        wait.until(ExpectedConditions.elementToBeClickable(categoryLabel)).click();
        wait.until(d -> !categoryCheckbox(categoryLabel).isSelected());
        wait.until(d -> visibleProductNames().equals(initialCatalog));
    }

    private WebElement categoryCheckbox(By categoryLabel) {
        WebElement label = driver.findElement(categoryLabel);
        String id = label.getAttribute("for");
        if (id != null && !id.isBlank()) {
            return driver.findElement(By.id(id));
        }
        return label.findElement(By.xpath(
                ".//input[@type='checkbox'] | ./preceding-sibling::input[@type='checkbox']"));
    }

    private List<String> visibleProductNames() {
        return driver.findElements(PRODUCT_NAMES).stream()
                .filter(WebElement::isDisplayed)
                .map(WebElement::getText)
                .map(String::trim)
                .filter(name -> !name.isEmpty())
                .toList();
    }
}
