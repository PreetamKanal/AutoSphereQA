package com.autosphere.tests;

import org.testng.Assert;
import org.testng.annotations.Test;

import com.autosphere.base.BaseTest;
import com.autosphere.pages.LoginPage;

/**
 * Sanity check: the application under test is reachable and shows its login
 * page. If this fails, every other test result is meaningless.
 */
public class SmokeTest extends BaseTest {

	@Test
	public void verifyLoginPageIsDisplayed() {
		Assert.assertTrue(new LoginPage(driver).isLoginButtonDisplayed(),
				"Login button should be visible on the start URL");
		Assert.assertTrue(driver.getTitle().contains("Swag Labs"),
				"Page title should contain 'Swag Labs' but was: " + driver.getTitle());
	}

}
