# Question & Answer - Week 12 JWT Assignment
## Detailed Answers for E-Learning Submission

---

## Q1: Mengapa JWT lebih baik daripada session-based authentication?

### Answer:

JWT (JSON Web Token) memiliki beberapa keunggulan signifikan dibanding session-based authentication:

#### 1. **Stateless Architecture**
- **JWT**: Server tidak perlu menyimpan informasi session di memory, database, atau cache
- **Session-based**: Server harus maintain session store untuk setiap user yang login
- **Impact**: JWT lebih scalable untuk aplikasi dengan traffic tinggi

```
Session-based flow:
Browser → Server → Check SessionStore → Allow/Deny

JWT flow:
Browser → Server → Verify Signature → Allow/Deny
(No session store needed)
```

#### 2. **Distributed Systems & Microservices**
- **JWT**: Token dapat diverifikasi oleh **any server** menggunakan shared secret
- **Session-based**: Memerlukan shared session store (Redis, Database) across servers
- **Contoh implementasi**:
  - 3 backend servers di load balancer
  - User login ke Server A, dapat token
  - User request ke Server B atau C
  - **JWT**: Server B/C bisa verify token langsung (stateless)
  - **Session**: Server B/C perlu query central session store

#### 3. **Mobile & Cross-Domain Friendly**
- **JWT**: Dapat dikirim di Authorization header, bekerja everywhere
- **Session**: Cookie berbasis domain, kompleks untuk cross-domain/CORS
- **Contoh**:
  ```javascript
  // JWT - Simple
  headers: { 'Authorization': 'Bearer token123' }
  
  // Session - Complex
  // Perlu setup CORS cookie policy, withCredentials, SameSite
  ```

#### 4. **Automatic Expiration**
- **JWT**: Token sudah embed expiry time (`exp` claim)
- **Session**: Harus manage session timeout terpisah
- **Benefit**: Automatic invalidation tanpa server intervention

#### 5. **Performance**
- **JWT**: 1 crypto operation (verify signature) per request
- **Session**: 1 database/cache lookup per request
- **Result**: Crypto lebih cepat dari I/O

#### 6. **Comparison Table**

| Aspect | JWT | Session |
|--------|-----|---------|
| Scalability | Excellent | Good |
| Infrastructure | Minimal | Requires session store |
| Microservices | Native support | Needs shared store |
| CORS | Easy | Complex |
| Mobile support | Excellent | Good |
| Stateless | Yes | No |
| Backend servers | Can scale freely | Need sticky sessions |

#### 7. **Real-world Implementation in Lab**
Di assignment ini, Anda tidak perlu buat table `sessions` atau manage session timeout. Backend hanya perlu menyimpan JWT secret, semua request bisa diverifikasi stateless.

---

## Q2: Mengapa secret key harus disimpan di environment variable, bukan di application.properties?

### Answer:

Menyimpan secret di environment variable adalah security best practice penting:

#### 1. **Source Code Security**
- **Problem**: Jika secret ada di `application.properties` yang di-commit ke git
  ```
  # BAD - file akan ter-upload ke GitHub
  app.jwt.secret=MyVerySecretKey12345678901234567890
  ```
- **Risk**: Siapapun clone repository bisa lihat secret
- **Impact**: Jika repo public, secret exposed ke seluruh internet

**Solusi**:
```properties
# GOOD - hanya placeholder, actual value di environment
app.jwt.secret=${JWT_SECRET}
```

#### 2. **Different Secrets Per Environment**
Setiap environment butuh secret berbeda:

| Environment | Secret | Storage |
|-------------|--------|---------|
| Development | `DevSecret12345678` | Local env variable |
| Staging | `StagingSecret12345678` | Server env variable |
| Production | `ProdSecretXYZ12345` | Secrets manager (Vault, AWS Secrets) |

```bash
# Development - Local PowerShell
$env:JWT_SECRET="DevSecret12345678"

# Production - Kubernetes secret
kubectl set env deployment/api JWT_SECRET=ProdSecretXYZ12345
```

