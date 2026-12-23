package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class ApplyLeavePage extends BasePage {
    public ApplyLeavePage(WebDriver driver) {
        super(driver);
    }

    public ApplyLeavePage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/applyLeave");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Apply Leave']"));
        return this;
    }

    public ApplyLeavePage selectLeaveType(String leaveType) {
        selectDropdownByLabel("Leave Type", leaveType);
        return this;
    }

    public ApplyLeavePage enterFromDate(String yyyyMmDd) {
        clickByLabelInput("From Date", yyyyMmDd);
        return this;
    }

    public ApplyLeavePage enterToDate(String yyyyMmDd) {
        clickByLabelInput("To Date", yyyyMmDd);
        return this;
    }

    public ApplyLeavePage enterComments(String comments) {
        By ta = By.cssSelector("textarea.oxd-textarea");
        clearAndType(ta, comments);
        return this;
    }

    public ApplyLeavePage submit() {
        clickSaveButton();
        captureToastIfPresent();
        return this;
    }

    public String getBalanceText() {
        List<WebElement> els = driver.findElements(By.cssSelector("p.orangehrm-leave-balance-text"));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public String getPageText() {
        return wait.visible(By.cssSelector(".orangehrm-card-container")).getText();
    }
}
