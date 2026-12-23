package com.orangehrm.pages.admin;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class JobTitlesPage extends BasePage {
    public JobTitlesPage(WebDriver driver) {
        super(driver);
    }

    public JobTitlesPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/admin/viewJobTitleList");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Job Titles']"));
        return this;
    }

    public JobTitlesPage addJobTitle(String title) {
        clickAddButton();
        wait.visible(By.xpath("//h6[normalize-space()='Add Job Title']"));
        clickByLabelInput("Job Title", title);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public JobTitlesPage editJobTitle(String currentTitle, String newTitle) {
        By editBtn = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + currentTitle + "']]//button[.//i[contains(@class,'bi-pencil-fill')]]");
        wait.clickable(editBtn).click();
        wait.visible(By.xpath("//h6[normalize-space()='Edit Job Title']"));
        clickByLabelInput("Job Title", newTitle);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public JobTitlesPage deleteJobTitle(String title) {
        By delBtn = By.xpath("//div[contains(@class,'oxd-table-card')][.//div[normalize-space()='" + title + "']]//button[.//i[contains(@class,'bi-trash')]]");
        wait.clickable(delBtn).click();
        confirmDeleteDialog();
        return this;
    }
}
