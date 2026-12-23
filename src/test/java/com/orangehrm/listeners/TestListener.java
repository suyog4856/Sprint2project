package com.orangehrm.listeners;

import com.orangehrm.driver.DriverFactory;
import com.orangehrm.utils.ScreenshotUtils;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.nio.file.Path;

public class TestListener implements ITestListener {
    @Override
    public void onTestStart(ITestResult result) {
        System.out.println("[START] " + result.getTestClass().getRealClass().getSimpleName() + "." + result.getName());
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        System.out.println("[PASS]  " + result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()
                + " (" + (result.getEndMillis() - result.getStartMillis()) + " ms)");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        Path shot = ScreenshotUtils.capture(DriverFactory.getDriver(), result.getName());
        System.out.println("[FAIL]  " + result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()
                + " | Reason: " + (result.getThrowable() != null ? result.getThrowable().getMessage() : "unknown")
                + (shot != null ? " | Screenshot: " + shot : ""));
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        System.out.println("[SKIP]  " + result.getTestClass().getRealClass().getSimpleName() + "." + result.getName());
    }

    @Override
    public void onFinish(ITestContext context) {
        System.out.println("=== Suite finished: " + context.getName()
                + " | Passed: " + context.getPassedTests().size()
                + " | Failed: " + context.getFailedTests().size()
                + " | Skipped: " + context.getSkippedTests().size() + " ===");
    }
}
