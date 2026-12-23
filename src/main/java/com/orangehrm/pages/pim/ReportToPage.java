package com.orangehrm.pages.pim;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

import java.util.List;

public class ReportToPage extends BasePage {
    public ReportToPage(WebDriver driver) {
        super(driver);
        wait.visible(By.xpath("//h6[normalize-space()='Report to']"));
    }

    public ReportToPage assignSupervisor(String supervisorQuery, String supervisorFullName, String reportingMethod) {
        By addSupervisor = By.xpath("//h6[normalize-space()='Assigned Supervisors']/following-sibling::button[normalize-space()='Add']");
        wait.clickable(addSupervisor).click();
        selectAutocompleteByLabel("Name", supervisorQuery, supervisorFullName);
        selectDropdownByLabel("Reporting Method", reportingMethod);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public List<String> getAssignedSupervisorsText() {
        return getTableRowTexts();
    }

    public String getPageBodyText() {
        return wait.visible(By.cssSelector(".orangehrm-edit-employee-content")).getText();
    }
}
