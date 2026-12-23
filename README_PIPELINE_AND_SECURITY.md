# 📚 Spring Catalog API - CI/CD Pipeline & Security Documentation

## 🎯 Ringkasan Komprehensif

Dokumentasi lengkap untuk implementasi **GitHub Actions CI/CD Pipeline** dengan **Security Checks (OWASP)** dan **Unit Testing** pada Spring Catalog API.

---

## 📂 Struktur File Documentation

```
spring.catalog.api/
├── .github/workflows/
│   └── ci-cd-pipeline.yml          ← MAIN PIPELINE FILE
├── Dockerfile                       ← Container image configuration
├── pom.xml                          ← Maven config dengan plugins
├── spotbugs-exclude.xml             ← SpotBugs configuration
├── checkstyle.xml                   ← Code style configuration
│
├── PIPELINE_DOCUMENTATION.md        ← Panduan lengkap CI/CD Pipeline
├── OWASP_CONCEPT_1_SQL_INJECTION.md ← Detailed SQL Injection tutorial
├── OWASP_1_TO_1_SQL_MAPPING.md      ← 1:1 SQL Query ke Java Code
├── OWASP_CONCEPTS_BEGINNER.md       ← Fundamental security concepts
│
└── src/
    └── test/java/.../
        ├── ApplicationTests.java    ← Existing tests
        ├── SecurityTests.java       ← NEW: Security-focused tests
        └── ...existing tests
```

---

## 🚀 Quick Start Guide

### Step 1: Siapkan Environment
```bash
# Navigate ke project directory
cd /path/to/spring.catalog.api

# Verify Java & Maven
java -version          # Should be Java 21
mvn -version          # Should be Maven 3.8+

# Verify Git
git --version
```

### Step 2: Commit Pipeline Files ke Repository
```bash
# Semua file sudah ada, tinggal commit
git add .github/workflows/ci-cd-pipeline.yml
git add Dockerfile
git add spotbugs-exclude.xml
git add checkstyle.xml
git add pom.xml
git add src/test/java/.../SecurityTests.java

git commit -m "Setup: CI/CD Pipeline dengan OWASP Security Checks & Unit Tests"
git push origin main
```

### Step 3: Lihat Pipeline Jalan
- Go to: https://github.com/your-org/spring.catalog.api/actions
- Pilih workflow "CI/CD Pipeline - Build, Test, Security & Deploy"
- Monitor progress di dashboard

### Step 4: Review Results
- Build artifacts → Actions → [Run] → Artifacts
- Test reports → Actions → [Run] → "Unit Tests" job
- Security findings → Repository → Security → Vulnerabilities

---

## 📋 Pipeline Jobs Breakdown

### 1️⃣ BUILD Job
**Waktu:** 2-3 menit  
**Output:** JAR file, build logs

```bash
mvn clean package -DskipTests
```

**Artifacts:**
- `app-jar/spring.catalog.api-*.jar`
- `build-logs/target/*`

---

### 2️⃣ UNIT TESTS Job
**Waktu:** 1-2 menit  
**Depends:** BUILD  
**Output:** Test results, code coverage

```bash
mvn clean test -DforkCount=1
```

**Test Classes Included:**
- ✅ `ApplicationTests.java` - Existing integration tests
- ✅ `SecurityTests.java` - **NEW** Security-focused unit tests
- ✅ Other existing test files

**Coverage:**
- Broken Access Control testing
- Authentication failure testing
- SQL Injection prevention testing
- XSS prevention testing
- Input validation testing

**Artifacts:**
- `test-results/target/surefire-reports/*.xml`
- JUnit report di GitHub UI

---

### 3️⃣ CODE QUALITY Job
**Waktu:** 2-3 menit  
**Depends:** BUILD  
**Output:** Quality reports (HTML)

**Tools yang dijalankan:**

| Tool | Purpose | Severity | Config File |
|------|---------|----------|-------------|
| SpotBugs | Bug detection | Medium | spotbugs-exclude.xml |
| Checkstyle | Code style | Warning | checkstyle.xml |
| PMD | Code analysis | Warning | Built-in rules |
| JaCoCo | Coverage | Info | pom.xml |

**Commands:**
```bash
mvn spotbugs:check
mvn checkstyle:check
mvn pmd:check
mvn jacoco:report
```

