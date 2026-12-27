package com.autosphere.tests;

import static org.hamcrest.Matchers.equalTo;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.autosphere.api.BaseApiTest;
import com.autosphere.api.pojo.UserRequest;
import com.autosphere.base.BaseTest;
import com.autosphere.pages.AutomationExerciseLoginPage;

/**
 * Hybrid API+UI test: the user is created through the automationexercise
 * REST API, then the same credentials log in through the real browser UI.
 * This proves the API and UI agree on account state — the core SDET idea
 * that neither layer alone can demonstrate.
 *
 * <p>Extends BaseTest to reuse the browser lifecycle (headless support,
 * safe teardown, failure screenshots). BaseTest's per-method reset loads
 * SauceDemo first; this test then navigates to automationexercise, which
 * is harmless. The created account is deleted again after the test.</p>
 */
public class HybridLoginTest extends BaseTest {

	private UserRequest apiUser;

	@BeforeMethod
	public void createUserViaApi() {
		apiUser = BaseApiTest.sampleUser(BaseApiTest.uniqueEmail("hybrid"));
		int status = BaseApiTest.createAccount(apiUser).statusCode();
		Assert.assertEquals(status, 200,
				"Setup failed: API did not create the hybrid test user (HTTP " + status + ")");
		// This API answers HTTP 200 for almost everything and carries the
		// real outcome in the body's response_code (201 = created). Prove
		// creation behaviourally: the new credentials must verify with
		// response_code 200.
		BaseApiTest.verifyLogin(apiUser.getEmail(), apiUser.getPassword())
				.then()
				.statusCode(200)
				.body("response_code", equalTo(200));
	}

	@Test
	public void apiCreatedUserCanLoginThroughUi() {
		driver.get("https://automationexercise.com/login");

		AutomationExerciseLoginPage page = new AutomationExerciseLoginPage(driver);
		page.enterEmail(apiUser.getEmail());
		page.enterPassword(apiUser.getPassword());
		page.clickLoginButton();

		String headerText = page.loggedInAsText();
		Assert.assertTrue(headerText.contains(apiUser.getName()),
				"Expected the header to show the logged-in user '" + apiUser.getName()
						+ "', but was: " + headerText);
	}

	@AfterMethod(alwaysRun = true)
	public void deleteUserViaApi() {
		if (apiUser != null) {
			BaseApiTest.deleteAccount(apiUser.getEmail(), apiUser.getPassword());
		}
	}
}
