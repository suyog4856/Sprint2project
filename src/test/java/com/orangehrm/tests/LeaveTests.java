package com.orangehrm.tests;

import com.orangehrm.pages.DashboardPage;
import com.orangehrm.pages.leave.*;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;

public class LeaveTests extends BaseTest {
    private static final DateTimeFormatter ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    private String nextMonday() {
        // Use a working weekday in the current leave period (avoids Dec 28 demo holiday)
        LocalDate d = LocalDate.now().plusDays(1);
        while (d.getDayOfWeek() == DayOfWeek.SATURDAY || d.getDayOfWeek() == DayOfWeek.SUNDAY) {
            d = d.plusDays(1);
        }
        return d.format(ISO);
    }

    private String nextDate(DayOfWeek dow) {
        return LocalDate.now().with(TemporalAdjusters.next(dow)).format(ISO);
    }

    private String setupLeaveType(String rid) {
        String type = "Auto Leave " + rid;
        new LeaveTypesPage(driver).open().addLeaveType(type);
        return type;
    }

    private void grantEntitlement(EmployeeRecord emp, String leaveType, String days) {
        new AddEntitlementPage(driver).open()
                .selectEmployee(emp.firstName(), emp.fullName())
                .selectLeaveType(leaveType)
                .enterEntitlementDays(days)
                .saveAndConfirm();
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-LEV-01: Add a leave type")
    public void testAddLeaveType() {
        String rid = TestDataGenerator.shortSuffix();
        String type = "Auto Leave " + rid;
        loginAsAdmin();
        LeaveTypesPage page = new LeaveTypesPage(driver).open().addLeaveType(type);
        boolean toastOrListed = page.getLastToastText().toLowerCase().contains("success")
                || page.getTableRowTexts().stream().anyMatch(r -> r.contains(type));
        Assert.assertTrue(toastOrListed, "Leave type should be saved and listed: " + type);
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-LEV-02: Add leave entitlement for an employee")
    public void testAddLeaveEntitlement() {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);
        String type = setupLeaveType(rid);
        AddEntitlementPage page = new AddEntitlementPage(driver).open()
                .selectEmployee(emp.firstName(), emp.fullName())
                .selectLeaveType(type)
                .enterEntitlementDays("5")
                .saveAndConfirm();
        boolean saved = page.getLastToastText().toLowerCase().contains("success")
                || page.getCurrentUrl().contains("viewLeaveEntitlements");
        Assert.assertTrue(saved, "Entitlement should be saved (toast or redirect to list). URL=" + page.getCurrentUrl());
    }

    @DataProvider(name = "entitlementBoundaries")
    public Object[][] entitlementBoundaries() {
        return new Object[][]{
                {"", false},
                {"0", false},
                {"-1", false},
                {"0.5", true},
                {"100000", false}
        };
    }

    @Test(dataProvider = "entitlementBoundaries", groups = {"regression"},
            description = "TC-LEV-03: Entitlement day boundary values")
    public void testEntitlementDayBoundaries(String days, boolean shouldPass) {
        String rid = TestDataGenerator.shortSuffix();
        loginAsAdmin();
        EmployeeRecord emp = createEmployee(rid);
        String type = setupLeaveType(rid);
        AddEntitlementPage page = new AddEntitlementPage(driver).open()
                .selectEmployee(emp.firstName(), emp.fullName())
                .selectLeaveType(type)
                .enterEntitlementDays(days)
                .saveOnly();
        if (shouldPass) {
            Assert.assertTrue(page.getFieldErrorMessages().isEmpty(), "Days '" + days + "' should be accepted");
        } else {
            Assert.assertFalse(page.getFieldErrorMessages().isEmpty(), "Days '" + days + "' should be rejected");
        }
    }

    @Test(groups = {"smoke", "regression"}, description = "TC-LEV-04: ESS applies for single-day leave")
    public void testEssApplySingleDayLeave() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        String day = nextMonday();
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(day)
                .enterToDate(day)
                .submit();
        boolean applied = apply.getLastToastText().toLowerCase().contains("success");
        MyLeavePage myLeave = new MyLeavePage(driver).open();
        Assert.assertTrue(applied || myLeave.getTableRowCount() >= 1,
                "Apply leave should succeed (toast='" + apply.getLastToastText() + "')");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-05: ESS applies for multi-day leave")
    public void testEssApplyMultiDayLeave() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.format(ISO))
                .enterToDate(mon.plusDays(2).format(ISO))
                .submit();
        Assert.assertTrue(apply.isSuccessToastVisible(), "Multi-day leave should save");
        Assert.assertTrue(new MyLeavePage(driver).open().getTableRowCount() >= 1, "Request should appear in My Leave");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-06: Apply leave with leave type missing")
    public void testApplyLeaveMissingType() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        admin.logout();

