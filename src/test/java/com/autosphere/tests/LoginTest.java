package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.LoginPage;
import com.autosphere.utils.ConfigReader;

public class LoginTest extends BaseTest {

	@Test
	public void validLogin() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName(ConfigReader.getUsername());
		loginpage.enterPassword(ConfigReader.getPassword());
		loginpage.clickLoginButton();

		Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
				"Expected the inventory page after a valid login, but was: " + driver.getCurrentUrl());
	}

	@Test
	public void invalidLogin() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName("Abdc");
		loginpage.enterPassword("dfghj");
		loginpage.clickLoginButton();

		String actualError = loginpage.errorMsg();
		Assert.assertEquals(actualError,
				"Epic sadface: Username and password do not match any user in this service");
		Assert.assertFalse(driver.getCurrentUrl().contains("inventory.html"),
				"User must stay on the login page after a failed login");
	}

}
