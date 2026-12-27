package com.autosphere.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

/**
 * verifyLogin endpoint: happy path, wrong password and missing parameter.
 * The test user is created through the API itself in setup and deleted in
 * teardown, so the class is independent of execution order and leaves no
 * residue on the shared demo API.
 *
 * <p>This API answers HTTP 200 for almost everything and carries the real
 * outcome in the body's {@code response_code} field (observed in CI), so
 * assertions check HTTP 200 plus {@code response_code}.</p>
 */
public class LoginApiTest extends BaseApiTest {

    private String email;

    @BeforeClass
    public void createTestUser() {
        email = uniqueEmail("apilogin");
        // The demo API answers HTTP 200 with response_code 201 in the body.
        createAccount(sampleUser(email))
                .then()
                .statusCode(200)
                .body("response_code", equalTo(201))
                .body("message", containsString("User created!"));
    }

    @AfterClass(alwaysRun = true)
    public void deleteTestUser() {
        if (email != null) {
            deleteAccount(email, DEFAULT_PASSWORD);
        }
    }

    @Test
    public void verifyLoginWithValidCredentialsReturns200() {
        verifyLogin(email, DEFAULT_PASSWORD)
                .then()
                .statusCode(200)
                .body("response_code", equalTo(200))
                .body("message", containsString("User exists!"));
    }

    @Test
    public void verifyLoginWithWrongPasswordReturns404() {
        verifyLogin(email, "wrong-password")
                .then()
                .statusCode(200)
                .body("response_code", equalTo(404))
                .body("message", containsString("User not found!"));
    }

    @Test
    public void verifyLoginMissingPasswordReturns400() {
        given().spec(SPEC)
                .formParam("email", email)
                .when().post("/verifyLogin")
                .then()
                .statusCode(200)
                .body("response_code", equalTo(400))
                .body("message", containsString("Bad request"));
    }
}
