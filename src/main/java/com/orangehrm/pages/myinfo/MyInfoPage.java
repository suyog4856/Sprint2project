package com.orangehrm.pages.myinfo;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class MyInfoPage extends BasePage {
    private static final By MIDDLE_NAME = By.name("middleName");

    public MyInfoPage(WebDriver driver) {
        super(driver);
    }

    public MyInfoPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/pim/viewMyDetails");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Personal Details']"));
        return this;
    }

    public String getMiddleName() {
        return wait.visible(MIDDLE_NAME).getAttribute("value").trim();
    }

    public MyInfoPage setMiddleName(String middleName) {
        clearAndType(MIDDLE_NAME, middleName);
        return this;
    }

    public MyInfoPage save() {
        By saveBtn = By.xpath("(//button[@type='submit' and normalize-space()='Save'])[1]");
        scrollClick(saveBtn);
        wait.waitForLoadersGone();
        return this;
    }
}
