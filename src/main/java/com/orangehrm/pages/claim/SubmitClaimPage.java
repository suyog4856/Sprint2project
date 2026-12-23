package com.orangehrm.pages.claim;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class SubmitClaimPage extends BasePage {
    public SubmitClaimPage(WebDriver driver) {
        super(driver);
    }

    public SubmitClaimPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/claim/submitClaim");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Create Claim Request']"));
        return this;
    }

    public SubmitClaimPage createClaim(String eventName, String currency) {
        selectDropdownByLabel("Event", eventName);
        selectDropdownByLabel("Currency", currency);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public SubmitClaimPage openAddExpense() {
        By addExpenseBtn = By.xpath("//h6[normalize-space()='Expenses']/following-sibling::button[normalize-space()='Add']");
        wait.clickable(addExpenseBtn).click();
        wait.visible(By.xpath("//p[normalize-space()='Add Expense']"));
        return this;
    }

    public SubmitClaimPage fillExpense(String expenseType, String dateYyyyMmDd, String amount) {
        if (expenseType != null && !expenseType.isEmpty()) {
            selectDropdownByLabel("Expense Type", expenseType);
        }
        if (dateYyyyMmDd != null && !dateYyyyMmDd.isEmpty()) {
            clickByLabelInput("Date", dateYyyyMmDd);
        }
        clickByLabelInput("Amount", amount);
        By modalSave = By.cssSelector(".oxd-dialog-container-default button[type='submit']");
        wait.clickable(modalSave).click();
        wait.waitForLoadersGone();
        return this;
    }

    public SubmitClaimPage submitClaim() {
        wait.clickable(By.xpath("//button[normalize-space()='Submit']")).click();
        wait.waitForLoadersGone();
        return this;
    }
}
