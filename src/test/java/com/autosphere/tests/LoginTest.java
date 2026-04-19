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
		
	}
	
	@Test
	public void invalidLogin() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName("Abdc");
		loginpage.enterPassword("dfghj");
		loginpage.clickLoginButton();
		
		String actualError = loginpage.errorMsg();
		//System.out.println(actualError);
		Assert.assertEquals(actualError, "Epic sadface: Username and password do not match any user in this service");
		
	}
	
	

}
