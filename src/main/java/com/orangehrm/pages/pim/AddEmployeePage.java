package com.orangehrm.pages.pim;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEmployeePage extends BasePage {
    private static final By FIRST_NAME = By.name("firstName");
    private static final By MIDDLE_NAME = By.name("middleName");
    private static final By LAST_NAME = By.name("lastName");
    private static final By CREATE_LOGIN_TOGGLE = By.cssSelector(".oxd-switch-input");

    public AddEmployeePage(WebDriver driver) {
        super(driver);
    }

    public AddEmployeePage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/pim/addEmployee");
        wait.waitForLoadersGone();
        wait.visible(FIRST_NAME);
        return this;
    }

    public AddEmployeePage enterFirstName(String firstName) {
        clearAndType(FIRST_NAME, firstName);
        return this;
    }

    public AddEmployeePage enterMiddleName(String middleName) {
        clearAndType(MIDDLE_NAME, middleName);
        return this;
    }

    public AddEmployeePage enterLastName(String lastName) {
        clearAndType(LAST_NAME, lastName);
        return this;
    }

    public String getEmployeeIdValue() {
        return wait.visible(inputByLabel("Employee Id")).getAttribute("value").trim();
    }

    public AddEmployeePage enterEmployeeId(String empId) {
        clickByLabelInput("Employee Id", empId);
        return this;
    }

    public AddEmployeePage enableCreateLoginDetails() {
        wait.clickable(CREATE_LOGIN_TOGGLE).click();
        wait.visible(inputByLabel("Username"));
        return this;
    }

    public AddEmployeePage enterLoginUsername(String username) {
        clickByLabelInput("Username", username);
        return this;
    }

    public AddEmployeePage enterLoginPassword(String password) {
        clickByLabelInput("Password", password);
        return this;
    }

    public AddEmployeePage enterLoginConfirmPassword(String confirmPassword) {
        clickByLabelInput("Confirm Password", confirmPassword);
        return this;
    }

    public AddEmployeePage save() {
        clickSaveButton();
        return this;
    }

    public PersonalDetailsPage saveExpectPersonalDetails() {
        clickSaveButton();
        wait.urlContains("/viewPersonalDetails");
        wait.waitForLoadersGone();
        return new PersonalDetailsPage(driver);
    }
}
