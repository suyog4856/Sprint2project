package com.orangehrm.pages;

import com.orangehrm.config.ConfigManager;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class LoginPage extends BasePage {
    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By LOGIN_BUTTON = By.cssSelector("button[type='submit']");
    private static final By ERROR_ALERT = By.cssSelector(".oxd-alert-content-text");

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/auth/login");
        wait.visible(USERNAME_INPUT);
        return this;
    }

    public LoginPage enterUsername(String username) {
        clearAndType(USERNAME_INPUT, username);
        return this;
    }

    public LoginPage enterPassword(String password) {
        clearAndType(PASSWORD_INPUT, password);
        return this;
    }

    public DashboardPage clickLoginExpectDashboard() {
        wait.clickable(LOGIN_BUTTON).click();
        wait.urlContains("/dashboard");
        wait.waitForLoadersGone();
        return new DashboardPage(driver);
    }

    public LoginPage clickLoginExpectFailure() {
        wait.clickable(LOGIN_BUTTON).click();
        return this;
    }

    public DashboardPage loginAs(String username, String password) {
        return open().enterUsername(username).enterPassword(password).clickLoginExpectDashboard();
    }

    public DashboardPage loginAsAdmin() {
        return loginAs(ConfigManager.get("admin.username"), ConfigManager.get("admin.password"));
    }

    public boolean isLoginPageDisplayed() {
        return wait.waitForVisibleShort(USERNAME_INPUT, 10);
    }

    public String getErrorAlertText() {
        if (wait.waitForVisibleShort(ERROR_ALERT, 8)) {
            return driver.findElement(ERROR_ALERT).getText().trim();
        }
        return "";
    }

    public List<String> getRequiredFieldMessages() {
        return getFieldErrorMessages();
    }
}
