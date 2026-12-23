package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.admin.AddUserPage;
import com.orangehrm.pages.admin.JobTitlesPage;
import com.orangehrm.pages.admin.UserManagementPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class AdminTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC-ADM-01: Admin adds a system user for an existing employee")
    public void testAddSystemUser() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);
        String username = TestDataGenerator.username(rid);

        UserManagementPage users = new UserManagementPage(driver).open();
        AddUserPage addUser = users.clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(emp.firstName(), emp.fullName())
                .enterUsername(username)
                .enterPassword(TestDataGenerator.validPassword())
                .enterConfirmPassword(TestDataGenerator.validPassword())
                .save();
        Assert.assertTrue(addUser.isSuccessToastVisible(), "Success toast should appear after creating user");

        users.open().searchByUsername(username);
        Assert.assertEquals(users.getTableRowCount(), 1, "Search should return exactly 1 row for new user");
    }

    @Test(groups = {"regression"}, description = "TC-ADM-02: Duplicate username is rejected")
    public void testDuplicateUsernameRejected() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EssUserRecord existing = createEmployeeWithEssUser(rid);
        EmployeeRecord second = createEmployee(rid + "b");

        AddUserPage addUser = new UserManagementPage(driver).open().clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(second.firstName(), second.fullName())
                .enterUsername(existing.username())
                .enterPassword(TestDataGenerator.validPassword())
                .enterConfirmPassword(TestDataGenerator.validPassword())
                .save();
        String err = addUser.getFieldErrorForLabel("Username");
        Assert.assertFalse(err.isEmpty(), "Duplicate username should show a field error");
    }

    @Test(groups = {"regression"}, description = "TC-ADM-03: Mandatory-field validation on Add User")
    public void testAddUserMandatoryFields() {
        loginAsAdmin();
        AddUserPage addUser = new UserManagementPage(driver).open().clickAdd();
        addUser.save();
        Assert.assertTrue(addUser.getFieldErrorMessages().size() >= 4,
                "Mandatory fields on Add User should show required messages");
    }

    @Test(groups = {"regression"}, description = "TC-ADM-04: Password and confirmation mismatch rejected")
    public void testPasswordMismatchRejected() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);

        AddUserPage addUser = new UserManagementPage(driver).open().clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(emp.firstName(), emp.fullName())
                .enterUsername(TestDataGenerator.username(rid))
                .enterPassword("QaPass!123")
                .enterConfirmPassword("Different!456")
                .save();
        String err = addUser.getFieldErrorForLabel("Confirm Password");
        Assert.assertFalse(err.isEmpty(), "Confirm Password mismatch should show validation error");
    }

    @DataProvider(name = "passwordLengthData")
    public Object[][] passwordLengthData() {
        return new Object[][]{
                {"TC-ADM-05", 6, false},
                {"TC-ADM-06", 7, true}
        };
    }

    @Test(dataProvider = "passwordLengthData", groups = {"regression"},
            description = "TC-ADM-05/06: Password length boundaries")
    public void testPasswordLengthBoundaries(String tcId, int length, boolean shouldPass) {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);
        String pwd = TestDataGenerator.passwordOfLength(length);

        AddUserPage addUser = new UserManagementPage(driver).open().clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(emp.firstName(), emp.fullName())
                .enterUsername(TestDataGenerator.username(rid))
                .enterPassword(pwd)
                .enterConfirmPassword(pwd)
                .save();

        if (shouldPass) {
            Assert.assertTrue(addUser.isSuccessToastVisible(), tcId + ": Minimum valid password should save");
        } else {
            Assert.assertFalse(addUser.getFieldErrorMessages().isEmpty(), tcId + ": Below-min password should be rejected");
        }
    }

    @DataProvider(name = "usernameLengthData")
    public Object[][] usernameLengthData() {
        String s = TestDataGenerator.shortSuffix();
        return new Object[][]{
                {"u" + s.substring(0, 3), false},
                {"u" + s.substring(0, 4), true},
                {TestDataGenerator.alphaOfLength(40), true},
                {TestDataGenerator.alphaOfLength(41), false}
        };
    }

    @Test(dataProvider = "usernameLengthData", groups = {"regression"},
            description = "TC-ADM-07: Username length boundaries")
    public void testUsernameLengthBoundaries(String username, boolean shouldPass) {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);

        AddUserPage addUser = new UserManagementPage(driver).open().clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(emp.firstName(), emp.fullName())
                .enterUsername(username)
                .enterPassword(TestDataGenerator.validPassword())
                .enterConfirmPassword(TestDataGenerator.validPassword())
                .save();
        if (shouldPass) {
            Assert.assertTrue(addUser.getFieldErrorForLabel("Username").isEmpty(),
                    "Valid username length " + username.length() + " should be accepted");
        } else {
            Assert.assertFalse(addUser.getFieldErrorForLabel("Username").isEmpty(),
                    "Invalid username length " + username.length() + " should be rejected");
        }
    }

    @Test(groups = {"regression"}, description = "TC-ADM-08: Search users by username, role and status")
    public void testSearchUsersByFilters() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);

        UserManagementPage users = new UserManagementPage(driver).open();
        users.searchByFilters(ess.username(), "", "");
        Assert.assertEquals(users.getTableRowCount(), 1, "Search by username should return 1 row");

        users.searchByFilters("", "ESS", "Enabled");
        Assert.assertTrue(users.getTableRowCount() >= 1, "Search by role/status should return matching users");

        users.searchByFilters("missing" + rid, "", "");
        Assert.assertTrue(users.isNoRecordsDisplayed(), "Non-existent username should show No Records Found");
    }

    @Test(groups = {"regression"}, description = "TC-ADM-09: Delete a user; cancel keeps the user")
    public void testDeleteUserCancelAndConfirm() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);

        UserManagementPage users = new UserManagementPage(driver).open();
        users.clickDeleteIconForUser(ess.username()).cancelDeleteDialog();
        users.searchByUsername(ess.username());
        Assert.assertEquals(users.getTableRowCount(), 1, "User must remain after cancelling delete");

        users.clickDeleteIconForUser(ess.username()).confirmDeleteDialog();
        Assert.assertTrue(users.isSuccessToastVisible(), "Success toast should show after delete");
        users.searchByUsername(ess.username());
        Assert.assertTrue(users.isNoRecordsDisplayed(), "User must be removed after confirming delete");
    }

    @Test(groups = {"regression"}, description = "TC-ADM-10: Add, edit and delete a job title")
    public void testJobTitleCrud() {
        String rid = TestDataGenerator.shortSuffix();
        String title = "Auto QA " + rid;
        String edited = title + " v2";
        loginAsAdmin();

        JobTitlesPage jobPage = new JobTitlesPage(driver).open().addJobTitle(title);
        Assert.assertTrue(jobPage.isSuccessToastVisible(), "Job title add toast should appear");
        Assert.assertTrue(jobPage.getTableRowTexts().stream().anyMatch(r -> r.contains(title)), "Added title should appear");

        jobPage.editJobTitle(title, edited);
        Assert.assertTrue(jobPage.getTableRowTexts().stream().anyMatch(r -> r.contains(edited)), "Edited title should appear");

        jobPage.deleteJobTitle(edited);
        Assert.assertFalse(jobPage.getTableRowTexts().stream().anyMatch(r -> r.contains(edited)), "Deleted title should be absent");
    }

    @Test(groups = {"e2e", "regression"}, description = "TC-ADM-11: Create employee and user, log out, log in as new user")
    public void testNewUserCanLoginEndToEnd() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        adminDash.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        Assert.assertTrue(essDash.isDisplayed(), "New user should reach Dashboard");
        Assert.assertFalse(essDash.menu().getMenuItemNames().contains("Admin"), "New ESS user should not see Admin");
    }
}