#### 3. **Compliance & Auditing**
- **Environment variables**: Dapat di-audit dan di-rotate
- **Code files**: Sulit di-audit, perlu rotate code + redeploy
- **Requirement**: Banyak compliance (PCI-DSS, ISO) require secrets terpisah dari code

#### 4. **Easy Rotation**
Saat secret compromise, dapat di-rotate tanpa redeploy:

```bash
# Change secret
export JWT_SECRET="NewSecretValue"

# Application akan gunakan secret baru saat restart
# Tidak perlu git commit, build, deploy ulang
```

#### 5. **Developers vs DevOps**
- **Developers**: Punya access ke source code
- **DevOps**: Manage production secrets
- **Benefit**: Developers tidak perlu tahu production secrets
- **Implementasi**: Hanya DevOps set production `JWT_SECRET`

#### 6. **Local Development Setup**
```powershell
# Local development - set temporary secret
$env:JWT_SECRET="LocalTestSecret12345678901234567890"

# Aplikasi baca dari environment, bukan dari file
./mvnw spring-boot:run

# Secret tidak di-track oleh git
# (PowerShell env vars tidak di-commit)
```

#### 7. **Implementation in Lab**

```properties
# application.properties - PUBLIC (OK to commit)
app.jwt.secret=${JWT_SECRET}
```

```powershell
# PowerShell - PRIVATE (Never commit)
# Run sebelum ./mvnw spring-boot:run
$env:JWT_SECRET="YourBase64Secret32ByteHere=="
```

#### 8. **What if secret in properties?**
Jika accidental commit terjadi:
1. Secret sudah di git history (tidak bisa unhide)
2. Perlu rotate secret production-wide
3. Bisa expose ke seluruh team
4. Compliance issue

---

## Q3: Mengapa JwtAuthenticationFilter harus berjalan sebelum UsernamePasswordAuthenticationFilter?

### Answer:

Filter chain order di Spring Security sangat critical untuk security dan functionality:

#### 1. **Filter Chain Architecture**
Spring Security menjalankan filters dalam urutan tertentu:

```
Incoming Request
    ↓
[JwtAuthenticationFilter] ← Kita tambah ini
    ↓
[UsernamePasswordAuthenticationFilter]
    ↓
[OtherFilters...]
    ↓
[SecurityContext] - Decide allow/deny
    ↓
Controller Handler
    ↓
Response
```

#### 2. **Why JWT First?**
Karena REST API menggunakan stateless authentication, kita ingin:

```
Priority 1: Check JWT token (REST API way)
Priority 2: Check form login (Web browser way) - DISABLED
```

#### 3. **Implementation Order**
```java
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // ... other config ...
            .addFilterBefore(
                jwtAuthenticationFilter,  // ← Our filter
                UsernamePasswordAuthenticationFilter.class  // ← Before this
            );
        return http.build();
    }
}
```

#### 4. **What if order reversed?**
Jika `UsernamePasswordAuthenticationFilter` berjalan duluan:

```
❌ WRONG ORDER:
Request /api/products + Bearer Token
    ↓
UsernamePasswordAuthenticationFilter (expects form data, not Bearer token)
    ↓
Result: Tidak tahu token is valid
    ↓
JwtAuthenticationFilter (runs too late)
    ↓
Result: 401 Unauthorized (incorrect reject)
```

#### 5. **Correct Flow**
```
✅ CORRECT ORDER:
Request /api/products + Bearer Token
    ↓
JwtAuthenticationFilter
    ├─ Extract token dari header Authorization
    ├─ Validate signature & expiry
    ├─ Set SecurityContext dengan username
    ↓
UsernamePasswordAuthenticationFilter (runs but no-op, JWT sudah handled)
    ↓
Result: Request diizinkan, 200 OK
```

#### 6. **Why not disable UsernamePasswordAuthenticationFilter?**
Karena kami sudah menonaktifkan form login:
```java
.formLogin(form -> form.disable())
.httpBasic(basic -> basic.disable())
```

