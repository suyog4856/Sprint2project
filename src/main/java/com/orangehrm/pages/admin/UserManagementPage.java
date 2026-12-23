package com.orangehrm.pages.admin;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class UserManagementPage extends BasePage {
    public UserManagementPage(WebDriver driver) {
        super(driver);
    }

    public UserManagementPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/admin/viewSystemUsers");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='System Users'] | //h6[normalize-space()='Admin']"));
        return this;
    }

    public AddUserPage clickAdd() {
        clickAddButton();
        return new AddUserPage(driver);
    }

    public UserManagementPage searchByUsername(String username) {
        clickByLabelInput("Username", username);
        clickSearchButton();
        return this;
    }

    public UserManagementPage searchByFilters(String username, String role, String status) {
        clickResetButton();
        if (username != null && !username.isEmpty()) {
            clickByLabelInput("Username", username);
        }
        if (role != null && !role.isEmpty()) {
            selectDropdownByLabel("User Role", role);
        }
        if (status != null && !status.isEmpty()) {
            selectDropdownByLabel("Status", status);
        }
        clickSearchButton();
        return this;
    }

    public EditUserPage openEditForUser(String username) {
        searchByUsername(username);
        By editBtn = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + username + "']]//button[.//i[contains(@class,'bi-pencil-fill')]]");
        wait.clickable(editBtn).click();
        wait.waitForLoadersGone();
        return new EditUserPage(driver);
    }

    public UserManagementPage clickDeleteIconForUser(String username) {
        searchByUsername(username);
        By delBtn = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + username + "']]//button[.//i[contains(@class,'bi-trash')]]");
        wait.clickable(delBtn).click();
        return this;
    }

    public boolean isUserListHeaderVisible() {
        return wait.waitForVisibleShort(By.xpath("//h5[normalize-space()='System Users']"), 5);
    }
}
