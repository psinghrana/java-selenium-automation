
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

    // Existing method: Reads data from columns A to D
    public static Object[][] readExcelData(
            String filePath, String sheetName) {

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(file)) {

            Sheet sheet = workbook.getSheet(sheetName);

           if (sheet == null) {

    System.out.println("Available Excel sheet names:");

    for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
        System.out.println(workbook.getSheetName(i));
    }

    throw new RuntimeException("Sheet not found: " + sheetName);
}

            int lastRow = sheet.getLastRowNum();

            Object[][] data = new Object[lastRow][4];

            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= lastRow; i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    throw new RuntimeException(
                        "Empty row found at Excel row: " + (i + 1)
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


    // New method: Reads login automation data from columns K to N
    public static Object[][] readLoginTestData(
            String filePath, String sheetName) {

        List<Object[]> testData = new ArrayList<>();

        try (FileInputStream file = new FileInputStream(filePath);
             Workbook workbook = WorkbookFactory.create(file)) {

            Sheet sheet = workbook.getSheet(sheetName);

            if (sheet == null) {

    System.out.println("Available Excel sheet names:");

    for (int i = 0; i < workbook.getNumberOfSheets(); i++) {
        System.out.println(workbook.getSheetName(i));
    }

    throw new RuntimeException("Sheet not found: " + sheetName);
}

            DataFormatter formatter = new DataFormatter();

            for (int i = 1; i <= sheet.getLastRowNum(); i++) {

                Row row = sheet.getRow(i);

                if (row == null) {
                    continue;
                }

                // Read Test Case ID from column A
                String testCaseId =
                    formatter.formatCellValue(row.getCell(0));

                // Process only login test cases
                if (!testCaseId.startsWith("LOGIN-")) {
                    continue;
                }

                // Read ExpectedResult from column M
                String expectedResult =
                    formatter.formatCellValue(row.getCell(12));

                // Include only SUCCESS and FAILURE scenarios
                if (!expectedResult.equalsIgnoreCase("SUCCESS")
                        && !expectedResult.equalsIgnoreCase("FAILURE")) {
                    continue;
                }

                // Read columns K, L, M and N
                Object[] data = new Object[4];

                for (int j = 0; j < 4; j++) {
                    data[j] = formatter.formatCellValue(
                        row.getCell(10 + j)
                    );
                }

                testData.add(data);
            }

            return testData.toArray(new Object[0][]);

        } catch (IOException e) {
            throw new RuntimeException(
                "Unable to read Excel file", e
            );
        }
    }
}
