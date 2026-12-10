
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

        LoginPage loginPage = new LoginPage(driver);

        // Perform login
        loginPage.login(username, password);

        String actualURL = driver.getCurrentUrl();

        if (expectedResult.equalsIgnoreCase("SUCCESS")) {

            Assert.assertTrue(
                    actualURL.contains("logged-in-successfully"),
                    "Login failed! Success page was not displayed."
            );

            System.out.println("Login successful for: " + username);

        } else if (expectedResult.equalsIgnoreCase("FAILURE")) {

            Assert.assertFalse(
                    actualURL.contains("logged-in-successfully"),
                    "Login should have failed, but it succeeded!"
            );

            // Verify exact error message when one is provided
            if (expectedMessage != null
                    && !expectedMessage.trim().isEmpty()
                    && !expectedMessage.startsWith("Verify the actual")) {

                Assert.assertEquals(
                        loginPage.getErrorMessage(),
                        expectedMessage,
                        "Error message does not match!"
                );
            }

            System.out.println("Invalid login handled for: " + username);
        }
    }
}
