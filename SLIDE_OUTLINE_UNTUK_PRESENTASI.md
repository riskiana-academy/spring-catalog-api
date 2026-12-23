# 📊 SLIDE OUTLINE - Untuk Presentasi di Kelas

**File Ini:** Outline untuk Anda buat slides (PowerPoint/Google Slides)  
**Target:** Presentasi 2-3 jam ke mahasiswa  
**Format:** Bullet points + visual ideas

---

## SLIDE 1: JUDUL & OVERVIEW

```
TITLE: Modern CI/CD Pipeline + OWASP Security + Unit Testing
SUBTITLE: Learning by Practice
DATE: [Date]
INSTRUCTOR: [Your Name]

CONTENT:
- Apa sih CI/CD itu?
- Kenapa OWASP penting?
- Bagaimana menulis secure code?

[Background: Code + Pipeline + Security icons]
```

---

## SLIDE 2: LEARNING OBJECTIVES

```
TITLE: Apa yang akan kita pelajari hari ini?

CONTENT (Bullet points):
✅ Mengerti CI/CD Pipeline & 7 jobs
✅ Menjalankan & monitor pipeline
✅ Memahami 6 OWASP vulnerabilities
✅ Menulis SQL queries yang aman
✅ Praktik coding security

OUTCOME:
Setelah selesai, Anda bisa:
- Menjalankan production-ready pipeline
- Identify & prevent security bugs
- Write secure code dengan confidence

[Icon: Target + Checkmarks]
```

---

## SLIDE 3: PIPELINE OVERVIEW

```
TITLE: Apa itu CI/CD Pipeline?

LEFT SIDE: "TANPA PIPELINE"
❌ Build fail tahu pas presentasi
❌ Test manual satu-satu
❌ Security bug? Semoga tidak ada
❌ Deploy risky

RIGHT SIDE: "DENGAN PIPELINE"
✅ Build error tahu instantly
✅ Automated 15+ tests
✅ Security scan otomatis
✅ Deploy safe & reproducible

BOTTOM: Diagram arrow showing transformation

[Icon: Before/After comparison]
```

---

## SLIDE 4: PIPELINE FLOW DIAGRAM

```
TITLE: 7 Jobs dalam Pipeline

DIAGRAM (Visual):
         git push
            ↓
    ┌─────────────────┐
    │   1. BUILD      │ Maven compile
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │  2. UNIT TESTS  │ 15+ test cases ✅
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │  3. QUALITY     │ SpotBugs, etc
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │ 4. SECURITY     │ CVE scan ✅
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │ 5. SONARQUBE    │ Metrics
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │  6. DOCKER      │ Container
    └─────────────────┘
            ↓
    ┌─────────────────┐
    │  7. DEPLOY      │ Deployment ✅
    └─────────────────┘

TIME: Total 2-5 minutes! ⏱️
```

---

## SLIDE 5: JOB 1 - BUILD

```
TITLE: Job 1: BUILD

TASK:
Compile Java source code → Package into .jar

COMMAND:
mvn clean package -DskipTests

INPUT: Java source code
OUTPUT: target/api.jar (executable)
TIME: ~30 seconds

IF ERROR:
❌ Compilation error
ACTION: Fix syntax & push again

[Icon: Hammer + Code]
```

---

## SLIDE 6: JOB 2 - UNIT TESTS

```
TITLE: Job 2: UNIT TESTS

TASK:
Run 15+ SecurityTests.java test cases

TESTS:
✅ Access Control (4 tests)
✅ Authentication (4 tests)
✅ XSS Prevention (2 tests)
✅ SQL Injection (1 test)
✅ CORS Security (3 tests)
✅ Input Validation (3 tests)

TOTAL: 15+ tests
PASS RATE: Expected 100% ✅
TIME: ~20 seconds

IF ERROR:
❌ 1+ test failed
ACTION: Debug & fix code

[Icon: Microscope + Test tubes]
```

---

