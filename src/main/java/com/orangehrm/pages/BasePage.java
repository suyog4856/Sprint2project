package com.orangehrm.pages;

import com.orangehrm.utils.WaitUtils;
import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.ArrayList;
import java.util.List;

public abstract class BasePage {
    protected final WebDriver driver;
    protected final WaitUtils wait;

    protected static final By TOAST_MESSAGE = By.cssSelector(".oxd-toast-content-text");
    protected static final By TOAST_CONTAINER = By.cssSelector(".oxd-toast");
    protected static final By PAGE_HEADING = By.cssSelector(".oxd-topbar-header-breadcrumb-module, h6.oxd-text--h6");
    protected static final By FIELD_ERRORS = By.cssSelector(".oxd-input-field-error-message");
    protected static final By TABLE_ROWS = By.cssSelector(".oxd-table-body .oxd-table-card");
    protected static final By NO_RECORDS_TEXT = By.xpath("//*[contains(@class,'orangehrm-horizontal-padding')]//*[contains(text(),'No Records Found')] | //*[contains(@class,'oxd-toast-content-text') and contains(text(),'No Records')]");
    protected static final By CONFIRM_DELETE_BTN = By.cssSelector(".oxd-dialog-container-default button.oxd-button--label-danger");
    protected static final By CANCEL_DELETE_BTN = By.cssSelector(".oxd-dialog-container-default button.oxd-button--ghost");
    protected static final By CONFIRM_DIALOG_BTN = By.cssSelector(".oxd-dialog-container-default button.oxd-button--secondary");
    protected static final By DROPDOWN_OPTIONS = By.cssSelector(".oxd-select-dropdown .oxd-select-option");
    protected static final By AUTOCOMPLETE_OPTIONS = By.cssSelector(".oxd-autocomplete-dropdown .oxd-autocomplete-option");

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WaitUtils(driver);
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public String getPageHeading() {
        try {
            return wait.visible(By.cssSelector(".oxd-topbar-header-breadcrumb-module")).getText().trim();
        } catch (TimeoutException e) {
            List<WebElement> h6s = driver.findElements(By.cssSelector("h6.oxd-text--h6"));
            return h6s.isEmpty() ? "" : h6s.get(0).getText().trim();
        }
    }

    public String waitForToastText() {
        try {
            wait.waitForVisibleShort(TOAST_CONTAINER, 10);
            List<WebElement> texts = driver.findElements(TOAST_MESSAGE);
            StringBuilder sb = new StringBuilder();
            for (WebElement el : texts) {
                String t = el.getText().trim();
                if (!t.isEmpty()) {
                    if (!sb.isEmpty()) sb.append(" | ");
                    sb.append(t);
                }
            }
            return sb.toString();
        } catch (TimeoutException | StaleElementReferenceException e) {
            return "";
        }
    }

    public boolean isSuccessToastVisible() {
        String text = waitForToastText().toLowerCase();
        return text.contains("success") || text.contains("saved") || text.contains("updated") || text.contains("deleted");
    }

    private String lastToastText = "";

    public String getLastToastText() {
        return lastToastText;
    }

    protected void captureToastIfPresent() {
        String t = waitForToastText();
        if (!t.isEmpty()) {
            lastToastText = t;
        }
    }

    public List<String> getFieldErrorMessages() {
        wait.waitForVisibleShort(FIELD_ERRORS, 5);
        List<String> errors = new ArrayList<>();
        for (WebElement el : driver.findElements(FIELD_ERRORS)) {
            if (el.isDisplayed()) {
                String t = el.getText().trim();
                if (!t.isEmpty()) errors.add(t);
            }
        }
        return errors;
    }

    public String getFieldErrorForLabel(String label) {
        String xp = "//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//span[contains(@class,'oxd-input-field-error-message')]";
        List<WebElement> els = driver.findElements(By.xpath(xp));
        return els.isEmpty() ? "" : els.get(0).getText().trim();
    }

