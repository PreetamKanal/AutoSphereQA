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

	@Test
	public void removeItemEmptiesCart() {
		CartPage cartpage = new CartPage(driver);
		cartpage.clickCartIcon();
		cartpage.clickRemoveButton();

		Assert.assertTrue(cartpage.isCartEmpty(),
				"Cart should be empty after removing the only item");
	}

	@Test
	public void continueShoppingReturnsToInventory() {
		CartPage cartpage = new CartPage(driver);
		cartpage.clickCartIcon();
		cartpage.clickContinueShopping();

		Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
				"Continue shopping should return to the products page, but was: "
						+ driver.getCurrentUrl());
	}

}
