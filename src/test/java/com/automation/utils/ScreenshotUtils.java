
package com.automation.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.Date;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class ScreenshotUtils {

    public static String captureScreenshot(
            WebDriver driver,
            String testName) {

        // Create timestamp
        String timestamp = new SimpleDateFormat(
                "yyyyMMdd_HHmmss"
        ).format(new Date());

        // Screenshot folder
        String folderPath = "screenshots";

        try {

            // Create folder if it does not exist
            Path folder = Paths.get(folderPath);

            if (!Files.exists(folder)) {
                Files.createDirectories(folder);
            }

            // Screenshot file name
            String fileName = testName + "_" + timestamp + ".png";

            Path destination = folder.resolve(fileName);

            // Capture screenshot
            File source = ((TakesScreenshot) driver)
                    .getScreenshotAs(OutputType.FILE);

            // Save screenshot
            Files.copy(source.toPath(), destination);

            System.out.println(
                    "Screenshot saved: " + destination.toAbsolutePath()
            );

            return destination.toAbsolutePath().toString();

        } catch (IOException e) {

            System.out.println(
                    "Failed to save screenshot: " + e.getMessage()
            );

            return null;
        }
    }
}