**Artifacts:**
- `quality-reports/target/site/index.html` (main dashboard)
- `quality-reports/target/site/spotbugs.html`
- `quality-reports/target/site/pmd.html`
- `quality-reports/target/site/jacoco/`

---

### 4️⃣ SECURITY SCAN Job
**Waktu:** 3-5 menit  
**Depends:** BUILD  
**Output:** Vulnerability reports, SARIF format

**Tools yang dijalankan:**

#### OWASP Dependency-Check
```
Purpose: Scan Maven dependencies untuk CVEs
Database: NVD (National Vulnerability Database)
Fail Level: MEDIUM
```

**Output:**
- `owasp-dependency-check-report.json`
- `owasp-dependency-check-report.sarif` → GitHub Security tab

**Example findings:**
- Log4Shell (CVE-2021-44228)
- Jackson vulnerabilities
- Outdated Spring versions

#### Trivy Scanner (FileSystem)
```
Purpose: Scan source code untuk misconfigurations & secrets
Severity: CRITICAL, HIGH
```

**Output:**
- `trivy-results.sarif` → GitHub Security tab

**Example findings:**
- Hardcoded credentials
- Insecure configurations
- Misconfigured settings

---

### 5️⃣ SONARQUBE ANALYSIS Job
**Waktu:** 2-3 menit (tergantung project size)  
**Depends:** BUILD  
**Output:** Code metrics, quality gates

**Metrics yang diukur:**
- Code Maintainability (Rating: A-E)
- Security Rating (Rating: A-E)
- Reliability Rating (Rating: A-E)
- Code Coverage (%)
- Technical Debt
- Code Smells
- Duplications

**Setup Required:**
- Create account di SonarCloud.io
- Add secrets: `SONAR_HOST_URL`, `SONAR_TOKEN`

**Dashboard:** https://sonarcloud.io/dashboard

---

### 6️⃣ CONTAINER BUILD Job
**Waktu:** 3-5 menit  
**Depends:** [unit-tests, code-quality, security-scan]  
**Trigger:** main atau develop branch push  
**Output:** Docker image, container scan results

**Steps:**
1. Build Docker image (multi-stage)
2. Push ke ghcr.io (GitHub Container Registry)
3. Scan image dengan Trivy
4. Upload scan results ke GitHub Security

**Image Tagging:**
```
ghcr.io/your-org/spring.catalog.api:latest
ghcr.io/your-org/spring.catalog.api:main
ghcr.io/your-org/spring.catalog.api:sha-abc123
```

**Dockerfile Features:**
- ✅ Multi-stage build (smaller image)
- ✅ Non-root user (security)
- ✅ Health check
- ✅ JVM tuning untuk container

---

### 7️⃣ DEPLOY Job (Optional)
**Waktu:** 1 menit  
**Depends:** container-build  
**Trigger:** main branch push only  
**Output:** GitHub deployment record

**Manual Deployment:**
```bash
docker pull ghcr.io/your-org/spring.catalog.api:latest

docker run -d \
  -p 8081:8081 \
  -e JWT_SECRET=your-secret \
  -e SPRING_PROFILES_ACTIVE=prod \
  ghcr.io/your-org/spring.catalog.api:latest

# Verify
curl http://localhost:8081/health
```

---

## 🔐 Security Coverage

### OWASP Top 10 - Pipeline Coverage

| OWASP #1 | Broken Access Control | ✅ Unit Tests, JWT validation |
|----------|----------------------|-------------------------------|
| **OWASP #2** | **Cryptographic Failures** | ✅ BCrypt check, Security tests |
| **OWASP #3** | **SQL Injection** | ✅ Dependency-Check, PMD rules |
| **OWASP #5** | **Security Misconfiguration** | ✅ Trivy, CORS config review |
| **OWASP #6** | **Vulnerable Components** | ✅ OWASP Dependency-Check, Trivy |
| **OWASP #8** | **XSS** | ✅ PMD rules, Security tests |

### Security Test Examples

**File:** `src/test/java/.../SecurityTests.java`

