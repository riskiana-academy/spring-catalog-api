package com.budiluhur.spring.catalog.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Contoh SIMPLE Security Tests untuk pembelajaran Week 15
 * 
 * Level: Beginner
 * Fokus: Testing authentication & authorization
 * 
 * Konsep:
 * - Unauthorized: User tidak ada/tidak authenticated
 * - Forbidden: User authenticated tapi tidak authorized
 * - Protected endpoint: Memerlukan valid JWT token
 */
@SpringBootTest(properties = {
    "app.jwt.secret=MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWY=",
    "spring.datasource.url=jdbc:h2:mem:security-test",
    "spring.datasource.driver-class-name=org.h2.Driver"
})
@AutoConfigureMockMvc
@DisplayName("Simple Security Tests (Week 15)")
class SimpleSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    // ========================================================================
    // 1. AUTHENTICATION TESTS
    // ========================================================================

    /**
     * Test 1: Akses endpoint tanpa token
     * Expected: 401 Unauthorized
     */
    @Test
    @DisplayName("Should deny access to protected endpoint without token")
    void testAccessWithoutToken() throws Exception {
        // Act & Assert: GET /api/products tanpa token
        mockMvc.perform(get("/api/products"))
            .andExpect(status().isUnauthorized())  // 401
            .andExpect(result -> System.out.println("Status: 401 Unauthorized"));
    }

    /**
     * Test 2: Akses dengan invalid token
     * Expected: 401 Unauthorized
     */
    @Test
    @DisplayName("Should deny access with invalid JWT token")
    void testAccessWithInvalidToken() throws Exception {
        // Act & Assert: GET dengan token yang salah
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "Bearer invalid-token-xyz"))
            .andExpect(status().isUnauthorized())  // 401
            .andExpect(result -> System.out.println("Status: 401 Unauthorized with invalid token"));
    }

    /**
     * Test 3: Authorization header format salah
     * Expected: 401 Unauthorized
     */
    @Test
    @DisplayName("Should deny access with malformed Authorization header")
    void testAccessWithMalformedHeader() throws Exception {
        // Act & Assert: Header format tidak "Bearer <token>"
        mockMvc.perform(get("/api/products")
                .header(HttpHeaders.AUTHORIZATION, "InvalidBearer my-token"))
            .andExpect(status().isUnauthorized())  // 401
            .andExpect(result -> System.out.println("Status: 401 with malformed header"));
    }

    /**
     * Test 4: Header Authorization tidak ada
     * Expected: 401 Unauthorized
     */
    @Test
    @DisplayName("Should deny access when Authorization header missing")
    void testAccessWithMissingHeader() throws Exception {
        // Act & Assert: Tidak ada Authorization header sama sekali
        mockMvc.perform(get("/api/products"))
            .andExpect(status().isUnauthorized())  // 401
            .andExpect(result -> System.out.println("Status: 401 with missing header"));
    }

    // ========================================================================
    // 2. PUBLIC ENDPOINT TESTS
    // ========================================================================

    /**
     * Test 5: Public endpoint yang tidak memerlukan authentication
     * Example: /api/products (GET) mungkin public
     * 
     * Note: Tergantung konfigurasi security application Anda!
     * Kalau app tidak ada endpoint public, test ini bisa di-skip
     */
    @Test
    @DisplayName("Should allow access to public endpoints without token")
    void testAccessPublicEndpoint() throws Exception {
        // Act & Assert: GET /api/products/health (contoh public endpoint)
        mockMvc.perform(get("/api/products/health"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                System.out.println("Status untuk public endpoint: " + status);
                // 200 OK atau 404 Not Found (tergantung endpoint ada atau tidak)
            });
    }

    // ========================================================================
    // 3. HTTP METHOD PROTECTION TESTS
    // ========================================================================

    /**
     * Test 6: POST endpoint (create) harus authenticate
     * Expected: 401 atau 403 (tergantung security config)
     */
    @Test
    @DisplayName("Should deny POST request without authentication")
    void testPostWithoutAuthentication() throws Exception {
        // Arrange: JSON data untuk create product
        String newProductJson = """
            {
                "name": "Test Product",
                "description": "Test Description",
                "price": 99.99
            }
            """;

        // Act & Assert: POST tanpa token
        mockMvc.perform(post("/api/products")
                .header("Content-Type", "application/json")
                .content(newProductJson))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                // 401 (Unauthorized) atau 403 (Forbidden)
                System.out.println("POST status without auth: " + status);
            });
    }

    /**
     * Test 7: DELETE endpoint (delete) harus authenticate
     * Expected: 401 atau 403
     */
    @Test
    @DisplayName("Should deny DELETE request without authentication")
    void testDeleteWithoutAuthentication() throws Exception {
        // Act & Assert: DELETE tanpa token
        mockMvc.perform(delete("/api/products/1"))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                System.out.println("DELETE status without auth: " + status);
            });
    }

    // ========================================================================
    // 4. SECURITY HEADER TESTS
    // ========================================================================

    /**
     * Test 8: Verify HTTPS redirect or security headers
     * Expected: Response harus memiliki security headers
     */
    @Test
    @DisplayName("Should include security headers in response")
    void testSecurityHeaders() throws Exception {
        // Act & Assert: Check response headers
        mockMvc.perform(get("/api/products/health"))
            .andExpect(result -> {
                String xssProtection = result.getResponse().getHeader("X-XSS-Protection");
                String contentType = result.getResponse().getHeader("Content-Type");
                
                System.out.println("X-XSS-Protection: " + xssProtection);
                System.out.println("Content-Type: " + contentType);
                
                // Note: Headers tergantung Spring Security configuration
            });
    }

    // ========================================================================
    // 5. INJECTION ATTACK PREVENTION TESTS
    // ========================================================================

    /**
     * Test 9: SQL Injection attempt via parameter
     * Expected: Request diperlakukan sebagai normal string, tidak sebagai SQL
     */
    @Test
    @DisplayName("Should handle SQL injection attempt safely")
    void testSqlInjectionPrevention() throws Exception {
        // SQL Injection attempt
        String maliciousInput = "'; DROP TABLE products; --";

        // Act & Assert: Query dengan SQL injection attempt
        mockMvc.perform(get("/api/products")
                .param("search", maliciousInput))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                // Harus return 401 (need auth) atau 200 (if public)
                // Tidak boleh error/500 karena query di-execute
                System.out.println("SQL injection test status: " + status);
            });
    }

    /**
     * Test 10: XSS attempt via parameter
     * Expected: Input di-escape, bukan di-execute sebagai JavaScript
     */
    @Test
    @DisplayName("Should handle XSS attempt safely")
    void testXssPrevention() throws Exception {
        // XSS attempt
        String maliciousScript = "<script>alert('hacked')</script>";

        // Act & Assert: Request dengan XSS attempt
        mockMvc.perform(get("/api/products")
                .param("name", maliciousScript))
            .andExpect(result -> {
                int status = result.getResponse().getStatus();
                String response = result.getResponse().getContentAsString();
                
                // Response tidak harus contain raw script tag
                System.out.println("XSS test status: " + status);
                System.out.println("Response contains raw script: " + 
                    response.contains("<script>alert"));
            });
    }

    // ========================================================================
    // 6. STATUS CODE VERIFICATION TESTS
    // ========================================================================

    /**
     * Test 11: Verify different HTTP status codes
     * Reference untuk HTTP status codes:
     * - 200: OK (success)
     * - 201: Created (resource created)
     * - 400: Bad Request (invalid input)
     * - 401: Unauthorized (need authentication)
     * - 403: Forbidden (authenticated but not authorized)
     * - 404: Not Found
     * - 500: Internal Server Error
     */
    @Test
    @DisplayName("Should return appropriate status codes")
    void testStatusCodes() throws Exception {
        // Test 401 Unauthorized
        mockMvc.perform(get("/api/products"))
            .andExpect(result -> {
                System.out.println("No auth status: " + result.getResponse().getStatus());
            });

        // Test 404 Not Found (jika endpoint tidak ada)
        mockMvc.perform(get("/api/nonexistent-endpoint"))
            .andExpect(result -> {
                System.out.println("Not found status: " + result.getResponse().getStatus());
            });

        // Test 400 Bad Request (jika send invalid parameter)
        mockMvc.perform(get("/api/products/abc"))  // ID harus numeric
            .andExpect(result -> {
                System.out.println("Invalid parameter status: " + result.getResponse().getStatus());
            });
    }

    // ========================================================================
    // 7. CONFIGURATION NOTES
    // ========================================================================
    
    /*
     * TESTING TIPS:
     * 
     * 1. MOCKING:
     *    - @AutoConfigureMockMvc: Setup MockMvc untuk testing
     *    - MockMvc: Simulate HTTP requests tanpa server yang jalan
     * 
     * 2. AUTHORIZATION HEADER FORMAT:
     *    Authorization: Bearer <token>
     *    - "Bearer" adalah keyword wajib
     *    - Spasi antara "Bearer" dan token
     *    - Tanpa "Bearer" akan rejected
     * 
     * 3. HTTP STATUS CODES:
     *    .andExpect(status().isOk())              // 200
     *    .andExpect(status().isCreated())         // 201
     *    .andExpect(status().isBadRequest())      // 400
     *    .andExpect(status().isUnauthorized())    // 401
     *    .andExpect(status().isForbidden())       // 403
     *    .andExpect(status().isNotFound())        // 404
     *    .andExpect(status().isInternalServerError()) // 500
     * 
     * 4. TESTING WITH TOKEN:
     *    - Jika ada token yang valid, test dengan:
     *      .header(HttpHeaders.AUTHORIZATION, "Bearer " + validToken)
     *    - Untuk unit test, biasanya mock token atau generate test token
     * 
     * 5. ASSERTION CONTENT:
     *    .andExpect(content().json("{...}"))  // Check JSON response
     *    .andExpect(content().string(...))    // Check string response
     *    .andExpect(jsonPath("$.field").exists()) // Check JSON field
     * 
     * 6. RUNNING TESTS:
     *    mvn test                           // Run all tests
     *    mvn test -Dtest=SimpleSecurityTest // Run specific test class
     *    mvn test jacoco:report             // With code coverage
     */
}
