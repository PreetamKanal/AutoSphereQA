package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage {
	
	WebDriver driver;
	
	By cartItemName = By.xpath("//*[@id=\"item_4_title_link\"]/div");
	By removeItem = By.id("remove-sauce-labs-backpack");
	By chceckout = By.id("checkout");
	By continueShopping = By.id("continue-shopping");
	
	By cartIcon = By.cssSelector("[data-test='shopping-cart-link']");

	public void clickCartIcon() {
	    driver.findElement(cartIcon).click();
	}
	
	//constructor
	public CartPage(WebDriver driver) {
		this.driver = driver;
	}
	
	public String getCartItemName() {
		return driver.findElement(cartItemName).getText();
	}
	
	public void clickRemoveButton() {
		driver.findElement(removeItem).click();
	}
	
	public void clickCheckout() {
		driver.findElement(chceckout).click();
	}

}