    protected void clearAndType(By locator, String value) {
        wait.waitForLoadersGone();
        WebElement el = wait.clickable(locator);
        try {
            el.click();
        } catch (ElementClickInterceptedException e) {
            wait.waitForLoadersGone();
            el.click();
        }
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.DELETE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    protected void clearAndType(WebElement el, String value) {
        wait.getWait().until(ExpectedConditions.elementToBeClickable(el));
        el.click();
        el.sendKeys(Keys.chord(Keys.CONTROL, "a"));
        el.sendKeys(Keys.DELETE);
        if (value != null && !value.isEmpty()) {
            el.sendKeys(value);
        }
    }

    protected void clickByLabelInput(String label, String value) {
        By input = inputByLabel(label);
        clearAndType(input, value);
    }

    protected By inputByLabel(String label) {
        return By.xpath("//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//input");
    }

    protected By dropdownByLabel(String label) {
        return By.xpath("//div[contains(@class,'oxd-input-group')][.//label[normalize-space()='" + label + "']]//div[contains(@class,'oxd-select-text')]");
    }

    public void selectDropdownByLabel(String label, String optionText) {
        WebElement dd = wait.clickable(dropdownByLabel(label));
        dd.click();
        wait.visible(By.cssSelector(".oxd-select-dropdown"));
        List<WebElement> options = driver.findElements(DROPDOWN_OPTIONS);
        for (WebElement opt : options) {
            if (opt.getText().trim().equalsIgnoreCase(optionText.trim())) {
                opt.click();
                return;
            }
        }
        // fallback partial match
        for (WebElement opt : options) {
            if (opt.getText().trim().toLowerCase().contains(optionText.trim().toLowerCase())) {
                opt.click();
                return;
            }
        }
        throw new NoSuchElementException("Dropdown option '" + optionText + "' not found for label '" + label + "'");
    }

    public void selectFirstNonPlaceholderOptionByLabel(String label) {
        WebElement dd = wait.clickable(dropdownByLabel(label));
        dd.click();
        wait.visible(By.cssSelector(".oxd-select-dropdown"));
        List<WebElement> options = driver.findElements(DROPDOWN_OPTIONS);
        for (WebElement opt : options) {
            String t = opt.getText().trim();
            if (!t.isEmpty() && !t.startsWith("--")) {
                opt.click();
                return;
            }
        }
        throw new NoSuchElementException("No selectable option found for label '" + label + "'");
    }

    public void selectAutocompleteByLabel(String label, String query, String expectedMatch) {
        By input = inputByLabel(label);
        String normExpected = expectedMatch == null ? "" : expectedMatch.replaceAll("\\s+", " ").trim().toLowerCase();
        String normQuery = query == null ? "" : query.trim().toLowerCase();

        for (int attempt = 0; attempt < 3; attempt++) {
            clearAndType(input, query);
            wait.sleepMillis(900);
            try {
                wait.visible(By.cssSelector(".oxd-autocomplete-dropdown"));
                wait.getWait().until(d -> {
                    List<WebElement> opts = d.findElements(AUTOCOMPLETE_OPTIONS);
                    if (opts.isEmpty()) return false;
                    String first = opts.get(0).getText().trim();
                    return !first.equalsIgnoreCase("Searching....");
                });
                List<WebElement> opts = driver.findElements(AUTOCOMPLETE_OPTIONS);
                for (WebElement opt : opts) {
                    String t = opt.getText().replaceAll("\\s+", " ").trim();
                    if (!t.equalsIgnoreCase("No Records Found") && (normExpected.isEmpty() || t.toLowerCase().contains(normExpected))) {
                        opt.click();
                        return;
                    }
                }
                for (WebElement opt : opts) {
                    String t = opt.getText().replaceAll("\\s+", " ").trim();
                    if (!t.equalsIgnoreCase("No Records Found") && !normQuery.isEmpty() && t.toLowerCase().contains(normQuery)) {
                        opt.click();
                        return;
                    }
                }
            } catch (TimeoutException | StaleElementReferenceException ignored) {
                // retry
            }
            wait.sleepMillis(1200);
        }
        throw new NoSuchElementException("Autocomplete match '" + expectedMatch + "' not found for query '" + query + "'");
    }

    public int getTableRowCount() {
        wait.waitForLoadersGone();
        return driver.findElements(TABLE_ROWS).size();
    }

    public List<String> getTableRowTexts() {
        wait.waitForLoadersGone();
        List<String> rows = new ArrayList<>();
        for (WebElement row : driver.findElements(TABLE_ROWS)) {
            rows.add(row.getText().replaceAll("\\s+", " ").trim());
        }
        return rows;
    }

    public boolean isNoRecordsDisplayed() {
        wait.waitForLoadersGone();
        if (wait.isVisibleNow(NO_RECORDS_TEXT)) {
            return true;
        }
        List<WebElement> spans = driver.findElements(By.xpath("//span[normalize-space()='No Records Found']"));
        return spans.stream().anyMatch(WebElement::isDisplayed);
    }

    public void confirmDeleteDialog() {
        wait.clickable(CONFIRM_DELETE_BTN).click();
        wait.waitForLoadersGone();
    }

    public void cancelDeleteDialog() {
        wait.clickable(CANCEL_DELETE_BTN).click();
    }

    public void confirmSecondaryDialog() {
        wait.clickable(CONFIRM_DIALOG_BTN).click();
        wait.waitForLoadersGone();
    }

    public void clickSaveButton() {
        wait.clickable(By.cssSelector("button[type='submit']")).click();
        wait.waitForLoadersGone();
    }

    public void clickSearchButton() {
        wait.clickable(By.xpath("//button[@type='submit' and normalize-space()='Search']")).click();
        wait.waitForLoadersGone();
    }

    public void clickResetButton() {
        wait.clickable(By.xpath("//button[normalize-space()='Reset']")).click();
        wait.waitForLoadersGone();
    }

    public void clickAddButton() {
        wait.clickable(By.xpath("//button[normalize-space()='Add']")).click();
        wait.waitForLoadersGone();
    }

    public void reload() {
        driver.navigate().refresh();
        wait.waitForLoadersGone();
    }

    public void scrollClick(By locator) {
        WebElement el = wait.clickable(locator);
        ((JavascriptExecutor) driver).executeScript("arguments[0].scrollIntoView({block:'center'});", el);
        el.click();
    }
}
