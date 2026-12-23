package com.orangehrm.tests;

import com.orangehrm.config.ConfigManager;
import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.LoginPage;
import com.orangehrm.pages.admin.UserManagementPage;
import com.orangehrm.utils.TestDataGenerator;
import org.openqa.selenium.Alert;
import org.openqa.selenium.NoAlertPresentException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.List;

public class AuthTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC-AUT-01: Admin logs in with valid credentials")
    public void testAdminLoginValidCredentials() {
        DashboardPage dashboard = loginAsAdmin();
        Assert.assertTrue(dashboard.isDisplayed(), "Dashboard should be displayed after Admin login");
        Assert.assertTrue(dashboard.getCurrentUrl().contains("/dashboard"), "URL should contain /dashboard");
        Assert.assertFalse(dashboard.getLoggedInUserName().isEmpty(), "Logged-in user name should be visible");
    }

    @Test(groups = {"regression"}, description = "TC-AUT-02: ESS user logs in with valid credentials")
    public void testEssUserLoginValidCredentials() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        adminDash.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        Assert.assertTrue(essDash.isDisplayed(), "Dashboard should be displayed for ESS user");
        List<String> menu = essDash.menu().getMenuItemNames();
        Assert.assertFalse(menu.contains("Admin"), "ESS menu should not contain Admin");
    }

    @DataProvider(name = "invalidCredentials")
    public Object[][] invalidCredentials() {
        String rid = TestDataGenerator.shortSuffix();
        return new Object[][]{
                {"TC-AUT-03", getAdminUsername(), "Wrong" + rid + "!"},
                {"TC-AUT-04", "nouser" + rid, "Any" + rid + "!"}
        };
    }

    @Test(dataProvider = "invalidCredentials", groups = {"smoke", "regression"},
            description = "TC-AUT-03/04: Login rejected for wrong password and unknown username")
    public void testLoginRejectedInvalidCredentials(String tcId, String username, String password) {
        LoginPage loginPage = openLoginPage()
                .enterUsername(username)
                .enterPassword(password)
                .clickLoginExpectFailure();
        String error = loginPage.getErrorAlertText();
        Assert.assertFalse(error.isEmpty(), tcId + ": Error alert should be displayed");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/auth/login"), tcId + ": Should remain on login page");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-AUT-05: Login with both fields empty")
    public void testLoginEmptyFields() {
        LoginPage loginPage = openLoginPage().clickLoginExpectFailure();
        List<String> errors = loginPage.getRequiredFieldMessages();
        Assert.assertEquals(errors.size(), 2, "Both username and password should show Required validation");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/auth/login"), "No navigation should occur");
    }

    @Test(groups = {"regression"}, description = "TC-AUT-06: Login with special characters and script-like input")
    public void testLoginSpecialCharactersAndScript() {
        LoginPage loginPage = openLoginPage()
                .enterUsername("' OR '1'='1")
                .enterPassword("<script>alert(1)</script>")
                .clickLoginExpectFailure();
        boolean alertPresent = false;
        try {
            Alert alert = driver.switchTo().alert();
            alert.dismiss();
            alertPresent = true;
        } catch (NoAlertPresentException ignored) {
            // expected
        }
        Assert.assertFalse(alertPresent, "No JS alert dialog should appear");
        Assert.assertFalse(loginPage.getErrorAlertText().isEmpty(), "Error alert should be shown gracefully");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/auth/login"), "User should stay on login page");
    }

    @Test(groups = {"regression"}, description = "TC-AUT-07: Disabled user cannot log in")
    public void testDisabledUserCannotLogin() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);

        new UserManagementPage(driver).open()
                .openEditForUser(ess.username())
                .selectStatus("Disabled")
                .save();
        adminDash.logout();

        LoginPage loginPage = openLoginPage()
                .enterUsername(ess.username())
                .enterPassword(ess.password())
                .clickLoginExpectFailure();
        Assert.assertFalse(loginPage.getErrorAlertText().isEmpty(), "Disabled user should see error alert");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/auth/login"), "Disabled user must stay on login page");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-AUT-08: Logout ends the session")
    public void testLogoutEndsSession() {
        DashboardPage dashboard = loginAsAdmin();
        LoginPage loginPage = dashboard.logout();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should appear after logout");

        driver.navigate().back();
        driver.navigate().refresh();
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Login page should remain after browser Back + refresh (session invalidated)");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-AUT-09: Protected page redirects unauthenticated user to login")
    public void testProtectedPageRedirectsToLogin() {
        driver.get(ConfigManager.getBaseUrl() + ConfigManager.get("protected.page.path"));
        LoginPage loginPage = new LoginPage(driver);
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Unauthenticated user should be redirected to login");
        Assert.assertTrue(loginPage.getCurrentUrl().contains("/auth/login"), "URL should contain /auth/login");
    }

    @Test(groups = {"regression"}, description = "TC-AUT-10: ESS user does not see Admin-only menu items")
    public void testEssMenuHidesAdminItems() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        adminDash.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        List<String> menu = essDash.menu().getMenuItemNames();
        Assert.assertFalse(menu.contains("Admin"), "ESS menu must not contain Admin");
        Assert.assertFalse(menu.contains("PIM"), "ESS menu must not contain PIM");
    }

    @Test(groups = {"regression"}, description = "TC-AUT-11: ESS user is blocked from Admin page by direct URL")
    public void testEssBlockedFromAdminDirectUrl() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        adminDash.logout();

        loginAs(ess.username(), ess.password());
        driver.get(ConfigManager.getBaseUrl() + ConfigManager.get("admin.only.page.path"));
        UserManagementPage adminPage = new UserManagementPage(driver);
        Assert.assertFalse(adminPage.isUserListHeaderVisible(), "ESS user must not see Admin System Users list");
    }
}
