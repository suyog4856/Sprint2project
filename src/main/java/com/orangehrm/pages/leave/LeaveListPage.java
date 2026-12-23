package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LeaveListPage extends BasePage {
    public LeaveListPage(WebDriver driver) {
        super(driver);
    }

    public LeaveListPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/viewLeaveList");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Leave List']"));
        return this;
    }

    public LeaveListPage filterByEmployee(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        clickSearchButton();
        return this;
    }

    public LeaveListPage filterByLeaveType(String leaveType) {
        selectDropdownByLabel("Leave Type", leaveType);
        clickSearchButton();
        return this;
    }

    public LeaveListPage approveFirstRow() {
        By btn = By.xpath("//button[normalize-space()='Approve']");
        wait.clickable(btn).click();
        wait.waitForLoadersGone();
        return this;
    }

    public LeaveListPage rejectFirstRow() {
        By btn = By.xpath("//button[normalize-space()='Reject']");
        wait.clickable(btn).click();
        wait.waitForLoadersGone();
        return this;
    }
}
