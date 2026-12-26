package com.autosphere.pages;

import java.time.Duration;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class LoginPage {

	WebDriver driver;

	private static final Duration WAIT_TIMEOUT = Duration.ofSeconds(5);

	// locators
	By username = By.id("user-name");
	By password = By.id("password");
	By loginButton = By.id("login-button");
	By errorMessage = By.cssSelector("[data-test='error']");

	private WebDriverWait wait;

	// Constructor
	public LoginPage(WebDriver driver) {
		this.driver = driver;
		this.wait = new WebDriverWait(driver, WAIT_TIMEOUT);
	}

	public void enterUserName(String user) {
		typeInto(username, user);
	}

	public void enterPassword(String pass) {
		typeInto(password, pass);
	}

	/**
	 * Waits until the field is visible before touching it, clears any leftover
	 * text (so retries never append to old input), then types.
	 */
	private void typeInto(By locator, String text) {
		WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
		field.clear();
		field.sendKeys(text);
	}

	public void clickLoginButton() {
		wait.until(ExpectedConditions.elementToBeClickable(loginButton)).click();
	}

	public boolean isLoginButtonDisplayed() {
		return driver.findElement(loginButton).isDisplayed();
	}

	public String errorMsg() {
		return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMessage)).getText();
	}

}
