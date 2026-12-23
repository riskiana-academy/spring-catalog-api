# 📖 MATERI PEMBELAJARAN: CI/CD Pipeline + OWASP Security + Unit Testing

**Mata Kuliah:** Week 10 Lecture  
**Topik:** CI/CD Pipeline, Security Best Practices, Unit Testing  
**Level:** Pemula s/d Intermediate  
**Durasi:** 2-3 jam (dapat disesuaikan)  
**Oleh:** Instructor/Profesor

---

## 🎯 TUJUAN PEMBELAJARAN

Setelah mengikuti materi ini, mahasiswa dapat:

### Level 1: Fundamental (Minimal)
- [ ] Menjelaskan apa itu CI/CD pipeline dan kegunaannya
- [ ] Memahami 7 jobs dalam pipeline yang telah dibuat
- [ ] Mengetahui tools apa yang digunakan untuk quality & security

### Level 2: Practical (Dasar)
- [ ] Menjalankan pipeline pertama kali
- [ ] Membaca dan menginterpretasikan hasil testing & security scan
- [ ] Menulis basic unit test untuk security

### Level 3: Aplikatif (Menengah)
- [ ] Memahami kerentanan OWASP (SQL Injection, XSS, Authentication)
- [ ] Menulis code yang aman (prepared statements, input validation)
- [ ] Troubleshoot ketika pipeline fail

---

## 📚 OUTLINE MATERI (Waktu: 2-3 Jam)

| No | Topik | Durasi | Metode |
|----|----|--------|--------|
| 1 | Pengenalan CI/CD Pipeline | 20 min | Presentasi + Demo |
| 2 | Arsitektur & 7 Jobs | 30 min | Presentasi + Diagram |
| 3 | Live Demo: Pipeline Jalan | 20 min | Demo praktis |
| 4 | Security Concepts & OWASP | 40 min | Presentasi + Lab |
| 5 | Practical: SQL Injection | 20 min | Coding demo |
| 6 | Praktik: Menulis Secure Code | 20 min | Lab exercise |
| 7 | Q&A & Kesimpulan | 10 min | Diskusi |
| **Total** | | **160 min** | |

---

## 🎓 BAGIAN 1: PENGENALAN CI/CD PIPELINE (20 menit)

### 1.1 Apa itu Pipeline?

**Definisi Sederhana:**
Pipeline adalah serangkaian proses otomatis yang berjalan **setiap kali Anda push code** ke GitHub.

**Analogi:**
Bayangkan Anda bekerja di pabrik:
- Tanpa pipeline: Setiap step dikerjakan manual satu-satu ❌ Lama & error-prone
- Dengan pipeline: Conveyor belt otomatis melakukan semua step ✅ Cepat & konsisten

```
Anda push code
     ↓
GitHub Actions terdeteksi
     ↓
Jalankan 7 jobs otomatis:
  1. Build ✅
  2. Test ✅
  3. Quality Check ✅
  4. Security Scan ✅
  5. SonarQube ✅
  6. Docker Build ✅
  7. Deploy ✅
     ↓
Selesai dalam 2-5 menit! ⏱️
```

### 1.2 Kenapa Penting?

**Sebelum Pipeline:**
```
❌ Build fail di local? Tahu pas presentasi
❌ Test yang fail? Manual jalanin satu-satu
❌ Security bug? Hope tidak ada yang find
❌ Deploy manual? Risky & error-prone
```

**Dengan Pipeline:**
```
✅ Build error? Langsung tahu pas commit
✅ Test error? Automated, 15+ tests
✅ Security bug? Scanner detect otomatis
✅ Deploy safe? Automated & reproducible
```

### 1.3 Benefits untuk Mahasiswa

```
Skill yang dipelajari:
  ✅ Automation mindset
  ✅ Testing discipline
  ✅ Security awareness
  ✅ DevOps fundamentals
  ✅ Modern development practices

Ini HIGHLY DEMANDED di industry! 🚀
```

---

## 🏗️ BAGIAN 2: ARSITEKTUR & 7 JOBS (30 menit)

### 2.1 Arsitektur Pipeline

