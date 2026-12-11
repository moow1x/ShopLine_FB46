
package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest extends BaseUiTest {

    private static final String LOGIN_URL = BASE_URL + "auth/login";
    private static final String ACCOUNT_EMAIL = "customer2@practicesoftwaretesting.com";
    private static final String ACCOUNT_USER_NAME = "Jack Howe";

    private static final By EMAIL_INPUT = By.cssSelector("[data-test='email']");
    private static final By PASSWORD_INPUT = By.cssSelector("[data-test='password']");
    private static final By LOGIN_SUBMIT = By.cssSelector("[data-test='login-submit']");
    private static final By PAGE_TITLE = By.cssSelector("[data-test='page-title']");
    private static final By NAV_MENU = By.cssSelector("[data-test='nav-menu']");
    private static final By NAV_SIGN_OUT = By.cssSelector("[data-test='nav-sign-out']");
    private static final By NAV_SIGN_IN = By.cssSelector("[data-test='nav-sign-in']");
    private static final By LOGIN_ERROR = By.cssSelector("[data-test='login-error']");

    @Test
    @DisplayName("TC-005 / F-20, GUI-60: вхід з коректними даними покупця і вихід")
    void successfulLoginAndLogout() {
        driver.get(LOGIN_URL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT))
                .sendKeys(ACCOUNT_EMAIL);

        driver.findElement(PASSWORD_INPUT).sendKeys(CUSTOMER_PASSWORD);

        wait.until(ExpectedConditions.elementToBeClickable(LOGIN_SUBMIT)).click();

        wait.until(ExpectedConditions.urlContains("/account"));

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)
        );

        WebElement navMenu = wait.until(
                ExpectedConditions.elementToBeClickable(NAV_MENU)
        );

        assertAll("Успішний вхід",
                () -> assertTrue(driver.getCurrentUrl().contains("/account")),
                () -> assertEquals("My account", title.getText().trim()),
                () -> assertTrue(navMenu.isDisplayed()),
                () -> assertEquals(ACCOUNT_USER_NAME, navMenu.getText().trim())
        );

        openAccountMenu();

        WebElement signOut = wait.until(
                ExpectedConditions.elementToBeClickable(NAV_SIGN_OUT)
        );

        signOut.click();

        WebElement signInLink = wait.until(
                ExpectedConditions.visibilityOfElementLocated(NAV_SIGN_IN)
        );

        assertTrue(
                signInLink.isDisplayed(),
                "Після виходу має з'явитися пункт Sign in"
        );
    }

    private void openAccountMenu() {
        WebElement navMenu = wait.until(
                ExpectedConditions.elementToBeClickable(NAV_MENU)
        );

        new Actions(driver)
                .moveToElement(navMenu)
                .click()
                .perform();

        try {
            new WebDriverWait(driver, Duration.ofSeconds(2))
                    .until(ExpectedConditions.visibilityOfElementLocated(NAV_SIGN_OUT));
        } catch (TimeoutException ex) {
            ((JavascriptExecutor) driver).executeScript(
                    "arguments[0].click();", navMenu
            );

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(NAV_SIGN_OUT)
            );
        }
    }

    @Test
    @DisplayName("TC-006 / F-20, GUI-60: вхід із неправильним паролем")
    void loginWithInvalidPasswordShowsError() {
        driver.get(LOGIN_URL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT))
                .sendKeys(ACCOUNT_EMAIL);

        driver.findElement(PASSWORD_INPUT).sendKeys("wrongpass123");

        wait.until(ExpectedConditions.elementToBeClickable(LOGIN_SUBMIT)).click();

        WebElement error = wait.until(
                ExpectedConditions.visibilityOfElementLocated(LOGIN_ERROR)
        );

        assertAll("Невірні облікові дані",
                () -> assertTrue(
                        driver.getCurrentUrl().contains("/auth/login"),
                        "Переходу зі сторінки входу не має бути"
                ),
                () -> assertTrue(
                        driver.findElement(LOGIN_SUBMIT).isDisplayed(),
                        "Форма входу має залишитися на екрані"
                ),
                () -> assertEquals(
                        "Invalid email or password",
                        error.getText().trim()
                )
        );
    }
}
