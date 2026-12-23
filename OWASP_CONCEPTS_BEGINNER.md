# OWASP Security Concepts - Untuk Mahasiswa Beginner

Panduan fundamental yang menjelaskan setiap security concept dengan analogies & examples.

---

## 🔐 OWASP #2: Cryptographic Failures (Password Hashing)

### Apa Masalahnya?

**Skenario Buruk:**
```
Database Bocor / Hacker Ambil Data

Database tidak terenkripsi:
┌────────┬──────────┬─────────────────┐
│ id     │ username │ password        │
├────────┼──────────┼─────────────────┤
│ 1      │ admin    │ admin123        │  ← Bisa dibaca langsung!
│ 2      │ user1    │ password        │  ← Hacker tahu password-nya
│ 3      │ john     │ abc12345        │  ← Semua akun terancam!
└────────┴──────────┴─────────────────┘

Hacker bisa login langsung dengan password ini ke semua service
(Gmail, Facebook, Bank, etc) karena user sering reuse password!
```

**Skenario Baik (Dengan Hashing):**
```
Database Bocor / Hacker Ambil Data

Database dengan BCrypt hashing:
┌────────┬──────────┬────────────────────────────────────────────┐
│ id     │ username │ password_hash                              │
├────────┼──────────┼────────────────────────────────────────────┤
│ 1      │ admin    │ $2a$10$N9qo8ucoag...                       │  ← Hanya hash!
│ 2      │ user1    │ $2a$10$YixueuP3H...                       │  ← Tidak bisa di-reverse
│ 3      │ john     │ $2a$10$h0ZiVCXyF...                       │  ← Hacker tidak tahu password
└────────┴──────────┴────────────────────────────────────────────┘

Hacker tidak bisa login (hanya punya hash, bukan password asli)
BCrypt tidak bisa di-reverse engineering!
```

### Analogi Dunia Nyata

```
❌ TANPA Hashing (Plaintext):
   Seperti simpan PIN ATM di nota dan tempel di mesin ATM
   Kalau ada yang lihat, semua uang hilang!

✅ DENGAN Hashing (BCrypt):
   Seperti ubah PIN jadi formula matematika rumit
   Walau ada yang lihat formula, tidak bisa hitung balik ke PIN
```

### ❌ Versi Rentan (Jangan Gunakan!)
```java
// User registrasi
@PostMapping("/register")
public void register(@RequestBody RegisterRequest request) {
    String plainPassword = request.getPassword();
    
    // ⚠️ JANGAN GUNAKAN INI!
    User user = new User();
    user.setUsername(request.getUsername());
    user.setPassword(plainPassword);  // Simpan langsung! 🔓
    
    userRepository.save(user);
}

// Database akan menyimpan password dalam plaintext
// Jika database bocor, semua password bisa dibaca!
```

### ✅ Versi Aman (Gunakan BCrypt)
```java
// Spring Security Configuration
@Configuration
public class SecurityConfig {
    
    @Bean
    public PasswordEncoder passwordEncoder() {
        // ✅ BCryptPasswordEncoder dengan strength 10
        return new BCryptPasswordEncoder(10);
    }
}

// User registrasi
@PostMapping("/register")
public void register(@RequestBody RegisterRequest request,
                    @Autowired PasswordEncoder passwordEncoder) {
    String plainPassword = request.getPassword();
    
    // ✅ Hash password sebelum simpan
    String hashedPassword = passwordEncoder.encode(plainPassword);
    
    User user = new User();
    user.setUsername(request.getUsername());
    user.setPassword(hashedPassword);  // Simpan hash! ✅
    
    userRepository.save(user);
}

// Saat login
@PostMapping("/login")
public AuthResponse login(@RequestBody LoginRequest request,
                         @Autowired PasswordEncoder passwordEncoder) {
    User user = userRepository.findByUsername(request.getUsername())
        .orElseThrow();
    
    // ✅ Bandingkan password input dengan hash di database
    if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
        throw new UnauthorizedException("Password salah");
    }
    
    return new AuthResponse(generateToken(user));
}
```