```
┌─────────────────────────────────────────────────────────┐
│                   GitHub Actions Pipeline                │
│                   (Triggered on git push)                │
└─────────────────────────────────────────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 1. BUILD             │  Maven clean package
   │ Compile & Package    │  Skip tests (run separately)
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 2. UNIT TESTS        │  15+ SecurityTests.java
   │ Run All Tests        │  Test reporting
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 3. CODE QUALITY      │  SpotBugs (bug detection)
   │ Quality Tools        │  Checkstyle (style)
   │                      │  PMD (issues)
   │                      │  JaCoCo (coverage)
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 4. SECURITY SCAN     │  OWASP Dependency-Check
   │ CVE Detection        │  Trivy scanner
   │                      │  SARIF output
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 5. SONARQUBE         │  Code metrics
   │ Code Analysis        │  Quality reporting
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 6. DOCKER BUILD      │  Multi-stage build
   │ Container Build      │  Image scanning
   │                      │  Registry push
   └──────────────────────┘
              ↓
   ┌──────────────────────┐
   │ 7. DEPLOY            │  GitHub deployment
   │ Deployment           │  Notifications
   └──────────────────────┘
```

### 2.2 Detail Setiap Job

#### Job 1: BUILD ⚙️
```
Input: Java source code
Process: Maven clean package
Output: .jar file (executable)
Waktu: ~30 detik

Jika error: Compilation error
Aksi: Fix code & push lagi
```

#### Job 2: UNIT TESTS 🧪
```
Input: Compiled .jar
Process: Maven test
Tests: 15+ security-focused test cases
Output: Test report (pass/fail)
Waktu: ~20 detik

Jika error: Test failed
Aksi: Fix code atau test, push lagi
```

#### Job 3: CODE QUALITY 📊
```
Input: Compiled code
Tools:
  • SpotBugs - Detect bugs automatically
  • Checkstyle - Enforce code style
  • PMD - Detect code issues
  • JaCoCo - Measure test coverage
Output: Quality metrics & reports
Waktu: ~30 detik

Jika error: Style violation atau too few coverage
Aksi: Fix style, add more tests
```

#### Job 4: SECURITY SCAN 🔐
```
Input: pom.xml (dependencies)
Tools:
  • OWASP Dependency-Check - Scan CVE
  • Trivy - File system scan
Output: Vulnerabilities list
Waktu: ~20 detik

Jika error: CVE found (medium or higher)
Aksi: Update vulnerable libraries
```

#### Job 5: SONARQUBE 📈
```
Input: Code + test results
Process: Advanced code analysis
Output: Complexity, smells, tech debt
Waktu: ~20 detik

(Optional - dapat disetup untuk integrasi khusus)
```

#### Job 6: DOCKER BUILD 🐳
```
Input: .jar file
Process: Build container image
Output: Docker image pushed to registry
Waktu: ~30 detik

Jika error: Dockerfile issue
Aksi: Fix Dockerfile, push lagi
```

#### Job 7: DEPLOY 🚀
```
Input: Docker image
Process: Create GitHub deployment
Output: Deployment record
Waktu: ~10 detik

Final Step: Semua jobs passed!
```

### 2.3 Total Waktu Eksekusi

```
Rata-rata: 2-5 menit per push
Faktor yang mempengaruhi:
  • Network speed
  • GitHub server load
  • Build complexity
  • Cache availability
```

---

## 🎬 BAGIAN 3: LIVE DEMO (20 menit)

### Demo 1: Push Code & Trigger Pipeline

**Instruktur demonstrasi:**

```bash
# Step 1: Show GitHub repo
# Klik tab "Actions"
# Explain: Ini di mana Anda lihat pipeline history

# Step 2: Modify kecil di code
# nano src/main/java/Application.java
# Change 1 character, save

# Step 3: Commit & Push
git add .
git commit -m "Demo: Trigger pipeline"
git push origin main

# Step 4: Show GitHub Actions running
# Klik Actions → Lihat latest run
# Show: Jobs sedang berjalan satu-satu
```

**Hasil yang diharapkan:**
```
✅ BUILD - 30 sec
✅ UNIT TESTS - 20 sec (15/15 passed)
✅ CODE QUALITY - 30 sec
✅ SECURITY SCAN - 20 sec
✅ SONARQUBE - 20 sec
✅ DOCKER BUILD - 30 sec
✅ DEPLOY - 10 sec
━━━━━━━━━━━━━━━━━━
Total: ~160 sec = 2.5 min
```

