package com.autosphere.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import com.autosphere.api.pojo.UserRequest;

/**
 * Account lifecycle over the API: create, read back, duplicate rejection
 * and delete. The lifecycle test is self-contained (creates and deletes
 * its own second user) so no test depends on another test having run.
 *
 * <p>This API answers HTTP 200 for almost everything and carries the real
 * outcome in the body's {@code response_code} field (observed in CI), so
 * assertions check HTTP 200 plus {@code response_code}.</p>
 */
public class AccountApiTest extends BaseApiTest {

    private String email;

    @BeforeClass
    public void createTestUser() {
        email = uniqueEmail("apiaccount");
        // The demo API answers HTTP 200 with response_code 201 in the body.
        createAccount(sampleUser(email))
                .then()
                .statusCode(200)
                .body("response_code", equalTo(201));
    }

    @AfterClass(alwaysRun = true)
    public void deleteTestUser() {
        if (email != null) {
            deleteAccount(email, DEFAULT_PASSWORD);
        }
    }

    @Test
    public void getUserDetailReturnsCreatedUser() {
        given().spec(SPEC)
                .formParam("email", email)
                .when().post("/getUserDetailByEmail")
                .then()
                .statusCode(200)
                .body("user[0].email", equalTo(email))
                .body("user[0].name", equalTo("Api User"));
    }

    @Test
    public void createAccountWithDuplicateEmailIsRejected() {
        createAccount(sampleUser(email))
                .then()
                .statusCode(200)
                .body("response_code", equalTo(400))
                .body("message", containsString("already exists"));
    }

    @Test
    public void createThenDeleteLifecycleRemovesTheUser() {
        UserRequest lifecycleUser = sampleUser(uniqueEmail("apilifecycle"));

        createAccount(lifecycleUser)
                .then()
                .statusCode(200)
                .body("response_code", equalTo(201))
                .body("message", containsString("User created!"));

        verifyLogin(lifecycleUser.getEmail(), lifecycleUser.getPassword())
                .then()
                .statusCode(200)
                .body("response_code", equalTo(200));

        deleteAccount(lifecycleUser.getEmail(), lifecycleUser.getPassword())
                .then()
                .statusCode(200)
                .body("response_code", equalTo(200))
                .body("message", containsString("Account deleted!"));

        verifyLogin(lifecycleUser.getEmail(), lifecycleUser.getPassword())
                .then()
                .statusCode(200)
                .body("response_code", equalTo(404));
    }
}
