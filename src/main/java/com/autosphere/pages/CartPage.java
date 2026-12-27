package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class CartPage {

	WebDriver driver;

	By cartItemName = By.xpath("//*[@id=\"item_4_title_link\"]/div");
	By removeItem = By.id("remove-sauce-labs-backpack");
	By checkoutButton = By.id("checkout");
	By cartIcon = By.cssSelector("[data-test='shopping-cart-link']");
	By continueShoppingButton = By.id("continue-shopping");
	By cartItems = By.cssSelector("[data-test='inventory-item-name']");

	// constructor
	public CartPage(WebDriver driver) {
		this.driver = driver;
	}

	public void clickCartIcon() {
		driver.findElement(cartIcon).click();
	}

	public String getCartItemName() {
		return driver.findElement(cartItemName).getText();
	}

	public void clickRemoveButton() {
		driver.findElement(removeItem).click();
	}

	public void clickCheckout() {
		driver.findElement(checkoutButton).click();
	}

	public void clickContinueShopping() {
		driver.findElement(continueShoppingButton).click();
	}

	public boolean isCartEmpty() {
		return driver.findElements(cartItems).isEmpty();
	}

}
