package com.example.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.helidon.microprofile.testing.junit5.HelidonTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.Response;
import org.junit.jupiter.api.Test;

@HelidonTest
class HelloResourceTest {

    @Inject
    WebTarget target;

    @Test
    void helloWithoutTokenIsUnauthorized() {
        try (Response response = target.path("/hello").request().get()) {
            assertEquals(401, response.getStatus());
        }
    }

    @Test
    void helloWithTokenReturnsGreeting() {
        try (Response response = target.path("/hello").request()
                .header("Authorization", "Bearer " + Keycloak.accessToken())
                .get()) {
            String body = response.readEntity(String.class);
            assertEquals(200, response.getStatus(), body);
            assertTrue(body.startsWith("Hello, "), body);
        }
    }
}
