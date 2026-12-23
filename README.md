# OrangeHRM Selenium Automation Suite

Automated UI testing project for **OrangeHRM Open Source 5.x** built with **Java**, **Selenium WebDriver 4**, **TestNG**, **Maven**, and the **Page Object Model (POM)**.

Derived from the reference documents in [reference](reference/):
- `OrangeHRM_SRS_Sample_Rakesh.pdf` (`SRS-OHRM-001`)
- `Test Scenarios.xlsx` (`TS-OHRM-001` — 126 scenarios)
- `Test Cases.xlsx` (`TC-OHRM-001` — 73 detailed test cases)
- `Automation Task Identification.xlsx` (`AT-OHRM-001` — 70 automation tasks)

## Project Structure

```
src/main/java/com/orangehrm/
  config/ConfigManager.java       # Config loader with -D system property overrides
  driver/DriverFactory.java       # ThreadLocal WebDriver factory (Chrome / Edge, headless toggle)
  utils/WaitUtils.java            # Explicit waits + OrangeHRM spinner/loader handling
  utils/TestDataGenerator.java    # Unique {rid} suffix and synthetic data generator
  utils/ScreenshotUtils.java      # Failure screenshot capture to target/screenshots/
  pages/
    BasePage.java                 # Shared oxd-* dropdown, autocomplete, toast, table, dialog helpers
    components/MainMenuComponent.java
    LoginPage.java
    DashboardPage.java
    admin/        (UserManagementPage, AddUserPage, EditUserPage, JobTitlesPage)
    pim/          (EmployeeListPage, AddEmployeePage, PersonalDetailsPage, ReportToPage)
    leave/        (LeaveTypesPage, AddEntitlementPage, LeaveEntitlementsReportPage, ApplyLeavePage, MyLeavePage, LeaveListPage)
    time/         (CustomersPage, ProjectsPage, MyTimesheetsPage, EmployeeTimesheetsPage)
    recruitment/  (VacanciesPage, AddVacancyPage, CandidatesPage, AddCandidatePage, CandidateDetailsPage)
    myinfo/       (MyInfoPage)
    directory/    (DirectoryPage)
    claim/        (ClaimConfigPage, SubmitClaimPage, EmployeeClaimsPage)
    performance/  (KpiPage)

src/test/java/com/orangehrm/
  listeners/TestListener.java     # Logs test lifecycle + captures screenshot on failure
  tests/
    BaseTest.java                 # WebDriver lifecycle + reusable setup helpers (no assertions)
    AuthTests.java                # TC-AUT-01 .. TC-AUT-11
    DashboardTests.java           # TC-DSH-01 .. TC-DSH-03
    AdminTests.java               # TC-ADM-01 .. TC-ADM-11
    PimTests.java                 # TC-PIM-01 .. TC-PIM-12
    LeaveTests.java               # TC-LEV-01 .. TC-LEV-18
    TimeTests.java                # TC-TIM-01 .. TC-TIM-05
    RecruitmentTests.java         # TC-REC-01 .. TC-REC-06
    SelfServiceTests.java         # TC-MYI-01 .. TC-MYI-03
    ClaimTests.java               # TC-CLM-01 .. TC-CLM-03
    PerformanceTests.java         # TC-PRF-01
```

## Design Rules Followed
- **Assertions live in test classes only** (never in page objects or setup helpers).
- **Synthetic, unique data per run** (`{rid}`) so tests stay independent on shared demo environments.
- **No hardcoded credentials in tests** — loaded from `src/test/resources/config.properties` (overridable via `-D`).
- **Explicit waits only** (`implicitlyWait(Duration.ZERO)`).

## Running Suites

Using the portable Maven installed in `.tools/apache-maven-3.9.9/bin/mvn.cmd` (or `mvn` if on PATH):

```powershell
# Smoke suite
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test -DsuiteXmlFile=testng-smoke.xml

# End-to-End suite
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test -DsuiteXmlFile=testng-e2e.xml

# Regression suite
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test -DsuiteXmlFile=testng-regression.xml

# Full suite (default)
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test

# Override browser / headed mode
.\.tools\apache-maven-3.9.9\bin\mvn.cmd test -DsuiteXmlFile=testng-smoke.xml -Dbrowser=edge -Dheadless=false
```

Failure screenshots are saved to `target/screenshots/`. TestNG reports are generated in `target/surefire-reports/`.