## SLIDE 7: JOB 3 - CODE QUALITY

```
TITLE: Job 3: CODE QUALITY CHECKS

TOOLS:
1. SpotBugs     - Detect bugs automatically
2. Checkstyle   - Enforce code style
3. PMD          - Detect code issues
4. JaCoCo       - Measure test coverage

METRICS:
📊 Bug density: 0 bugs/1000 lines
📊 Style compliance: 100%
📊 Test coverage: >80%

TIME: ~30 seconds

IF ERROR:
❌ Style violation atau low coverage
ACTION: Fix formatting, add more tests

[Icon: Graph + Chart]
```

---

## SLIDE 8: JOB 4 - SECURITY SCAN

```
TITLE: Job 4: SECURITY SCAN

TOOLS:
1. OWASP Dependency-Check
   → Scan pom.xml untuk CVE
   → Check known vulnerabilities
   
2. Trivy
   → File system scan
   → Detect security issues

RESULT:
✅ NO CRITICAL CVE FOUND (or)
❌ CVE-2021-XXXXX found (CVSS: 7.5)

IF ERROR:
❌ Critical CVE detected
ACTION: Update vulnerable libraries

TIME: ~20 seconds

[Icon: Shield + Security lock]
```

---

## SLIDE 9: JOBS 5-7 (QUICK OVERVIEW)

```
TITLE: Jobs 5-7 Summary

JOB 5: SONARQUBE
├─ Advanced code analysis
├─ Complexity & tech debt metrics
└─ Time: ~20 seconds

JOB 6: DOCKER BUILD
├─ Build container image
├─ Scan image for vulnerabilities
├─ Push to registry
└─ Time: ~30 seconds

JOB 7: DEPLOY
├─ Create GitHub deployment record
├─ Send notifications
└─ Time: ~10 seconds

TOTAL EXECUTION: 2-5 minutes! ⏱️

[Icons: SonarQube logo, Docker logo, Deploy arrow]
```

---

## SLIDE 10: LIVE DEMO SETUP

```
TITLE: Live Demo Time! 🎬

WHAT WE'LL DO:
1. Push code ke GitHub
2. Watch pipeline run
3. Review results

GITHUB ACTIONS TAB:
├─ Show pipeline history
├─ Show job logs
├─ Show test results
├─ Show security findings

PREP:
✅ Open GitHub repo in browser
✅ Terminal ready for git push
✅ All 7 jobs akan jalan otomatis

[Screenshot: GitHub Actions interface]
```

---

## SLIDE 11: OWASP INTRODUCTION

```
TITLE: OWASP Top 10 Vulnerabilities

OWASP = Open Web Application Security Project
Dokumentasi Top 10 Web Vulnerabilities

WE'LL COVER:
1. Broken Access Control (IDOR)
2. Cryptographic Failures (Password hashing)
3. SQL Injection
4. Cross-Site Scripting (XSS)
5. Security Misconfiguration (CORS)
6. Vulnerable Dependencies (CVE)

UNTUK SETIAP: Explain → Code example → How to prevent

[Icons: Bug, Lock, Shield, Eye, Settings, Package]
```

---

## SLIDE 12: OWASP #1 - BROKEN ACCESS CONTROL

```
TITLE: OWASP #1: Broken Access Control (IDOR)

VULNERABILITY:
User bisa akses resource milik user lain

SCENARIO:
Login as User ID 1
Akses /users/999 → GET User 999 info
Result: Hacker baca profile semua user! 😱

❌ VULNERABLE CODE:
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    return userService.getUserById(id);  // No check!
}

✅ SECURE CODE:
if (!id.equals(user.getId())) {
    throw new AccessDeniedException("Not allowed!");
}
return userService.getUserById(id);

LESSON: Always check if user is authorized!

[Icon: Lock with broken chain]
```

---

## SLIDE 13: OWASP #2 - CRYPTOGRAPHIC FAILURES

