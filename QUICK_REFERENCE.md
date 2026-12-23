# 🚀 CI/CD Pipeline & Security - Quick Reference Sheet

**Untuk:** Mahasiswa Java Spring Boot Week 10  
**Topic:** GitHub Actions CI/CD Pipeline + OWASP Security + Unit Tests

---

## 🎯 Apa yang Sudah Dibuat?

```
✅ GitHub Actions Pipeline (.github/workflows/ci-cd-pipeline.yml)
   ├─ BUILD (Maven compile)
   ├─ UNIT TESTS (JUnit)
   ├─ CODE QUALITY (SpotBugs, Checkstyle, PMD)
   ├─ SECURITY SCAN (OWASP Dependency-Check, Trivy)
   ├─ SONARQUBE (Code metrics)
   ├─ DOCKER BUILD & PUSH
   └─ DEPLOY (GitHub deployment)

✅ Security Unit Tests (src/test/java/.../SecurityTests.java)
   ├─ Broken Access Control
   ├─ Authentication Tests
   ├─ SQL Injection Prevention
   ├─ XSS Prevention
   └─ Input Validation

✅ Configuration Files
   ├─ Dockerfile (Multi-stage, secure)
   ├─ pom.xml (Updated with quality plugins)
   ├─ spotbugs-exclude.xml (Bug detection config)
   └─ checkstyle.xml (Code style config)

✅ Documentation (4 educational files)
   ├─ PIPELINE_DOCUMENTATION.md (Comprehensive guide)
   ├─ OWASP_CONCEPT_1_SQL_INJECTION.md (Educational)
   ├─ OWASP_1_TO_1_SQL_MAPPING.md (Practical examples)
   └─ OWASP_CONCEPTS_BEGINNER.md (Fundamental concepts)
```

---

## 📋 7 Pipeline Jobs

| # | Job | Purpose | Duration | Output |
|---|-----|---------|----------|--------|
| 1 | **BUILD** | Maven compile & package | 2-3 min | JAR file |
| 2 | **UNIT TESTS** | Run JUnit tests | 1-2 min | Test report + Coverage |
| 3 | **CODE QUALITY** | SpotBugs, Checkstyle, PMD | 2-3 min | Quality reports (HTML) |
| 4 | **SECURITY SCAN** | OWASP + Trivy scan | 3-5 min | Vulnerability reports |
| 5 | **SONARQUBE** | Code metrics & analysis | 2-3 min | Maintainability score |
| 6 | **DOCKER BUILD** | Build & push container | 3-5 min | Docker image in registry |
| 7 | **DEPLOY** | GitHub deployment record | 1 min | Deployment tracking |

**Total Duration:** ~15-25 minutes

---

## 🔐 Security Coverage

### OWASP Issues yang Di-Cover

```
❌ BROKEN ACCESS CONTROL (IDOR)
   → Solution: JWT validation + ownership check
   → Test: testAccessControlWithoutToken()

❌ CRYPTOGRAPHIC FAILURES (Plaintext passwords)
   → Solution: BCrypt password hashing
   → Tool: Spring Security PasswordEncoder

❌ SQL INJECTION
   → Solution: Prepared Statements (Spring Data JPA)
   → Test: testLoginWithSqlInjection()
   → Tool: Dependency-Check, PMD

❌ CROSS-SITE SCRIPTING (XSS)
   → Solution: Escape HTML, CSP headers
   → Test: testXssPreventionInProductName()
   → Tool: PMD rules

❌ SECURITY MISCONFIGURATION
   → Solution: Limited CORS, error handling
   → Test: testCorsPreflightUnauthorizedOrigin()
   → Tool: Trivy scanner
```

---

## 🧪 Unit Tests Included

**File:** `src/test/java/.../SecurityTests.java`

