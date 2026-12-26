package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage {

	WebDriver driver;

	// locators
	By username = By.id("user-name");
	By password = By.id("password");
	By loginButton = By.id("login-button");
	By errorMessage = By.cssSelector("[data-test='error']");

	// Constructor
	public LoginPage(WebDriver driver) {
		this.driver = driver;
	}

	public void enterUserName(String user) {
		driver.findElement(username).sendKeys(user);
	}

	public void enterPassword(String pass) {
		driver.findElement(password).sendKeys(pass);
	}

	public void clickLoginButton() {
		driver.findElement(loginButton).click();
	}

	public boolean isLoginButtonDisplayed() {
		return driver.findElement(loginButton).isDisplayed();
	}

	public String errorMsg() {
		return driver.findElement(errorMessage).getText();
	}

}
