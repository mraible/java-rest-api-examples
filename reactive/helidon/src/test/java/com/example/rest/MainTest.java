package com.example.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import io.helidon.webserver.WebServerConfig;
import io.helidon.webserver.testing.junit5.ServerTest;
import io.helidon.webserver.testing.junit5.SetUpServer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(KeycloakExtension.class)
@ServerTest
class MainTest {

    private final URI uri;

    MainTest(URI uri) {
        this.uri = uri;
    }

    @SetUpServer
    static void server(WebServerConfig.Builder server) {
        Main.setup(server);
    }

    @Test
    void helloWithoutTokenIsUnauthorized() throws Exception {
        assertEquals(401, get(null).statusCode());
    }

    @Test
    void helloWithTokenReturnsGreeting() throws Exception {
        HttpResponse<String> response = get(Keycloak.accessToken());
        assertEquals(200, response.statusCode(), response.body());
        assertTrue(response.body().startsWith("Hello, "), response.body());
    }

    private HttpResponse<String> get(String token) throws Exception {
        HttpRequest.Builder request = HttpRequest.newBuilder(uri.resolve("/hello"));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
