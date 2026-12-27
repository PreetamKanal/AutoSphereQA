package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.ProductPage;

public class ProductTest extends BaseTest {

	@BeforeMethod
	public void loginToApp() {
		login();
	}

	@Test
	public void addBackpackToCart() {
		ProductPage productpage = new ProductPage(driver);
		productpage.clickbackPackAddCart();

		Assert.assertEquals(productpage.getCartCount(), "1",
				"Cart badge should show 1 after adding one item");
		Assert.assertEquals(productpage.getBackPackPrice(), "$29.99",
				"Backpack price on the products page");
	}

	@Test
	public void sortByPriceLowToHighShowsCheapestFirst() {
		ProductPage productpage = new ProductPage(driver);
		productpage.selectSortByPriceLowToHigh();

		Assert.assertEquals(productpage.getFirstItemPrice(), "$7.99",
				"Cheapest item (Sauce Labs Onesie) should be first after price sorting");
	}

	@Test
	public void clickingBackpackOpensDetailPage() {
		ProductPage productpage = new ProductPage(driver);
		productpage.clickbackPack();

		Assert.assertTrue(driver.getCurrentUrl().contains("inventory-item.html"),
				"Expected the product detail page, but was: " + driver.getCurrentUrl());
		Assert.assertEquals(productpage.getProductDetailName(), "Sauce Labs Backpack",
				"Detail page should show the backpack name");
	}

}