```
✅ 15+ Security-Focused Tests

Access Control Tests (3):
  • Without token
  • With invalid token
  • With malformed header

Authentication Tests (4):
  • Invalid credentials
  • Empty username
  • Empty password
  • SQL injection attempt

CORS & Configuration Tests (3):
  • Allowed origin preflight
  • Unauthorized origin preflight
  • Error handling (no stack trace)

XSS Prevention Tests (2):
  • XSS in product name
  • XSS in query parameters

Input Validation Tests (3):
  • Price validation
  • Name validation
  • Oversized payload
```

---

## 🚀 How to Use (Step by Step)

### Step 1: Commit to Repository
```bash
git add .github/workflows/ci-cd-pipeline.yml
git add Dockerfile pom.xml spotbugs-exclude.xml checkstyle.xml
git add src/test/java/.../SecurityTests.java
git commit -m "Setup: CI/CD Pipeline dengan Security Checks"
git push origin main
```

### Step 2: Monitor Pipeline
- Go to: GitHub Repository → Actions
- Click: "CI/CD Pipeline - Build, Test, Security & Deploy"
- Watch: Jobs run sequentially

### Step 3: Review Results
```
✅ Artifact → App JAR file
✅ Tests → JUnit report (passed/failed count)
✅ Quality → HTML reports (SpotBugs, Checkstyle, etc)
✅ Security → Vulnerability findings
✅ Docker → Image pushed to ghcr.io
```

---

## 📊 Expected Pipeline Output

### Green (✅ Success)
```
BUILD         ✅ 2:45
  └─ Compile successful

UNIT TESTS    ✅ 1:30
  └─ 42 tests passed, 0 failed
  └─ Coverage: 65%

CODE QUALITY  ✅ 2:15
  └─ SpotBugs: 0 High severity
  └─ Checkstyle: 5 warnings

SECURITY SCAN ✅ 4:20
  └─ OWASP DC: No critical CVEs
  └─ Trivy: 1 info level

SONARQUBE     ✅ 2:30
  └─ Maintainability: A
  └─ Security: A

DOCKER BUILD  ✅ 4:10
  └─ Image: ghcr.io/.../app:latest
  └─ Scan: No critical vulns

DEPLOY        ✅ 0:30
  └─ Deployment recorded

Total: ✅ 18 minutes
```

### Red (❌ Failure)
```
Pipeline berhenti di job yang gagal
Baca error message di GitHub Actions
Fix code, push lagi
Pipeline restart otomatis
```

---

## 🔧 Configuration Quick Reference

### GitHub Secrets (Optional - for SonarCloud)
```
Repository Settings → Secrets → Add:
  SONAR_HOST_URL = https://sonarcloud.io
  SONAR_TOKEN = (from sonarcloud.io)
```

### Environment Variables (for Deployment)
```
# .env (do NOT commit to git!)
JWT_SECRET=your-production-secret
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=your-db-url
```

### Git Ignore
```
# .gitignore
.env
application-prod.properties
*.key
secrets/
```

---

## 📚 Documentation Files - Mana yang Dibaca?

| File | Target | Purpose | Read Time |
|------|--------|---------|-----------|
| **README_PIPELINE_AND_SECURITY.md** | Everyone | Overview & quick start | 15 min |
| **PIPELINE_DOCUMENTATION.md** | DevOps/Leads | Complete pipeline guide | 45 min |
| **OWASP_CONCEPT_1_SQL_INJECTION.md** | Mahasiswa | Understand SQL injection | 30 min |
| **OWASP_1_TO_1_SQL_MAPPING.md** | Developers | Practical examples | 20 min |
| **OWASP_CONCEPTS_BEGINNER.md** | Mahasiswa Pemula | Fundamental concepts | 40 min |

**Rekomendasi untuk Mahasiswa:**
1. Mulai: README_PIPELINE_AND_SECURITY.md
2. Lanjut: OWASP_CONCEPT_1_SQL_INJECTION.md
3. Practice: OWASP_1_TO_1_SQL_MAPPING.md
4. Deep dive: OWASP_CONCEPTS_BEGINNER.md