```
TITLE: OWASP #2: Cryptographic Failures

VULNERABILITY:
Password disimpan sebagai plain text

SCENARIO:
Database: password = "password123"
Database bocor → Hacker login langsung! 😱

❌ VULNERABLE CODE:
user.password = inputPassword;
Database: password = "password123"

✅ SECURE CODE:
user.password = BCrypt.hashpw(inputPassword, 
                             BCrypt.gensalt());
Database: password = "$2a$10$N9qo8uLOick..." (hash)

Jika database bocor:
Hacker hanya dapat hash yang worthless!

LESSON: Always hash passwords!

[Icon: Encrypted lock]
```

---

## SLIDE 14: OWASP #3 - SQL INJECTION

```
TITLE: OWASP #3: SQL Injection

VULNERABILITY:
Hacker inject SQL commands melalui input

SCENARIO:
Input: ' OR '1'='1
Query: SELECT * FROM users WHERE id = '' OR '1'='1'
Result: Return SEMUA users! Database compromised! 😱

❌ VULNERABLE CODE:
String query = "SELECT * FROM users WHERE id = " + id;

✅ SECURE CODE (Prepared Statement):
String query = "SELECT * FROM users WHERE id = ?";
PreparedStatement ps = conn.prepareStatement(query);
ps.setInt(1, id);  // Parameter terpisah

✅ SECURE CODE (Spring Data):
userRepository.findById(id);  // Parameterized automatically

KEY: Use prepared statements, NEVER concatenate!

[Diagram: SQL Injection attack flow]
```

---

## SLIDE 15: OWASP #4 - XSS (CROSS-SITE SCRIPTING)

```
TITLE: OWASP #4: Cross-Site Scripting (XSS)

VULNERABILITY:
Hacker inject JavaScript yang dijalankan di browser

SCENARIO:
Comment: <script>alert('Hacked!')</script>
Semua user yang buka halaman → Script jalan! 😱

❌ VULNERABLE CODE:
<div>${userComment}</div>

✅ SECURE CODE (Thymeleaf auto-escape):
<div th:text="${userComment}">Default</div>

Script tags di-escape jadi text, tidak jalan!

LESSON: Always sanitize user input before rendering!

[Icon: Browser with warning]
```

---

## SLIDE 16: OWASP #5 - SECURITY MISCONFIGURATION

```
TITLE: OWASP #5: Security Misconfiguration

VULNERABILITY:
Wrong CORS setting, exposed error messages, etc

SCENARIO:
@CrossOrigin(origins = "*")  // Allow ALL websites!
Attacker website bisa akses API Anda! 😱

❌ VULNERABLE CODE:
@CrossOrigin(origins = "*")

✅ SECURE CODE:
@CrossOrigin(origins = "https://yourdomain.com")

LESSON: Configure only trusted origins!

[Icon: Settings with warning]
```

---

## SLIDE 17: OWASP #6 - VULNERABLE DEPENDENCIES

```
TITLE: OWASP #6: Vulnerable Dependencies

VULNERABILITY:
Using library dengan known CVE (security bug)

SCENARIO:
pom.xml:
  <dependency>
    <artifactId>log4j</artifactId>
    <version>2.14.1</version>  <!-- CVE-2021-44228 -->
  </dependency>

Hacker exploit → Remote code execution! 😱

SOLUTION:
✅ Update ke fixed version
✅ OWASP Dependency-Check dalam pipeline
✅ Automatic detection & failure

LESSON: Keep dependencies updated!

[Icon: Package with warning]
```

---

## SLIDE 18: PRACTICAL - SQL INJECTION MAPPING

