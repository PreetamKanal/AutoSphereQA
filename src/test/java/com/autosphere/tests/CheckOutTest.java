package com.autosphere.tests;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.CartPage;
import com.autosphere.pages.CheckOutPage;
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
	public void verifyCheckOutPage() {
		CheckOutPage checkoutpage = new CheckOutPage(driver);
		checkoutpage.enterFirstname("Preetam");
		checkoutpage.enterLastname("K");
		checkoutpage.enterPostalcode("1233");
		checkoutpage.clickContinue();
		checkoutpage.clickfinish(); //finish in the checkout-overview 
	}
}
