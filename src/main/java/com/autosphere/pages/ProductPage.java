package com.autosphere.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class ProductPage {

	WebDriver driver;
	
	By product = By.xpath("//*[@id=\"header_container\"]/div[2]/span");
	
	By backPack =By.xpath("//*[@id=\"item_4_title_link\"]/div");
	By backPackAddCart = By.id("add-to-cart-sauce-labs-backpack");
	By backPackPrice = By.xpath("//*[@id=\"inventory_container\"]/div/div[1]/div[2]/div[2]/div");
	By backPackDescription = By.cssSelector("[data-test='inventory-item-desc']");
	
	By cartCount = By.cssSelector("[data-test='shopping-cart-badge']");
	
	By bikeLight = By.xpath("//*[@id=\"item_0_title_link\"]/div");
	By bikelightAddCart = By.id("add-to-cart-sauce-labs-bike-light");
	By bikelightPrice = By.xpath("//*[@id=\"inventory_container\"]/div/div[2]/div[2]/div[2]/div");
	By bikelightDescription = By.xpath("//*[@id=\"inventory_container\"]/div/div[2]/div[2]/div[1]/div");
	
	//constructor
	public ProductPage(WebDriver driver) {
		this.driver=driver;
	}
	
	public String getBackpackDiscription() {
		return driver.findElement(backPackDescription).getText();		
	}
	
	public String getbikelightPrice() {
		return driver.findElement(bikelightPrice).getText();		
	}
	
	public String getBikelightDiscription() {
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
	
	public String getBackprice() {
		return driver.findElement(backPackPrice).getText();		
	}
	
	public String getCartCount() {
	    return driver.findElement(cartCount).getText();
	}
	
	
}
