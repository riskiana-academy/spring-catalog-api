# Assignment Week 12: Login dan Proteksi API dengan JWT

## 📌 Informasi Assignment

**Minggu:** Week 12  
**Topik:** Authentication & Authorization dengan JWT  
**GitHub Repository:** https://github.com/riskiana-academy/spring-catalog-api  
**Deadline:** Sesuai jadwal akademik  

---

## 🎯 Tujuan Pembelajaran

Setelah menyelesaikan assignment ini, Anda mampu:

1. ✅ Menjelaskan alur authentication berbasis JWT dari browser ke backend
2. ✅ Mengimplementasikan login endpoint dengan JWT token generation
3. ✅ Membuat dan memvalidasi JWT signature dengan secret key
4. ✅ Menggunakan JWT filter untuk memeriksa Bearer token pada setiap request
5. ✅ Melindungi endpoint API dengan Spring Security configuration
6. ✅ Mengirim Bearer token dari frontend untuk operasi CRUD
7. ✅ Membuktikan API menolak request yang tidak memiliki token atau token invalid
8. ✅ Memahami perbedaan JWT stateless vs session-based authentication

---

## 📋 Requirement

Sebelum memulai, pastikan Anda sudah:

- [ ] Menyelesaikan praktik Week 10 (Backend Catalog API)
- [ ] Menyelesaikan praktik Week 11 (Frontend Catalog)
- [ ] Memiliki JDK 21 dan Maven Wrapper (`./mvnw.cmd`)
- [ ] MySQL berjalan dengan database `catalog_db`
- [ ] Spring Security dan JJWT dependency sudah ada di `pom.xml`
- [ ] Frontend folder tersedia di `frontend/`
- [ ] VS Code dengan Live Server extension untuk frontend

---

## 🛠️ Implementation Checklist

### Part A: Backend Configuration & JWT Utils

**Deliverable:** Configure JWT secret, implement JwtUtils class, dan setup authentication

**Steps:**

1. **Configure JWT Secret (5 menit)**
   - Buka `src/main/resources/application.properties`
   - Tambahkan: `app.jwt.secret=${JWT_SECRET}`
   - Pastikan secret minimal 32 byte dalam Base64 format
   - Set environment variable `JWT_SECRET` di PowerShell:
     ```powershell
     $env:JWT_SECRET="YourBase64Secret32ByteHere=="
     ```

2. **Implement JwtUtils Class (20 menit)**
   - File: `src/main/java/com/budiluhur/spring/catalog/api/security/JwtUtils.java`
   - Fungsi yang harus ada:
     - `generateToken(String username)` - create JWT dengan 1 jam expiry
     - `extractUsername(String token)` - extract subject dari token
     - `isTokenValid(String token)` - validate signature & expiry
   - Gunakan JJWT library
   - Set expiry time: 3600 detik (1 jam)

3. **Implement JwtAuthenticationFilter (15 menit)**
   - File: `src/main/java/com/budiluhur/spring/catalog/api/security/JwtAuthenticationFilter.java`
   - Extend `OncePerRequestFilter`
   - Extract Bearer token dari header `Authorization`
   - Validate token dan set SecurityContext
   - Jika invalid, clear SecurityContext

4. **Configure Spring Security (10 menit)**
   - File: `src/main/java/com/budiluhur/spring/catalog/api/config/SecurityConfig.java`
   - Rules:
     - `/api/auth/**` - public (login)
     - `/api/products/**` - authenticated
     - `OPTIONS` - public (CORS preflight)
   - Disable: form login, HTTP basic, session creation
   - Add: `JwtAuthenticationFilter` before `UsernamePasswordAuthenticationFilter`

### Part B: Frontend Integration

**Deliverable:** Implement login page, store token, send Bearer token sa setiap API request

**Steps:**

1. **Login Page Enhancement (10 menit)**
   - File: `frontend/login.html` dan `frontend/login.js`
   - Komponen yang perlu:
     - Username input field
     - Password input field
     - Login button
     - Error message display
   - Credentials untuk testing: `admin` / `password123`

2. **Token Storage & Logout (10 menit)**
   - Simpan token di `localStorage.jwtToken` setelah login sukses
   - Tambah logout button di halaman catalog
   - Logout handler: hapus token dan redirect ke login

