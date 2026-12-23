package com.orangehrm.pages.admin;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class EditUserPage extends BasePage {
    public EditUserPage(WebDriver driver) {
        super(driver);
        wait.visible(By.xpath("//h6[normalize-space()='Edit User']"));
    }

    public EditUserPage selectStatus(String status) {
        selectDropdownByLabel("Status", status);
        return this;
    }

    public EditUserPage selectRole(String role) {
        selectDropdownByLabel("User Role", role);
        return this;
    }

    public EditUserPage save() {
        clickSaveButton();
        return this;
    }
}