### Bagaimana BCrypt Bekerja?

```
Input: password = "admin123"

Step 1: Generate random salt
  Salt = random 16 bytes = $2a$10$N9qo8ucoag...

Step 2: Hash password + salt dengan algorithm Blowfish
  Hash = bcrypt("admin123" + salt)
  = $2a$10$N9qo8ucoag46CeKMQ60BDe

Step 3: Simpan di database
  password_hash = $2a$10$N9qo8ucoag46CeKMQ60BDe

---

Saat login:
Input: password = "admin123"

Step 1: Ambil hash dari database
  saved_hash = $2a$10$N9qo8ucoag46CeKMQ60BDe

Step 2: Ekstrak salt dari hash
  salt = $2a$10$N9qo8ucoag (20 karakter pertama)

Step 3: Hash password input dengan salt yang sama
  input_hash = bcrypt("admin123" + salt)
  = $2a$10$N9qo8ucoag46CeKMQ60BDe

Step 4: Bandingkan
  input_hash == saved_hash
  ✅ COCOK! Login berhasil

---

Jika user memasukkan password salah:
Input: password = "wrong123"

Step 1: Ambil hash dari database
  saved_hash = $2a$10$N9qo8ucoag46CeKMQ60BDe

Step 2: Ekstrak salt
  salt = $2a$10$N9qo8ucoag

Step 3: Hash password salah dengan salt
  input_hash = bcrypt("wrong123" + salt)
  = $2a$10$XyZ9876543210abcd... (BERBEDA!)

Step 4: Bandingkan
  input_hash != saved_hash
  ❌ TIDAK COCOK! Login gagal
```

### ✅ Testing Cryptographic Security
```java
@SpringBootTest
class CryptographicSecurityTests {
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Test
    void shouldNotStorePlaintextPassword() {
        String plainPassword = "admin123";
        String hashedPassword = passwordEncoder.encode(plainPassword);
        
        // Hash harus berbeda dari plaintext
        assertNotEquals(plainPassword, hashedPassword);
        
        // Hash harus selalu dimulai dengan $2a$10$ (BCrypt format)
        assertTrue(hashedPassword.startsWith("$2a$10$"));
    }
    
    @Test
    void shouldGenerateDifferentHashForSamePassword() {
        String password = "admin123";
        
        String hash1 = passwordEncoder.encode(password);
        String hash2 = passwordEncoder.encode(password);
        
        // Meski password sama, hash berbeda (karena salt berbeda)
        assertNotEquals(hash1, hash2);
        
        // Tapi keduanya match dengan password asli
        assertTrue(passwordEncoder.matches(password, hash1));
        assertTrue(passwordEncoder.matches(password, hash2));
    }
    
    @Test
    void shouldRejectWrongPassword() {
        String correctPassword = "admin123";
        String wrongPassword = "wrong123";
        
        String hashedPassword = passwordEncoder.encode(correctPassword);
        
        // Wrong password tidak match
        assertFalse(passwordEncoder.matches(wrongPassword, hashedPassword));
    }
}
```

---

## 🔐 OWASP #5: Security Misconfiguration

### Apa Masalahnya?

**Contoh Misconfiguration:**

#### 1. CORS Terlalu Terbuka
```java
// ❌ JANGAN GUNAKAN!
@CrossOrigin(origins = "*")  // Semua origin bisa akses!
@GetMapping("/api/users")
public List<User> getUsers() {
    return userRepository.findAll();
}
```

**Bahaya:**
```
Hacker buka website jahat (misalnya: hack.com)
Website jahat punya code JavaScript:
  
  fetch('https://your-api.com/api/users')
    .then(res => res.json())
    .then(users => sendToHacker(users))

Kalau user login di your-api.com dan buka hack.com,
browser akan kirim cookie/token ke hack.com!
(CSRF Attack)
```

