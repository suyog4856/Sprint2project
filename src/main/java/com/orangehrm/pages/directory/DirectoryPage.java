package com.orangehrm.pages.directory;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.ArrayList;
import java.util.List;

public class DirectoryPage extends BasePage {
    public DirectoryPage(WebDriver driver) {
        super(driver);
    }

    public DirectoryPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/directory/viewDirectory");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Directory']"));
        return this;
    }

    public DirectoryPage searchByEmployeeName(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        clickSearchButton();
        return this;
    }

    public List<String> getCardTexts() {
        wait.waitForLoadersGone();
        List<String> cards = new ArrayList<>();
        for (WebElement el : driver.findElements(By.cssSelector(".orangehrm-directory-card"))) {
            cards.add(el.getText().replaceAll("\\s+", " ").trim());
        }
        return cards;
    }
}