### Demo 2: Inspect Test Results

**Instruktur menunjukkan:**

```
1. Klik job "UNIT TESTS"
2. Expand logs → Lihat 15+ test cases passing
3. Show output:
   
   SecurityTests.java
   ✅ testUnauthorizedAccess() - PASSED
   ✅ testInvalidTokenAccess() - PASSED
   ✅ testExpiredTokenAccess() - PASSED
   ✅ testIDORPrevention() - PASSED
   ✅ testPasswordMustBeHashed() - PASSED
   ... (10+ more tests)
   
   TOTAL: 15/15 PASSED ✅

4. Explain: Setiap test mengcheck security
```

### Demo 3: Security Scan Results

**Instruktur menunjukkan:**

```
1. Klik job "SECURITY SCAN"
2. Lihat report:
   
   OWASP Dependency-Check Results:
   
   Spring Framework 5.3.x
   Spring Security 5.7.x
   Log4j 2.17.x
   
   Status: ✅ NO CRITICAL CVE FOUND
   
   (Jika ada, akan show: CVE-XXXX-XXXXX, CVSS score, etc)
   
3. Explain: Tools ini otomatis scan untuk known vulnerabilities
```

---

## 🔐 BAGIAN 4: SECURITY CONCEPTS & OWASP (40 menit)

### 4.1 Apa itu OWASP?

**Definisi:**
OWASP = Open Web Application Security Project

Organisasi yang dokumentasikan **Top 10 Web Vulnerabilities** yang paling sering.

### 4.2 Top 6 Vulnerabilities (yang kami cover)

#### 🔴 OWASP #1: Broken Access Control (IDOR)

**Masalah:**
```java
// ❌ VULNERABLE CODE
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userService.getUserById(id);  // Tidak cek siapa yang request!
}

Scenario:
- Login sebagai User ID 1
- Akses /users/999 → GET User 999 info (tapi user 999 ≠ Anda!)
- Hacker bisa baca profile semua user! 😱
```

**Solusi:**
```java
// ✅ SECURE CODE
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id, @AuthenticationPrincipal User user) {
    if (!id.equals(user.getId())) {
        throw new AccessDeniedException("Anda tidak boleh akses user lain!");
    }
    return userService.getUserById(id);
}

Sekarang: Hanya bisa akses profile sendiri! ✅
```

#### 🔴 OWASP #2: Cryptographic Failures (Password Hashing)

**Masalah:**
```java
// ❌ VULNERABLE: Password disimpan plain text!
user.password = inputPassword;  // "password123" disimpan apa adanya
Database: password = "password123"

Jika database bocor:
- Hacker langsung bisa login dengan password itu!
- Semua password user COMPROMISED! 😱
```

**Solusi:**
```java
// ✅ SECURE: Password di-hash dengan BCrypt
user.password = BCrypt.hashpw(inputPassword, BCrypt.gensalt());
Database: password = "$2a$10$N9qo8uLOickgx2ZMRZoMyeA..." (hash, bukan plain)

Jika database bocor:
- Hash tidak bisa di-reverse ke password!
- Hacker hanya dapat hash yang worthless! ✅
```

#### 🔴 OWASP #3: SQL Injection

**Masalah:**
```java
// ❌ VULNERABLE: String concatenation
String username = request.getParameter("username");
String query = "SELECT * FROM users WHERE username = '" + username + "'";
Statement stmt = conn.createStatement();
ResultSet rs = stmt.executeQuery(query);

Hacker input: ' OR '1'='1
Query jadi: SELECT * FROM users WHERE username = '' OR '1'='1'
Hasil: Return SEMUA users! Database COMPROMISED! 😱
```

**Solusi:**
```java
// ✅ SECURE: Prepared Statement (parameter binding)
String username = request.getParameter("username");
String query = "SELECT * FROM users WHERE username = ?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, username);  // Parameter di-pass terpisah
ResultSet rs = ps.executeQuery();

Sekarang: Input di-treat sebagai STRING LITERAL, bukan SQL code!
Hacker input ' OR '1'='1 → Database: Cari user dengan nama "' OR '1'='1" (not found) ✅
```

#### 🔴 OWASP #4: Cross-Site Scripting (XSS)