```java
// Broken Access Control
testAccessControlWithoutToken()
testAccessControlWithInvalidToken()

// Authentication
testLoginWithInvalidCredentials()
testLoginWithSqlInjection()

// CORS & Misconfiguration
testCorsPreflightAllowedOrigin()
testCorsPreflightUnauthorizedOrigin()

// XSS Prevention
testXssPreventionInProductName()
testXssPreventionInQueryParams()

// Input Validation
testProductPriceValidation()
testProductNameValidation()
```

---

## 📖 Documentation Files

### 1. PIPELINE_DOCUMENTATION.md
**Target Audience:** DevOps Engineers, Team Leads  
**Length:** Comprehensive  
**Content:**
- Complete pipeline overview
- Job details & requirements
- GitHub Secrets setup
- Understanding reports
- Troubleshooting guide
- Best practices

**Use Case:** Reference guide untuk memahami & maintain pipeline

---

### 2. OWASP_CONCEPT_1_SQL_INJECTION.md
**Target Audience:** Mahasiswa, Junior Developers  
**Length:** Detailed educational  
**Content:**
- Fundamental database concepts
- SQL Injection vulnerability explanation
- Visualized attack diagrams
- Prepared Statement explanation
- Java implementation examples (bad vs good)
- Comparison table
- Testing examples

**Use Case:** Deep dive into SQL Injection untuk mahasiswa pemula

---

### 3. OWASP_1_TO_1_SQL_MAPPING.md
**Target Audience:** Mahasiswa, Developers  
**Length:** Practical examples  
**Content:**
- 1:1 mapping antara SQL query dan Java code
- Vulnerable code examples
- Safe code examples (3 levels)
- Side-by-side comparison
- 5 practical scenarios:
  1. Simple SELECT
  2. SEARCH dengan LIKE
  3. LOGIN validation
  4. UPDATE statement
  5. DELETE statement

**Use Case:** Practical reference untuk menulis secure code

---

### 4. OWASP_CONCEPTS_BEGINNER.md
**Target Audience:** Mahasiswa Pemula  
**Length:** Educational, beginner-friendly  
**Content:**
- Cryptographic Failures (Password Hashing)
  - BCrypt explanation
  - Vulnerable vs safe code
  - Testing examples
- Security Misconfiguration (CORS, Error Handling, Secrets)
  - CORS vulnerability
  - Stack trace exposure
  - Hardcoded secrets
  - Secure implementations
- Cross-Site Scripting (XSS)
  - Attack scenarios
  - innerHTML vs textContent
  - CSP headers
  - Testing

**Use Case:** Fundamental understanding untuk mahasiswa pemula

---

## 🧪 Testing Locally

### Run Unit Tests
```bash
# All tests
mvn clean test

# Specific test class
mvn test -Dtest=SecurityTests

# With coverage
mvn clean test jacoco:report
# Open: target/site/jacoco/index.html
```

### Run Security Checks
```bash
# SpotBugs
mvn spotbugs:gui

# Checkstyle
mvn checkstyle:check

# PMD
mvn pmd:check

# All quality checks
mvn clean verify
```

### Build Docker Image
```bash
# Build
docker build -t spring-catalog:local .

# Run
docker run -d -p 8081:8081 spring-catalog:local

# Test
curl http://localhost:8081/health

# Stop
docker stop $(docker ps -q --filter ancestor=spring-catalog:local)
```

### Scan with Trivy
```bash
# Install
# https://github.com/aquasecurity/trivy

# Scan filesystem
trivy fs .

# Scan image
trivy image spring-catalog:local
```

---

## 🔧 Configuration & Setup

### GitHub Secrets (Optional - for SonarCloud)

**Repository Settings → Secrets and Variables → Actions**

```
SONAR_HOST_URL=https://sonarcloud.io
SONAR_TOKEN=your-token-from-sonarcloud
```

### Environment Variables (for Deployment)

```bash
# .env file (do NOT commit!)
JWT_SECRET=your-production-secret
SPRING_PROFILES_ACTIVE=prod
DATABASE_URL=your-db-url
DATABASE_USER=your-db-user
DATABASE_PASSWORD=your-db-pass
```

### Git Ignore

```
# .gitignore
.env
application-prod.properties
*.key
*.pem
secrets/
target/
.sonar/
```

---

## 📊 Expected Pipeline Results

### ✅ Successful Pipeline Run

