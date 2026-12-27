package com.autosphere.api;

import static io.restassured.RestAssured.given;

import com.autosphere.api.pojo.UserRequest;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

/**
 * Shared REST Assured setup for the automationexercise API suite.
 *
 * <p>One reusable {@link RequestSpecification} (base URI + form content
 * type) so individual tests only declare parameters and assertions. The
 * account helpers are {@code public static} utilities because the hybrid
 * UI test lives in the {@code tests} package and reuses them without
 * extending this class (it extends BaseTest for its browser lifecycle).</p>
 *
 * <p>Every account created through these helpers uses a unique email and
 * is deleted again by the owning test class — the demo API is shared
 * public infrastructure, so tests must clean up after themselves.</p>
 */
public class BaseApiTest {

    public static final String BASE_URI = "https://automationexercise.com/api";
    public static final String DEFAULT_PASSWORD = "Password123!";

    protected static final RequestSpecification SPEC = new RequestSpecBuilder()
            .setBaseUri(BASE_URI)
            .setContentType(ContentType.URLENC)
            .addHeader("User-Agent", "AutoSphereQA-API-Tests/1.0 (REST Assured)")
            .build();

    /** Unique email per run so parallel/repeated runs never collide. */
    public static String uniqueEmail(String prefix) {
        return prefix + System.nanoTime() + "@testmail.com";
    }

    /** A fully-populated valid user; the API rejects partial payloads. */
    public static UserRequest sampleUser(String email) {
        UserRequest user = new UserRequest();
        user.setName("Api User");
        user.setEmail(email);
        user.setPassword(DEFAULT_PASSWORD);
        user.setTitle("Mr");
        user.setBirthDate("10");
        user.setBirthMonth("05");
        user.setBirthYear("1990");
        user.setFirstName("Api");
        user.setLastName("User");
        user.setCompany("AutoSphereQA");
        user.setAddress1("1 Test Street");
        user.setAddress2("");
        user.setCountry("United States");
        user.setZipcode("12345");
        user.setState("TestState");
        user.setCity("TestCity");
        user.setMobileNumber("9876543210");
        return user;
    }

    public static Response createAccount(UserRequest user) {
        return given().spec(SPEC).formParams(user.toFormParams())
                .when().post("/createAccount");
    }

    public static Response verifyLogin(String email, String password) {
        return given().spec(SPEC)
                .formParam("email", email)
                .formParam("password", password)
                .when().post("/verifyLogin");
    }

    public static Response deleteAccount(String email, String password) {
        return given().spec(SPEC)
                .formParam("email", email)
                .formParam("password", password)
                .when().delete("/deleteAccount");
    }
}