```
TITLE: SQL Injection: 1:1 Vulnerable vs Secure

SCENARIO 1: Simple SELECT

❌ VULNERABLE:
query = "SELECT * FROM users WHERE id = " + id;

✅ SECURE (Prepared):
query = "SELECT * FROM users WHERE id = ?";
ps.setInt(1, id);

✅ SECURE (Spring):
userRepository.findById(id);

[Side-by-side code comparison]

SCENARIO 2: LOGIN FORM

❌ VULNERABLE:
query = "SELECT * FROM users WHERE " +
        "username = '" + username + "' AND " +
        "password = '" + password + "'";

✅ SECURE:
query = "SELECT * FROM users WHERE username = ? AND password = ?";
ps.setString(1, username);
ps.setString(2, password);

[Detailed explanation of each]
```

---

## SLIDE 19: LAB EXERCISE 1

```
TITLE: Lab Exercise 1: Fix Vulnerable Code

TASK:
Instruktur show vulnerable code
Mahasiswa: Identify vulnerability & fix it

EXAMPLE:
@PostMapping("/products")
public Product create(@RequestBody String name) {
    String query = "INSERT INTO products (name) " +
                   "VALUES ('" + name + "')";
    stmt.execute(query);
}

QUESTIONS:
1. Apa vulnerability-nya?
2. Bagaimana cara fix-nya?
3. Gunakan prepared statement!

DISCUSSION:
Call on students untuk answer
Explain solution bersama-sama

[Code editor background]
```

---

## SLIDE 20: LAB EXERCISE 2

```
TITLE: Lab Exercise 2: Sanitize User Input

TASK:
Fix XSS vulnerability dalam template

EXAMPLE:
@GetMapping("/profile")
public String getProfile(@RequestParam String username) {
    return "<h1>Welcome " + username + "</h1>";
}

VULNERABILITY:
User bisa input JavaScript!

SOLUTION:
1. Use Thymeleaf template
2. Auto-escape dengan th:text
3. Write test untuk verify

[Demonstrate template rendering]
```

---

## SLIDE 21: LAB EXERCISE 3

```
TITLE: Lab Exercise 3: Password Hashing

TASK:
Implement BCrypt hashing

VULNERABLE:
user.setPassword(plainText);

SECURE:
String hashed = BCrypt.hashpw(plainText, BCrypt.gensalt());
user.setPassword(hashed);

VERIFICATION:
BCrypt.checkpw(inputPassword, storedHash);

HANDS-ON:
Mahasiswa: Implement di repo mereka
Test: Push & watch pipeline pass

[Code example + test case]
```

---

## SLIDE 22: TESTING & MONITORING

```
TITLE: Testing in Pipeline

WHAT WE TEST:
✅ Access Control (4 tests)
✅ Authentication (4 tests)
✅ XSS Prevention (2 tests)
✅ SQL Injection (1 test)
✅ CORS Security (3 tests)
✅ Input Validation (3 tests)

HOW TO VIEW:
1. GitHub Actions → Select run
2. Click "UNIT TESTS" job
3. See all 15+ tests passing/failing

IF TEST FAILS:
1. Click test name for details
2. Read error message
3. Debug locally
4. Push fix

CONTINUOUS MONITORING:
Every push triggers pipeline automatically!

[Screenshot: GitHub test results]
```

---

## SLIDE 23: SECURITY SCAN RESULTS

```
TITLE: Security Scan Results

OWASP DEPENDENCY-CHECK:
✅ Scans pom.xml
✅ Compares dengan CVE database
✅ Reports vulnerabilities

TRIVY SCANNER:
✅ File system scan
✅ Finds security issues
✅ SARIF format output

INTERPRETATION:
GREEN: ✅ No critical CVE found
YELLOW: ⚠️ Medium severity found
RED: 🔴 Critical vulnerability

ACTION:
If red → Update library → Push → Pipeline rerun

[Screenshot: Security scan dashboard]
```

---

## SLIDE 24: KEY TAKEAWAYS

