package com.example.rest;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.startsWith;

import io.quarkus.test.common.WithTestResource;
import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

@QuarkusTest
@WithTestResource(KeycloakResource.class)
public class HelloResourceTest {

    @Test
    public void testHelloEndpoint() {
        given()
            .when().get("/hello")
            .then()
            .statusCode(401);
    }

    @Test
    public void testHelloEndpointWithToken() {
        given()
            .auth().oauth2(Keycloak.accessToken())
            .when().get("/hello")
            .then()
            .statusCode(200)
            .body(startsWith("Hello, "));
    }
}
