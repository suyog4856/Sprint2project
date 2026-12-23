package com.orangehrm.pages.admin;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddUserPage extends BasePage {
    public AddUserPage(WebDriver driver) {
        super(driver);
        wait.visible(By.xpath("//h6[normalize-space()='Add User']"));
    }

    public AddUserPage selectRole(String role) {
        selectDropdownByLabel("User Role", role);
        return this;
    }

    public AddUserPage selectStatus(String status) {
        selectDropdownByLabel("Status", status);
        return this;
    }

    public AddUserPage selectEmployeeName(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        return this;
    }

    public AddUserPage enterUsername(String username) {
        clickByLabelInput("Username", username);
        return this;
    }

    public AddUserPage enterPassword(String password) {
        clickByLabelInput("Password", password);
        return this;
    }

    public AddUserPage enterConfirmPassword(String confirmPassword) {
        clickByLabelInput("Confirm Password", confirmPassword);
        return this;
    }

    public AddUserPage save() {
        clickSaveButton();
        return this;
    }
}
