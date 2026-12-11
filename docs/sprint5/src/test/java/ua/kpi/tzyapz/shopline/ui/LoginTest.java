package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.support.ui.ExpectedConditions;

import static org.junit.jupiter.api.Assertions.*;

class LoginTest extends BaseUiTest {

    private static final String LOGIN_URL = BASE_URL + "auth/login";

    private static final String SAFE_CUSTOMER_EMAIL =
            "customer2@practicesoftwaretesting.com";

    private static final String NON_EXISTENT_EMAIL =
            "nonexistent.fb46@example.com";

    private static final By EMAIL_INPUT =
            By.cssSelector("[data-test='email']");

    private static final By PASSWORD_INPUT =
            By.cssSelector("[data-test='password']");

    private static final By LOGIN_SUBMIT =
            By.cssSelector("[data-test='login-submit']");

    private static final By PAGE_TITLE =
            By.cssSelector("[data-test='page-title']");

    private static final By NAV_MENU =
            By.cssSelector("[data-test='nav-menu']");

    private static final By NAV_SIGN_OUT =
            By.cssSelector("[data-test='nav-sign-out']");

    private static final By LOGIN_ERROR =
            By.cssSelector("[data-test='login-error']");

    @Test
    @DisplayName("TC-005 / F-20: успішний вхід і вихід покупця")
    void successfulLoginAndLogout() {

        JavascriptExecutor js = (JavascriptExecutor) driver;

        driver.get(LOGIN_URL);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT)
        ).sendKeys(SAFE_CUSTOMER_EMAIL);

        driver.findElement(PASSWORD_INPUT)
                .sendKeys(CUSTOMER_PASSWORD);

        wait.until(
                ExpectedConditions.elementToBeClickable(LOGIN_SUBMIT)
        ).click();

        wait.until(
                ExpectedConditions.urlContains("/account")
        );

        WebElement title = wait.until(
                ExpectedConditions.visibilityOfElementLocated(PAGE_TITLE)
        );

        WebElement navMenu = wait.until(
                ExpectedConditions.elementToBeClickable(NAV_MENU)
        );

        assertAll("Успішний вхід",
                () -> assertEquals(
                        "My account",
                        title.getText().trim()
                ),
                () -> assertTrue(navMenu.isDisplayed())
        );

        System.out.println("[LOGIN] Successful login");
        System.out.println("[LOGIN] Current URL: "
                + driver.getCurrentUrl());

        js.executeScript(
                "arguments[0].click();",
                navMenu
        );

        wait.until(
                ExpectedConditions.attributeToBe(
                        NAV_MENU,
                        "aria-expanded",
                        "true"
                )
        );

        System.out.println("[LOGOUT] Dropdown menu opened");

        WebElement signOut = wait.until(
                ExpectedConditions.elementToBeClickable(NAV_SIGN_OUT)
        );

        assertEquals(
                "Sign out",
                signOut.getText().trim(),
                "Знайдений елемент має бути кнопкою Sign out"
        );

        System.out.println("[LOGOUT] Element: "
                + signOut.getAttribute("outerHTML"));

        js.executeScript(
                "arguments[0].click();",
                signOut
        );

        System.out.println(
                "[LOGOUT] Sign out clicked via JavaScript"
        );

        try {

            wait.until(
                    ExpectedConditions.urlContains("/auth/login")
            );

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            EMAIL_INPUT
                    )
            );

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            PASSWORD_INPUT
                    )
            );

            wait.until(
                    ExpectedConditions.visibilityOfElementLocated(
                            LOGIN_SUBMIT
                    )
            );

            wait.until(
                    ExpectedConditions.invisibilityOfElementLocated(
                            NAV_MENU
                    )
            );

        } catch (TimeoutException e) {

            System.out.println(
                    "[LOGOUT ERROR] Current URL: "
                            + driver.getCurrentUrl()
            );

            throw e;
        }

        // 7. Перевірка успішного виходу
        assertAll("Успішний вихід",
                () -> assertTrue(
                        driver.getCurrentUrl().contains("/auth/login"),
                        "Після виходу має відкритися сторінка авторизації"
                ),
                () -> assertTrue(
                        driver.findElement(EMAIL_INPUT).isDisplayed()
                ),
                () -> assertTrue(
                        driver.findElement(PASSWORD_INPUT).isDisplayed()
                ),
                () -> assertTrue(
                        driver.findElement(LOGIN_SUBMIT).isDisplayed()
                )
        );

        System.out.println("[LOGOUT] Successful logout");
        System.out.println("[LOGOUT] Current URL: "
                + driver.getCurrentUrl());
    }

    @Test
    @DisplayName("TC-006 / F-20, GUI-60: вхід із неправильним паролем")
    void loginWithInvalidPasswordShowsError() {

        driver.get(LOGIN_URL);

        wait.until(
                ExpectedConditions.visibilityOfElementLocated(EMAIL_INPUT)
        ).sendKeys(NON_EXISTENT_EMAIL);

        driver.findElement(PASSWORD_INPUT)
                .sendKeys("wrongpass123");

        driver.findElement(LOGIN_SUBMIT).click();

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
