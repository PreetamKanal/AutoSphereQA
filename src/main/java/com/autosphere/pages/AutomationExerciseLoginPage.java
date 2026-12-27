package com.autosphere.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

/**
 * Page object for automationexercise.com's login page. Exists for the
 * hybrid API+UI test: the account is created through the REST API, then
 * this page object proves the same credentials work in the real browser UI.
 * Same pattern as LoginPage — explicit waits, no assertions here.
 */
public class AutomationExerciseLoginPage {

	WebDriver driver;

	private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(5);

	// locators (automationexercise exposes stable data-qa hooks)
	By email = By.cssSelector("[data-qa='login-email']");
	By password = By.cssSelector("[data-qa='login-password']");
	By loginButton = By.cssSelector("[data-qa='login-button']");
	By loggedInLabel = By.xpath("//a[contains(., 'Logged in as')] | //li[contains(., 'Logged in as')]");

	private WebDriverWait wait;

	public AutomationExerciseLoginPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
	}

	public void enterEmail(String value) {
		typeInto(email, value);
	}

	public void enterPassword(String value) {
		typeInto(password, value);
	}

	private void typeInto(By locator, String text) {
		WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		field.clear();
		field.sendKeys(text);
	}

	public void clickLoginButton() {
		wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
	}

	/** Returns the header text shown after login, e.g. "Logged in as Api User". */
	public String loggedInAsText() {
		// Post-login redirect on this ad-heavy demo app can be slow; typing
		// keeps the 5s budget, this read gets a longer one.
		return new WebDriverWait(driver, Duration.ofSeconds(15))
				.until(ExpectedConditions.visibilityOfElementLocated(loggedInLabel)).getText().trim();
	}
}
