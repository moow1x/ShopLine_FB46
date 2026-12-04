package ua.kpi.tzyapz.shopline.ui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class ContactTest extends BaseUiTest {

    private static final String CONTACT_URL = BASE_URL + "contact";

    private static final By FIRST_NAME = By.id("first_name");
    private static final By LAST_NAME = By.id("last_name");
    private static final By EMAIL = By.id("email");
    private static final By SUBJECT = By.id("subject");
    private static final By MESSAGE = By.id("message");
    private static final By SEND = By.cssSelector("[data-test='contact-submit']");
    private static final By MESSAGE_ERROR = By.cssSelector("[data-test='message-error']");
    private static final By SUCCESS = By.cssSelector(".alert.alert-success");

    @Test
    @DisplayName("TC-024 / F-140, GUI-50: повідомлення з 49 символів відхиляється")
    void shortMessageIsRejected() {
        driver.get(CONTACT_URL);

        wait.until(ExpectedConditions.visibilityOfElementLocated(FIRST_NAME)).sendKeys("Test");
        driver.findElement(LAST_NAME).sendKeys("Tester");
        driver.findElement(EMAIL).sendKeys("t4.contact@example.com");
        new Select(driver.findElement(SUBJECT)).selectByValue("customer-service");

        WebElement message = driver.findElement(MESSAGE);
        message.sendKeys("a".repeat(49));
        assertEquals(49, message.getDomProperty("value").length());

        wait.until(ExpectedConditions.elementToBeClickable(SEND)).click();
        WebElement error = wait.until(ExpectedConditions.visibilityOfElementLocated(MESSAGE_ERROR));
        String errorText = error.getText().toLowerCase(Locale.ROOT);

        assertAll("Відхилення короткого повідомлення",
                () -> assertTrue(error.isDisplayed(), "Помилка має бути видимою біля Message"),
                () -> assertTrue(errorText.contains("50") && errorText.contains("character"),
                        "Очікується помилка мінімальної довжини, отримано: " + error.getText()),
                () -> assertTrue(driver.findElement(SEND).isDisplayed(), "Форма має залишитися на екрані"),
                () -> assertFalse(driver.findElements(SUCCESS).stream().anyMatch(WebElement::isDisplayed),
                        "Підтвердження надсилання не повинно з'явитися")
        );
    }
}
