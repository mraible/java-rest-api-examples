package com.example.rest;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Points the JWT provider at the Keycloak test container instead of Auth0.
 * It must run before Helidon's server extension, which builds the global config from system properties and application.yaml.
 */
class KeycloakExtension implements BeforeAllCallback {

    static final String JWKS_URI = "security.providers.0.jwt.atn-token.jwk.resource.uri";

    @Override
    public void beforeAll(ExtensionContext context) {
        System.setProperty(JWKS_URI, Keycloak.jwksUri());
    }
}