#### 2. Stack Trace Terekspos
```java
// ❌ JANGAN GUNAKAN!
@GetMapping("/products/{id}")
public Product getProduct(@PathVariable Long id) {
    // Jika exception terjadi, error page menampilkan stack trace
    return productRepository.findById(id).orElseThrow();
}

// Error response ke user:
// {
//   "error": "java.lang.NullPointerException at ...",
//   "stackTrace": [ "com.budiluhur.spring...", "java.lang..." ]
// }

// Hacker bisa analisis stack trace untuk tau struktur code!
```

#### 3. Secret Key Hardcoded
```java
// ❌ JANGAN GUNAKAN!
public class JwtUtils {
    private static final String SECRET_KEY = "super-secret-key-12345";  // 🔓
    
    public String generateToken(User user) {
        return Jwts.builder()
            .setSubject(user.getUsername())
            .signWith(SignatureAlgorithm.HS256, SECRET_KEY)  // Orang bisa lihat!
            .compact();
    }
}

// Jika code di-commit ke GitHub, semua orang tahu secret key!
// Semua token bisa di-forge!
```

### ✅ Versi Aman

#### 1. CORS Dibatasi
```java
@Configuration
public class CorsConfig {
    
    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")
                    .allowedOrigins("http://127.0.0.1:5500", "https://your-domain.com")  // ✅ Hanya origin terpercaya
                    .allowedMethods("GET", "POST", "PUT", "DELETE")
                    .allowedHeaders("Authorization", "Content-Type")
                    .allowCredentials(true)
                    .maxAge(3600);
            }
        };
    }
}
```

#### 2. Exception Handling (Hide Stack Trace)
```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException e) {
        // ✅ Jangan expose stack trace
        ErrorResponse error = new ErrorResponse(
            404,
            "Resource not found",  // User-friendly message
            null  // Jangan kirim stack trace
        );
        return new ResponseEntity<>(error, HttpStatus.NOT_FOUND);
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception e) {
        // ✅ Log ke server, tapi jangan kirim ke user
        logger.error("Unexpected error: ", e);  // Server tahu detailnya
        
        ErrorResponse error = new ErrorResponse(
            500,
            "Internal server error",  // Generic message
            null
        );
        return new ResponseEntity<>(error, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
```

#### 3. Secret Key dari Environment Variable
```java
@Configuration
public class JwtConfig {
    
    @Value("${app.jwt.secret}")  // ✅ Baca dari environment variable
    private String secretKey;
    
    @Bean
    public JwtTokenProvider jwtTokenProvider() {
        return new JwtTokenProvider(secretKey);
    }
}

// application.properties (hanya untuk development!)
// app.jwt.secret=dev-secret-key-only

// application-prod.properties (di-ignore dari git!)
// app.jwt.secret=ACTUAL-SECRET-FROM-SECURE-VAULT

// Saat deploy:
// docker run -e JWT_SECRET="actual-production-secret" my-app
```

**File yang HARUS di .gitignore:**
```
# .gitignore
application-prod.properties
.env
*.key
*.pem
secrets/
```

---

## 🔓 OWASP #8: Cross-Site Scripting (XSS)

### Apa Masalahnya?

**Skenario Attack:**
```
User 1 masukkan comment di forum:
  <img src=x onerror="alert('hacked')">

Jika comment disimpan TANPA escape & ditampilkan tanpa filter:
  Semua user yang buka halaman akan:
    1. Lihat tag <img src=x onerror=...>
    2. Browser jalankan event onerror
    3. Alert muncul atau script jahat dijalankan

Bahaya:
  - Steal cookies/session tokens
  - Redirect user ke phishing page
  - Modifikasi konten halaman
  - Jalankan malware di browser user
```

