package com.autosphere.api;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.emptyString;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.not;

import org.testng.annotations.Test;

/**
 * Read-only catalogue endpoints: product list, brand list and search.
 * These need no account, so they double as the API smoke tests — if the
 * demo API is down, these fail first and fastest.
 */
public class ProductsApiTest extends BaseApiTest {

    @Test
    public void productsListReturnsProducts() {
        given().spec(SPEC)
                .when().post("/productsList")
                .then()
                .statusCode(200)
                .body("products.size()", greaterThan(0))
                .body("products[0].name", not(emptyString()));
    }

    @Test
    public void brandsListReturnsBrands() {
        given().spec(SPEC)
                .when().post("/brandsList")
                .then()
                .statusCode(200)
                .body("brands.size()", greaterThan(0))
                .body("brands[0].brand", not(emptyString()));
    }

    @Test
    public void searchProductReturnsMatchesForKnownTerm() {
        given().spec(SPEC)
                .formParam("search_term", "top")
                .when().post("/searchProduct")
                .then()
                .statusCode(200)
                .body("searched_products.size()", greaterThan(0));
    }

    @Test
    public void searchUnknownTermStillReturns200() {
        given().spec(SPEC)
                .formParam("search_term", "zzz-no-such-product-123")
                .when().post("/searchProduct")
                .then()
                .statusCode(200);
    }
}
