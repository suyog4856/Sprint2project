package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.components.MainMenuComponent;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class DashboardTests extends BaseTest {

    @Test(groups = {"smoke", "regression"}, description = "TC-DSH-01: Main menu opens each module")
    public void testMainMenuNavigation() {
        DashboardPage dashboard = loginAsAdmin();
        MainMenuComponent menu = dashboard.menu();
        List<String> modulesToCheck = List.of("Admin", "PIM", "Leave", "Time", "Recruitment", "My Info", "Performance", "Dashboard", "Directory");

        for (String item : modulesToCheck) {
            menu.clickMenuItem(item);
            String heading = dashboard.getPageHeading();
            Assert.assertFalse(heading.isEmpty(), "Page heading should not be empty for menu item: " + item);
            String active = menu.getActiveMenuName();
            Assert.assertEquals(active, item, "Active menu item should match clicked item: " + item);
        }
    }

    @Test(groups = {"regression"}, description = "TC-DSH-02: Quick Launch shortcuts open correct pages")
    public void testQuickLaunchShortcuts() {
        DashboardPage dashboard = loginAsAdmin();
        List<String> shortcuts = dashboard.getQuickLaunchLabels();
        Assert.assertFalse(shortcuts.isEmpty(), "Quick Launch shortcuts should be displayed on Dashboard");

        for (String label : shortcuts) {
            dashboard.clickQuickLaunch(label);
            Assert.assertFalse(dashboard.getCurrentUrl().endsWith("/dashboard/index"),
                    "Shortcut '" + label + "' should navigate away from Dashboard");
            dashboard.menu().clickMenuItem("Dashboard");
        }
    }

    @Test(groups = {"regression"}, description = "TC-DSH-03: Admin and ESS menus differ as permitted")
    public void testAdminAndEssMenusDiffer() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage adminDash = loginAsAdmin();
        List<String> adminMenu = adminDash.menu().getMenuItemNames();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        adminDash.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        List<String> essMenu = essDash.menu().getMenuItemNames();

        Assert.assertTrue(adminMenu.containsAll(essMenu), "Every ESS menu item should be present in Admin menu");
        Assert.assertTrue(adminMenu.size() > essMenu.size(), "Admin menu should have more items than ESS menu");
    }
}
