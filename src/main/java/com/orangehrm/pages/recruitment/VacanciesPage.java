package com.orangehrm.pages.recruitment;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class VacanciesPage extends BasePage {
    public VacanciesPage(WebDriver driver) {
        super(driver);
    }

    public VacanciesPage open() {
        driver.get(ConfigManager.getBaseUrl() + "/web/index.php/recruitment/viewJobVacancy");
        wait.waitForLoadersGone();
        wait.visible(By.xpath("//h5[normalize-space()='Vacancies']"));
        return this;
    }

    public AddVacancyPage clickAdd() {
        clickAddButton();
        return new AddVacancyPage(driver);
    }
}
