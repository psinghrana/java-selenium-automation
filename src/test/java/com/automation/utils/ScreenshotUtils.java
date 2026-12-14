
package com.automation.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.UUID;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotUtils {

    public static String captureScreenshot(
            WebDriver driver,
            String testName) {

        String timestamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss"
        ).format(new Date());

        String folderPath = "screenshots";

        try {

            Path folder = Paths.get(folderPath);

            Files.createDirectories(folder);

            String safeTestName = testName.replaceAll(
                    "[^a-zA-Z0-9_-]",
                    "_"
            );

            String fileName =
                    safeTestName
                    + "_"
                    + timestamp
                    + "_"
                    + UUID.randomUUID()
                    + ".png";

            Path destination = folder.resolve(fileName);

            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            Files.copy(source.toPath(), destination);

            System.out.println(
                    "Screenshot saved: "
                    + destination.toAbsolutePath()
            );

            return destination.toAbsolutePath().toString();

        } catch (IOException e) {

            System.out.println(
                    "Failed to save screenshot: "
                    + e.getMessage()
            );

            return null;
        }
    }
}