### ❌ Versi Rentan (Node.js Backend + JavaScript Frontend)
```java
// Backend: REST API
@PostMapping("/comments")
public Comment createComment(@RequestBody CommentRequest request) {
    Comment comment = new Comment();
    comment.setText(request.getText());  // Simpan langsung, no escaping
    return commentRepository.save(comment);
}

// Frontend: JavaScript (di client browser)
fetch('/api/comments')
    .then(res => res.json())
    .then(comments => {
        comments.forEach(comment => {
            // ❌ JANGAN GUNAKAN innerHTML!
            document.getElementById('comments').innerHTML += comment.text;
            // Jika comment.text = "<img src=x onerror=alert('xss')>"
            // Script akan JALANKAN!
        });
    });
```

### ✅ Versi Aman

#### Opsi 1: Server-side Escaping (Backend)
```java
// Backend: Escape HTML saat menyimpan atau mengirim
import org.apache.commons.text.StringEscapeUtils;

@PostMapping("/comments")
public Comment createComment(@RequestBody CommentRequest request) {
    Comment comment = new Comment();
    // ✅ Escape HTML special characters
    String escapedText = StringEscapeUtils.escapeHtml4(request.getText());
    comment.setText(escapedText);
    return commentRepository.save(comment);
}

// Database akan simpan:
// &lt;img src=x onerror="alert('xss')"&gt;

// Frontend terima:
// {text: "&lt;img src=x onerror=\"alert('xss')\"&gt;"}
// Browser render sebagai text, bukan HTML!
```

#### Opsi 2: Client-side Protection (Frontend - Lebih Aman)
```javascript
// ✅ GUNAKAN textContent, bukan innerHTML!
fetch('/api/comments')
    .then(res => res.json())
    .then(comments => {
        comments.forEach(comment => {
            const p = document.createElement('p');
            // ✅ textContent render sebagai TEXT BIASA, tidak eksekusi HTML
            p.textContent = comment.text;
            document.getElementById('comments').appendChild(p);
        });
    });

// Browser akan display literal text:
// <img src=x onerror="alert('xss')">
// (Tidak jalankan script)
```

#### Opsi 3: Content Security Policy (Header)
```java
@Configuration
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.headers(headers -> headers
            .contentSecurityPolicy(csp -> csp
                // ✅ CSP header mencegah inline script
                .policyDirectives("default-src 'self'; script-src 'self'")
            )
        );
        return http.build();
    }
}

// Response Header:
// Content-Security-Policy: default-src 'self'; script-src 'self'
//
// Browser tidak akan jalankan:
// - Inline script (<script>alert('xss')</script>)
// - Event handler (<img onerror=alert()>)
// - Hanya script dari domain yang sama yang dijalankan
```

### ✅ Testing XSS Prevention
```java
@SpringBootTest
class XssPreventionTests {
    
    @Autowired
    private MockMvc mockMvc;
    
    @Test
    void shouldEscapeXssPayload() throws Exception {
        String xssPayload = "<img src=x onerror=\"alert('xss')\">";
        String commentJson = "{\"text\":\"" + xssPayload + "\"}";
        
        mockMvc.perform(post("/api/comments")
                .contentType(MediaType.APPLICATION_JSON)
                .content(commentJson))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.text", 
                containsString("&lt;img")));  // ✅ Harus di-escape
    }
}
```

---

## 📚 Kesimpulan Security Concepts

| OWASP Risk | Masalah | Solusi |
|-----------|---------|--------|
| **SQL Injection** | Input langsung di query | Gunakan Prepared Statement |
| **Cryptographic Failures** | Password plaintext | Gunakan BCrypt hashing |
| **Broken Access Control** | Tidak cek ownership | Validasi user authorization |
| **XSS** | HTML tidak di-escape | Gunakan textContent, CSP headers |
| **Security Misc** | CORS terbuka, stack trace exposed | Batasi CORS, exception handling |

**Golden Rule:**
> "Jangan pernah percaya input dari user. Validasi, escape, dan secure semuanya."

---

## 📖 Referensi

- [OWASP Top 10 2021](https://owasp.org/Top10/)
- [Spring Security Guide](https://spring.io/guides/gs/securing-web/)
- [OWASP Password Storage Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
- [OWASP XSS Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cross_Site_Scripting_Prevention_Cheat_Sheet.html)
