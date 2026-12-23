package com.orangehrm.pages.performance;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class KpiPage extends BasePage {
    public KpiPage(WebDriver driver) {
        super(driver);
    }

    public KpiPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/performance/searchKpi");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Key Performance Indicators for Job Title']"));
        return this;
    }

    public KpiPage addKpi(String kpiName, String jobTitle) {
        clickAddButton();
        wait.visible(By.xpath("//h6[normalize-space()='Add Key Performance Indicator']"));
        clickByLabelInput("Key Performance Indicator", kpiName);
        selectDropdownByLabel("Job Title", jobTitle);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }
}