**Masalah:**
```java
// ❌ VULNERABLE: User input di-render langsung
String userComment = request.getParameter("comment");
// Save ke database
comment.setText(userComment);

User input: <script>alert('Hacked!')</script>
HTML render: <div>⬇️ <script>alert('Hacked!')</script> </div>
Hasil: JavaScript jalan di browser semua user! 😱
```

**Solusi:**
```java
// ✅ SECURE: Auto-escape dengan Thymeleaf (default)
<div th:text="${comment.text}">Default</div>

User input: <script>alert('Hacked!')</script>
HTML render: <div>&lt;script&gt;alert(...)&lt;/script&gt;</div>
Hasil: Script di-escape jadi text, tidak jalan! ✅
```

#### 🔴 OWASP #5: Security Misconfiguration (CORS)

**Masalah:**
```java
// ❌ VULNERABLE: Izinkan semua origin
@CrossOrigin(origins = "*")
@RestController
public class ApiController { ... }

Hasil:
- Website jahat (attacker.com) bisa akses API Anda
- Hacker bisa send request atas nama user yang login! 😱
```

**Solusi:**
```java
// ✅ SECURE: Izinkan hanya trusted origin
@CrossOrigin(origins = "https://yourdomain.com")
@RestController
public class ApiController { ... }

Sekarang: Hanya yourdomain.com yang bisa akses ✅
```

#### 🔴 OWASP #6: Vulnerable Dependencies (CVE)

**Masalah:**
```
Pom.xml:
  <dependency>
    <groupId>log4j</groupId>
    <artifactId>log4j</artifactId>
    <version>2.14.1</version>  <!-- Vulnerable version! -->
  </dependency>

Hacker: Exploit Log4Shell vulnerability
Hasil: Remote code execution! 😱
```

**Solusi:**
```
Update ke version yang fix:
  <version>2.17.1</version>  <!-- Fix available -->

OWASP Dependency-Check dalam pipeline:
✅ Automatically scan pom.xml
✅ Compare dengan known CVE database
✅ Report vulnerable dependencies
✅ Build FAIL jika ada critical CVE
```

### 4.3 OWASP in Action

**Live Demo:**
```
1. Show: SecurityTests.java
2. Demonstrate: 15+ test cases
   ✅ Access control tests
   ✅ Authentication tests
   ✅ XSS prevention tests
   ✅ SQL injection prevention tests
   
3. Show: Bagaimana test mencegah vulnerabilities
```

---

## 💻 BAGIAN 5: PRACTICAL - SQL INJECTION (20 menit)

### 5.1 1:1 Mapping SQL → Java

**Scenario 1: Simple SELECT**

```sql
-- SQL Query
SELECT * FROM users WHERE id = 123

-- ❌ VULNERABLE Java
String id = "123";
String query = "SELECT * FROM users WHERE id = " + id;
Statement stmt = conn.createStatement();
ResultSet rs = stmt.executeQuery(query);

-- Hacker inject: id = "123 OR 1=1"
-- Query jadi: SELECT * FROM users WHERE id = 123 OR 1=1
-- Result: SEMUA users returned! ❌

-- ✅ SECURE Java (Level 1)
String id = "123";
String query = "SELECT * FROM users WHERE id = ?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setInt(1, Integer.parseInt(id));
ResultSet rs = ps.executeQuery();

-- Query: SELECT * FROM users WHERE id = ? (parameter terpisah)
-- Result: Hanya user dengan id = 123 ✅

-- ✅ SECURE Java (Level 2 - Spring Data)
@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findById(Long id);
}

userRepository.findById(123);  // Simple & secure! ✅
```

**Scenario 2: SELECT dengan LIKE**

```sql
-- SQL
SELECT * FROM users WHERE username LIKE '%search%'

-- ❌ VULNERABLE
String search = "%smith%";
String query = "SELECT * FROM users WHERE username LIKE '" + search + "'";

-- ✅ SECURE
String search = "%smith%";
String query = "SELECT * FROM users WHERE username LIKE ?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, search);  // Safe! ✅
```

**Scenario 3: LOGIN Form**

