package com.orangehrm.pages.recruitment;

import com.orangehrm.pages.BasePage;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CandidateDetailsPage extends BasePage {
    public CandidateDetailsPage(WebDriver driver) {
        super(driver);
        wait.waitForLoadersGone();
    }

    public String getStatusText() {
        By status = By.cssSelector(".orangehrm-recruitment-status p");
        return wait.visible(status).getText().trim();
    }

    public CandidateDetailsPage clickShortlistAndSave() {
        wait.clickable(By.xpath("//button[normalize-space()='Shortlist']")).click();
        wait.visible(By.xpath("//h6[normalize-space()='Shortlist Candidate']"));
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public CandidateDetailsPage scheduleInterview(String title, String interviewerQuery, String interviewerMatch, String dateYyyyMmDd) {
        wait.clickable(By.xpath("//button[normalize-space()='Schedule Interview']")).click();
        wait.visible(By.xpath("//h6[normalize-space()='Schedule Interview']"));
        clickByLabelInput("Interview Title", title);
        selectAutocompleteByLabel("Interviewer", interviewerQuery, interviewerMatch);
        clickByLabelInput("Date", dateYyyyMmDd);
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }

    public CandidateDetailsPage clickActionAndSave(String buttonText) {
        wait.clickable(By.xpath("//button[normalize-space()='" + buttonText + "']")).click();
        wait.waitForLoadersGone();
        clickSaveButton();
        wait.waitForLoadersGone();
        return this;
    }
}