3. **API Helper Function (10 menit)**
   - File: `frontend/app.js`
   - Buat function: `requestApi(url, options)`
   - Fungsi ini harus:
     - Ambil token dari `localStorage.jwtToken`
     - Tambahkan header: `Authorization: Bearer {token}`
     - Handle 401 response (clear token & redirect to login)
     - Handle error responses gracefully
   - Gunakan function ini untuk semua API calls (GET, POST, PUT, DELETE)

---

## 🧪 Testing Instructions

### Test Case A: API Menolak Request Tanpa Token

**Objective:** Membuktikan endpoint `/api/products` menolak request yang tidak memiliki Bearer token

**Tools:** Postman atau cURL

**Steps:**

1. **Setup Postman:**
   - Buka Postman
   - Create environment: `Catalog API`
   - Tambah variable: `baseUrl = http://localhost:8081`

2. **Test dengan cURL:**
   ```powershell
   # Request tanpa token
   curl -X GET "http://localhost:8081/api/products" `
        -H "Content-Type: application/json"
   ```

3. **Expected Result:**
   - HTTP Status: **401 Unauthorized**
   - Response body: Empty atau error message
   - ⚠️ **Bukan 403 Forbidden** dan **Bukan 302 Redirect**

4. **Test dengan Token Palsu:**
   ```powershell
   # Request dengan token invalid
   curl -X GET "http://localhost:8081/api/products" `
        -H "Authorization: Bearer invalid-token-xyz" `
        -H "Content-Type: application/json"
   ```

5. **Expected Result:**
   - HTTP Status: **401 Unauthorized**
   - Response: Consistent dengan test tanpa token

**Dokumentasi untuk Assignment:**
- Screenshot Postman menunjukkan:
  - Request tab: URL dan headers (tanpa Authorization)
  - Response tab: status 401
  - Timestamps menunjukkan kapan test dilakukan

---

### Test Case B: API Menerima Request Dengan Valid Token

**Objective:** Membuktikan endpoint `/api/products` menerima dan memproses request dengan valid Bearer token

**Tools:** Postman atau Browser DevTools

**Step 1: Login dan Dapatkan Token**

```powershell
# 1. Login dan capture response
curl -X POST "http://localhost:8081/api/auth/login" `
     -H "Content-Type: application/json" `
     -d '{"username":"admin","password":"password123"}'
```

Expected response:
```json
{
  "token": "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMzEwMzIwMCwiZXhwIjoxNzAzMTA2ODAwfQ.SIGNATURE",
  "tokenType": "Bearer"
}
```

**Step 2: Gunakan Token untuk Akses API**

```powershell
# 2. GET dengan valid token
$token = "eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9..."
curl -X GET "http://localhost:8081/api/products" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json"
```

Expected response:
- HTTP Status: **200 OK**
- Body: Array of products (JSON)

**Step 3: Create Product (POST)**

```powershell
# 3. POST dengan valid token
$token = "eyJ0eXAi..."
curl -X POST "http://localhost:8081/api/products" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json" `
     -d '{
       "id": "TEST-JWT-001",
       "name": "JWT Test Product",
       "price": 50000
     }'
```

Expected response:
- HTTP Status: **201 Created**
- Body: Created product object

**Step 4: Update Product (PUT)**

```powershell
# 4. PUT dengan valid token
$token = "eyJ0eXAi..."
curl -X PUT "http://localhost:8081/api/products/TEST-JWT-001" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json" `
     -d '{
       "name": "JWT Test Product - Updated",
       "price": 75000
     }'
```

Expected response:
- HTTP Status: **200 OK**
- Body: Updated product object

**Step 5: Delete Product (DELETE)**

```powershell
# 5. DELETE dengan valid token
$token = "eyJ0eXAi..."
curl -X DELETE "http://localhost:8081/api/products/TEST-JWT-001" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json"
```

Expected response:
- HTTP Status: **204 No Content**
- Body: Empty

**Step 6: Verify Delete (GET)**

```powershell
# 6. Verify product sudah dihapus
$token = "eyJ0eXAi..."
curl -X GET "http://localhost:8081/api/products/TEST-JWT-001" `
     -H "Authorization: Bearer $token" `
     -H "Content-Type: application/json"
