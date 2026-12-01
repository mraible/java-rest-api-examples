package com.example.rest;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.utility.MountableFile;

/**
 * Starts Keycloak once per test run with a realm that has a client for the client credentials grant,
 * so tests can call the API with a real signed access token.
 */
public final class Keycloak {

    private static final String REALM = "rest-api";
    private static final String CLIENT_ID = "rest-api-test";
    private static final String CLIENT_SECRET = "test-secret";
    private static final Pattern ACCESS_TOKEN = Pattern.compile("\"access_token\"\\s*:\\s*\"([^\"]+)\"");

    private static final GenericContainer<?> CONTAINER = new GenericContainer<>(image())
        .withCopyFileToContainer(MountableFile.forClasspathResource("keycloak-realm.json"), "/opt/keycloak/data/import/realm.json")
        .withCommand("start-dev", "--import-realm")
        .withExposedPorts(8080)
        .waitingFor(Wait.forHttp("/realms/" + REALM + "/.well-known/openid-configuration")
            .forPort(8080)
            .withStartupTimeout(Duration.ofMinutes(3)));

    static {
        CONTAINER.start();
    }

    private Keycloak() {
    }

    /**
     * Reads the Keycloak image from src/test/resources/keycloak/Dockerfile, which Dependabot keeps up to date.
     */
    private static String image() {
        try (InputStream dockerfile = Keycloak.class.getResourceAsStream("/keycloak/Dockerfile")) {
            if (dockerfile == null) {
                throw new IllegalStateException("Missing src/test/resources/keycloak/Dockerfile, which sets the Keycloak image");
            }
            return new String(dockerfile.readAllBytes(), StandardCharsets.UTF_8).lines()
                .map(String::strip)
                .filter(line -> line.startsWith("FROM "))
                .map(line -> line.substring("FROM ".length()).strip())
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("No FROM line in src/test/resources/keycloak/Dockerfile"));
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't read src/test/resources/keycloak/Dockerfile", e);
        }
    }

    public static String issuer() {
        return "http://" + CONTAINER.getHost() + ":" + CONTAINER.getMappedPort(8080) + "/realms/" + REALM;
    }

    public static String jwksUri() {
        return issuer() + "/protocol/openid-connect/certs";
    }

    public static String accessToken() {
        String form = "grant_type=client_credentials&client_id=" + CLIENT_ID + "&client_secret=" + CLIENT_SECRET;
        HttpRequest request = HttpRequest.newBuilder(URI.create(issuer() + "/protocol/openid-connect/token"))
            .header("Content-Type", "application/x-www-form-urlencoded")
            .POST(HttpRequest.BodyPublishers.ofString(form))
            .build();
        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            Matcher matcher = ACCESS_TOKEN.matcher(response.body());
            if (response.statusCode() != 200 || !matcher.find()) {
                throw new IllegalStateException("Keycloak didn't issue a token: " + response.statusCode() + " " + response.body());
            }
            return matcher.group(1);
        } catch (IOException e) {
            throw new IllegalStateException("Couldn't reach Keycloak at " + issuer(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while getting a token from Keycloak", e);
        }
    }
}
