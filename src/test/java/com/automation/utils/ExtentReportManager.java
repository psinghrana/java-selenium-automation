
package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReportManager {

    private static ExtentReports extent;

    private ExtentReportManager() {
    }

    public static synchronized ExtentReports getInstance() {

        if (extent == null) {

            String browser = System.getenv("BROWSER");

            if (browser == null || browser.isBlank()) {
                browser = System.getProperty("browser", "chrome");
            }

            String suite = System.getenv("TEST_SUITE");

            if (suite == null || suite.isBlank()) {
                suite = System.getProperty("testSuite", "ALL");
            }

            browser = browser.toLowerCase();
            suite = suite.toLowerCase();

            String reportPath =
                    "test-output/ExtentReport-"
                    + browser + "-"
                    + suite + ".html";

            ExtentSparkReporter sparkReporter =
                    new ExtentSparkReporter(reportPath);

            sparkReporter.config().setDocumentTitle(
                    "Automation Test Report - "
                    + browser.toUpperCase()
            );

            sparkReporter.config().setReportName(
                    "Selenium Automation Framework - "
                    + browser.toUpperCase()
                    + " - "
                    + suite.toUpperCase()
            );

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            extent.setSystemInfo("Tester", "Pranjal");
            extent.setSystemInfo("Framework", "Selenium + TestNG");
            extent.setSystemInfo("Language", "Java");
            extent.setSystemInfo("Browser", browser.toUpperCase());
            extent.setSystemInfo("Test Suite", suite.toUpperCase());

        }

        return extent;
    }
}