```

Expected response:
- HTTP Status: **404 Not Found**

**Dokumentasi untuk Assignment:**
- Screenshots untuk setiap step:
  1. Login response dengan token
  2. POST - 201 Created
  3. PUT - 200 OK
  4. DELETE - 204 No Content
  5. Verify - 404 Not Found
- Atau gunakan Postman Collection export (`.json`)

---

### Test Case C: Browser Testing (Frontend Integration)

**Objective:** Membuktikan frontend dan backend terintegrasi dengan baik

**Steps:**

1. **Start Backend:**
   ```powershell
   # Set JWT_SECRET environment variable
   $env:JWT_SECRET="YourBase64Secret32ByteHere=="
   
   # Start application
   .\mvnw.cmd spring-boot:run
   ```

2. **Start Frontend (Live Server):**
   - Open folder: `frontend/`
   - Right-click `login.html` → Open with Live Server
   - Browser akan membuka: `http://localhost:5500/frontend/login.html`

3. **Test Login:**
   - Input username: `admin`
   - Input password: `password123`
   - Click Login button
   - Expected: Page redirect ke `index.html`

4. **Verify Token di Browser:**
   - Open DevTools (F12)
   - Tab: Application → Local Storage
   - Look for: `jwtToken` key dengan value adalah JWT token
   - Screenshot: Tampilkan local storage dengan token

5. **Verify Request Header:**
   - Stay di DevTools, tab: Network
   - Lakukan aksi: Tambah produk, Edit produk, atau Hapus produk
   - Click pada request `/api/products`
   - Tab: Request Headers
   - Verify ada: `Authorization: Bearer eyJ0eXAi...`
   - Screenshot: Tampilkan Authorization header

6. **Test Logout:**
   - Click tombol "Keluar" (Logout)
   - Expected: Page redirect ke login.html
   - Buka Local Storage lagi, verify `jwtToken` sudah dihapus

7. **Test Direct Access ke Catalog Tanpa Login:**
   - Delete `jwtToken` dari Local Storage
   - Buka URL: `http://localhost:5500/frontend/index.html`
   - Expected: Page redirect ke login.html
   - Verify tidak bisa akses catalog tanpa token

**Dokumentasi untuk Assignment:**
- Screenshots:
  1. Login page dengan credentials
  2. Redirect ke index.html setelah login sukses
  3. Local Storage menunjukkan `jwtToken`
  4. Network tab menunjukkan request header dengan Authorization
  5. Produk berhasil ditambah/diedit/dihapus
  6. Local Storage setelah logout (token kosong)
  7. Redirect ke login saat direct access index.html

---

## 📝 Jawaban Pertanyaan (Why?)

**Jawab pertanyaan-pertanyaan berikut dalam assignment submission:**

### Question 1: Mengapa JWT lebih baik daripada session-based authentication?

**Jawaban yang diharapkan:**
- **Stateless**: Server tidak perlu menyimpan data session di memory/database, lebih scalable
- **Distributed**: Token dapat diverifikasi di server manapun tanpa perlu shared session storage
- **Mobile-friendly**: Cocok untuk aplikasi mobile, single-page apps, dan microservices
- **Bandwidth**: Token dikirim di header setiap request, bukan cookie yang perlu divalidasi di server
- **CORS-friendly**: Tidak ada masalah CORS seperti cookie
- **Ekspirasi otomatis**: Token memiliki expiry time yang built-in

**Contoh dalam implementasi:**
- Anda tidak perlu membuat database session table
- Jika ada 10 instance backend di load balancer, semua bisa verify token dengan secret yang sama
- Frontend bisa menyimpan token di `localStorage` tanpa batasan domain

---

### Question 2: Mengapa secret key harus disimpan di environment variable, bukan di application.properties?

**Jawaban yang diharapkan:**
- **Security**: Environment variable tidak masuk ke git repository, mengurangi risiko expose secret
- **Configuration management**: Berbeda environment (dev, staging, production) bisa punya secret berbeda
- **Best practice**: Secrets harus dipisahkan dari kode source
- **Deployment**: Saat deploy ke production, hanya perlu set environment variable, tidak perlu ubah code

**Contoh dalam implementasi:**
- Jika secret di `application.properties` dan push ke github, siapapun bisa clone dan lihat secret
- Di production, DevOps team bisa set environment variable tanpa ubah aplikasi
- Local development bisa punya secret test, production punya secret real

