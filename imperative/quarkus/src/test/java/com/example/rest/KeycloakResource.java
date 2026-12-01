package com.example.rest;

import java.util.Map;

import io.quarkus.test.common.QuarkusTestResourceLifecycleManager;

/**
 * Points the app at the Keycloak test container instead of Auth0.
 */
public class KeycloakResource implements QuarkusTestResourceLifecycleManager {

    @Override
    public Map<String, String> start() {
        return Map.of(
            "mp.jwt.verify.issuer", Keycloak.issuer(),
            "mp.jwt.verify.publickey.location", Keycloak.jwksUri()
        );
    }

    @Override
    public void stop() {
        // Testcontainers removes the container when the test JVM exits.
    }
}