Jadi filter ini tidak akan process apapun, harmless.

#### 7. **Multiple Authentication Methods**
Suatu aplikasi mungkin support:
- **REST API**: JWT via Authorization header
- **Web UI**: Form login via POST

Order yang tepat:
1. JwtAuthenticationFilter (REST)
2. UsernamePasswordAuthenticationFilter (Form)

Kedua bisa coexist, tergantung request type.

---

## Q4: Mengapa endpoint `/api/auth/**` harus public, sedangkan `/api/products/**` harus authenticated?

### Answer:

Authorization configuration harus sesuai dengan security model aplikasi:

#### 1. **User Flow & Access**
```
Scenario 1: Brand new user
  ├─ Belum login (tidak punya token)
  ├─ Akses /api/auth/login (PUBLIC) → Dapat token
  └─ Sekarang bisa akses /api/products (AUTHENTICATED)

Scenario 2: Hacker tanpa credentials
  ├─ Tidak bisa akses /api/auth/login (need correct username/password)
  ├─ Tidak bisa akses /api/products (need token)
  └─ Result: Completely blocked
```

#### 2. **Spring Security Configuration**
```java
.authorizeHttpRequests(auth -> auth
    .requestMatchers("/api/auth/**").permitAll()  // ← Public
    .requestMatchers("/api/products/**").authenticated()  // ← Protected
    .anyRequest().permitAll()
)
```

#### 3. **Why /api/auth public?**
Karena user **belum punya token**, jadi **harus bisa** akses login endpoint:

```
User login process:
1. Browser POST /api/auth/login (PUBLIC - no token needed)
2. Backend verify username/password
3. Backend return JWT token
4. Browser save token
5. Browser can now akses /api/products (AUTHENTICATED)
```

Jika `/api/auth` require token juga:
```
❌ DEADLOCK:
1. User ingin login
2. Need /api/auth/login
3. /api/auth/login require token
4. Need login untuk dapat token
5. DEADLOCK - tidak bisa login!
```

#### 4. **Why /api/products authenticated?**
Karena products adalah resource penting yang harus dilindungi:

```
Product operations:
- GET /api/products (Read all)
- POST /api/products (Create)
- PUT /api/products/{id} (Update)
- DELETE /api/products/{id} (Delete)

Security requirement:
- Hanya authorized users bisa perform operations
- Hanya yang sudah login (punya token) diizinkan
- Orang random tidak bisa ubah/hapus products
```

#### 5. **Threat Prevention**
```
Threat 1: Unauthorized DELETE
Hacker: DELETE /api/products/PROD001
No token → 401 Unauthorized → Blocked ✓

Threat 2: Credential brute force
Hacker: POST /api/auth/login {"username":"admin","password":"try123"}
Wrong credentials → 401 Unauthorized → Blocked ✓
(Hacker dapat try, tapi akan fail dengan wrong password)

Threat 3: Bypass login
Hacker: GET /api/products
No token → 401 Unauthorized → Blocked ✓
(Direct access ke products tanpa login blocked)
```

#### 6. **Access Control Matrix**

| Endpoint | Public | With Token | Expected |
|----------|--------|-----------|----------|
| POST /api/auth/login | ✅ | N/A | 200 OK (if correct credentials) |
| GET /api/products | ❌ | ✅ | 401 if no token; 200 if valid |
| POST /api/products | ❌ | ✅ | 401 if no token; 201 if valid |
| PUT /api/products/{id} | ❌ | ✅ | 401 if no token; 200 if valid |
| DELETE /api/products/{id} | ❌ | ✅ | 401 if no token; 204 if valid |

#### 7. **Frontend Protection vs Backend Protection**
```
Frontend (login.html):
- Check localStorage.jwtToken
- If empty → redirect to login
- Purpose: User experience

Backend (SecurityConfig):
- Check Authorization header
- If invalid → return 401
- Purpose: Security enforcement

Both are needed!
- Frontend: prevent user confusion
- Backend: prevent bypass (direct API calls)
```

