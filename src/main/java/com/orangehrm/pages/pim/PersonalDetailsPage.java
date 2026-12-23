package com.orangehrm.pages.pim;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PersonalDetailsPage extends BasePage {
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By FIRST_NAME = By.name("firstName");
    private static final By LAST_NAME = By.name("lastName");

    public PersonalDetailsPage(WebDriver driver) {
        super(driver);
        wait.waitForLoadersGone();
    }

    public String getMiddleName() {
        return wait.visible(MIDDLE_NAME).getAttribute("value").trim();
    }

    public PersonalDetailsPage setMiddleName(String middleName) {
        clearAndType(MIDDLE_NAME, middleName);
        return this;
    }

    public String getFirstName() {
        return wait.visible(FIRST_NAME).getAttribute("value").trim();
    }

    public String getLastName() {
        return wait.visible(LAST_NAME).getAttribute("value").trim();
    }

    public String getEmployeeId() {
        return wait.visible(inputByLabel("Employee Id")).getAttribute("value").trim();
    }

    public PersonalDetailsPage savePersonalDetails() {
        By saveBtn = By.xpath("(//button[@type='submit' and normalize-space()='Save'])[1]");
        scrollClick(saveBtn);
        wait.waitForLoadersGone();
        return this;
    }

    public ReportToPage goToReportTo() {
        By tab = By.xpath("//a[normalize-space()='Report-to']");
        wait.clickable(tab).click();
        wait.waitForLoadersGone();
        return new ReportToPage(driver);
    }
}
