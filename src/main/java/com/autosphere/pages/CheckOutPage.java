package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CheckOutPage {

	WebDriver driver;

	By firstname = By.id("first-name");
	By lastname = By.id("last-name");
	By postalcode = By.id("postal-code");
	By continueButton = By.id("continue");
	By cancel = By.id("cancel");
	By finishButton = By.id("finish");
	By completeHeader = By.cssSelector("[data-test='complete-header']");

	public CheckOutPage(WebDriver driver) {
		this.driver = driver;
	}

	public void enterFirstname(String firstname) {
		driver.findElement(this.firstname).sendKeys(firstname);
	}

	public void enterLastname(String lastname) {
		driver.findElement(this.lastname).sendKeys(lastname);
	}

	public void enterPostalcode(String postalcode) {
		driver.findElement(this.postalcode).sendKeys(postalcode);
	}

	public void clickContinue() {
		driver.findElement(continueButton).click();
	}

	public void clickCancel() {
		driver.findElement(cancel).click();
	}

	public void clickFinish() {
		driver.findElement(finishButton).click();
	}

	public String getCompleteHeaderText() {
		return driver.findElement(completeHeader).getText();
	}

}