---

## Q5: Bagaimana cara membuktikan Authorization header dikirim dengan correct?

### Answer:

Ada beberapa cara untuk verify Authorization header dikirim ke server:

#### 1. **Browser DevTools - Network Tab (Easiest)**

**Steps:**
1. Open DevTools (F12)
2. Click **Network** tab
3. Perform action (create/edit/delete product)
4. Find request ke `/api/products`
5. Click request
6. Look for **Request Headers** section
7. Find: `Authorization: Bearer eyJ0eXAi...`

**Screenshot evidence:**
```
Request Headers:
  Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...
  Content-Type: application/json
  Accept: application/json
```

#### 2. **Postman - Authorization Tab**

**Steps:**
1. Create request (GET, POST, PUT, DELETE)
2. Click **Authorization** tab
3. Type: **Bearer Token**
4. Token: `{{jwtToken}}` atau paste token
5. Click **Send**
6. Response tabs show:
   - **Headers** tab → shows what was sent
   - **Code** snippet → shows raw request

**Evidence in Postman:**
```
Authorization header sent:
> Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...

Response:
< 200 OK
(If token is valid and correct)
```

#### 3. **cURL with Verbose Flag**

```powershell
# PowerShell with -v (verbose)
curl -v -X GET "http://localhost:8081/api/products" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json"
```

**Output shows:**
```
> GET /api/products HTTP/1.1
> Host: localhost:8081
> Authorization: Bearer eyJ0eXAi...  ← Proof header sent
> Content-Type: application/json
>
< HTTP/1.1 200 OK
< Content-Type: application/json
<
[products list...]
```

#### 4. **Backend Logging (Verification)**

Tambah log di `JwtAuthenticationFilter`:

```java
@Override
protected void doFilterInternal(HttpServletRequest request, ...) {
    String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
    
    // Log untuk verifikasi
    System.out.println("Authorization header: " + authorization);
    
    if (authorization != null && authorization.startsWith("Bearer ")) {
        String token = authorization.substring(7);
        System.out.println("Extracted token: " + token.substring(0, 20) + "...");
        
        if (jwtUtils.isTokenValid(token)) {
            String username = jwtUtils.extractUsername(token);
            System.out.println("Token valid for user: " + username);
            // set SecurityContext...
        }
    }
}
```

**Output:**
```
Authorization header: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...
Extracted token: eyJ0eXAiOiJKV1QiLCJhbGc...
Token valid for user: admin
```

#### 5. **VS Code REST Client Extension**

Buat file `.http` atau `.rest`:

```http
### Get products with token
GET http://localhost:8081/api/products
Authorization: Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...
Content-Type: application/json

### Response will show:
# Headers sent:
# Authorization: Bearer eyJ0eXAi...
#
# Response: 200 OK
# [products...]
```

#### 6. **Verification Checklist**

| Method | Difficulty | Speed | Best For |
|--------|-----------|-------|----------|
| DevTools Network | Easy | Fast | Local testing |
| Postman | Easy | Fast | API testing |
| cURL verbose | Medium | Medium | Automation |
| Backend logging | Hard | Slow | Debugging |
| VS Code REST | Medium | Fast | Development |

#### 7. **What to verify**

Pastikan:
- ✅ Header name exactly: `Authorization` (case-sensitive pada beberapa server)
- ✅ Format: `Bearer {token}` (space between Bearer and token)
- ✅ Token value: Long Base64 string starting with `eyJ0`
- ✅ Present dalam EVERY request ke `/api/products`
- ✅ Absent saat access `/api/auth/login` (tidak perlu token)

---

**Assignment Submission:**
- Jawab semua 5 pertanyaan di atas
- Minimal 150 kata per pertanyaan
- Include code examples
- Include screenshots dari DevTools/Postman
- Lampirkan evidence dari testing

---

