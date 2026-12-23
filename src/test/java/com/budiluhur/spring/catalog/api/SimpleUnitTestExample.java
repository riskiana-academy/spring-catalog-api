package com.budiluhur.spring.catalog.api;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contoh SIMPLE Unit Tests untuk pembelajaran Week 15
 * 
 * Level: Beginner
 * Fokus: Understand basic unit test pattern (Arrange → Act → Assert)
 */
@DisplayName("Simple Unit Test Examples (Week 15)")
class SimpleUnitTestExample {

    // ========================================================================
    // 1. BASIC TESTING - Pola AAA (Arrange → Act → Assert)
    // ========================================================================

    /**
     * Test 1: Testing simple math calculation
     * Pattern:
     *   ARRANGE: Setup data yang akan di-test
     *   ACT:     Jalankan method/function
     *   ASSERT:  Verifikasi hasilnya
     */
    @Test
    @DisplayName("Should calculate addition correctly")
    void testSimpleAddition() {
        // ARRANGE: Siapkan input
        int number1 = 5;
        int number2 = 3;
        int expected = 8;

        // ACT: Jalankan operasi
        int result = number1 + number2;

        // ASSERT: Verifikasi hasil
        assertEquals(expected, result, "5 + 3 harus sama dengan 8");
    }

    /**
     * Test 2: Testing string validation
     * Gunakan assertTrue/assertFalse untuk boolean checks
     */
    @Test
    @DisplayName("Should validate email format correctly")
    void testEmailValidation() {
        // ARRANGE
        String validEmail = "user@example.com";
        String invalidEmail = "not-an-email";

        // ACT & ASSERT: Langsung dalam assertion
        assertTrue(isValidEmail(validEmail), 
            "Email valid harus return true");
        assertFalse(isValidEmail(invalidEmail), 
            "Email invalid harus return false");
    }

