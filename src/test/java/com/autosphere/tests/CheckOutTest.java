package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.CheckOutPage;
import com.autosphere.pages.CartPage;
import com.autosphere.pages.ProductPage;

public class CheckOutTest extends BaseTest {

	@BeforeMethod
	public void loginAndGoToCheckout() {
		login();
		ProductPage productPage = new ProductPage(driver);
		productPage.clickbackPackAddCart();
		CartPage cartPage = new CartPage(driver);
		cartPage.clickCartIcon();
		cartPage.clickCheckout();
	}

	@Test
	public void verifyOrderConfirmation() {
		CheckOutPage checkoutpage = new CheckOutPage(driver);
		checkoutpage.enterFirstname("Preetam");
		checkoutpage.enterLastname("K");
		checkoutpage.enterPostalcode("1233");
		checkoutpage.clickContinue();
		checkoutpage.clickFinish(); // finish button is on the checkout overview

		Assert.assertEquals(checkoutpage.getCompleteHeaderText(), "Thank you for your order!",
				"Order confirmation header must be shown after finishing checkout");
		Assert.assertTrue(driver.getCurrentUrl().contains("checkout-complete.html"),
				"Expected the checkout-complete page, but was: " + driver.getCurrentUrl());
	}

	@Test
	public void cancelCheckoutReturnsToInventory() {
		CheckOutPage checkoutpage = new CheckOutPage(driver);
		checkoutpage.clickCancel();

		Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
				"Cancelling checkout should return to the products page, but was: "
						+ driver.getCurrentUrl());
	}

}
