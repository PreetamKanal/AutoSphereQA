package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.CartPage;
import com.autosphere.pages.LoginPage;
import com.autosphere.pages.ProductPage;

public class CartTest extends BaseTest{
	
	@BeforeMethod
	public void LoginAndCart() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName("standard_user");
		loginpage.enterPassword("secret_sauce");
		loginpage.clickLoginButton();
		
		ProductPage productpage = new ProductPage(driver);
		productpage.clickbackPackAddCart();
		
	}
	
	@Test
	public void verifyName() {
		CartPage cartpage = new CartPage(driver);
	String actual=cartpage.getCartItemName();
	Assert.assertEquals(actual, "Sauce Labs Backpack");
	}

}
