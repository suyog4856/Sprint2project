package com.orangehrm.pages.recruitment;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class AddCandidatePage extends BasePage {
    public AddCandidatePage(WebDriver driver) {
        super(driver);
        wait.visible(By.xpath("//h6[normalize-space()='Add Candidate']"));
    }

    public AddCandidatePage enterFirstName(String firstName) {
        clearAndType(By.name("firstName"), firstName);
        return this;
    }

    public AddCandidatePage enterLastName(String lastName) {
        clearAndType(By.name("lastName"), lastName);
        return this;
    }

    public AddCandidatePage selectVacancy(String vacancyName) {
        selectDropdownByLabel("Vacancy", vacancyName);
        return this;
    }

    public AddCandidatePage enterEmail(String email) {
        clickByLabelInput("Email", email);
        return this;
    }

    public AddCandidatePage save() {
        clickSaveButton();
        return this;
    }

    public CandidateDetailsPage saveExpectDetails() {
        clickSaveButton();
        wait.urlContains("/addCandidate/");
        wait.waitForLoadersGone();
        return new CandidateDetailsPage(driver);
    }
}
