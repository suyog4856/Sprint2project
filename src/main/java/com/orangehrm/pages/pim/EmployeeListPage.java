package com.orangehrm.pages.pim;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EmployeeListPage extends BasePage {
    public EmployeeListPage(WebDriver driver) {
        super(driver);
    }

    public EmployeeListPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/pim/viewEmployeeList");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Employee Information']"));
        return this;
    }

    public AddEmployeePage clickAdd() {
        clickAddButton();
        return new AddEmployeePage(driver);
    }

    public EmployeeListPage searchByName(String name) {
        clickResetButton();
        clickByLabelInput("Employee Name", name);
        clickSearchButton();
        return this;
    }

    public EmployeeListPage searchById(String empId) {
        clickResetButton();
        clickByLabelInput("Employee Id", empId);
        clickSearchButton();
        return this;
    }

    public PersonalDetailsPage openEmployeeById(String empId) {
        searchById(empId);
        By row = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + empId + "']]");
        wait.clickable(row).click();
        wait.waitForLoadersGone();
        return new PersonalDetailsPage(driver);
    }

    public EmployeeListPage deleteEmployeeById(String empId) {
        searchById(empId);
        By delBtn = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + empId + "']]//button[.//i[contains(@class,'bi-trash')]]");
        wait.clickable(delBtn).click();
        confirmDeleteDialog();
        return this;
    }

    public EmployeeListPage selectRowCheckboxById(String empId) {
        By cb = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + empId + "']]//span[contains(@class,'oxd-checkbox-input')]");
        wait.clickable(cb).click();
        return this;
    }

    public EmployeeListPage clickDeleteSelectedAndConfirm() {
        By btn = By.xpath("//button[normalize-space()='Delete Selected']");
        wait.clickable(btn).click();
        confirmDeleteDialog();
        return this;
    }
}
