package com.orangehrm.tests;

import com.orangehrm.pages.admin.JobTitlesPage;
import com.orangehrm.pages.performance.KpiPage;
import com.orangehrm.utils.TestDataGenerator;
import org.testng.Assert;
import org.testng.annotations.Test;

public class PerformanceTests extends BaseTest {

    @Test(groups = {"regression"}, description = "TC-PRF-01: Admin defines a KPI for a job title")
    public void testDefineKpi() {
        String rid = TestDataGenerator.shortSuffix();
        String jobTitle = "Auto QA " + rid;
        String kpi = "Auto KPI " + rid;
        loginAsAdmin();
        new JobTitlesPage(driver).open().addJobTitle(jobTitle);

        KpiPage kpiPage = new KpiPage(driver).open().addKpi(kpi, jobTitle);
        Assert.assertTrue(kpiPage.isSuccessToastVisible(), "KPI save toast should appear");
        Assert.assertTrue(kpiPage.getTableRowTexts().stream().anyMatch(r -> r.contains(kpi)),
                "KPI should appear in the KPI list");
    }
}
