package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LeaveEntitlementsReportPage extends BasePage {
    public LeaveEntitlementsReportPage(WebDriver driver) {
        super(driver);
    }

    public LeaveEntitlementsReportPage openMyReport() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/viewMyLeaveEntitlements");
        wait.waitForLoadersGone();
        return this;
    }

    public LeaveEntitlementsReportPage openUsageReport() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/viewLeaveBalanceReport");
        wait.waitForLoadersGone();
        return this;
    }

    public LeaveEntitlementsReportPage filterByLeaveType(String leaveType) {
        selectDropdownByLabel("Leave Type", leaveType);
        clickSearchButton();
        return this;
    }

    public String getFirstRowText() {
        var rows = getTableRowTexts();
        return rows.isEmpty() ? "" : rows.get(0);
    }

    public String getLeaveBalanceText() {
        By bal = By.xpath("//div[contains(@class,'orangehrm-leave-balance')] | //div[contains(@class,'oxd-table-card')]");
        wait.waitForLoadersGone();
        return driver.findElements(bal).stream().map(e -> e.getText().replaceAll("\\s+", " ").trim()).findFirst().orElse("");
    }
}
