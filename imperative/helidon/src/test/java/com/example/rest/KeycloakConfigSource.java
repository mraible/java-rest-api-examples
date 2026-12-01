package com.example.rest;

import java.util.Map;
import java.util.Set;

import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Points MicroProfile JWT at the Keycloak test container instead of Auth0.
 * Registered in META-INF/services so it only applies to tests.
 */
public class KeycloakConfigSource implements ConfigSource {

    private static final Set<String> KEYS = Set.of("mp.jwt.verify.issuer", "mp.jwt.verify.publickey.location");

    @Override
    public Map<String, String> getProperties() {
        return Map.of(
            "mp.jwt.verify.issuer", Keycloak.issuer(),
            "mp.jwt.verify.publickey.location", Keycloak.jwksUri()
        );
    }

    @Override
    public Set<String> getPropertyNames() {
        return KEYS;
    }

    @Override
    public String getValue(String propertyName) {
        return KEYS.contains(propertyName) ? getProperties().get(propertyName) : null;
    }

    @Override
    public String getName() {
        return "keycloak-test";
    }

    @Override
    public int getOrdinal() {
        return 1000;
    }
}