```
✅ BUILD              (2-3 min)
  └─ ✅ Compile successful, JAR created

✅ UNIT TESTS        (1-2 min)
  └─ ✅ 42 tests passed, 0 failed
  └─ ✅ Code coverage: 65%

✅ CODE QUALITY      (2-3 min)
  └─ ✅ SpotBugs: 0 High severity bugs
  └─ ✅ Checkstyle: 5 warnings (minor)
  └─ ✅ PMD: 2 minor issues

✅ SECURITY SCAN     (3-5 min)
  └─ ✅ OWASP DC: No critical/high CVEs
  └─ ✅ Trivy: 1 info level finding

✅ SONARQUBE        (2-3 min)
  └─ ✅ Maintainability: A
  └─ ✅ Security: A
  └─ ✅ Reliability: A

✅ CONTAINER BUILD  (3-5 min)
  └─ ✅ Image built: ghcr.io/.../spring.catalog.api:latest
  └─ ✅ Image scan: No critical vulnerabilities

✅ DEPLOY           (1 min)
  └─ ✅ Deployment recorded in GitHub
  └─ ✅ Ready for manual deployment

Total Time: ~15-25 minutes
Status: ✅ ALL PASSED
```

---

## 🎓 Learning Path untuk Mahasiswa

### Week 1: Understand the Pipeline
1. Baca: `PIPELINE_DOCUMENTATION.md` (Overview section)
2. Baca: Pipeline visualization
3. Lihat: GitHub Actions dashboard
4. Pahami: Job dependencies

### Week 2: Security Concepts
1. Baca: `OWASP_CONCEPT_1_SQL_INJECTION.md`
2. Baca: `OWASP_1_TO_1_SQL_MAPPING.md` (1-5 mapping examples)
3. Practice: Write SQL injection vulnerable code, then fix it
4. Test: Run SecurityTests.java

### Week 3: Security Deep Dive
1. Baca: `OWASP_CONCEPTS_BEGINNER.md`
2. Pahami: Cryptographic failures, Misconfiguration, XSS
3. Practice: Implement secure code for each concept
4. Code Review: Review existing code untuk security issues

### Week 4: Pipeline Mastery
1. Baca: `PIPELINE_DOCUMENTATION.md` (complete)
2. Setup: GitHub Secrets (SonarCloud)
3. Trigger: Pipeline dengan manual push
4. Analyze: Review all reports & artifacts
5. Document: Create runbook untuk deployment

---

## ❓ FAQ

**Q: Berapa lama pipeline jalan?**  
A: ~15-25 menit (tergantung project size & server load)

**Q: Apakah semua jobs harus pass?**  
A: Yes, container build & deploy hanya jalan jika unit-tests, code-quality, security-scan PASS

**Q: Bagaimana jika test gagal?**  
A: Pipeline stop, baca error message di GitHub Actions, fix code, push lagi

**Q: Bisakah skip security checks?**  
A: Bisa edit YAML, tapi NOT RECOMMENDED. Security checks itu penting!

**Q: Bagaimana deploy ke production?**  
A: Deploy job create GitHub deployment record. Actual deployment bisa manual atau via CD tools (Kubernetes, ArgoCD, etc)

**Q: Bagaimana jika dependency ada CVE?**  
A: Update dependency di pom.xml, pipeline akan re-scan, CVE harus resolved sebelum deploy

---

## 📚 Additional Resources

- **GitHub Actions:** https://docs.github.com/en/actions
- **Spring Boot:** https://spring.io/projects/spring-boot
- **OWASP Top 10:** https://owasp.org/www-project-top-ten/
- **Dependency-Check:** https://jeremylong.github.io/DependencyCheck/
- **SonarQube:** https://www.sonarsource.com/
- **Trivy:** https://github.com/aquasecurity/trivy
- **Spring Security:** https://spring.io/projects/spring-security

---

## 📞 Support & Questions

Untuk questions atau issues:
1. Check troubleshooting section di `PIPELINE_DOCUMENTATION.md`
2. Review GitHub Actions logs untuk error details
3. Check OWASP documentation files untuk security concepts
4. Contact: (your contact info)

---

**Last Updated:** 2024  
**Status:** ✅ Production Ready  
**Version:** 1.0.0
