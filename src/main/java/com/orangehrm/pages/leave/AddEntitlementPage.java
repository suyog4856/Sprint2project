package com.orangehrm.pages.leave;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddEntitlementPage extends BasePage {
    public AddEntitlementPage(WebDriver driver) {
        super(driver);
    }

    public AddEntitlementPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/leave/addLeaveEntitlement");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//p[normalize-space()='Add Leave Entitlement']"));
        return this;
    }

    public AddEntitlementPage selectEmployee(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Employee Name", query, fullNameMatch);
        return this;
    }

    public AddEntitlementPage selectLeaveType(String leaveType) {
        selectDropdownByLabel("Leave Type", leaveType);
        return this;
    }

    public AddEntitlementPage enterEntitlementDays(String days) {
        clickByLabelInput("Entitlement", days);
        return this;
    }

    public AddEntitlementPage saveAndConfirm() {
        clickSaveButton();
        if (wait.waitForVisibleShort(CONFIRM_DIALOG_BTN, 5)) {
            confirmSecondaryDialog();
        }
        captureToastIfPresent();
        wait.waitForLoadersGone();
        return this;
    }

    public AddEntitlementPage saveOnly() {
        clickSaveButton();
        return this;
    }
}
