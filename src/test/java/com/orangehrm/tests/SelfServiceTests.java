package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.directory.DirectoryPage;
import com.orangehrm.pages.myinfo.MyInfoPage;
import com.orangehrm.pages.pim.EmployeeListPage;
import com.orangehrm.pages.pim.PersonalDetailsPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

public class SelfServiceTests extends BaseTest {

    @Test(groups = {"regression"}, description = "TC-MYI-01/02: ESS edits permitted field and Admin sees it in PIM")
    public void testEssEditVisibleToAdmin() {
        String rid = TestDataGenerator.shortSuffix();
        String newMiddle = "My" + rid;
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        MyInfoPage myInfo = new MyInfoPage(driver).open()
                .setMiddleName(newMiddle)
                .save();
        Assert.assertTrue(myInfo.isSuccessToastVisible(), "My Info save toast should appear");
        myInfo.reload();
        Assert.assertEquals(myInfo.getMiddleName(), newMiddle, "ESS edit should persist after reload");
        essDash.logout();

        loginAsAdmin();
        PersonalDetailsPage details = new EmployeeListPage(driver).open()
                .openEmployeeById(ess.employee().employeeId());
        Assert.assertEquals(details.getMiddleName(), newMiddle, "Admin should see updated middle name in PIM");
    }

    @Test(groups = {"regression"}, description = "TC-MYI-03: Directory search by name")
    public void testDirectorySearchByName() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);

        DirectoryPage dir = new DirectoryPage(driver).open()
                .searchByEmployeeName(emp.firstName(), emp.fullName());
        Assert.assertTrue(dir.getCardTexts().stream().anyMatch(c -> c.contains(emp.firstName())),
                "Directory should list the matching employee");
    }
}
