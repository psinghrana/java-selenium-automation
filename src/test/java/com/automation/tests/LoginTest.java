
package com.automation.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.automation.base.BaseTest;
import com.automation.pages.LoginPage;
import com.automation.utils.ExcelUtils;

public class LoginTest extends BaseTest {

    // Excel file location
    private static final String FILE_PATH =
            "test-data/Login_Logout_Test_Scenarios.xlsx";

    // Excel sheet name
    private static final String SHEET_NAME = "Sheet1";

    // DataProvider reads login data from Excel
    @DataProvider(name = "loginData")
    public Object[][] getLoginData() {

        return ExcelUtils.readLoginTestData(
                FILE_PATH,
                SHEET_NAME
        );
    }

    // Execute login test for every Excel data row
    @Test(dataProvider = "loginData")
    public void verifyLogin(
            String username,
            String password,
            String expectedResult,
            String expectedMessage) {

        test.info("Starting login test");

        test.info("Username: " + username);
        test.info("Expected Result: " + expectedResult);

        LoginPage loginPage = new LoginPage(driver);

        // Perform login
        test.info("Entering username and password");

        loginPage.login(username, password);

        test.info("Login action completed");

        String actualURL = driver.getCurrentUrl();

        test.info("Actual URL: " + actualURL);

        // Verify successful login
        if (expectedResult.equalsIgnoreCase("SUCCESS")) {

            Assert.assertTrue(
                    actualURL.contains("logged-in-successfully"),
                    "Login failed! Success page was not displayed."
            );

            test.pass("Login successful for: " + username);

            System.out.println(
                    "Login successful for: " + username
            );

        }

        // Verify unsuccessful login
        else if (expectedResult.equalsIgnoreCase("FAILURE")) {

            Assert.assertTrue(
        actualURL.contains("wrong-url"),
        "Intentional failure to test screenshot capture."
);

            test.info("Verifying error message");

            // Verify exact error message when provided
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

            test.pass("Invalid login handled for: " + username);

            System.out.println(
                    "Invalid login handled for: " + username
            );

        } else {

            Assert.fail(
                    "Invalid expectedResult value: " + expectedResult
            );
        }
    }
}
