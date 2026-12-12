
package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import java.time.Duration;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

    private WebDriver driver;

    // Locators
    private By usernameField = By.id("username");
    private By passwordField = By.id("password");
    private By submitButton = By.id("submit");
    private By errorMessage = By.id("error");

    // Constructor
    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    // Enter username
    public void enterUsername(String username) {
        driver.findElement(usernameField).sendKeys(username);
    }

    // Enter password
    public void enterPassword(String password) {
        driver.findElement(passwordField).sendKeys(password);
    }

    // Click login button
    public void clickLogin() {
        driver.findElement(submitButton).click();
    }

    // Login action
    public void login(String username, String password) {
        enterUsername(username);
        enterPassword(password);
        clickLogin();
    }


    // Get login error message with explicit wait
public String getErrorMessage() {

    WebDriverWait wait = new WebDriverWait(
            driver,
            Duration.ofSeconds(10)
    );

    return wait.until(
            ExpectedConditions.visibilityOfElementLocated(errorMessage)
    ).getText();
}
}
