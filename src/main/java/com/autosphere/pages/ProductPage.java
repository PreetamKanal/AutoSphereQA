package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.Select;

public class ProductPage {

	WebDriver driver;

	By backPack = By.xpath("//*[@id=\"item_4_title_link\"]/div");
	By backPackAddCart = By.id("add-to-cart-sauce-labs-backpack");
	By backPackPrice = By.xpath("//*[@id=\"inventory_container\"]/div/div[1]/div[2]/div[2]/div");
	By backPackDescription = By.cssSelector("[data-test='inventory-item-desc']");

	By cartCount = By.cssSelector("[data-test='shopping-cart-badge']");
	By sortDropdown = By.cssSelector("[data-test='product-sort-container']");
	By firstItemPrice = By.xpath("(//*[@data-test='inventory-item-price'])[1]");
	By productDetailName = By.cssSelector("[data-test='inventory-item-name']");

	By bikeLight = By.xpath("//*[@id=\"item_0_title_link\"]/div");
	By bikelightAddCart = By.id("add-to-cart-sauce-labs-bike-light");
	By bikelightPrice = By.xpath("//*[@id=\"inventory_container\"]/div/div[2]/div[2]/div[2]/div");
	By bikelightDescription = By.xpath("//*[@id=\"inventory_container\"]/div/div[2]/div[2]/div[1]/div");

	// constructor
	public ProductPage(WebDriver driver) {
		this.driver = driver;
	}

	public String getBackpackDescription() {
		return driver.findElement(backPackDescription).getText();
	}

	public String getBikeLightPrice() {
		return driver.findElement(bikelightPrice).getText();
	}

	public String getBikeLightDescription() {
		return driver.findElement(bikelightDescription).getText();
	}

	public void clickbackPack() {
		driver.findElement(backPack).click();
	}

	public void clickbackPackAddCart() {
		driver.findElement(backPackAddCart).click();
	}

	public void clickbikeLight() {
		driver.findElement(bikeLight).click();
	}

	public void clickbikelightAddCart() {
		driver.findElement(bikelightAddCart).click();
	}

	public String getBackPackPrice() {
		return driver.findElement(backPackPrice).getText();
	}

	public String getCartCount() {
		return driver.findElement(cartCount).getText();
	}

	public void selectSortByPriceLowToHigh() {
		new Select(driver.findElement(sortDropdown)).selectByValue("lohi");
	}

	public String getFirstItemPrice() {
		return driver.findElement(firstItemPrice).getText();
	}

	public String getProductDetailName() {
		return driver.findElement(productDetailName).getText();
	}

}
