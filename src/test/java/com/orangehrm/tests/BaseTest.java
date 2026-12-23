package com.orangehrm.tests;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.driver.DriverFactory;
import com.orangehrm.listeners.TestListener;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.admin.AddUserPage;
import com.orangehrm.pages.admin.UserManagementPage;
import com.orangehrm.pages.pim.AddEmployeePage;
import com.orangehrm.pages.pim.PersonalDetailsPage;
import com.orangehrm.utils.TestDataGenerator;
import org.openqa.selenium.WebDriver;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;

@Listeners(TestListener.class)
public abstract class BaseTest {
    protected WebDriver driver;

    public record EmployeeRecord(String firstName, String lastName, String fullName, String employeeId) {}
    public record EssUserRecord(EmployeeRecord employee, String username, String password) {}

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        driver = DriverFactory.initDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        DriverFactory.quitDriver();
    }

    protected LoginPage openLoginPage() {
        return new LoginPage(driver).open();
    }

    protected DashboardPage loginAsAdmin() {
        return new LoginPage(driver).loginAsAdmin();
    }

    protected DashboardPage loginAs(String username, String password) {
        return new LoginPage(driver).loginAs(username, password);
    }

    protected String getAdminUsername() {
        return ConfigManager.get("admin.username");
    }

    protected String getAdminPassword() {
        return ConfigManager.get("admin.password");
    }

    /**
     * Setup helper (no assertions): creates an employee with mandatory fields and returns its record.
     */
    protected EmployeeRecord createEmployee(String rid) {
        String first = TestDataGenerator.firstName(rid);
        String last = TestDataGenerator.lastName(rid);
        String uniqueEmpId = ("E" + rid);
        if (uniqueEmpId.length() > 10) {
            uniqueEmpId = uniqueEmpId.substring(0, 10);
        }
        AddEmployeePage add = new AddEmployeePage(driver).open();
        PersonalDetailsPage details = add.enterFirstName(first)
                .enterLastName(last)
                .enterEmployeeId(uniqueEmpId)
                .saveExpectPersonalDetails();
        String savedId = details.getEmployeeId();
        return new EmployeeRecord(first, last, first + " " + last, savedId.isEmpty() ? uniqueEmpId : savedId);
    }

    /**
     * Setup helper (no assertions): creates an employee and an enabled ESS login linked to it.
     */
    protected EssUserRecord createEmployeeWithEssUser(String rid) {
        EmployeeRecord emp = createEmployee(rid);
        String username = TestDataGenerator.username(rid);
        String password = TestDataGenerator.validPassword();
        UserManagementPage users = new UserManagementPage(driver).open();
        AddUserPage addUser = users.clickAdd();
        addUser.selectRole("ESS")
                .selectStatus("Enabled")
                .selectEmployeeName(emp.firstName(), emp.fullName())
                .enterUsername(username)
                .enterPassword(password)
                .enterConfirmPassword(password)
                .save();
        return new EssUserRecord(emp, username, password);
    }
}