```sql
-- SQL
SELECT * FROM users WHERE username = 'admin' AND password = 'pass123'

-- ❌ VULNERABLE
String username = request.getParameter("username");
String password = request.getParameter("password");
String query = "SELECT * FROM users WHERE username = '" + username + 
               "' AND password = '" + password + "'";

-- Hacker input username: admin' --
-- Query jadi: SELECT * FROM users WHERE username = 'admin' --' AND password = ...
-- Comment (--) membuat password check terlewat!
-- Result: Login as admin tanpa password! 😱

-- ✅ SECURE
String username = request.getParameter("username");
String password = request.getParameter("password");
String query = "SELECT * FROM users WHERE username = ? AND password = ?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setString(1, username);
ps.setString(2, password);
ResultSet rs = ps.executeQuery();

-- Sekarang: Input di-treat sebagai literal, bukan SQL code! ✅
```

### 5.2 Key Takeaway

```
RULE: NEVER concatenate user input ke SQL query!

❌ BAD:  query = "SELECT * FROM users WHERE id = " + id;
✅ GOOD: query = "SELECT * FROM users WHERE id = ?";
         ps.setInt(1, id);  // Separate parameter

TIPS untuk mengingat:
- Think: Input should be DATA, not CODE!
- Prepared statements treat input sebagai data
- Hacker payload jadi harmless text, bukan executable code
```

---

## 🧪 BAGIAN 6: PRAKTIK - MENULIS SECURE CODE (20 menit)

### 6.1 Lab Exercise 1: Fix Vulnerable Code

**Activity:**
Instruktur menampilkan vulnerable code, mahasiswa diminta untuk fix.

```java
// VULNERABLE CODE (Mahasiswa diminta untuk fix)
@PostMapping("/products")
public Product createProduct(@RequestBody String productName) {
    String query = "INSERT INTO products (name) VALUES ('" + productName + "')";
    stmt.execute(query);
    return new Product(productName);
}

TASK:
1. Identify: Apa vulnerability-nya?
2. Fix: Ubah ke prepared statement
3. Test: Jalankan test case
```

**Solution:**
```java
// SECURE CODE
@PostMapping("/products")
public Product createProduct(@RequestBody String productName) {
    String query = "INSERT INTO products (name) VALUES (?)";
    PreparedStatement ps = conn.prepareStatement(query);
    ps.setString(1, productName);  // Safe parameter binding
    ps.execute();
    return new Product(productName);
}
```

### 6.2 Lab Exercise 2: Sanitize User Input

**Activity:**

```java
// VULNERABLE CODE (Mahasiswa diminta untuk fix)
@GetMapping("/user-profile")
public String getUserProfile(@RequestParam String username) {
    // Display user-provided username directly
    return "<h1>Welcome " + username + "</h1>";
}

User input: <script>alert('XSS')</script>
Result: JavaScript executed!

TASK:
1. How to sanitize this input?
2. Use Thymeleaf template?
3. Write test case?
```

**Solution:**

```java
// SECURE CODE
@GetMapping("/user-profile")
public String getUserProfile(@RequestParam String username, Model model) {
    model.addAttribute("username", username);
    return "profile";  // Use Thymeleaf template
}

// Template: profile.html
<h1>Welcome <span th:text="${username}">Default</span></h1>

// Thymeleaf otomatis escape HTML entities! ✅
```

### 6.3 Lab Exercise 3: Proper Password Hashing

**Activity:**

```java
// VULNERABLE CODE
@PostMapping("/register")
public void register(@RequestParam String password) {
    user.setPassword(password);  // Plain text! ❌
    userRepository.save(user);
}

TASK:
1. Implement BCrypt hashing
2. Store hashed password
3. Verify during login
```

**Solution:**

```java
// SECURE CODE
@PostMapping("/register")
public void register(@RequestParam String password) {
    String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
    user.setPassword(hashedPassword);  // Hashed! ✅
    userRepository.save(user);
}

// Login verification
@PostMapping("/login")
public boolean login(@RequestParam String password, User user) {
    return BCrypt.checkpw(password, user.getPassword());  // Verify hash ✅
}
```

---

## ❓ BAGIAN 7: Q&A & KESIMPULAN (10 menit)

### 7.1 Common Questions & Answers

**Q: Apakah Pipeline otomatis setiap push?**  
A: Iya! Setiap kali Anda push ke main branch, 7 jobs otomatis jalan.

**Q: Bagaimana jika pipeline fail?**  
A: Baca error message di GitHub Actions. Fix dan push lagi.