---

## 🎓 Learning Outcomes

Setelah setup & paham pipeline ini, mahasiswa akan bisa:

✅ Memahami CI/CD pipeline dari A-Z  
✅ Menulis secure code (SQL, passwords, XSS)  
✅ Membuat unit tests untuk security  
✅ Interpret security scan reports  
✅ Deploy Docker containers secara aman  
✅ Fix vulnerabilities di dependencies  
✅ Understand OWASP Top 10 (minimal)  

---

## ⚡ Common Issues & Solutions

| Issue | Cause | Solution |
|-------|-------|----------|
| **Pipeline timeout** | Build too slow | Increase `initial_wait` in YAML |
| **Tests fail** | H2 DB not setup | Check `application.properties` test config |
| **Docker push fails** | Auth issue | Verify GITHUB_TOKEN permission |
| **Sonar errors** | No secrets | Setup SONAR_TOKEN in GitHub secrets |
| **Security warnings** | Old dependencies | Update pom.xml, re-push |

---

## 🏃 Run Tests Locally (Faster Feedback)

```bash
# Unit tests only
mvn clean test

# Specific security tests
mvn test -Dtest=SecurityTests

# Code quality checks
mvn clean verify

# Docker build & test
docker build -t app:test .
docker run -p 8081:8081 app:test
curl http://localhost:8081/health
```

---

## 📌 Key Concepts Explained Simply

### Prepared Statement (SQL Injection Prevention)
```
❌ Bad: "SELECT * WHERE id = " + userInput  (hacker bisa inject)
✅ Good: "SELECT * WHERE id = ?" (SQL & data terpisah)
```

### BCrypt (Password Security)
```
❌ Bad: Store password as plaintext
✅ Good: Hash password with BCrypt (one-way, can't reverse)
```

### CORS (Cross-Site Scripting Prevention)
```
❌ Bad: @CrossOrigin("*")  (semua origin bisa akses)
✅ Good: @CrossOrigin("http://localhost:5500")  (hanya specific origin)
```

### Prepared Statement vs Direct SQL
```
Direct SQL:        Prepared Statement:
❌ Vulnerable      ✅ Safe
❌ Slow            ✅ Fast (pre-compiled)
❌ Manual escape   ✅ Automatic escape
```

---

## 🎯 Success Criteria

Pipeline dianggap SUKSES jika:

- ✅ All 7 jobs completed successfully
- ✅ No CRITICAL/HIGH severity CVEs found
- ✅ All unit tests PASSED
- ✅ Code quality PASSED (no high severity issues)
- ✅ Docker image built & pushed
- ✅ GitHub Security tab shows findings resolved
- ✅ Deployment record created

---

## 📞 Quick Links

- **Pipeline File:** `.github/workflows/ci-cd-pipeline.yml`
- **Security Tests:** `src/test/java/.../SecurityTests.java`
- **Main Docs:** `README_PIPELINE_AND_SECURITY.md`
- **GitHub Actions:** `https://github.com/your-org/your-repo/actions`
- **GitHub Security:** `https://github.com/your-org/your-repo/security`

---

## ✨ Highlights

🎉 **Ini adalah production-grade CI/CD pipeline** yang:
- Mencegah vulnerable code masuk ke production
- Automatically scan dependencies untuk CVEs
- Enforce code quality standards
- Run comprehensive security tests
- Build & push Docker containers
- Track deployments

🎓 **Mahasiswa belajar:**
- Practical security (bukan hanya teori)
- DevOps best practices
- Code quality importance
- Security in SDLC (Software Development Life Cycle)

🚀 **Pipeline ini bisa langsung dipakai di production** dengan minimal tweaks!

---

**Created For:** Spring Catalog API - Week 10  
**Last Updated:** 2024  
**Status:** ✅ Ready to Use  
**Complexity:** Beginner-Friendly (dengan docs yang detailed)
