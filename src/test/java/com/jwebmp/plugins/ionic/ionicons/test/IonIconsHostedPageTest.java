package com.jwebmp.plugins.ionic.ionicons.test;

import com.jwebmp.plugins.ionic.ionicons.*;

import com.guicedee.client.IGuiceContext;
import com.guicedee.guicedinjection.GuiceApplication;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises the plugin through the real application entry point: {@link GuiceApplication} boots Guiced discovery and
 * the JWebMP Vert.x connector, which hosts the annotated pages; the tests fetch them over loopback HTTP.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class IonIconsHostedPageTest {
    private int port;
    private HttpClient client;

    @BeforeAll
    void startApplication() throws IOException {
        try (ServerSocket free = new ServerSocket(0)) {
            port = free.getLocalPort();
        }
        System.setProperty("HTTP_PORT", Integer.toString(port));
        client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        GuiceApplication.run(IonIconsFixtureApplication.class);
    }

    @AfterAll
    void stopApplication() {
        client.close();
        IGuiceContext.instance().destroy();
        System.clearProperty("HTTP_PORT");
    }

    private HttpResponse<String> get(String path) throws Exception {
        return client.send(
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                        .timeout(Duration.ofSeconds(20))
                        .GET()
                        .build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void hostedPageReferencesTheRuntimeAndRendersTheIcons() throws Exception {
        HttpResponse<String> response = get("/ionicons");

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("content-type").orElse("").startsWith("text/html"));
        String html = response.body();
        assertTrue(html.contains("<script src=\"" + IonIconsPageConfigurator.getBasePath()
                        + "ionicons.esm.js\" type=\"module\"></script>"),
                () -> html);
        assertTrue(html.contains("<ion-icon name=\"heart\"></ion-icon>"), () -> html);
        assertTrue(html.contains("<ion-icon name=\"home-outline\" size=\"large\"></ion-icon>"), () -> html);
        assertTrue(html.contains("<ion-icon name=\"logo-github\"></ion-icon>"), () -> html);
        assertEquals(1, html.split("ionicons.esm.js", -1).length - 1, "runtime must be referenced once");
        assertFalse(html.contains("ionicons.min.css"), "Ionicons 8 has no stylesheet");
    }

    @Test
    void anIconThatWasNeverAssignedIsNotRenderedAsANamelessIcon() throws Exception {
        // The core renderer isolates a component that fails to render (logged at SEVERE) and keeps serving the page.
        HttpResponse<String> response = get("/ionicons-missing-icon");

        assertEquals(200, response.statusCode());
        assertFalse(response.body().contains("<ion-icon"), () -> response.body());
        assertTrue(response.body().contains("<title>Ionicons missing icon</title>"), () -> response.body());
    }

    @Test
    void anUnknownRouteIsNotServed() throws Exception {
        assertEquals(404, get("/ionicons-unknown").statusCode());
    }
}