---

### Question 3: Mengapa JwtAuthenticationFilter harus berjalan sebelum UsernamePasswordAuthenticationFilter?

**Jawaban yang diharapkan:**
- **Filter chain order**: Urutan filter penting untuk prioritas authentication
- **JWT first**: Karena kita ingin handle JWT token terlebih dahulu
- **UsernamePasswordAuthenticationFilter**: Filter ini untuk login form, kita disable di REST API
- **Short-circuit**: Jika JWT valid, request langsung diteruskan tanpa perlu form login
- **Stateless REST**: REST API tidak butuh form login mechanism

**Contoh dalam implementasi:**
```
Request masuk
  → JwtAuthenticationFilter (extract & validate token)
    → Jika valid, set SecurityContext
    → Jika invalid, clear SecurityContext
  → UsernamePasswordAuthenticationFilter (kita disable, skip)
  → Endpoint handler
```

---

### Question 4: Mengapa endpoint `/api/auth/**` harus public, sedangkan `/api/products/**` harus authenticated?

**Jawaban yang diharapkan:**
- **Login endpoint**: User belum punya token, jadi `/api/auth/login` harus accessible
- **Resource endpoint**: Setelah login, user punya token, baru bisa akses `/api/products`
- **Security principle**: Zero-trust untuk resource penting (products), open untuk authentication
- **User flow**: User login terlebih dahulu mendapat token, baru bisa akses resource
- **Prevention**: Tanpa ini, orang yang tidak login juga bisa akses/ubah/hapus products

**Contoh dalam implementasi:**
```
1. User akses /api/auth/login (public, tidak perlu token) → dapat token
2. User kirim request ke /api/products dengan Authorization header (authenticated, perlu token)
3. Jika user tidak ada token, /api/products balik 401
```

---

### Question 5: Mengapa token yang sudah dikirim dari browser masih valid setelah logout di frontend?

**Jawaban yang diharapkan:**
- **Stateless limitation**: JWT tidak bisa dicabut di server, karena server tidak menyimpan state
- **Token validity**: Token tetap valid sampai expiry time, apakah disimpan di browser atau tidak
- **Frontend logout**: Logout hanya menghapus token dari `localStorage` di client side
- **Workaround**: 
  - Gunakan token blacklist/revocation list (tambah complexity)
  - Set expiry time pendek (1 jam)
  - Implement refresh token mechanism
- **Trade-off**: Convenience (stateless) vs Control (session-based)

**Contoh dalam implementasi:**
- Token dibuat dengan expiry 1 jam (3600 detik)
- Jika logout tapi token disalin sebelum logout, token masih valid sampai 1 jam
- Di production, gunakan refresh token + access token untuk mitigasi

---

### Question 6: Mengapa `requestApi` helper di frontend harus handle 401 response?

**Jawaban yang diharapkan:**
- **Token expiry**: Token bisa expiry saat user masih browsing
- **Token revocation**: Backend bisa invalidate token (future enhancement)
- **User experience**: Auto logout lebih baik daripada error page
- **Security**: Jangan cache token yang sudah expired
- **Redirect**: Kembalikan user ke login page agar bisa refresh token

**Contoh dalam implementasi:**
```javascript
if (response.status === 401) {
    localStorage.removeItem('jwtToken');  // Clear expired token
    window.location.replace('login.html');  // Redirect to login
    throw new Error('Session expired');
}
```

---

### Question 7: Bagaimana cara membuktikan bahwa request berisi Authorization header yang correct?

**Jawaban yang diharapkan:**
- **DevTools Network tab**: Inspect request header saat buat produk
- **Postman**: View request saat mengirim dengan bearer token
- **cURL**: Output header dengan flag `-v` atau `-i`
- **Backend logging**: Add log di filter untuk print header
- **HTTP Client**: VS Code REST Client extension

**Contoh dalam implementasi:**

**Menggunakan DevTools:**
1. Open DevTools (F12)
2. Network tab
3. Lakukan aksi (POST produk)
4. Click request `/api/products`
5. Headers tab → Look for `Authorization: Bearer eyJ0eXAi...`