```
TITLE: 🎯 Key Takeaways

1. CI/CD PIPELINE
   ✅ Automates all quality & security checks
   ✅ Saves time & reduces human error
   ✅ 7 jobs running in parallel

2. SECURITY MINDSET
   ✅ Always think about vulnerabilities
   ✅ 6 OWASP vulnerabilities we covered
   ✅ Prevention is key!

3. SECURE CODING
   ✅ Use prepared statements (not string concat)
   ✅ Hash passwords (use BCrypt)
   ✅ Sanitize input (use Thymeleaf)
   ✅ Proper CORS configuration
   ✅ Keep dependencies updated

4. TESTING
   ✅ Write tests for security scenarios
   ✅ Test must pass before deploy
   ✅ Automation catches bugs early

[Icons: Pipeline, Shield, Code, Test]
```

---

## SLIDE 25: ACTION ITEMS

```
TITLE: What To Do Now

FOR NEXT WEEK:
1. ✅ READ Documentation
   - Choose your path (10 min to 60 min)
   - QUICK_REFERENCE.md recommended

2. ✅ PRACTICE
   - Clone repo
   - Run pipeline locally
   - Modify code & push

3. ✅ EXPERIMENT
   - Change test cases
   - Write new tests
   - See pipeline react

4. ✅ ASSIGNMENTS (Due: [Date])
   - Fix 3 vulnerable code examples
   - Write 3 new test cases
   - Submit via GitHub

[Icons: Book, Keyboard, Experiment, Submission]
```

---

## SLIDE 26: Q&A

```
TITLE: Questions & Answers

COMMON Q&A:
Q: Kapan pipeline jalan?
A: Setiap kali push ke main branch

Q: Berapa lama tunggu?
A: 2-5 menit

Q: Pipeline fail, apa yang dilakukan?
A: Read error → Fix code → Push again

Q: Apakah SQL Injection bisa terjadi di Spring?
A: Tidak, jika pakai parameterized queries

RESOURCES:
📄 QUICK_REFERENCE.md - 10 min read
📄 README_PIPELINE_AND_SECURITY.md - 30 min read
📄 PIPELINE_DOCUMENTATION.md - 60 min read
📄 MATERI_PEMBELAJARAN_CI_CD_SECURITY.md - This file

Open Floor for Questions!

[Icon: Question mark]
```

---

## SLIDE 27: THANK YOU & RESOURCES

```
TITLE: Thank You!

WHAT WE LEARNED:
✅ CI/CD Pipeline fundamentals
✅ 7 jobs & their purposes
✅ 6 OWASP vulnerabilities
✅ How to write secure code
✅ Security testing practices

YOU CAN NOW:
✅ Understand modern DevOps
✅ Build secure applications
✅ Use pipeline for quality assurance
✅ Identify & prevent vulnerabilities

RESOURCES FOR DEEPER LEARNING:
📚 All documentation files in repo
📚 GitHub Actions official docs
📚 OWASP Top 10 website
📚 Spring Security documentation

NEXT TOPIC: [Next week's topic]

[Background: Success celebration]
```

---

## 📌 TIPS UNTUK PRESENTASI

```
GENERAL:
✅ Jangan terlalu banyak text di slide
✅ Gunakan visuals & diagrams
✅ Demo adalah yang paling powerful
✅ Berinteraksi dengan students
✅ Ask "Ada yang tidak mengerti?" frequently

TIMING:
- Slide 1-3: 5 min (Intro)
- Slide 4-10: 20 min (Pipeline overview)
- Slide 11-19: 60 min (OWASP & code examples)
- Slide 20-23: 20 min (Lab exercises)
- Slide 24-27: 10 min (Wrap up)
Total: ~115 minutes

INTERACTION:
- After each vulnerability, ask: "Questions?"
- During lab exercise, walk around help students
- Call on students for answers
- Encourage participation
- Let them type/code along

DEMO BEST PRACTICES:
- Use large font size (18pt+)
- Zoom in if needed (120%+)
- Use terminal/editor with syntax highlighting
- Show real output, not just slides
- Let students see actual execution
```

---

Semoga slide outline ini membantu! Silakan customize sesuai kebutuhan kelas Anda. 🚀📊

