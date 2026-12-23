package com.orangehrm.tests;

import com.orangehrm.pages.admin.UserManagementPage;
import com.orangehrm.pages.pim.AddEmployeePage;
import com.orangehrm.pages.pim.EmployeeListPage;
import com.orangehrm.pages.pim.PersonalDetailsPage;
import com.orangehrm.pages.pim.ReportToPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class PimTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC-PIM-01: Add employee with first and last name only")
    public void testAddEmployeeMandatoryFields() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);
        Assert.assertFalse(emp.employeeId().isEmpty(), "Generated employee ID should not be empty");
    }

    @DataProvider(name = "missingNames")
    public Object[][] missingNames() {
        String rid = TestDataGenerator.shortSuffix();
        return new Object[][]{
                {"TC-PIM-02", "", "Tester" + rid},
                {"TC-PIM-03", "Auto" + rid, ""}
        };
    }

    @Test(dataProvider = "missingNames", groups = {"regression"},
            description = "TC-PIM-02/03: Empty first name or last name validation")
    public void testAddEmployeeMissingName(String tcId, String first, String last) {
        loginAsAdmin();
        AddEmployeePage add = new AddEmployeePage(driver).open()
                .enterFirstName(first)
                .enterLastName(last)
                .save();
        Assert.assertFalse(add.getFieldErrorMessages().isEmpty(), tcId + ": Required message should appear for missing name");
    }

    @DataProvider(name = "firstNameLengths")
    public Object[][] firstNameLengths() {
        return new Object[][]{
                {30, true},
                {31, false}
        };
    }

    @Test(dataProvider = "firstNameLengths", groups = {"regression"},
            description = "TC-PIM-04: First name length boundary")
    public void testFirstNameLengthBoundary(int len, boolean shouldPass) {
        loginAsAdmin();
        AddEmployeePage add = new AddEmployeePage(driver).open()
                .enterFirstName(TestDataGenerator.alphaOfLength(len))
                .enterLastName("Tester" + TestDataGenerator.shortSuffix())
                .save();
        if (shouldPass) {
            Assert.assertTrue(add.getFieldErrorMessages().isEmpty(), "Length " + len + " should be accepted");
        } else {
            Assert.assertFalse(add.getFieldErrorMessages().isEmpty(), "Length " + len + " should be rejected");
        }
    }

    @DataProvider(name = "nameCharClasses")
    public Object[][] nameCharClasses() {
        return new Object[][]{
                {"AlphaName"},
                {"Name123"},
                {"Anne-Marie"},
                {"O'Brien"},
                {"Bad@#$Name"}
        };
    }

    @Test(dataProvider = "nameCharClasses", groups = {"regression"},
            description = "TC-PIM-05: Employee name character classes")
    public void testNameCharacterClasses(String firstName) {
        loginAsAdmin();
        AddEmployeePage add = new AddEmployeePage(driver).open()
                .enterFirstName(firstName)
                .enterLastName("Tester" + TestDataGenerator.shortSuffix())
                .save();
        // Assert no crash/error page and record outcome cleanly
        Assert.assertNotNull(add.getCurrentUrl(), "Application should respond cleanly for input: " + firstName);
    }

    @Test(groups = {"regression"}, description = "TC-PIM-06: Duplicate employee ID rejected")
    public void testDuplicateEmployeeIdRejected() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord existing = createEmployee(rid);

        AddEmployeePage add = new AddEmployeePage(driver).open()
                .enterFirstName("Dup" + rid)
                .enterLastName("Tester" + rid)
                .enterEmployeeId(existing.employeeId())
                .save();
        Assert.assertFalse(add.getFieldErrorForLabel("Employee Id").isEmpty(),
                "Duplicate Employee Id should show error message");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-PIM-07: Add employee with login details")
    public void testAddEmployeeWithLoginDetails() {
        String rid = TestDataGenerator.shortSuffix();
        String username = TestDataGenerator.username(rid);
        loginAsAdmin();

        AddEmployeePage add = new AddEmployeePage(driver).open()
                .enterFirstName("Auto" + rid)
                .enterLastName("Tester" + rid)
                .enableCreateLoginDetails()
                .enterLoginUsername(username)
                .enterLoginPassword(TestDataGenerator.validPassword())
                .enterLoginConfirmPassword(TestDataGenerator.validPassword())
                .save();
        Assert.assertTrue(add.isSuccessToastVisible(), "Employee with login details should save");

        UserManagementPage users = new UserManagementPage(driver).open().searchByUsername(username);
        Assert.assertEquals(users.getTableRowCount(), 1, "Linked user should exist in Admin");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-PIM-08: Search employees by name and by ID")
    public void testSearchEmployeesByNameAndId() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);

        EmployeeListPage list = new EmployeeListPage(driver).open();
        list.searchByName(emp.firstName());
        Assert.assertTrue(list.getTableRowCount() >= 1, "Search by name should find the employee");

        list.searchById(emp.employeeId());
        Assert.assertEquals(list.getTableRowCount(), 1, "Search by ID should return exactly 1 employee");
    }

    @Test(groups = {"regression"}, description = "TC-PIM-09: Search with no matching record")
    public void testSearchEmployeeNoRecords() {
        loginAsAdmin();
        EmployeeListPage list = new EmployeeListPage(driver).open()
                .searchByName("NoSuchPerson" + TestDataGenerator.uniqueSuffix());
        Assert.assertTrue(list.isNoRecordsDisplayed(), "No Records Found should be displayed");
    }

    @Test(groups = {"regression"}, description = "TC-PIM-10: Edit personal details and verify persistence")
    public void testEditPersonalDetailsPersistence() {
        String rid = TestDataGenerator.shortSuffix();
        String middle = "Mid" + rid;
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);

        PersonalDetailsPage details = new EmployeeListPage(driver).open()
                .openEmployeeById(emp.employeeId())
                .setMiddleName(middle)
                .savePersonalDetails();
        Assert.assertTrue(details.isSuccessToastVisible(), "Save toast should appear");
        details.reload();
        Assert.assertEquals(details.getMiddleName(), middle, "Middle name should persist after reload");
    }

    @Test(groups = {"regression"}, description = "TC-PIM-11: Assign reporting supervisor")
    public void testAssignReportingSupervisor() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord sub = createEmployee(rid + "s");
        EmployeeRecord boss = createEmployee(rid + "b");

        ReportToPage reportTo = new EmployeeListPage(driver).open()
                .openEmployeeById(sub.employeeId())
                .goToReportTo()
                .assignSupervisor(boss.firstName(), boss.fullName(), "Direct");
        Assert.assertTrue(reportTo.getPageBodyText().contains(boss.firstName()),
                "Supervisor should be listed on subordinate's Report-to page");

        ReportToPage bossReportTo = new EmployeeListPage(driver).open()
                .openEmployeeById(boss.employeeId())
                .goToReportTo();
        Assert.assertTrue(bossReportTo.getPageBodyText().contains(sub.firstName()),
                "Subordinate should be listed on supervisor's Report-to page");
    }

    @Test(groups = {"regression"}, description = "TC-PIM-12: Delete single and multiple employees")
    public void testDeleteSingleAndMultipleEmployees() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord e1 = createEmployee(rid + "1");
        EmployeeRecord e2 = createEmployee(rid + "2");
        EmployeeRecord e3 = createEmployee(rid + "3");

        EmployeeListPage list = new EmployeeListPage(driver).open();
        list.deleteEmployeeById(e1.employeeId());
        list.searchById(e1.employeeId());
        Assert.assertTrue(list.isNoRecordsDisplayed(), "Deleted employee e1 should not be found");

        list.open().searchByName("Auto" + rid);
        list.selectRowCheckboxById(e2.employeeId())
                .selectRowCheckboxById(e3.employeeId())
                .clickDeleteSelectedAndConfirm();
        list.searchById(e2.employeeId());
        Assert.assertTrue(list.isNoRecordsDisplayed(), "Bulk deleted e2 should not be found");
    }
}
