# 🚀 Week 15: Simple CI/CD Pipeline & Web Security Basics



---

## 📋 Daftar Isi

1. [Konsep Dasar Pipeline](#konsep-dasar-pipeline)
2. [Contoh Simple Pipeline](#contoh-simple-pipeline)
3. [Unit Testing Sederhana](#unit-testing-sederhana)
4. [Security Basics & OWASP](#security-basics--owasp)
5. [Praktik Terbaik (Best Practices)](#praktik-terbaik-best-practices)
6. [Checklist Pembelajaran](#checklist-pembelajaran)

---

## 🎯 Konsep Dasar Pipeline

### Apa itu CI/CD Pipeline?

**Definisi Sederhana:**  
Pipeline adalah **sistem otomasi** yang berjalan setiap kali Anda push code ke repository. Sistemnya secara otomatis:
- ✅ Compile code
- ✅ Jalankan tests
- ✅ Cek security
- ✅ Deploy (opsional)

### Analogi
```
Tanpa Pipeline:                 Dengan Pipeline:
❌ Compile manual               ✅ Otomatis saat push
❌ Test jalankan manual         ✅ Otomatis
❌ Cek error manual             ✅ Otomatis
❌ Deploy manual & risky        ✅ Otomatis & safe
⏱️ Lama & error-prone           ⏱️ Cepat & konsisten
```

### Tahapan Pipeline (4 Fase)

```
📝 Code Push
    ↓
1️⃣  BUILD    → Compile & package
    ↓
2️⃣  TEST     → Unit tests run
    ↓
3️⃣  SECURITY → Scan vulnerabilities
    ↓
4️⃣  DEPLOY   → Push ke server (optional)
```

---

## 📦 Contoh Simple Pipeline

### Pipeline YAML Sederhana (GitHub Actions)


```yaml
# File: .github/workflows/simple-pipeline.yml
name: Simple CI Pipeline

on:
  push:
    branches: [ main ]
  pull_request:
    branches: [ main ]

jobs:
  # ========== STEP 1: BUILD ==========
  build:
    name: Build Project
    runs-on: ubuntu-latest
    
    steps:
      - name: Checkout Code
        uses: actions/checkout@v4
      
      - name: Setup JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven
      
      - name: Build with Maven
        run: mvn clean package -DskipTests
      
      - name: Upload JAR
        uses: actions/upload-artifact@v4
        with:
          name: app-jar
          path: target/*.jar

  # ========== STEP 2: UNIT TEST ==========
  test:
    name: Run Unit Tests
    runs-on: ubuntu-latest
    needs: build
    
    steps:
      - name: Checkout Code
        uses: actions/checkout@v4
      
      - name: Setup JDK 21
        uses: actions/setup-java@v4
        with:
          java-version: '21'
          distribution: 'temurin'
          cache: maven
      
      - name: Run Tests
        run: mvn clean test
      
      - name: Upload Test Results
        if: always()
        uses: actions/upload-artifact@v4
        with:
          name: test-results
          path: target/surefire-reports/

  # ========== STEP 3: SECURITY CHECK ==========
  security:
    name: Security Scan
    runs-on: ubuntu-latest
    needs: build
    
    steps:
      - name: Checkout Code
        uses: actions/checkout@v4
      
      - name: Trivy Filesystem Scan
        uses: aquasecurity/trivy-action@master
        with:
          scan-type: 'fs'
          scan-ref: '.'
          format: 'table'
          severity: 'CRITICAL,HIGH'
```

### Penjelasan Pipeline

| Tahap | Fungsi | Tools |
|-------|--------|-------|
| **Build** | Compile code, download dependencies | Maven |
| **Test** | Jalankan automated unit tests | JUnit |
| **Security** | Scan vulnerabilities di dependencies | Trivy |

### Cara Melihat Pipeline Berjalan

1. Push code ke GitHub:
   ```bash
   git add .
   git commit -m "feat: add new feature"
   git push origin main
   ```

2. Buka GitHub → Actions tab
   - Lihat pipeline berjalan
   - Tunggu semua tahap selesai (5-10 menit)
   - Lihat hasil di console

---

## 📝 Unit Testing Sederhana

### Konsep Unit Test

**Unit Test** = test untuk **satu function/method** secara terisolasi.

### Contoh 1: Simple Math Test

```java
// File: src/test/java/com/budiluhur/MathUtilTest.java

package com.budiluhur;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MathUtilTest {
    
    @Test
    void testAddition() {
        // Arrange: Siapkan input
        int a = 5;
        int b = 3;
        
        // Act: Jalankan function
        int result = a + b;
        
        // Assert: Verifikasi hasil
        assertEquals(8, result);
    }
    
    @Test
    void testSubtraction() {
        assertEquals(2, 5 - 3);
    }
    
    @Test
    void testDivisionByZero() {
        // Test error handling
        assertThrows(ArithmeticException.class, () -> {
            int result = 5 / 0;
        });
    }
}
```

### Contoh 2: Testing Spring Controller

```java
// File: src/test/java/com/budiluhur/ProductControllerTest.java

package com.budiluhur;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ProductControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testGetAllProducts_ReturnsOk() throws Exception {
        mockMvc.perform(get("/api/products"))
            .andExpect(status().isOk());
    }
    
    @Test
    void testGetProductById_ReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/products/999"))
            .andExpect(status().isNotFound());
    }
}
```

### Contoh 3: Testing Security (Authentication)

```java
// File: src/test/java/com/budiluhur/SecurityTest.java

package com.budiluhur;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void testUnauthorizedAccess_ShouldReturn401() throws Exception {
        // Tanpa token, tidak boleh akses protected endpoint
        mockMvc.perform(get("/api/admin/users"))
            .andExpect(status().isUnauthorized());
    }
    
    @Test
    void testWithValidToken_ShouldReturn200() throws Exception {
        // Dengan valid token, boleh akses
        mockMvc.perform(get("/api/admin/users")
            .header("Authorization", "Bearer valid-jwt-token"))
            .andExpect(status().isOk());
    }
}
```

### Menjalankan Test Lokal

```bash
# Jalankan semua tests
mvn test

# Jalankan satu test class
mvn test -Dtest=ProductControllerTest

# Jalankan dengan coverage report
mvn test jacoco:report
# Buka: target/site/jacoco/index.html
```

---

## 🔒 Security Basics & OWASP

### Top 3 Web Vulnerabilities (OWASP Top 10)

#### 1️⃣ SQL Injection

**Apa itu?**  
Menyisipkan SQL code berbahaya melalui input untuk merusak/mencuri data.

**❌ WRONG - Vulnerable:**
```java
// JANGAN GUNAKAN! Rentan SQL Injection
String query = "SELECT * FROM users WHERE username = '" + username + "'";
```

**Contoh Serangan:**
```
Input: ' OR '1'='1
Query: SELECT * FROM users WHERE username = '' OR '1'='1'
Hasil: Return semua users! 🚨
```

**✅ CORRECT - Secure:**
```java
// Gunakan PreparedStatement (parameterized queries)
String query = "SELECT * FROM users WHERE username = ?";
PreparedStatement stmt = connection.prepareStatement(query);
stmt.setString(1, username);
ResultSet rs = stmt.executeQuery();
```

**Spring Data JPA:**
```java
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring otomatis use prepared statement
    User findByUsername(String username);
}
```

#### 2️⃣ Cross-Site Scripting (XSS)

**Apa itu?**  
Menyisipkan JavaScript code berbahaya di input, lalu dijalankan di browser user lain.

**❌ WRONG - Vulnerable:**
```java
// JANGAN! Direct render user input ke HTML
@PostMapping("/comment")
public String saveComment(@RequestParam String text) {
    // Jika user input: <script>alert('hacked')</script>
    // Script akan jalan di browser user lain!
    return "Comment saved: " + text;
}
```

**✅ CORRECT - Secure:**
```java
// Method 1: Use Spring Security & HTML escaping
@PostMapping("/comment")
public String saveComment(@RequestParam String text) {
    // Spring MVC otomatis escape HTML special chars
    model.addAttribute("comment", text);
    return "comment-view";  // Template akan auto-escape
}

// Method 2: Explicit HTML encoding
import org.springframework.security.web.util.UrlUtils;
import org.owasp.encoder.Encode;

public String safeComment(String userInput) {
    return Encode.forHtml(userInput);
    // <script> → &lt;script&gt;
}
```

#### 3️⃣ Broken Authentication

**Apa itu?**  
Implementasi authentication yang salah → attacker bisa bypass login.

**❌ WRONG - Vulnerable:**
```java
// JANGAN! Simpan password plain-text
@PostMapping("/register")
public void register(@RequestParam String username, @RequestParam String password) {
    User user = new User();
    user.setPassword(password); // ❌ Plain text password!
    userRepository.save(user);
}
```

**✅ CORRECT - Secure:**
```java
// Method 1: Use Spring Security Password Encoder
@Configuration
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

@PostMapping("/register")
public void register(@RequestParam String username, @RequestParam String password) {
    User user = new User();
    user.setPassword(passwordEncoder.encode(password)); // ✅ Encrypted!
    userRepository.save(user);
}

// Method 2: Use JWT for stateless auth
@PostMapping("/login")
public ResponseEntity<String> login(@RequestParam String username, 
                                     @RequestParam String password) {
    // Verify username & password
    if (isValidCredentials(username, password)) {
        String token = jwtProvider.generateToken(username);
        return ResponseEntity.ok(token);
    }
    return ResponseEntity.status(401).build();
}
```

### OWASP Top 10 (Versi 2024)

| Rank | Vulnerability | Risiko | Contoh |
|------|---|---|---|
| 1 | **Broken Access Control** | Akses resource tidak authorized | User biasa akses admin page |
| 2 | **Cryptographic Failures** | Encrypt/decrypt yang salah | Password stored plain-text |
| 3 | **Injection** | SQL/NoSQL/Command injection | SQL injection |
| 4 | **Insecure Design** | Design flaw sejak awal | Tidak ada rate limiting |
| 5 | **Security Misconfiguration** | Config security yang salah | Debug mode enabled production |
| 6 | **Vulnerable Components** | Library/dependency outdated | Old version Spring Boot |
| 7 | **Authentication Failure** | Broken auth implementation | Weak password policy |
| 8 | **Software & Data Integrity** | Insecure update mechanism | Download dari non-HTTPS |
| 9 | **Logging & Monitoring** | Tidak ada audit trail | Error tidak di-log |
| 10 | **SSRF** | Server-Side Request Forgery | Attacker akses internal resource |

---

## 🛡️ Best Practices

### 1. Input Validation

**Prinsip:** ✅ **Whitelist** (terima yang valid), ❌ Jangan **Blacklist** (tolak yang invalid)

```java
// ❌ WRONG - Blacklist (tidak lengkap)
public boolean isValidEmail(String email) {
    return !email.contains("<script>");
}

// ✅ CORRECT - Whitelist (pasti valid)
public boolean isValidEmail(String email) {
    String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Z|a-z]{2,}$";
    return email.matches(emailRegex);
}

// ✅ Spring Validation
@Entity
class User {
    @Email(message = "Email harus valid")
    private String email;
    
    @Pattern(regexp = "^[A-Za-z0-9]+$", message = "Username hanya alphanumeric")
    private String username;
    
    @Min(value = 8, message = "Password minimal 8 karakter")
    private String password;
}
```

### 2. Secure Communication (HTTPS)

```java
// application.properties
server.ssl.enabled=true
server.ssl.key-store=classpath:keystore.jks
server.ssl.key-store-password=${SSL_PASSWORD}

// HSTS Header (force HTTPS)
server.servlet.session.cookie.secure=true
server.servlet.session.cookie.http-only=true
```

### 3. Error Handling (Jangan expose detail)

```java
// ❌ WRONG - Expose detail
@ExceptionHandler(Exception.class)
public ResponseEntity<String> handleException(Exception e) {
    return ResponseEntity.status(500)
        .body("Error: " + e.getMessage()); // ❌ Hacker lihat detail
}

// ✅ CORRECT - Generic message
@ExceptionHandler(Exception.class)
public ResponseEntity<ErrorResponse> handleException(Exception e) {
    logger.error("Error detail: ", e); // Log detail di server
    
    return ResponseEntity.status(500)
        .body(new ErrorResponse("Internal server error")); // Generic ke client
}
```

### 4. Logging & Monitoring

```java
// Jangan log sensitive data
// ❌ WRONG
logger.info("User login: " + username + " password: " + password);

// ✅ CORRECT
logger.info("User login attempt: " + username);
logger.debug("Auth successful for user: " + userId);

// Log security events
logger.warn("Unauthorized access attempt from IP: " + ipAddress);
logger.error("SQL injection detected in parameter: " + paramName);
```

### 5. Dependency Updates

```bash
# Check untuk outdated dependencies
mvn dependency:tree | grep outdated

# Update dependencies
mvn versions:display-dependency-updates

# Update plugin versions
mvn versions:display-plugin-updates
```

---

## 📊 Checklist Pembelajaran

Setelah mengikuti session ini, Anda seharusnya bisa:

### Level 1: Memahami Konsep
- [ ] Explain apa itu CI/CD pipeline
- [ ] Draw diagram: Code Push → Build → Test → Security → Deploy
- [ ] Sebutkan 3 tools dalam pipeline (Maven, JUnit, Trivy)

### Level 2: Praktik Dasar
- [ ] Jalankan `mvn test` di local
- [ ] Baca hasil test report
- [ ] Identify failed test dan fix nya
- [ ] Push code ke GitHub dan lihat pipeline berjalan

### Level 3: Implementasi
- [ ] Tulis 3 unit tests untuk method sendiri
- [ ] Test security: SQL injection prevention
- [ ] Test authentication: authorized vs unauthorized access
- [ ] Generate test coverage report

### Level 4: Security Awareness
- [ ] Identify SQL injection vulnerability dalam code
- [ ] Explain 3 fixes untuk SQL injection
- [ ] Understand difference: Whitelist vs Blacklist
- [ ] Apply input validation di endpoint

---

## 🎯 Latihan Praktik

### Exercise 1: Tulis Simple Unit Test

Buat test untuk method berikut:

```java
// File: src/main/java/com/budiluhur/ProductValidator.java
public class ProductValidator {
    
    public static boolean isValidProductName(String name) {
        return name != null && name.length() >= 3 && name.length() <= 100;
    }
    
    public static boolean isValidPrice(Double price) {
        return price != null && price > 0;
    }
}

// TODO: Create test file dan tulis tests
// - Test valid product name
// - Test null name
// - Test name terlalu pendek
// - Test valid price
// - Test zero price
// - Test negative price
```

### Exercise 2: Identify & Fix Security Issue

```java
// File: src/main/java/com/budiluhur/ProductController.java
@PostMapping("/products/search")
public List<Product> searchByName(@RequestParam String name) {
    // ❌ VULNERABLE: SQL Injection
    // TODO: Identify vulnerability dan fix menggunakan repository method
    
    return productRepository.search("SELECT * FROM products WHERE name = '" + name + "'");
}

// HINT: Use Spring Data JPA method
// productRepository.findByNameContainingIgnoreCase(name);
```

### Exercise 3: Testing Authentication

```java
// TODO: Extend SecurityTest dengan:
// 1. Test unauthorized access to /api/admin/delete endpoint
// 2. Test authorized admin akses /api/admin/delete
// 3. Test user biasa tidak bisa akses admin endpoint
// 4. Test invalid JWT token return 401
```

---

## 📚 Referensi & Resource

### OWASP
- **OWASP Top 10 2024:** https://owasp.org/www-project-top-ten/
- **OWASP Cheat Sheet Series:** https://cheatsheetseries.owasp.org/

### Spring Security
- **Spring Security Docs:** https://spring.io/projects/spring-security
- **Password Encoding:** https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html

### Testing
- **JUnit 5 Documentation:** https://junit.org/junit5/
- **Spring Testing Guide:** https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.testing

### Tools
- **GitHub Actions:** https://docs.github.com/en/actions
- **Trivy:** https://aquasecurity.github.io/trivy/
- **Maven:** https://maven.apache.org/

---

## ❓ FAQ

**Q: Berapa lama jalankan test?**  
A: Biasanya 2-5 menit untuk unit tests 50+ cases.

**Q: Apa yang dilakukan Trivy?**  
A: Scan dependencies untuk known vulnerabilities (CVE).

**Q: Bagaimana jika test fail di pipeline?**  
A: GitHub akan reject merge PR. Fix test locally, commit, dan push lagi.

**Q: Harus semua tests pass?**  
A: Ya, ideally 100%. Minimum 80% coverage untuk enterprise.

**Q: Apa difference antara unit test dan integration test?**  
A: Unit test = test satu method. Integration test = test multiple components bersama.

---

## 📝 Notes

- Pipeline berjalan **otomatis** setiap push (don't worry!)
- **Local test first** sebelum push
- **Read security warnings** dari Trivy scan - jangan ignore!
- Pipeline fail = **good thing!** Better catch di pipeline daripada production.

---

**Selamat belajar! 🎓**

Jika ada pertanyaan, hubungi instructor atau buka GitHub Issues.
