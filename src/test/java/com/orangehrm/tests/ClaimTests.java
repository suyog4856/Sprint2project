package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.claim.ClaimConfigPage;
import com.orangehrm.pages.claim.EmployeeClaimsPage;
import com.orangehrm.pages.claim.SubmitClaimPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class ClaimTests extends BaseTest {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String[] setupEventAndExpense(String rid) {
        String event = "Auto Event " + rid;
        String expense = "Auto Expense " + rid;
        ClaimConfigPage cfg = new ClaimConfigPage(driver);
        cfg.addEvent(event);
        cfg.addExpenseType(expense);
        return new String[]{event, expense};
    }

    @Test(groups = {"regression"}, description = "TC-CLM-01: ESS submits a claim with one expense")
    public void testEssSubmitClaim() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] ev = setupEventAndExpense(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        SubmitClaimPage claim = new SubmitClaimPage(driver).open()
                .createClaim(ev[0], "United States Dollar")
                .openAddExpense()
                .fillExpense(ev[1], LocalDate.now().format(ISO), "100")
                .submitClaim();
        Assert.assertTrue(claim.isSuccessToastVisible(), "Claim submission toast should appear");
    }

    @DataProvider(name = "invalidAmounts")
    public Object[][] invalidAmounts() {
        return new Object[][]{
                {"0"}, {"-5"}, {"abc"}
        };
    }

    @Test(dataProvider = "invalidAmounts", groups = {"regression"},
            description = "TC-CLM-02: Invalid expense amounts rejected")
    public void testInvalidExpenseAmounts(String badAmount) {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] ev = setupEventAndExpense(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        SubmitClaimPage claim = new SubmitClaimPage(driver).open()
                .createClaim(ev[0], "United States Dollar")
                .openAddExpense()
                .fillExpense(ev[1], LocalDate.now().format(ISO), badAmount);
        Assert.assertFalse(claim.getFieldErrorMessages().isEmpty(),
                "Invalid expense amount '" + badAmount + "' should be rejected");
    }

    @Test(groups = {"e2e", "regression"}, description = "TC-CLM-03: Claim cycle end-to-end")
    public void testClaimCycleEndToEnd() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] ev = setupEventAndExpense(rid);
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        new SubmitClaimPage(driver).open()
                .createClaim(ev[0], "United States Dollar")
                .openAddExpense()
                .fillExpense(ev[1], LocalDate.now().format(ISO), "100")
                .submitClaim();
        essDash.logout();

        loginAsAdmin();
        EmployeeClaimsPage empClaims = new EmployeeClaimsPage(driver).open()
                .openClaimForEmployee(ess.employee().firstName(), ess.employee().fullName())
                .approveClaim();
        Assert.assertTrue(empClaims.isSuccessToastVisible(), "Claim approve toast should appear");
    }
}
