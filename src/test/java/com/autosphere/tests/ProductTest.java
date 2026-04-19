package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.LoginPage;
import com.autosphere.pages.ProductPage;

public class ProductTest extends BaseTest{
	
	@BeforeMethod
	public void loginpage() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName("standard_user");
		loginpage.enterPassword("secret_sauce");
		loginpage.clickLoginButton();
		
	}
	
	@Test
	public void addCartBackpack() {
		ProductPage productpage = new ProductPage(driver);
		String discription =productpage.getBackpackDiscription();
		System.out.println(discription);
		productpage.clickbackPackAddCart();
		
		Assert.assertEquals(productpage.getCartCount(), "1");
	}
	

}
