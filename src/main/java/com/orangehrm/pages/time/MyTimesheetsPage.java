package com.orangehrm.pages.time;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;

public class MyTimesheetsPage extends BasePage {
    public MyTimesheetsPage(WebDriver driver) {
        super(driver);
    }

    public MyTimesheetsPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/time/viewMyTimesheet");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='My Timesheet']"));
        return this;
    }

    public MyTimesheetsPage clickEdit() {
        wait.clickable(By.xpath("//button[normalize-space()='Edit']")).click();
        wait.waitForLoadersGone();
        return this;
    }

    public MyTimesheetsPage selectProjectAndActivity(String projectQuery, String projectMatch, String activityName) {
        By projInput = By.cssSelector(".orangehrm-timesheet-table-body-row input[placeholder='Type for hints...']");
        clearAndType(projInput, projectQuery);
        wait.visible(By.cssSelector(".oxd-autocomplete-dropdown"));
        wait.getWait().until(d -> {
            List<WebElement> opts = d.findElements(AUTOCOMPLETE_OPTIONS);
            return !opts.isEmpty() && !opts.get(0).getText().trim().equalsIgnoreCase("Searching....");
        });
        for (WebElement opt : driver.findElements(AUTOCOMPLETE_OPTIONS)) {
            if (opt.getText().toLowerCase().contains(projectMatch.toLowerCase())) {
                opt.click();
                break;
            }
        }
        By actDd = By.cssSelector(".orangehrm-timesheet-table-body-row .oxd-select-text");
        wait.clickable(actDd).click();
        wait.visible(By.cssSelector(".oxd-select-dropdown"));
        for (WebElement opt : driver.findElements(DROPDOWN_OPTIONS)) {
            if (opt.getText().trim().equalsIgnoreCase(activityName)) {
                opt.click();
                break;
            }
        }
        return this;
    }

    public MyTimesheetsPage enterDayHours(int dayIndexZeroBased, String hours) {
        List<WebElement> inputs = driver.findElements(By.cssSelector(".orangehrm-timesheet-table-body-row td.orangehrm-timesheet-table-body-cell.--duration-input input"));
        if (dayIndexZeroBased < inputs.size()) {
            clearAndType(inputs.get(dayIndexZeroBased), hours);
        }
        return this;
    }

    public MyTimesheetsPage save() {
        clickSaveButton();
        return this;
    }

    public MyTimesheetsPage submitTimesheet() {
        wait.clickable(By.xpath("//button[normalize-space()='Submit']")).click();
        wait.waitForLoadersGone();
        return this;
    }

    public String getStatusText() {
        List<WebElement> els = driver.findElements(By.xpath("//p[contains(text(),'Status:')]"));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    public String getWeeklyTotalText() {
        List<WebElement> els = driver.findElements(By.cssSelector(".orangehrm-timesheet-table-body-row .--total"));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }
}
