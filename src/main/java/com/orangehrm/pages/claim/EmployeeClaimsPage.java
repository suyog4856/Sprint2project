package com.orangehrm.pages.claim;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeClaimsPage extends BasePage {
    public EmployeeClaimsPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeClaimsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/claim/viewAssignClaim");
        wait.waitForLoadersGone();
        return this;
    }

    public EmployeeClaimsPage openClaimForEmployee(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        clickSearchButton();
        By viewDetails = By.xpath("//button[normalize-space()='View Details']");
        wait.clickable(viewDetails).click();
        wait.waitForLoadersGone();
        return this;
    }

    public EmployeeClaimsPage approveClaim() {
        wait.clickable(By.xpath("//button[normalize-space()='Approve']")).click();
        wait.waitForLoadersGone();
        return this;
    }
}
