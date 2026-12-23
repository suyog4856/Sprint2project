package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.time.CustomersPage;
import com.orangehrm.pages.time.EmployeeTimesheetsPage;
import com.orangehrm.pages.time.MyTimesheetsPage;
import com.orangehrm.pages.time.ProjectsPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class TimeTests extends BaseTest {

    private String[] setupCustomerProjectActivity(String rid) {
        String customer = "AutoCust " + rid;
        String project = "AutoProj " + rid;
        String activity = "AutoAct " + rid;
        new CustomersPage(driver).open().addCustomer(customer);
        new ProjectsPage(driver).open().addProject(project, customer, customer).addActivity(activity);
        return new String[]{customer, project, activity};
    }

    @Test(groups = {"regression"}, description = "TC-TIM-01: Create a timesheet with valid hours")
    public void testCreateTimesheetValidHours() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] cpa = setupCustomerProjectActivity(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        MyTimesheetsPage ts = new MyTimesheetsPage(driver).open()
                .clickEdit()
                .selectProjectAndActivity(cpa[1], cpa[1], cpa[2])
                .enterDayHours(0, "8")
                .enterDayHours(1, "8")
                .enterDayHours(2, "8")
                .save();
        Assert.assertTrue(ts.isSuccessToastVisible(), "Timesheet should save successfully");
    }

    @Test(groups = {"regression"}, description = "TC-TIM-02: Submit a saved timesheet")
    public void testSubmitTimesheet() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] cpa = setupCustomerProjectActivity(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        MyTimesheetsPage ts = new MyTimesheetsPage(driver).open()
                .clickEdit()
                .selectProjectAndActivity(cpa[1], cpa[1], cpa[2])
                .enterDayHours(0, "8")
                .save()
                .submitTimesheet();
        Assert.assertTrue(ts.getStatusText().toLowerCase().contains("submitted"),
                "Timesheet status should be Submitted");
    }

    @DataProvider(name = "invalidHours")
    public Object[][] invalidHours() {
        return new Object[][]{
                {"-1"}, {"24.5"}, {"25"}, {"abc"}, {"8:75"}
        };
    }

    @Test(dataProvider = "invalidHours", groups = {"regression"},
            description = "TC-TIM-03: Invalid timesheet hour values rejected")
    public void testInvalidTimesheetHours(String badHours) {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] cpa = setupCustomerProjectActivity(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        MyTimesheetsPage ts = new MyTimesheetsPage(driver).open()
                .clickEdit()
                .selectProjectAndActivity(cpa[1], cpa[1], cpa[2])
                .enterDayHours(0, badHours)
                .save();
        Assert.assertFalse(ts.getFieldErrorMessages().isEmpty(),
                "Invalid hours '" + badHours + "' should trigger validation error");
    }

    @Test(groups = {"e2e", "regression"}, description = "TC-TIM-04/05: Timesheet cycle end-to-end")
    public void testTimesheetCycleEndToEnd() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String[] cpa = setupCustomerProjectActivity(rid);
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        new MyTimesheetsPage(driver).open()
                .clickEdit()
                .selectProjectAndActivity(cpa[1], cpa[1], cpa[2])
                .enterDayHours(0, "8")
                .save()
                .submitTimesheet();
        essDash.logout();

        loginAsAdmin();
        EmployeeTimesheetsPage empTs = new EmployeeTimesheetsPage(driver).open()
                .viewEmployeeTimesheet(ess.employee().firstName(), ess.employee().fullName())
                .approve();
        Assert.assertTrue(empTs.getStatusText().toLowerCase().contains("approved"),
                "Timesheet status should be Approved");
    }
}
