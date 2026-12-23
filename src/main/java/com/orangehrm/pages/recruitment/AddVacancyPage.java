package com.orangehrm.pages.recruitment;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddVacancyPage extends BasePage {
    public AddVacancyPage(WebDriver driver) {
        super(driver);
        wait.visible(By.xpath("//h6[normalize-space()='Add Vacancy']"));
    }

    public AddVacancyPage enterVacancyName(String name) {
        clickByLabelInput("Vacancy Name", name);
        return this;
    }

    public AddVacancyPage selectJobTitle(String jobTitle) {
        selectDropdownByLabel("Job Title", jobTitle);
        return this;
    }

    public AddVacancyPage selectHiringManager(String query, String fullNameMatch) {
        selectAutocompleteByLabel("Hiring Manager", query, fullNameMatch);
        return this;
    }

    public AddVacancyPage save() {
        clickSaveButton();
        return this;
    }
}
