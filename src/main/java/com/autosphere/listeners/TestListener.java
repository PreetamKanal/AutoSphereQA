package com.autosphere.listeners;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.autosphere.base.BaseTest;

/**
 * Saves a screenshot and the page source of the browser whenever a test
 * fails, under {@code target/screenshots/}, so CI artifacts show what the
 * user actually saw instead of just a stack trace.
 */
public class TestListener implements ITestListener {

    private static final Logger log = LoggerFactory.getLogger(TestListener.class);
    private static final Path OUTPUT_DIR = Path.of("target", "screenshots");
    private static final DateTimeFormatter TIMESTAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");

    @Override
    public void onTestFailure(ITestResult result) {
        Object testInstance = result.getInstance();
        if (!(testInstance instanceof BaseTest)) {
            return;
        }
        WebDriver driver = ((BaseTest) testInstance).getDriver();
        if (driver == null) {
            return; // failure happened before the browser existed
        }
        String className = result.getTestClass().getRealClass().getSimpleName();
        String name = className + "-" + result.getMethod().getMethodName() + "-"
                + TIMESTAMP.format(LocalDateTime.now());
        try {
            Files.createDirectories(OUTPUT_DIR);
            if (driver instanceof TakesScreenshot screenshotDriver) {
                Files.write(OUTPUT_DIR.resolve(name + ".png"),
                        screenshotDriver.getScreenshotAs(OutputType.BYTES));
            }
            Files.writeString(OUTPUT_DIR.resolve(name + ".html"), driver.getPageSource(),
                    StandardCharsets.UTF_8);
            log.error("Test failed: {}.{} - screenshot and page source saved under {}",
                    className, result.getMethod().getMethodName(), OUTPUT_DIR);
        } catch (IOException e) {
            log.warn("Could not save failure artifacts for {}: {}", name, e.getMessage());
        }
    }
}
