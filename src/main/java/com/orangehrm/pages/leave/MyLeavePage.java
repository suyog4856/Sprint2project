package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MyLeavePage extends BasePage {
    public MyLeavePage(WebDriver driver) {
        super(driver);
    }

    public MyLeavePage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/viewMyLeaveList");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='My Leave List']"));
        return this;
    }

    public MyLeavePage cancelFirstPendingRequest() {
        By cancelBtn = By.xpath("//button[normalize-space()='Cancel']");
        wait.clickable(cancelBtn).click();
        wait.waitForLoadersGone();
        return this;
    }
}
