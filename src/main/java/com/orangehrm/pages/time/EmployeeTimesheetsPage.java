package com.orangehrm.pages.time;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeTimesheetsPage extends BasePage {
    public EmployeeTimesheetsPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeTimesheetsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/time/viewEmployeeTimesheet");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Select Employee']"));
        return this;
    }

    public EmployeeTimesheetsPage viewEmployeeTimesheet(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public EmployeeTimesheetsPage approve() {
        wait.clickable(By.xpath("//button[normalize-space()='Approve']")).click();
        wait.waitForLoadersGone();
        return this;
    }

    public String getStatusText() {
        var els = driver.findElements(By.xpath("//p[contains(text(),'Status:')]"));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }
}
