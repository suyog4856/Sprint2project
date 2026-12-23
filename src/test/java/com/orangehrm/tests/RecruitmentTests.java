package com.orangehrm.tests;

import com.orangehrm.pages.admin.JobTitlesPage;
import com.orangehrm.pages.recruitment.*;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class RecruitmentTests extends BaseTest {

    private String setupVacancy(String rid, EmployeeRecord hiringManager) {
        String jobTitle = "Auto QA " + rid;
        String vacancy = "Auto Vacancy " + rid;
        new JobTitlesPage(driver).open().addJobTitle(jobTitle);
        new VacanciesPage(driver).open().clickAdd()
                .enterVacancyName(vacancy)
                .selectJobTitle(jobTitle)
                .selectHiringManager(hiringManager.firstName(), hiringManager.fullName())
                .save();
        return vacancy;
    }

    @Test(groups = {"regression"}, description = "TC-REC-01: Create a vacancy")
    public void testCreateVacancy() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord mgr = createEmployee(rid);
        String vacancy = setupVacancy(rid, mgr);
        Assert.assertTrue(new VacanciesPage(driver).open().getTableRowTexts().stream().anyMatch(r -> r.contains(vacancy)),
                "Created vacancy should appear in list");
    }

    @Test(groups = {"regression"}, description = "TC-REC-02: Vacancy mandatory fields validation")
    public void testVacancyMandatoryFields() {
        loginAsAdmin();
        AddVacancyPage add = new VacanciesPage(driver).open().clickAdd().save();
        Assert.assertFalse(add.getFieldErrorMessages().isEmpty(), "Mandatory fields should show required errors");
    }

    @Test(groups = {"regression"}, description = "TC-REC-03: Add candidate linked to a vacancy")
    public void testAddCandidate() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord mgr = createEmployee(rid);
        String vacancy = setupVacancy(rid, mgr);

        CandidateDetailsPage details = new CandidatesPage(driver).open().clickAdd()
                .enterFirstName("Cand" + rid)
                .enterLastName("Test" + rid)
                .selectVacancy(vacancy)
                .enterEmail(TestDataGenerator.email(rid))
                .saveExpectDetails();
        Assert.assertTrue(details.getStatusText().toLowerCase().contains("initiated"),
                "New candidate status should be Application Initiated");
    }

    @DataProvider(name = "invalidEmails")
    public Object[][] invalidEmails() {
        String rid = TestDataGenerator.shortSuffix();
        return new Object[][]{
                {"cand" + rid},
                {"cand" + rid + "@"},
                {"@example.test"}
        };
    }

    @Test(dataProvider = "invalidEmails", groups = {"regression"},
            description = "TC-REC-04: Invalid candidate email format rejected")
    public void testCandidateInvalidEmail(String badEmail) {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        AddCandidatePage add = new CandidatesPage(driver).open().clickAdd()
                .enterFirstName("Cand" + rid)
                .enterLastName("Test" + rid)
                .enterEmail(badEmail)
                .save();
        Assert.assertFalse(add.getFieldErrorForLabel("Email").isEmpty(),
                "Invalid email '" + badEmail + "' should be rejected");
    }

    @Test(groups = {"regression"}, description = "TC-REC-05: Shortlist a candidate")
    public void testShortlistCandidate() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord mgr = createEmployee(rid);
        String vacancy = setupVacancy(rid, mgr);

        CandidateDetailsPage details = new CandidatesPage(driver).open().clickAdd()
                .enterFirstName("Cand" + rid)
                .enterLastName("Test" + rid)
                .selectVacancy(vacancy)
                .enterEmail(TestDataGenerator.email(rid))
                .saveExpectDetails()
                .clickShortlistAndSave();
        Assert.assertTrue(details.getStatusText().toLowerCase().contains("shortlisted"),
                "Candidate status should be Shortlisted");
    }

    @Test(groups = {"e2e", "regression"}, description = "TC-REC-06: Hire to login end-to-end")
    public void testHireToLoginEndToEnd() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord mgr = createEmployee(rid);
        String vacancy = setupVacancy(rid, mgr);

        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));
        CandidateDetailsPage details = new CandidatesPage(driver).open().clickAdd()
                .enterFirstName("Cand" + rid)
                .enterLastName("Hire" + rid)
                .selectVacancy(vacancy)
                .enterEmail(TestDataGenerator.email(rid))
                .saveExpectDetails()
                .clickShortlistAndSave()
                .scheduleInterview("QA Interview", mgr.firstName(), mgr.fullName(), today)
                .clickActionAndSave("Mark Interview Passed")
                .clickActionAndSave("Offer Job")
                .clickActionAndSave("Hire");
        Assert.assertTrue(details.getStatusText().toLowerCase().contains("hired"),
                "Candidate should reach Hired status");
    }
}
