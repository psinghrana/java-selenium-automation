
package com.automation.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.automation.base.BaseTest;
import com.automation.base.Browser;
import com.automation.pages.LoginPage;
import com.automation.utils.ExcelUtils;

public class LoginTest extends BaseTest {

    private static final String FILE_PATH =
            "test-data/Login_Logout_Test_Scenarios.xlsx";

    private static final String SHEET_NAME = "Sheet1";

    @DataProvider(name = "loginData", parallel = true)
    public Object[][] getLoginData() {

        String suite = System.getenv("TEST_SUITE");

        if (suite == null || suite.isBlank()) {
            suite = System.getProperty("testSuite", "ALL");
        }

        return ExcelUtils.readLoginTestData(
                FILE_PATH,
                SHEET_NAME,
                suite
        );
    }

    @Browser({"CHROME", "EDGE"})
    @Test(dataProvider = "loginData")
    public void verifyLogin(
            String username,
            String password,
            String expectedResult,
            String expectedMessage) {

        getTest().info("Starting login test");
        getTest().info("Username: " + username);
        getTest().info("Expected Result: " + expectedResult);

        LoginPage loginPage = new LoginPage(getDriver());

        getTest().info("Entering username and password");

        loginPage.login(username, password);

        String actualURL = getDriver().getCurrentUrl();

        getTest().info("Actual URL: " + actualURL);

        if (expectedResult.equalsIgnoreCase("SUCCESS")) {

            Assert.assertTrue(
                    actualURL.contains("logged-in-successfully"),
                    "Login failed! Success page was not displayed."
            );

            getTest().pass(
                    "Login successful for: " + username
            );

        } else if (expectedResult.equalsIgnoreCase("FAILURE")) {

            Assert.assertTrue(
                    actualURL.contains("practice-test-login"),
                    "Invalid login did not remain on the login page."
            );

            if (expectedMessage != null
                    && !expectedMessage.trim().isEmpty()
                    && !expectedMessage.startsWith("Verify the actual")) {

                String actualErrorMessage =
                        loginPage.getErrorMessage();

                Assert.assertEquals(
                        actualErrorMessage,
                        expectedMessage,
                        "Error message does not match!"
                );
            }

            getTest().pass(
                    "Invalid login handled for: " + username
            );

        } else {

            Assert.fail(
                    "Invalid expectedResult value: " + expectedResult
            );
        }
    }
}
