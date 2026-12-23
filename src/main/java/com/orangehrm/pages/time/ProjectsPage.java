package com.orangehrm.pages.time;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProjectsPage extends BasePage {
    public ProjectsPage(WebDriver driver) {
        super(driver);
    }

    public ProjectsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/time/viewProjects");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Projects']"));
        return this;
    }

    public ProjectsPage addProject(String name, String customerQuery, String customerMatch) {
        clickAddButton();
        wait.visible(By.xpath("//h6[normalize-space()='Add Project']"));
        clickByLabelInput("Name", name);
        selectAutocompleteByLabel("Customer Name", customerQuery, customerMatch);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public ProjectsPage addActivity(String activityName) {
        By addActBtn = By.xpath("//h6[normalize-space()='Activities']/following-sibling::button[normalize-space()='Add']");
        wait.clickable(addActBtn).click();
        wait.visible(By.xpath("//p[normalize-space()='Add Project Activity']"));
        clickByLabelInput("Name", activityName);
        By modalSave = By.cssSelector(".oxd-dialog-container-default button[type='submit']");
        wait.clickable(modalSave).click();
        wait.waitForLoadersGone();
        return this;
    }
}
