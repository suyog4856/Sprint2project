package com.orangehrm.pages.time;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CustomersPage extends BasePage {
    public CustomersPage(WebDriver driver) {
        super(driver);
    }

    public CustomersPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/time/viewCustomers");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h6[normalize-space()='Customers']"));
        return this;
    }

    public CustomersPage addCustomer(String name) {
        clickAddButton();
        wait.visible(By.xpath("//h6[normalize-space()='Add Customer']"));
        clickByLabelInput("Name", name);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }
}
