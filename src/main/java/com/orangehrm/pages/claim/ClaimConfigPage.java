package com.orangehrm.pages.claim;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ClaimConfigPage extends BasePage {
    public ClaimConfigPage(WebDriver driver) {
        super(driver);
    }

    public ClaimConfigPage addEvent(String name) {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/claim/viewEvents");
        wait.waitForLoadersGone();
        clickAddButton();
        clickByLabelInput("Event Name", name);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public ClaimConfigPage addExpenseType(String name) {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/claim/viewExpense");
        wait.waitForLoadersGone();
        clickAddButton();
        clickByLabelInput("Name", name);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }
}