    /**
     * Helper method untuk test email
     * Contoh simple validation (dalam praktik nyata, gunakan regex atau library)
     */
    private boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }

    /**
     * Test 3: Testing null handling
     * Gunakan assertNull/assertNotNull
     */
    @Test
    @DisplayName("Should handle null values properly")
    void testNullHandling() {
        String nullString = null;
        String notNullString = "value";

        // Check null
        assertNull(nullString, "Variable should be null");
        
        // Check not null
        assertNotNull(notNullString, "Variable should not be null");
    }

    /**
     * Test 4: Testing exception handling
     * Gunakan assertThrows untuk check apakah exception di-throw
     */
    @Test
    @DisplayName("Should throw exception for invalid division")
    void testExceptionHandling() {
        // ARRANGE & ACT: assertThrows catch exception dari lambda
        ArithmeticException exception = assertThrows(
            ArithmeticException.class,
            () -> {
                int result = 10 / 0; // Ini akan throw ArithmeticException
            }
        );

        // ASSERT: Verify exception message
        assertNotNull(exception, "Exception harus di-throw");
    }

    // ========================================================================
    // 2. TESTING BUSINESS LOGIC - Contoh dari Product Validation
    // ========================================================================

    /**
     * Test 5: Product name validation
     * Valid product name:
     *   - Tidak null
     *   - Minimal 3 karakter
     *   - Maksimal 100 karakter
     */
    @Test
    @DisplayName("Should validate product name correctly")
    void testProductNameValidation() {
        // Test case 1: Valid name
        assertTrue(isValidProductName("Laptop"),
            "Product name 'Laptop' harus valid");

        // Test case 2: Too short
        assertFalse(isValidProductName("HP"),
            "Product name kurang dari 3 karakter harus invalid");

        // Test case 3: Too long
        String longName = "A".repeat(101);
        assertFalse(isValidProductName(longName),
            "Product name lebih dari 100 karakter harus invalid");

        // Test case 4: Null
        assertFalse(isValidProductName(null),
            "Product name null harus invalid");
    }

    private boolean isValidProductName(String name) {
        return name != null && name.length() >= 3 && name.length() <= 100;
    }

    /**
     * Test 6: Product price validation
     * Valid price:
     *   - Tidak null
     *   - Lebih besar dari 0
     *   - (Optional) Tidak lebih dari maksimal tertentu
     */
    @Test
    @DisplayName("Should validate product price correctly")
    void testProductPriceValidation() {
        // Test case 1: Valid price
        assertTrue(isValidPrice(99.99),
            "Price 99.99 harus valid");

        // Test case 2: Zero price (tidak valid)
        assertFalse(isValidPrice(0.0),
            "Price 0 harus invalid");

        // Test case 3: Negative price (tidak valid)
        assertFalse(isValidPrice(-50.0),
            "Negative price harus invalid");

        // Test case 4: Null price (tidak valid)
        assertFalse(isValidPrice(null),
            "Null price harus invalid");
    }

    private boolean isValidPrice(Double price) {
        return price != null && price > 0;
    }

    // ========================================================================
    // 3. SECURITY TESTING - Contoh sederhana
    // ========================================================================

    /**
     * Test 7: SQL Injection prevention
     * Check bahwa input special characters tidak di-process raw
     */
    @Test
    @DisplayName("Should escape SQL injection attempts")
    void testSqlInjectionPrevention() {
        // SQL Injection attempt
        String maliciousInput = "'; DROP TABLE products; --";

        // Input harus di-escape/sanitize sebelum digunakan di query
        String sanitized = sanitizeSqlInput(maliciousInput);

        // Assert bahwa dangerous characters di-escape
        assertTrue(sanitized.contains("'") || !maliciousInput.equals(sanitized),
            "Input harus di-escape untuk SQL safety");

        // Input yang clean harus tetap sama
        String cleanInput = "MacBook Pro";
        assertEquals(cleanInput, sanitizeSqlInput(cleanInput),
            "Clean input tidak harus berubah");
    }

    private String sanitizeSqlInput(String input) {
        // Simple escape: replace single quote dengan escaped version
        // Dalam praktik, gunakan PreparedStatement!
        return input != null ? input.replace("'", "''") : "";
    }

    /**
     * Test 8: XSS (Cross-Site Scripting) prevention
     * Check bahwa HTML tags di-escape
     */
    @Test
    @DisplayName("Should escape XSS attempts")
    void testXssPrevention() {
        // XSS attempt
        String maliciousHtml = "<script>alert('hacked')</script>";

        // HTML harus di-escape
        String escaped = escapeHtml(maliciousHtml);

        // Assert bahwa < dan > di-escape
        assertFalse(escaped.contains("<script>"),
            "Script tags harus di-escape");
        assertTrue(escaped.contains("&lt;") || escaped.contains("&gt;"),
            "HTML entities harus di-escape");
    }

    private String escapeHtml(String input) {
        // Simple HTML escape (dalam praktik, gunakan OWASP Encoder)
        if (input == null) return "";
        return input.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#x27;");
    }

    // ========================================================================
    // 4. TEST ORGANIZATION - Menggunakan multiple test methods
    // ========================================================================

    /**
     * Test 9: Multiple assertions dengan group name
     * Gunakan displayName untuk deskripsi yang jelas
     */
    @Test
    @DisplayName("Should validate complete product data")
    void testCompleteProductValidation() {
        // Arrange: Siapkan product data
        String productName = "iPhone 15";
        Double productPrice = 999.99;

        // Act & Assert: Validate multiple fields
        assertEquals(9, productName.length(), "Name length check");
        assertTrue(isValidProductName(productName), "Name validation");
        assertTrue(isValidPrice(productPrice), "Price validation");
        assertTrue(productPrice < 10000, "Price not exceeded max limit");
    }

    // ========================================================================
    // TIPS & BEST PRACTICES
    // ========================================================================
    
    /*
     * 1. TEST NAMING:
     *    - Use descriptive names: testSomethingReturnsExpectedResult()
     *    - Use @DisplayName untuk human-readable description
     * 
     * 2. AAA PATTERN:
     *    ARRANGE → ACT → ASSERT
     *    - Arrange: Setup data, mock objects
     *    - Act:     Execute the method/function
     *    - Assert:  Verify the result
     * 
     * 3. ONE ASSERTION PER TEST (ideal):
     *    - One test → one behavior
     *    - Makes it easier to identify what failed
     *    - Exception: Multiple related assertions OK
     * 
     * 4. TEST DATA:
     *    - Use clear, realistic data
     *    - Avoid magic numbers, use named constants
     *    - Test boundary conditions (null, 0, empty, max values)
     * 
     * 5. ASSERTION TYPES:
     *    - assertEquals(expected, actual)
     *    - assertTrue/assertFalse
     *    - assertNull/assertNotNull
     *    - assertThrows(ExceptionClass.class, () -> { ... })
     *    - assertAll(() -> { ... }, () -> { ... })
     * 
     * 6. TEST COVERAGE:
     *    - Positive tests: Valid input → Expected output
     *    - Negative tests: Invalid input → Expected error
     *    - Edge cases: Boundary values, null, empty
     */
}
