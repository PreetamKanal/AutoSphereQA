package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.CartPage;
import com.autosphere.pages.ProductPage;

public class CartTest extends BaseTest {

	@BeforeMethod
	public void addItemToCart() {
		login();
		ProductPage productpage = new ProductPage(driver);
		productpage.clickbackPackAddCart();
	}

	@Test
	public void verifyCartShowsAddedItem() {
		CartPage cartpage = new CartPage(driver);
		cartpage.clickCartIcon(); // navigate to the cart before reading its contents
		Assert.assertEquals(cartpage.getCartItemName(), "Sauce Labs Backpack");
	}

}
