# 🚀 CI/CD Pipeline dengan Security Checks - Spring Catalog API

Dokumentasi lengkap untuk GitHub Actions CI/CD pipeline yang mencakup build, testing, code quality, security scanning, dan deployment.

## 📋 Table of Contents

1. [Overview Pipeline](#overview-pipeline)
2. [Jobs & Stages](#jobs--stages)
3. [Security Checks](#security-checks)
4. [Setup Instructions](#setup-instructions)
5. [Running Locally](#running-locally)
6. [GitHub Secrets Configuration](#github-secrets-configuration)
7. [Understanding Reports](#understanding-reports)

---

## Overview Pipeline

### Pipeline Flow

```
┌─────────────────────────────────────────────────────────────────┐
│                    GitHub Actions CI/CD                          │
└─────────────────────────────────────────────────────────────────┘
                              │
                    ┌─────────┴─────────┐
                    ▼                   ▼
              ┌────────────┐      ┌──────────────┐
              │   BUILD    │      │   Unit Test  │
              │  (Maven)   │      │  (JUnit)     │
              └────────────┘      └──────────────┘
                    │                   │
                    └─────────┬─────────┘
                              ▼
              ┌────────────────────────────────┐
              │   Code Quality Checks          │
              │  - SpotBugs                    │
              │  - Checkstyle                  │
              │  - PMD                         │
              └────────────────────────────────┘
                              │
              ┌───────────────┼───────────────┐
              ▼               ▼               ▼
        ┌──────────┐    ┌──────────┐    ┌──────────┐
        │  OWASP   │    │  SonarQube │   │  Trivy   │
        │Dependency│   │  Analysis   │   │  Scanner │
        │  Check   │    │             │   │          │
        └──────────┘    └──────────────┘   └──────────┘
                              │
              ┌───────────────┴───────────────┐
              ▼                               ▼
        ┌────────────────┐          ┌────────────────┐
        │ Docker Build   │          │ Docker Scan    │
        │ & Push         │          │ (Trivy)        │
        └────────────────┘          └────────────────┘
                              │
              ┌───────────────┴───────────────┐
              ▼                               ▼
        ┌────────────────┐          ┌────────────────┐
        │   Deploy       │          │  Notification  │
        │  (Optional)    │          │  & Tracking    │
        └────────────────┘          └────────────────┘
```

---

## Jobs & Stages

### 1️⃣ **BUILD** Job
**Status:** Essential | **On:** Every push & PR

```yaml
Job Name: build
Trigger: Push ke main/develop, PR ke main/develop
Steps:
  ✓ Checkout code
  ✓ Setup JDK 21
  ✓ Maven clean package (skip tests)
  ✓ Upload JAR artifact (retained 5 days)
  ✓ Upload build logs

Outputs:
  - app-jar (artifact)
  - build-logs (artifact)
```

**Command yang dijalankan:**
```bash
mvn clean package -DskipTests
```

---

### 2️⃣ **UNIT TESTS** Job
**Status:** Essential | **Depends On:** build

```yaml
Job Name: unit-tests
Steps:
  ✓ Checkout code
  ✓ Setup JDK 21
  ✓ Run Maven tests (JUnit)
  ✓ Publish test results ke GitHub
  ✓ Upload test reports
  ✓ Generate code coverage

Outputs:
  - test-results (artifact)
  - JUnit report di PR
```

**Command yang dijalankan:**
```bash
mvn clean test -DforkCount=1
```

**Coverage:** Test reports di-publish ke GitHub UI

---

### 3️⃣ **CODE QUALITY** Job
**Status:** Important | **Depends On:** build

**Tools yang digunakan:**

| Tool | Purpose | Severity |
|------|---------|----------|
| **SpotBugs** | Detect potential bugs | High |
| **Checkstyle** | Code style validation | Medium |
| **PMD** | Code analysis & issues | Medium |
| **JaCoCo** | Code coverage measurement | Medium |

**Commands:**
```bash
# Bug detection
mvn spotbugs:check

# Style validation
mvn checkstyle:check

# Code analysis
mvn pmd:check

# Coverage report
mvn jacoco:report
```

**Configuration Files:**
- `spotbugs-exclude.xml` - SpotBugs exclusions
- `checkstyle.xml` - Code style rules

---

### 4️⃣ **SECURITY SCAN** Job
**Status:** Critical | **Depends On:** build

**Tools yang digunakan:**

#### A. OWASP Dependency-Check
```
Purpose: Scan Maven dependencies untuk known vulnerabilities
CVE Database: National Vulnerability Database (NVD)
Fail Threshold: MEDIUM

Output:
  - JSON report
  - SARIF format (untuk GitHub Security)
```

**Apa yang di-scan:**
- Maven dependencies (pom.xml)
- Transitive dependencies
- Known CVEs dalam libraries

**Example Vulnerabilities yang tertangkap:**
- Log4Shell (CVE-2021-44228)
- Jackson deserialization (CVE-2017-7525)
- Vulnerable Spring versions
- dan ratusan CVE lainnya

#### B. Trivy Scanner
```
Purpose: Scan filesystem untuk misconfiguration dan secrets
Severity Levels: CRITICAL, HIGH, MEDIUM, LOW

Scans:
  - Configuration files
  - Container images
  - Secret patterns
```

---

### 5️⃣ **SONARQUBE ANALYSIS** Job
**Status:** Important | **Depends On:** build

```yaml
Metrics yang diukur:
  - Code Maintainability
  - Security Hotspots
  - Code Smells
  - Technical Debt
  - Duplications
  - Coverage gaps

Requirements:
  - SonarQube Server (self-hosted atau SonarCloud)
  - SONAR_HOST_URL secret
  - SONAR_TOKEN secret
```

**Setup SonarCloud (Free):**
1. Go to https://sonarcloud.io
2. Login dengan GitHub
3. Create new organization
4. Add secrets ke GitHub:
   - `SONAR_HOST_URL`: https://sonarcloud.io
   - `SONAR_TOKEN`: Token dari SonarCloud

---

### 6️⃣ **CONTAINER BUILD** Job
**Status:** Important | **Depends On:** [unit-tests, code-quality, security-scan]

```yaml
Job Name: container-build
Trigger: main atau develop branch push

Steps:
  ✓ Setup Docker Buildx
  ✓ Login ke GitHub Container Registry (ghcr.io)
  ✓ Build Docker image (multi-stage)
  ✓ Push ke registry
  ✓ Scan image dengan Trivy
  ✓ Upload scan results ke GitHub Security

Image Tagging:
  - latest (untuk default branch)
  - branch name (e.g., main, develop)
  - commit SHA
  - semantic version (jika tag)

Registry: ghcr.io/your-org/spring-catalog-api
```

**Dockerfile Features:**
- Multi-stage build (smaller image)
- Non-root user (security)
- Health check
- JVM tuning untuk container

---

### 7️⃣ **DEPLOY** Job
**Status:** Optional | **Trigger:** main branch push only

```yaml
Job Name: deploy
Condition: github.ref == 'refs/heads/main'

Steps:
  ✓ Create GitHub deployment record
  ✓ Display deployment info
  ✓ Notification

Configuration:
  environment: production
  required_contexts: []
```

**Manual Deployment:**
```bash
# Pull image
docker pull ghcr.io/your-org/spring-catalog-api:latest

# Run container
docker run -d \
  -p 8081:8081 \
  -e JWT_SECRET=your-secret \
  -e SPRING_PROFILES_ACTIVE=prod \
  ghcr.io/your-org/spring-catalog-api:latest

# Verify
curl http://localhost:8081/health
```

---

## Security Checks

### 🔐 OWASP Top 10 Coverage

Pipeline mengcover celah keamanan berikut:

| OWASP Risk | Check Method | Tool |
|-----------|--------------|------|
| **Broken Access Control** | Unit tests, Integration tests | JUnit + Spring Security Test |
| **Cryptographic Failures** | Dependency scan, Code review | OWASP DC, Trivy |
| **Injection (SQL, Command)** | SAST, Dependency check | Trivy, SonarQube |
| **Insecure Design** | Code analysis | PMD, SpotBugs |
| **Security Misconfiguration** | Trivy, Container scan | Trivy, Docker analysis |
| **Vulnerable Components** | Dependency-Check | OWASP DC |
| **Authentication Failures** | Unit tests | JUnit |
| **XSS (Cross-Site Scripting)** | PMD rules, Code review | PMD, manual review |
| **CSRF Protection** | Spring Security config | Config review |
| **Using Components with Known Vulns** | Dependency-Check | OWASP DC |

### Security Scanning Details

#### OWASP Dependency-Check
```
Fail Condition: MEDIUM severity atau lebih tinggi
Database: NVD (National Vulnerability Database)
Update: Otomatis saat pipeline jalan

Output Format:
  - JSON: dependency-check-report.json
  - SARIF: dependency-check-report.sarif (GitHub Security)
  
Interpretasi Hasil:
  ✓ Green: No vulnerabilities
  ⚠️ Yellow: Medium/Low vulnerabilities (warning)
  🔴 Red: High/Critical vulnerabilities (fail)
```

#### Trivy Scanner
```
Scan Type: FileSystem (untuk source code)
Severity: CRITICAL, HIGH (minimum)
Checks:
  - Misconfigured settings
  - Hardcoded secrets
  - Insecure defaults
  - Vulnerable files

Output: SARIF format → GitHub Security tab
```

#### Container Scan
```
Scan Type: Image (Docker container)
Triggers: Setelah Docker build
Database: Trivy vulnerability database
Checks:
  - Base OS vulnerabilities
  - Package manager vulnerabilities
  - Application vulnerabilities

Result: Uploaded ke GitHub Security → "Trivy (Container)" tab
```

---

## Setup Instructions

### Prerequisites
- GitHub repository dengan Spring Catalog API
- Java 21 installed (locally)
- Maven 3.8+
- Docker (untuk local testing)

### Step 1: Create Workflow Files

```bash
# Create workflows directory
mkdir -p .github/workflows

# Copy ci-cd-pipeline.yml to this directory
cp ci-cd-pipeline.yml .github/workflows/

# Copy configuration files
cp spotbugs-exclude.xml .
cp checkstyle.xml .
```

### Step 2: Update pom.xml

Pastikan sudah ada plugins untuk:
- Maven Surefire (testing)
- JaCoCo (coverage)
- SpotBugs (bug detection)
- Checkstyle (style)
- PMD (analysis)
- SonarQube (metrics)

✅ Sudah included dalam file pom.xml yang kami update.

### Step 3: Commit & Push

```bash
git add .github/workflows/ci-cd-pipeline.yml
git add spotbugs-exclude.xml
git add checkstyle.xml
git add pom.xml
git commit -m "Setup: CI/CD Pipeline dengan Security Checks"
git push origin main
```

### Step 4: Configure GitHub Secrets (Optional)

Go to: Repository → Settings → Secrets and Variables → Actions

**Jika menggunakan SonarCloud:**
```
SONAR_HOST_URL=https://sonarcloud.io
SONAR_TOKEN=xxxxx (dari SonarCloud)
```

**Jika menggunakan self-hosted SonarQube:**
```
SONAR_HOST_URL=https://sonarqube.company.com
SONAR_LOGIN=token
```

---

## Running Locally

### Unit Tests
```bash
# Run all tests
mvn clean test

# Run specific test class
mvn test -Dtest=ApplicationTests

# Run with coverage
mvn clean test jacoco:report
# Report at: target/site/jacoco/index.html
```

### Code Quality Checks
```bash
# SpotBugs
mvn spotbugs:gui
mvn spotbugs:check

# Checkstyle
mvn checkstyle:check

# PMD
mvn pmd:check

# All quality checks
mvn clean verify
```

### Security Scanning
```bash
# Install OWASP Dependency-Check CLI
# https://jeremylong.github.io/DependencyCheck/dependency-check_cli.html

dependency-check.sh --project "Spring Catalog" --scan . --format JSON

# Or use Maven plugin
mvn org.owasp:dependency-check-maven:check
```

### Docker Build & Test
```bash
# Build image
docker build -t spring-catalog:local .

# Run container
docker run -d -p 8081:8081 spring-catalog:local

# Test
curl http://localhost:8081/health

# Stop
docker stop $(docker ps -q --filter ancestor=spring-catalog:local)
```

### Scan Docker Image
```bash
# Install Trivy
# https://github.com/aquasecurity/trivy

trivy image spring-catalog:local

# Output in JSON
trivy image --format json spring-catalog:local > scan-results.json
```

---

## GitHub Secrets Configuration

### For SonarCloud (Free & Recommended)

1. **Go to SonarCloud:**
   - https://sonarcloud.io
   - Sign up dengan GitHub account

2. **Create Organization:**
   - Click "Create new organization"
   - Select GitHub org
   - Create

3. **Create Project:**
   - Add new project
   - Select your repository
   - Setup SonarCloud

4. **Get Token:**
   - Go to: Account → Security → Tokens
   - Generate new token
   - Copy token

5. **Add Secrets di GitHub:**
   - Repo → Settings → Secrets and Variables → Actions
   - New repository secret:
     - Name: `SONAR_HOST_URL`
     - Value: `https://sonarcloud.io`
   - New repository secret:
     - Name: `SONAR_TOKEN`
     - Value: `paste-your-token-here`

---

## Understanding Reports

### 1. Build Reports

**Location:** Actions → Build → Artifacts

```
app-jar/
  └── spring.catalog.api-0.0.1-SNAPSHOT.jar

build-logs/
  └── target/ (whole directory)
```

### 2. Test Reports

**Location:** Actions → Unit Tests → Summary

Akan terlihat:
- ✅ Total tests
- ⏱️ Execution time
- 📊 Pass/fail rate

**Detail:** Click test name untuk lihat stack trace

### 3. Code Quality Reports

**Location:** Artifacts → quality-reports

```
target/site/
├── index.html (main report)
├── spotbugs.html (bug analysis)
├── checkstyle-result.xml
├── pmd.html
└── jacoco/ (coverage)
    └── index.html
```

### 4. OWASP Dependency-Check Report

**Location:** 
- Artifacts → owasp-dependency-check-report
- GitHub → Security tab → Vulnerabilities

**Report Contents:**
```json
{
  "reportSchema": "1.4",
  "vulnerabilities": [
    {
      "source": "NVD",
      "cve": "CVE-2021-44228",
      "severity": "CRITICAL",
      "dependency": "log4j-core:2.14.1",
      "description": "...",
      "references": [...]
    }
  ]
}
```

**How to fix:**
1. Click pada CVE link untuk details
2. Update dependency version
3. Commit dan push
4. Pipeline akan re-scan

### 5. SonarQube Analysis

**Location:** 
- SonarCloud dashboard (jika setup)
- Pipeline logs (jika self-hosted)

**Metrics:**
```
Maintainability Rating: A-E
Security Rating: A-E
Reliability Rating: A-E
Coverage: Percentage
Duplications: Percentage
Technical Debt: Time estimate
```

### 6. GitHub Security Tab

**Location:** Repository → Security → Vulnerabilities

Shows:
- 🔴 OWASP Dependency-Check findings
- 🔴 Trivy findings (filesystem)
- 🔴 Trivy findings (container)

Each dapat di-dismiss atau akan auto-resolve jika dependency di-update.

---

## Best Practices

### ✅ Code Quality

```java
// GOOD: Clear naming, proper validation
@PostMapping("/products")
public ProductResponse createProduct(
    @Valid @RequestBody ProductCreateRequest request) {
    
    // Validation sudah dilakukan by @Valid
    return productService.createProduct(request);
}

// BAD: Poor naming, no validation
@PostMapping("/p")
public ProductResponse c(@RequestBody Map request) {
    // Potential SQL injection, no validation
}
```

### ✅ Security

```java
// GOOD: Secure password storage
@Component
public class PasswordEncoderConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

// GOOD: Proper JWT validation
@PostMapping("/auth/login")
public AuthResponse login(@Valid @RequestBody LoginRequest request) {
    // Authentication & token generation
}

// BAD: Plaintext password
password = request.getPassword(); // Never store plaintext!
```

### ✅ Testing

```java
// GOOD: Comprehensive test with security
@SpringBootTest
class ProductControllerTest {
    @Test
    void shouldReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/products"))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldReturnProductsWithValidToken() throws Exception {
        // Get valid token first
        mockMvc.perform(get("/api/products")
            .header("Authorization", "Bearer " + token))
            .andExpect(status().isOk());
    }
}
```

---

## Troubleshooting

### ❌ Build Fails: Maven Plugin Not Found

**Error:**
```
Plugin not found: org.apache.maven.plugins:maven-spotbugs-plugin:4.8.3.1
```

**Solution:**
```bash
# Clean cache
mvn clean

# Update plugins
mvn -U clean package
```

### ❌ Tests Fail: Database Connection

**Error:**
```
java.sql.SQLException: Unable to get a connection
```

**Solution:**
Pastikan H2 database configuration di pom.xml:
```xml
<dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <scope>runtime</scope>
</dependency>
```

### ❌ Docker Push Fails: Authentication

**Error:**
```
denied: permission_denied: User is not authorized
```

**Solution:**
- Verify GITHUB_TOKEN has `packages: write` permission
- Check workflow permissions di Actions settings

### ❌ SonarQube Error: No Server URL

**Error:**
```
Please provide the following mandatory parameters: sonar.host.url
```

**Solution:**
Jangan gunakan SonarQube jika tidak di-setup. Comment atau skip:
```yaml
# sonarqube-analysis:
#   # Commented out - setup SonarCloud first
```

---

## Demo & Validation

### ✅ Checklist Setelah Setup

- [ ] Workflow file ada di `.github/workflows/ci-cd-pipeline.yml`
- [ ] Configuration files ada (spotbugs-exclude.xml, checkstyle.xml)
- [ ] pom.xml sudah di-update dengan plugins
- [ ] Git commit & push ke main/develop
- [ ] Check GitHub Actions untuk:
  - [ ] ✅ Build job successful
  - [ ] ✅ Unit tests passed
  - [ ] ✅ Code quality checks completed
  - [ ] ✅ Security scans completed
- [ ] Review artifacts dan reports

### 🎯 Expected Results

**Pipeline Status:** ✅ All checks passed

**Artifacts Generated:**
- ✅ app-jar (JAR file)
- ✅ test-results (JUnit XML)
- ✅ quality-reports (HTML)
- ✅ owasp-dependency-check-report (JSON)

**Security Tab Shows:**
- ✅ Dependency vulnerabilities (jika ada)
- ✅ Trivy findings (jika ada)

**Docker Image:**
- ✅ Image built & pushed ke ghcr.io
- ✅ Image scanned dengan Trivy

---

## Resources

- **GitHub Actions:** https://docs.github.com/en/actions
- **Spring Boot Testing:** https://spring.io/guides/gs/testing-web/
- **OWASP Top 10:** https://owasp.org/www-project-top-ten/
- **Dependency-Check:** https://jeremylong.github.io/DependencyCheck/
- **SonarQube:** https://www.sonarsource.com/
- **Trivy:** https://github.com/aquasecurity/trivy
- **Docker Security:** https://docs.docker.com/engine/security/

---

**Dibuat untuk:** Spring Catalog API - Week 10 Lecture  
**Last Updated:** 2024  
**Status:** ✅ Production Ready
