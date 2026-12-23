package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LeaveTypesPage extends BasePage {
    public LeaveTypesPage(WebDriver driver) {
        super(driver);
    }

    public LeaveTypesPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/leaveTypeList");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Leave Types']"));
        return this;
    }

    public LeaveTypesPage addLeaveType(String name) {
        clickAddButton();
        wait.visible(By.xpath("//h6[normalize-space()='Add Leave Type']"));
        clickByLabelInput("Name", name);
        clickSaveButton();
        captureToastIfPresent();
        wait.waitForLoadersGone();
        return this;
    }
}
