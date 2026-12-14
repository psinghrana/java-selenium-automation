
package com.automation.base;

import java.lang.reflect.Method;
import java.time.Duration;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.edge.EdgeDriver;
import org.openqa.selenium.edge.EdgeOptions;
import org.openqa.selenium.PageLoadStrategy;
import org.openqa.selenium.TimeoutException;

import org.testng.ITestResult;
import org.testng.SkipException;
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

    private static final ThreadLocal<WebDriver> driver =
            new ThreadLocal<>();

    private static final ThreadLocal<ExtentTest> test =
            new ThreadLocal<>();

    protected static final ExtentReports extent =
            ExtentReportManager.getInstance();

    protected WebDriver getDriver() {
        return driver.get();
    }

    protected ExtentTest getTest() {
        return test.get();
    }

    private String getBrowser() {

        String browser = System.getenv("BROWSER");

        if (browser == null || browser.isBlank()) {
            browser = System.getProperty("browser");
        }

        if (browser == null || browser.isBlank()) {
            browser = ConfigReader.getProperty("browser");
        }

        return browser.trim().toUpperCase();
    }

    @BeforeMethod(alwaysRun = true)
    public void setUp(Method method) {

        String browser = getBrowser();

        ExtentTest extentTest = extent.createTest(
                method.getName() + " - " + browser
        );

        test.set(extentTest);

        getTest().info("Browser: " + browser);
        getTest().info("Test: " + method.getName());

        // Browser-specific test selection
        Browser browserAnnotation =
                method.getAnnotation(Browser.class);

        if (browserAnnotation != null) {

            boolean supported = false;

            for (String allowedBrowser :
                    browserAnnotation.value()) {

                if (allowedBrowser.equalsIgnoreCase(browser)) {
                    supported = true;
                    break;
                }
            }

            if (!supported) {

                throw new SkipException(
                        method.getName()
                        + " is not configured for "
                        + browser
                );
            }
        }

        WebDriver webDriver;

        if (browser.equals("CHROME")) {

            ChromeOptions options = new ChromeOptions();

            options.setPageLoadStrategy(
                    PageLoadStrategy.EAGER
            );

            webDriver = new ChromeDriver(options);

        } else if (browser.equals("EDGE")) {

            EdgeOptions options = new EdgeOptions();

            options.setPageLoadStrategy(
                    PageLoadStrategy.EAGER
            );

            // Jenkins headless execution configuration
            options.addArguments("--headless=new");
            options.addArguments("--disable-gpu");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1920,1080");

            webDriver = new EdgeDriver(options);

        } else {

            throw new IllegalArgumentException(
                    "Unsupported browser: " + browser
                    + ". Select CHROME or EDGE."
            );
        }

        driver.set(webDriver);

        try {

            getDriver().manage().timeouts()
                    .pageLoadTimeout(Duration.ofSeconds(90));

            getDriver().manage().window().maximize();

            getDriver().get(
                    ConfigReader.getProperty("baseUrl")
            );

        } catch (TimeoutException e) {

            System.out.println(
                    "Page loading timed out. Checking page availability."
            );

            if (getDriver().getCurrentUrl() == null
                    || getDriver().getCurrentUrl().equals("about:blank")) {

                throw e;
            }

        } catch (RuntimeException | Error e) {

            try {
                webDriver.quit();
            } finally {
                driver.remove();
            }

            throw e;
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {

        WebDriver webDriver = getDriver();
        ExtentTest extentTest = getTest();

        try {

            if (extentTest != null) {

                if (result.getStatus() == ITestResult.SUCCESS) {

                    extentTest.log(
                            Status.PASS,
                            "Test Passed"
                    );

                } else if (result.getStatus() == ITestResult.FAILURE) {

                    extentTest.log(
                            Status.FAIL,
                            "Test Failed"
                    );

                    extentTest.log(
                            Status.FAIL,
                            result.getThrowable()
                    );

                    if (webDriver != null) {

                        try {

                            String screenshotPath =
                                    ScreenshotUtils.captureScreenshot(
                                            webDriver,
                                            result.getName()
                                            + "_"
                                            + Thread.currentThread().getId()
                                    );

                            if (screenshotPath != null) {

                                extentTest.addScreenCaptureFromPath(
                                        screenshotPath,
                                        "Failure Screenshot"
                                );
                            }

                        } catch (Exception e) {

                            extentTest.warning(
                                    "Screenshot capture failed: "
                                    + e.getMessage()
                            );
                        }
                    }

                } else if (result.getStatus() == ITestResult.SKIP) {

                    extentTest.log(
                            Status.SKIP,
                            "Test Skipped"
                    );
                }
            }

        } finally {

            if (webDriver != null) {

                try {
                    webDriver.quit();
                } finally {
                    driver.remove();
                }
            }

            test.remove();
        }
    }

    @AfterSuite(alwaysRun = true)
    public void flushReport() {
        extent.flush();
    }
}
