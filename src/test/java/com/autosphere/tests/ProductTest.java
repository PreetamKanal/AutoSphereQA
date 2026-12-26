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

}
