package com.orangehrm.pages.recruitment;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CandidatesPage extends BasePage {
    public CandidatesPage(WebDriver driver) {
        super(driver);
    }

    public CandidatesPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/recruitment/viewCandidates");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Candidates']"));
        return this;
    }

    public AddCandidatePage clickAdd() {
        clickAddButton();
        return new AddCandidatePage(driver);
    }
}