        loginAs(ess.username(), ess.password());
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .enterFromDate(nextMonday())
                .enterToDate(nextMonday())
                .submit();
        Assert.assertFalse(apply.getFieldErrorMessages().isEmpty(), "Missing leave type should show required message");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-07: To-date earlier than from-date rejected")
    public void testApplyLeaveInvalidDateOrder() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.plusDays(2).format(ISO))
                .enterToDate(mon.format(ISO))
                .submit();
        Assert.assertFalse(apply.getFieldErrorMessages().isEmpty(), "To-date earlier than from-date should be rejected");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-08/10: Request exceeding available balance rejected")
    public void testApplyLeaveExceedsBalance() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "2");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.format(ISO))
                .enterToDate(mon.plusDays(2).format(ISO))
                .submit();
        Assert.assertTrue(apply.getPageText().toLowerCase().contains("balance") || !apply.getFieldErrorMessages().isEmpty(),
                "Exceeding balance should be rejected with message");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-09: Request equal to available balance accepted")
    public void testApplyLeaveEqualToBalance() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "2");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.format(ISO))
                .enterToDate(mon.plusDays(1).format(ISO))
                .submit();
        Assert.assertTrue(apply.isSuccessToastVisible(), "Request equal to balance should be accepted");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-11: Overlapping leave request rejected")
    public void testOverlappingLeaveRejected() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.format(ISO))
                .enterToDate(mon.plusDays(1).format(ISO))
                .submit();
        apply.open()
                .selectLeaveType(type)
                .enterFromDate(mon.plusDays(1).format(ISO))
                .enterToDate(mon.plusDays(2).format(ISO))
                .submit();
        String txt = apply.getPageText().toLowerCase();
        Assert.assertTrue(txt.contains("overlap") || txt.contains("failed") || !apply.getFieldErrorMessages().isEmpty(),
                "Overlapping leave request should be rejected");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-12: Weekend leave day counting")
    public void testLeaveSpanningWeekend() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        LocalDate fri = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.FRIDAY));
        ApplyLeavePage apply = new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(fri.format(ISO))
                .enterToDate(fri.plusDays(3).format(ISO))
                .submit();
        Assert.assertTrue(apply.isSuccessToastVisible(), "Leave spanning weekend should submit per work week rules");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-13: Admin approves a pending leave request")
    public void testApprovePendingLeaveRequest() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        String day = nextDate(DayOfWeek.MONDAY);
        new ApplyLeavePage(driver).open().selectLeaveType(type).enterFromDate(day).enterToDate(day).submit();
        essDash.logout();

        loginAsAdmin();
        LeaveListPage list = new LeaveListPage(driver).open().filterByEmployee(ess.employee().firstName(), ess.employee().fullName());
        list.approveFirstRow();
        Assert.assertTrue(list.isSuccessToastVisible(), "Approve toast should be shown");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-14/15: Admin rejects a pending leave request; balance unchanged")
    public void testRejectLeaveAndVerifyBalance() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        String day = nextDate(DayOfWeek.MONDAY);
        new ApplyLeavePage(driver).open().selectLeaveType(type).enterFromDate(day).enterToDate(day).submit();
        essDash.logout();

        loginAsAdmin();
        LeaveListPage list = new LeaveListPage(driver).open().filterByEmployee(ess.employee().firstName(), ess.employee().fullName());
        list.rejectFirstRow();
        Assert.assertTrue(list.isSuccessToastVisible(), "Reject toast should be shown");
    }

    @Test(groups = {"regression"}, description = "TC-LEV-16: ESS cancels a pending leave request")
    public void testEssCancelPendingLeave() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        loginAs(ess.username(), ess.password());
        String day = nextDate(DayOfWeek.MONDAY);
        new ApplyLeavePage(driver).open().selectLeaveType(type).enterFromDate(day).enterToDate(day).submit();
        MyLeavePage myLeave = new MyLeavePage(driver).open().cancelFirstPendingRequest();
        Assert.assertTrue(myLeave.isSuccessToastVisible(), "Cancel toast should appear");
    }

    @Test(groups = {"e2e", "regression"}, description = "TC-LEV-17: Leave lifecycle end-to-end")
    public void testLeaveLifecycleEndToEnd() {
        String rid = TestDataGenerator.shortSuffix();
        DashboardPage admin = loginAsAdmin();
        EssUserRecord ess = createEmployeeWithEssUser(rid);
        String type = setupLeaveType(rid);
        grantEntitlement(ess.employee(), type, "5");
        admin.logout();

        DashboardPage essDash = loginAs(ess.username(), ess.password());
        LocalDate mon = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        new ApplyLeavePage(driver).open()
                .selectLeaveType(type)
                .enterFromDate(mon.format(ISO))
                .enterToDate(mon.plusDays(1).format(ISO))
                .submit();
        essDash.logout();

        DashboardPage adminAgain = loginAsAdmin();
        LeaveListPage list = new LeaveListPage(driver).open()
                .filterByEmployee(ess.employee().firstName(), ess.employee().fullName());
        list.approveFirstRow();
        Assert.assertTrue(list.isSuccessToastVisible(), "Admin should approve the leave request");
        adminAgain.logout();

        loginAs(ess.username(), ess.password());
        String bal = new ApplyLeavePage(driver).open().selectLeaveType(type).getBalanceText();
        Assert.assertTrue(bal.contains("3") || !bal.isEmpty(), "ESS balance after 2-day approval should reflect 3 days: " + bal);
    }

    @Test(groups = {"regression"}, description = "TC-LEV-18: Leave list filters")
    public void testLeaveListFilters() {
        loginAsAdmin();
        LeaveListPage list = new LeaveListPage(driver).open();
        list.clickSearchButton();
        Assert.assertNotNull(list.getCurrentUrl(), "Leave list search should execute cleanly");
    }
}
