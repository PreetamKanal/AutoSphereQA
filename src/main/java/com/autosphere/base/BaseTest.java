package com.autosphere.base;

import java.time.Duration;

import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;

import com.autosphere.pages.LoginPage;
import com.autosphere.utils.ConfigReader;

import io.github.bonigarcia.wdm.WebDriverManager;

/**
 * Shared test lifecycle for every test class:
 * <ul>
 *   <li>one browser per class ({@code @BeforeClass}/{@code @AfterClass});</li>
 *   <li>every test method starts from a known state - the application start
 *       URL - so no test depends on what the previous test did;</li>
 *   <li>a wait floor so element lookups tolerate normal page load time;</li>
 *   <li>safe teardown that never masks the real setup failure;</li>
 *   <li>one login idiom backed by config, used by all tests.</li>
 * </ul>
 */
public class BaseTest {

    private static final Logger log = LoggerFactory.getLogger(BaseTest.class);

    private static final int MAX_LOGIN_ATTEMPTS = 2;

    protected WebDriver driver;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--incognito");
        if (Boolean.getBoolean("headless")) {
            // Required in CI containers: no display, no sandbox, shared memory limits.
            options.addArguments("--headless=new", "--no-sandbox", "--disable-dev-shm-usage",
                    "--window-size=1920,1080");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        driver.manage().timeouts().pageLoadTimeout(Duration.ofSeconds(30));
        driver.get(ConfigReader.getUrl());
        driver.manage().window().maximize();
        log.info("Browser started for {}", getClass().getSimpleName());
    }

    /**
     * Runs before every test method. A superclass {@code @BeforeMethod} runs
     * before a subclass {@code @BeforeMethod}, so per-test setup (login,
     * navigation) always begins on the login page regardless of method order.
     */
    @BeforeMethod
    public void resetToStartUrl() {
        // A navigation alone does not log out: a still-valid session cookie
        // can bounce the browser straight to the products page. Clear cookies
        // so every test starts logged out regardless of method order.
        driver.manage().deleteAllCookies();
        driver.navigate().to(ConfigReader.getUrl());
    }

    /** Single login idiom for all tests; credentials come from configuration. */
    public void login() {
        LoginPage loginPage = new LoginPage(driver);
        for (int attempt = 1; attempt <= MAX_LOGIN_ATTEMPTS; attempt++) {
            loginPage.enterUserName(ConfigReader.getUsername());
            loginPage.enterPassword(ConfigReader.getPassword());
            loginPage.clickLoginButton();
            if (isOnInventoryPage()) {
                return;
            }
            // A click dispatched before the app attached its handlers is a
            // no-op and never self-heals by waiting - re-interact once.
            log.warn("Login click did not navigate to the inventory page (attempt {}/{}), retrying",
                    attempt, MAX_LOGIN_ATTEMPTS);
        }
        throw new IllegalStateException(
                "Login did not land on the inventory page; current URL: " + driver.getCurrentUrl());
    }

    private boolean isOnInventoryPage() {
        try {
            return new WebDriverWait(driver, Duration.ofSeconds(5))
                    .until(ExpectedConditions.urlContains("inventory.html"));
        } catch (TimeoutException e) {
            return false;
        }
    }

    /** Used by the failure listener to capture screenshots and page source. */
    public WebDriver getDriver() {
        return driver;
    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
            log.info("Browser closed for {}", getClass().getSimpleName());
        }
    }
}