**Q: Berapa lama tunggu pipeline selesai?**  
A: 2-5 menit tergantung server GitHub.

**Q: Apakah SQL Injection bisa terjadi dengan Spring Data JPA?**  
A: Tidak, jika pakai parameterized queries (default di Spring).

**Q: Bagaimana jika lupa hash password?**  
A: Gunakan framework seperti Spring Security yang otomatis hash.

---

## 🎓 KESIMPULAN & ACTION ITEMS

### Apa yang Sudah Dipelajari:

✅ CI/CD Pipeline fundamentals (7 jobs)  
✅ Automation benefits untuk quality & security  
✅ Top 6 OWASP vulnerabilities & cara prevention  
✅ 1:1 SQL Injection mapping (vulnerable vs secure)  
✅ Secure coding practices  

### Action Items untuk Mahasiswa:

```
1. BACA DOKUMENTASI (Choose your path):
   • Pemula: MULAI_DARI_SINI.md → QUICK_REFERENCE.md
   • Practical: README_PIPELINE_AND_SECURITY.md
   • Deep: PIPELINE_DOCUMENTATION.md

2. PRAKTIK:
   • Clone repo
   • Run pipeline locally atau di GitHub
   • Lihat 7 jobs berjalan
   • Review test results
   • Review security scan results

3. EKSPERIMEN:
   • Modifikasi SecurityTests.java
   • Tambah test case sendiri
   • Push ke GitHub
   • Lihat pipeline react

4. LAB ASSIGNMENT:
   • Fix 3 vulnerable code examples
   • Write 3 new test cases
   • Submit via GitHub
```

### Skills yang Diperoleh:

```
✅ Modern DevOps practices
✅ Security mindset
✅ Testing discipline
✅ Automation appreciation
✅ Industry-relevant knowledge

Ini VALUABLE untuk career Anda! 🚀
```

---

## 📚 REFERENSI DOKUMENTASI

**Untuk belajar lebih lanjut:**

| Topik | File | Waktu |
|-------|------|-------|
| Quick start | QUICK_REFERENCE.md | 10 min |
| Setup & learn | README_PIPELINE_AND_SECURITY.md | 30 min |
| Technical deep dive | PIPELINE_DOCUMENTATION.md | 60 min |
| Security theory | OWASP_CONCEPTS_BEGINNER.md | 50 min |
| Practical SQL mapping | OWASP_1_TO_1_SQL_MAPPING.md | 45 min |
| SQL Injection detail | OWASP_CONCEPT_1_SQL_INJECTION.md | 40 min |
| Test examples | SecurityTests.java | 20 min |

---

## 🎯 CATATAN UNTUK INSTRUKTUR

### Persiapan Sebelum Mengajar:

```
1. Setup:
   ☐ Clone repository
   ☐ Pastikan pipeline sudah ready
   ☐ Test push & lihat 7 jobs jalan
   ☐ Siapkan demo GitHub Actions

2. Equipment:
   ☐ Laptop/Desktop untuk demo
   ☐ Projector untuk class
   ☐ GitHub account dengan repo access
   ☐ Browser (Chrome recommended)

3. Materials:
   ☐ Print handout (optional)
   ☐ Siapkan code examples di editor
   ☐ Terminal ready untuk demo
```

### During Class:

```
Time Management:
- Job 1-2: 20 min (don't rush overview)
- Job 2-3: 30 min (explain architecture)
- Job 3: 20 min (live demo important!)
- Job 4: 40 min (security is critical)
- Job 5: 20 min (practical coding)
- Job 6: 20 min (hands-on labs)
- Job 7: 10 min (wrap up)

Engagement:
- Bertanya frequently: "Ada yang tidak mengerti?"
- Call on students untuk participate
- Show live demo, jangan cuma slide
- Let them ask questions
```

### Assignment Ideas:

```
1. BASIC:
   - Fix 1 vulnerable code example
   - Run pipeline & observe

2. INTERMEDIATE:
   - Write 2 new security tests
   - Review SQL queries in codebase

3. ADVANCED:
   - Implement new security check
   - Write 3-5 comprehensive tests
   - Document your security findings
```

---

**Semoga materi ini membantu dalam mengajar! 🎓📚**

Jika ada pertanyaan atau revisi, silakan modify file ini sesuai kebutuhan kelas Anda.

**Happy Teaching!** 🚀

