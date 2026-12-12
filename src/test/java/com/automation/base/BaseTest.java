
package com.automation.base;

import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;

import org.testng.ITestResult;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;

import com.automation.utils.ConfigReader;
import com.automation.utils.ExtentReportManager;
import com.automation.utils.ScreenshotUtils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;

public class BaseTest {

    protected WebDriver driver;

    protected static ExtentReports extent =
            ExtentReportManager.getInstance();

    protected ExtentTest test;

    @BeforeMethod
    public void setUp() {

        String browser = ConfigReader.getProperty("browser");

        if (browser.equalsIgnoreCase("chrome")) {

            ChromeOptions options = new ChromeOptions();

            options.setPageLoadStrategy(PageLoadStrategy.EAGER);

            driver = new ChromeDriver(options);

        } else {
            throw new IllegalArgumentException(
                    "Browser not supported: " + browser
            );
        }

        driver.manage().timeouts()
                .pageLoadTimeout(Duration.ofSeconds(90));

        driver.manage().window().maximize();

        try {

            driver.get(ConfigReader.getProperty("baseUrl"));

        } catch (TimeoutException e) {

            System.out.println(
                    "Page loading timed out. Checking page availability."
            );

            if (driver.getCurrentUrl() == null
                    || driver.getCurrentUrl().equals("about:blank")) {

                throw e;
            }
        }

        test = extent.createTest(
                getClass().getSimpleName()
        );
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        if (result.getStatus() == ITestResult.SUCCESS) {

            test.log(Status.PASS, "Test Passed");

        } else if (result.getStatus() == ITestResult.FAILURE) {

            test.log(Status.FAIL, "Test Failed");

            test.log(Status.FAIL, result.getThrowable());

            // Capture screenshot on failure
            if (driver != null) {

                String screenshotPath =
                        ScreenshotUtils.captureScreenshot(
                                driver,
                                result.getName()
                        );

                // Attach screenshot to Extent Report
                if (screenshotPath != null) {

                    try {

                        test.addScreenCaptureFromPath(
                                screenshotPath,
                                "Failure Screenshot"
                        );

                    } catch (Exception e) {

                        test.warning(
                                "Unable to attach screenshot: "
                                + e.getMessage()
                        );
                    }
                }
            }

        } else if (result.getStatus() == ITestResult.SKIP) {

            test.log(Status.SKIP, "Test Skipped");
        }

        // Close browser
        if (driver != null) {

            driver.quit();
            driver = null;
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {

        extent.flush();
    }
}
