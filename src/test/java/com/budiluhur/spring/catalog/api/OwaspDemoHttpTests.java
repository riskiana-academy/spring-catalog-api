package com.budiluhur.spring.catalog.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=")
@ActiveProfiles("owasp-demo")
class OwaspDemoHttpTests {
    @LocalServerPort
    private int port;
    private final HttpClient client = HttpClient.newHttpClient();

    @Test
    void liveHttpDemonstratesBothVulnerabilitiesAndFixes() throws Exception {
        HttpRequest login = HttpRequest.newBuilder(uri("/api/auth/demo-login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"username\":\"alice\",\"password\":\"alice123\"}"))
                .build();
        HttpResponse<String> loginResponse = client.send(login, HttpResponse.BodyHandlers.ofString());
        assertThat(loginResponse.statusCode()).isEqualTo(200);
        String token = new ObjectMapper().readTree(loginResponse.body()).get("token").asText();

        assertThat(get("/api/demo/orders/vulnerable/102", token).statusCode()).isEqualTo(200);
        assertThat(get("/api/demo/orders/fixed/102", token).statusCode()).isEqualTo(403);
        String payload = URLEncoder.encode("' OR '1'='1", StandardCharsets.UTF_8);
        HttpResponse<String> unsafe = get("/api/demo/search/vulnerable?name=" + payload, token);
        HttpResponse<String> safe = get("/api/demo/search/fixed?name=" + payload, token);
        assertThat(unsafe.statusCode()).isEqualTo(200);
        assertThat(new ObjectMapper().readTree(unsafe.body()).size()).isEqualTo(2);
        assertThat(safe.statusCode()).isEqualTo(200);
        assertThat(new ObjectMapper().readTree(safe.body()).size()).isZero();
    }

    private HttpResponse<String> get(String path, String token) throws Exception {
        HttpRequest request = HttpRequest.newBuilder(uri(path))
                .header("Authorization", "Bearer " + token).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private URI uri(String path) {
        return URI.create("http://127.0.0.1:" + port + path);
    }
}
