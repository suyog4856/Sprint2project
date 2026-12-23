package com.orangehrm.pages;

import com.orangehrm.pages.components.MainMenuComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class DashboardPage extends BasePage {
    private static final By DASHBOARD_HEADING = By.xpath("//h6[contains(@class,'oxd-topbar-header-breadcrumb-module') and normalize-space()='Dashboard']");
    private static final By USER_DROPDOWN = By.cssSelector(".oxd-userdropdown-tab");
    private static final By LOGOUT_LINK = By.xpath("//a[normalize-space()='Logout']");
    private static final By QUICK_LAUNCH_BUTTONS = By.cssSelector(".orangehrm-quick-launch-card button");
    private static final By USER_NAME_LABEL = By.cssSelector(".oxd-userdropdown-name");

    public DashboardPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDisplayed() {
        return wait.waitForVisibleShort(DASHBOARD_HEADING, 12) && getCurrentUrl().contains("/dashboard");
    }

    public String getLoggedInUserName() {
        return wait.visible(USER_NAME_LABEL).getText().trim();
    }

    public MainMenuComponent menu() {
        return new MainMenuComponent(driver);
    }

    public LoginPage logout() {
        wait.clickable(USER_DROPDOWN).click();
        wait.clickable(LOGOUT_LINK).click();
        wait.urlContains("/auth/login");
        return new LoginPage(driver);
    }

    public List<String> getQuickLaunchLabels() {
        wait.waitForLoadersGone();
        List<String> labels = new ArrayList<>();
        for (WebElement btn : driver.findElements(QUICK_LAUNCH_BUTTONS)) {
            String title = btn.getAttribute("title");
            if (title != null && !title.isBlank()) {
                labels.add(title.trim());
            }
        }
        return labels;
    }

    public void clickQuickLaunch(String title) {
        By btn = By.cssSelector(".orangehrm-quick-launch-card button[title='" + title + "']");
        wait.clickable(btn).click();
        wait.waitForLoadersGone();
    }
}
