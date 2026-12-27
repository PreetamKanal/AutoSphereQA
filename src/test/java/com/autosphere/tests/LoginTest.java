package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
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
	public void problemUserCanLogin() {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName("problem_user");
		loginpage.enterPassword(ConfigReader.getPassword());
		loginpage.clickLoginButton();

		Assert.assertTrue(driver.getCurrentUrl().contains("inventory.html"),
				"problem_user should still reach the inventory page, but was: " + driver.getCurrentUrl());
	}

	/**
	 * Negative-login cases: wrong credentials, locked account, and empty
	 * fields. Each row becomes its own test invocation (the @BeforeMethod
	 * reset in BaseTest runs before every row, so rows stay independent).
	 */
	@DataProvider(name = "invalidLogins")
	public Object[][] invalidLogins() {
		return new Object[][] {
			{ "Abdc", "dfghj", "Username and password do not match any user" },
			{ "standard_user", "wrong_password", "Username and password do not match any user" },
			{ "locked_out_user", "secret_sauce", "Sorry, this user has been locked out." },
			{ "", "secret_sauce", "Username is required" },
			{ "standard_user", "", "Password is required" },
		};
	}

	@Test(dataProvider = "invalidLogins")
	public void invalidLoginDataDriven(String username, String password, String expectedError) {
		LoginPage loginpage = new LoginPage(driver);

		loginpage.enterUserName(username);
		loginpage.enterPassword(password);
		loginpage.clickLoginButton();

		String actualError = loginpage.errorMsg();
		Assert.assertTrue(actualError.contains(expectedError),
				"Expected an error containing '" + expectedError + "' for user '" + username
						+ "', but was: " + actualError);
		Assert.assertFalse(driver.getCurrentUrl().contains("inventory.html"),
				"User must stay on the login page after a failed login");
	}

}