**Menggunakan cURL verbose:**
```powershell
curl -v -X GET "http://localhost:8081/api/products" `
     -H "Authorization: Bearer $token"
```

**Menggunakan Postman:**
1. Send request
2. Tab "Headers" di bawah
3. Lihat `Authorization: Bearer {token}`

---

## 📤 Submission Requirements

**Deliverables yang harus dikumpulkan:**

1. ✅ **Source code** (push ke GitHub)
   - Backend: Semua file Java di implementasi
   - Frontend: `login.html`, `login.js`, `app.js` dengan JWT handling
   - Branch: `main` atau `week12-jwt` (documented)

2. ✅ **Testing Screenshots** (PDF atau Markdown)
   - Test Case A: 2 screenshots (without token, with invalid token)
   - Test Case B: 5 screenshots (login, POST, PUT, DELETE, verify delete)
   - Test Case C: 7 screenshots (browser testing full flow)

3. ✅ **Answers to Questions** (Markdown atau Text file)
   - 7 jawaban lengkap dengan explanations
   - Minimal 100 kata per pertanyaan
   - Include code examples

4. ✅ **Demo Recording** (Optional but recommended)
   - Screen recording menunjukkan:
     - Login flow
     - Token di localStorage
     - Request header di DevTools
     - CRUD operations
     - Logout
   - Duration: 3-5 menit
   - Format: MP4 atau WebM

---

## 🔗 GitHub Submission

**Branch naming:** `week12-jwt` atau `assignment/week12`

**Commit message format:**
```
feat: implement JWT authentication for catalog API

- Add JwtUtils for token generation and validation
- Implement JwtAuthenticationFilter for Bearer token verification
- Configure Spring Security with stateless authentication
- Integrate JWT token handling in frontend
- Add login and logout functionality
- Protect /api/products endpoints with authentication

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>
```

**Push ke repository:**
```powershell
git checkout -b week12-jwt
git add .
git commit -m "feat: implement JWT authentication for catalog API"
git push origin week12-jwt
```

---

## 📚 Reference Materials

- [JWT Introduction](https://jwt.io/)
- [Spring Security Documentation](https://spring.io/projects/spring-security)
- [JJWT Library](https://github.com/jwtk/jjwt)
- [Bearer Token Format (RFC 6750)](https://tools.ietf.org/html/rfc6750)
- [CORS in Spring](https://spring.io/guides/gs/rest-service-cors/)

---

## ⏱️ Time Estimate

| Component | Time |
|-----------|------|
| Backend Configuration | 50 menit |
| Frontend Integration | 30 menit |
| Testing (Test A) | 20 menit |
| Testing (Test B) | 30 menit |
| Testing (Test C) | 30 menit |
| Q&A Answers | 60 menit |
| Documentation | 30 menit |
| **Total** | **~4 jam** |

---

## ✅ Grading Criteria

| Criteria | Weight | Notes |
|----------|--------|-------|
| Backend Implementation | 25% | JwtUtils, Filter, SecurityConfig correct |
| Frontend Integration | 20% | Login, Token storage, Bearer token sending |
| Test Case A Results | 15% | Prove 401 untuk request tanpa/invalid token |
| Test Case B Results | 15% | Prove CRUD dengan valid token |
| Q&A Answers | 15% | Explanation lengkap dan correct |
| Code Quality | 10% | Clean code, proper naming, comments where needed |

---

## 🆘 Troubleshooting

| Issue | Solution |
|-------|----------|
| `Could not resolve placeholder 'JWT_SECRET'` | Set environment variable terlebih dahulu sebelum `mvnw spring-boot:run` |
| `WeakKeyException` | Secret harus minimal 32 byte, gunakan Base64 encoded string |
| Token tidak dikirim ke backend | Verify `localStorage.jwtToken` ada isi, check `requestApi` function add Authorization header |
| 401 pada semua request | Cek secret sama di environment dan JwtUtils, cek token expiry, restart backend |
| Login button tidak bekerja | Verify `AuthController` ada `@CrossOrigin`, check browser console untuk error |
| CORS error di browser | Add `@CrossOrigin(origins = "*")` di `AuthController` dan `ProductController` |

---

**Last Updated:** 2024-12-08  
**Created by:** Copilot SDK  
**For:** Riskiana Academy - Spring Catalog API Course  
