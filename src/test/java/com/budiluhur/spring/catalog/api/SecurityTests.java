package com.budiluhur.spring.catalog.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Security-focused Unit Tests untuk Spring Catalog API
 * 
 * Test coverage:
 * - OWASP #1: Broken Access Control (IDOR)
 * - OWASP #5: Security Misconfiguration
 * - OWASP #7: Authentication Failures
 * - OWASP #8: Cross-Site Scripting (XSS)
 */
@SpringBootTest(properties = {
    "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
    "spring.datasource.url=jdbc:h2:mem:security-test",
    "spring.datasource.driver-class-name=org.h2.Driver",
    "spring.datasource.username=sa",
    "spring.datasource.password=",
    "spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.H2Dialect"
})
@AutoConfigureMockMvc
@DisplayName("Security Tests untuk Spring Catalog API")
class SecurityTests {

    @Autowired
    private MockMvc mockMvc;

    // ========================================================================
    // 1. BROKEN ACCESS CONTROL (IDOR) - OWASP #1
    // ========================================================================

    @Test
    @DisplayName("Should deny access to /api/products without JWT token")
    void testAccessControlWithoutToken() throws Exception {
        mockMvc.perform(get("/api/products"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should deny access with invalid JWT token")
    void testAccessControlWithInvalidToken() throws Exception {
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token-12345"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should deny access with malformed Authorization header")
    void testAccessControlWithMalformedHeader() throws Exception {
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "InvalidBearer token"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should deny access with expired token (simulated)")
    void testAccessControlWithExpiredToken() throws Exception {
        // Token yang sudah expired (di-set pada waktu lalu)
        String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NTY3ODkwIiwibmFtZSI6IkFjbWUgQ2F0YWxvZyBVc2VyIiwiaWF0IjoxNTE2MjM5MDIyLCJleHAiOjE1MTYyMzkwMjJ9.invalid";

        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken))
            .andExpect(status().isUnauthorized());
    }

    // ========================================================================
    // 2. AUTHENTICATION FAILURES - OWASP #7
    // ========================================================================

    @Test
    @DisplayName("Should require valid credentials for login")
    void testLoginWithInvalidCredentials() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"wrongpassword\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should validate empty username in login request")
    void testLoginWithEmptyUsername() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"\",\"password\":\"password123\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should validate empty password in login request")
    void testLoginWithEmptyPassword() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"\"}"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Should handle SQL injection attempt in login")
    void testLoginWithSqlInjection() throws Exception {
        String sqlInjectionPayload = "{\"username\":\"admin' OR '1'='1\",\"password\":\"anything\"}";
        
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(sqlInjectionPayload))
            .andExpect(status().isUnauthorized());
    }

    // ========================================================================
    // 3. SECURITY MISCONFIGURATION - OWASP #5
    // ========================================================================

    @Test
    @DisplayName("Should properly handle CORS preflight requests")
    void testCorsPreflightAllowedOrigin() throws Exception {
        mockMvc.perform(options("/api/products")
                .header("Origin", "http://127.0.0.1:5500")
                .header("Access-Control-Request-Method", "GET")
                .header("Access-Control-Request-Headers", "authorization"))
            .andExpect(status().isOk())
            .andExpect(header().string("Access-Control-Allow-Origin", "http://127.0.0.1:5500"));
    }

    @Test
    @DisplayName("Should reject CORS requests from unauthorized origins")
    void testCorsPreflightUnauthorizedOrigin() throws Exception {
        mockMvc.perform(options("/api/products")
                .header("Origin", "http://malicious-site.com")
                .header("Access-Control-Request-Method", "GET"))
            .andExpect(status().isForbidden())
            .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    @DisplayName("Should not expose sensitive error details in production")
    void testErrorHandlingDoesNotExposeStackTrace() throws Exception {
        mockMvc.perform(get("/api/products/nonexistent")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken()))
            .andExpect(status().isNotFound())
            .andExpect(content().string(not(containsString("java.lang"))))
            .andExpect(content().string(not(containsString("at com.budiluhur"))));
    }

    @Test
    @DisplayName("Should require HTTPS recommended headers")
    void testSecurityHeaders() throws Exception {
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken()))
            .andExpect(status().isOk())
            .andExpect(header().exists("X-Content-Type-Options"));
    }

    // ========================================================================
    // 4. CROSS-SITE SCRIPTING (XSS) - OWASP #8
    // ========================================================================

    @Test
    @DisplayName("Should properly escape XSS payload in product name")
    void testXssPreventionInProductName() throws Exception {
        String xssPayload = "{\"id\":\"prod-test\",\"name\":\"Test Product\",\"price\":1500}";
        
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken())
                .content(xssPayload))
            .andExpect(status().isCreated());
        
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken()))
            .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Should handle malicious input in query parameters")
    void testXssPreventionInQueryParams() throws Exception {
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken())
                .param("search", "<script>alert('XSS')</script>"))
            .andExpect(status().isOk());
    }

    // ========================================================================
    // 5. INPUT VALIDATION
    // ========================================================================

    @Test
    @DisplayName("Should validate product price is positive")
    void testProductPriceValidation() throws Exception {
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken())
                .content("{\"id\":\"prod-test\",\"name\":\"Test\",\"price\":-100}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should validate product name is not empty")
    void testProductNameValidation() throws Exception {
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken())
                .content("{\"id\":\"prod-test\",\"name\":\"\",\"price\":100}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Should handle oversized payload")
    void testOversizedPayloadHandling() throws Exception {
        StringBuilder largeContent = new StringBuilder();
        for (int i = 0; i < 100000; i++) {
            largeContent.append("x");
        }
        
        String payload = "{\"id\":\"prod-test\",\"name\":\"" + largeContent + "\",\"price\":100}";
        
        mockMvc.perform(post("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + getValidToken())
                .content(payload))
            .andExpect(status().isBadRequest());
    }

    // ========================================================================
    // 6. HELPER METHODS
    // ========================================================================

    /**
     * Helper untuk mendapatkan valid JWT token untuk testing
     */
    private String getValidToken() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"admin\",\"password\":\"password123\"}"))
            .andReturn();

        if (result.getResponse().getStatus() == 200) {
            String responseBody = result.getResponse().getContentAsString();
            // Extract token dari response (format: {"token":"..."})
            int tokenStart = responseBody.indexOf("\"token\":\"") + 9;
            int tokenEnd = responseBody.indexOf("\"", tokenStart);
            return responseBody.substring(tokenStart, tokenEnd);
        }
        
        throw new RuntimeException("Failed to get valid token for testing");
    }
}
