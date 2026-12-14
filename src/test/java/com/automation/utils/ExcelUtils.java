
package com.automation.utils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;

public class ExcelUtils {

    public static Object[][] readExcelData(
            String filePath,
            String sheetName) {

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(file)) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new RuntimeException(
                        "Sheet not found: " + sheetName
                );
            }

            int lastRow = sheet.getLastRowNum();

            Object[][] data = new Object[lastRow][4];

            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= lastRow; i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    throw new RuntimeException(
                            "Empty row found: " + (i + 1)
                    );
                }

                for (int j = 0; j < 4; j++) {
                    data[i - 1][j] =
                            formatter.formatCellValue(row.getCell(j));
                }
            }

            return data;

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to read Excel file", e
            );
        }
    }

    // Backward-compatible method
    public static Object[][] readLoginTestData(
            String filePath,
            String sheetName) {

        return readLoginTestData(
                filePath,
                sheetName,
                "ALL"
        );
    }

    // Filter scenarios according to selected Jenkins suite
    public static Object[][] readLoginTestData(
            String filePath,
            String sheetName,
            String testSuite) {

        List<Object[]> testData = new ArrayList<>();

        String selectedSuite = testSuite.trim().toUpperCase();

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(file)) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {
                throw new RuntimeException(
                        "Sheet not found: " + sheetName
                );
            }

            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                String testCaseId =
                        formatter.formatCellValue(row.getCell(0));

                if (!testCaseId.startsWith("LOGIN-")) {
                    continue;
                }

                String expectedResult =
                        formatter.formatCellValue(row.getCell(12))
                                .trim()
                                .toUpperCase();

                if (!expectedResult.equals("SUCCESS")
                        && !expectedResult.equals("FAILURE")) {
                    continue;
                }

                boolean includeScenario;

                switch (selectedSuite) {

                    case "POSITIVE":
                        includeScenario =
                                expectedResult.equals("SUCCESS");
                        break;

                    case "NEGATIVE":
                        includeScenario =
                                expectedResult.equals("FAILURE");
                        break;

                    case "ALL":
                    case "REGRESSION":
                        includeScenario = true;
                        break;

                    default:
                        throw new IllegalArgumentException(
                                "Invalid TEST_SUITE: " + selectedSuite
                        );
                }

                if (!includeScenario) {
                    continue;
                }

                Object[] data = new Object[4];

                for (int j = 0; j < 4; j++) {

                    data[j] = formatter.formatCellValue(
                            row.getCell(10 + j)
                    );
                }

                testData.add(data);
            }

            if (testData.isEmpty()) {
                throw new RuntimeException(
                        "No login scenarios found for suite: "
                        + selectedSuite
                );
            }

            return testData.toArray(new Object[0][]);

        } catch (IOException e) {
            throw new RuntimeException(
                    "Unable to read Excel file", e
            );
        }
    }
}
