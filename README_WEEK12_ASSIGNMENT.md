# 📚 Week 12 JWT Assignment - Complete Package
## Panduan Lengkap untuk E-Learning Submission

---

## 📦 Package Contents

Saya telah menyiapkan **4 dokumen lengkap** untuk assignment Week 12:

### 1. **ASSIGNMENT_WEEK12_JWT.md** (Main Assignment Document)
   - 📋 Requirement checklist
   - 🛠️ Implementation steps (Part A & B)
   - 🧪 Testing instructions (Test Case A, B, C)
   - 📝 7 Pertanyaan beserta tips jawaban
   - 📊 Grading criteria
   - ⏱️ Time estimate (~4 jam)
   - 🔗 GitHub submission format

**File di:** `C:\data\lecture\week10\spring.catalog.api\ASSIGNMENT_WEEK12_JWT.md`

### 2. **TESTING_GUIDE_WEEK12.md** (Testing Screenshots & Steps)
   - 📸 Screenshot guides untuk setiap test case
   - 🧪 Test Case A: Requests tanpa token (2 scenarios)
   - ✅ Test Case B: Requests dengan valid token (6 scenarios)
   - 🌐 Test Case C: Browser testing full flow (7 scenarios)
   - 🎬 Video demo guide
   - 🛠️ Troubleshooting tips

**File di:** `C:\data\lecture\week10\spring.catalog.api\TESTING_GUIDE_WEEK12.md`

### 3. **QA_ANSWERS_WEEK12.md** (Detailed Q&A)
   - ❓ 5 Pertanyaan lengkap dengan detailed answers
   - 📊 Comparison tables & flow diagrams
   - 💡 Real-world examples
   - 🔐 Security explanations
   - ✍️ Ready-to-submit answers

**File di:** `C:\data\lecture\week10\spring.catalog.api\QA_ANSWERS_WEEK12.md`

### 4. **LAB_GUIDE_WEEK12.md** (Original Lab Guide - Reference)
   - 🎯 Konsep & architecture
   - 📖 Step-by-step implementation
   - 🔧 Configuration guide
   - 🚀 Application startup

**File di:** `C:\data\lecture\week10\spring.catalog.api\LAB_GUIDE_WEEK12.md`

---

## 🎯 Quick Start Guide

### Step 1: Understand Requirements (30 menit)
1. Baca: **ASSIGNMENT_WEEK12_JWT.md** - Section "🎯 Tujuan Pembelajaran"
2. Review: **LAB_GUIDE_WEEK12.md** - Section "Alur Konsep"
3. Checklist: Part A & B implementation requirements

### Step 2: Implement Backend (50 menit)
Follow instructions di **ASSIGNMENT_WEEK12_JWT.md** → "Part A: Backend Configuration & JWT Utils"

**Files to create/modify:**
- ✅ `src/main/resources/application.properties` - Add JWT_SECRET
- ✅ `src/main/java/.../security/JwtUtils.java` - Create new
- ✅ `src/main/java/.../security/JwtAuthenticationFilter.java` - Create new
- ✅ `src/main/java/.../config/SecurityConfig.java` - Modify/Create

### Step 3: Implement Frontend (30 menit)
Follow instructions di **ASSIGNMENT_WEEK12_JWT.md** → "Part B: Frontend Integration"

**Files to modify:**
- ✅ `frontend/login.html` - Add form fields
- ✅ `frontend/login.js` - Login handler + token storage
- ✅ `frontend/app.js` - requestApi helper + Bearer token

### Step 4: Test (120 menit)
1. **Test A** (20 menit): Follow TESTING_GUIDE_WEEK12.md → "Test Case A"
   - Verify 401 without token
   - Take 2 screenshots

2. **Test B** (30 menit): Follow TESTING_GUIDE_WEEK12.md → "Test Case B"
   - Login → GET → POST → PUT → DELETE
   - Take 5 screenshots (B.1 to B.6)

3. **Test C** (30 menit): Follow TESTING_GUIDE_WEEK12.md → "Test Case C"
   - Browser full flow testing
   - Take 7 screenshots (C.1 to C.7)

4. **Document Results**: Compile screenshots into PDF atau Markdown

### Step 5: Answer Questions (60 menit)
1. Baca: **QA_ANSWERS_WEEK12.md** - 5 pertanyaan dengan detailed answers
2. Modify: Gunakan sebagai template, tambahkan code examples Anda sendiri
3. Write: 150+ kata per pertanyaan

### Step 6: Submit (30 menit)
1. Push ke GitHub dengan branch: `week12-jwt`
2. Create Markdown/PDF file dengan:
   - Testing screenshots
   - Q&A answers
3. Upload ke e-learning platform

---

## 🔗 GitHub URL untuk Assignment

**Repository:** https://github.com/riskiana-academy/spring-catalog-api

**Expected branch:** `week12-jwt` atau `assignment/week12`

**Commit format:**
```bash
git checkout -b week12-jwt
git add .
git commit -m "feat: implement JWT authentication for catalog API

- Add JwtUtils for token generation and validation
- Implement JwtAuthenticationFilter for Bearer token verification
- Configure Spring Security with stateless authentication
- Integrate JWT token handling in frontend
- Add login and logout functionality
- Protect /api/products endpoints with authentication

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>"
git push origin week12-jwt
```

---

## 📋 Deliverables Checklist

### Code (GitHub)
- [ ] JwtUtils.java implemented
- [ ] JwtAuthenticationFilter.java implemented
- [ ] SecurityConfig.java configured
- [ ] application.properties updated
- [ ] login.html completed
- [ ] login.js with token storage
- [ ] app.js with requestApi helper & Bearer token
- [ ] All files pushed to `week12-jwt` branch

### Testing Documentation
- [ ] Test Case A - Screenshot 1 (No auth)
- [ ] Test Case A - Screenshot 2 (Invalid token)
- [ ] Test Case B - Screenshot 1 (Login 200)
- [ ] Test Case B - Screenshot 2 (GET 200)
- [ ] Test Case B - Screenshot 3 (POST 201)
- [ ] Test Case B - Screenshot 4 (PUT 200)
- [ ] Test Case B - Screenshot 5 (DELETE 204)
- [ ] Test Case B - Screenshot 6 (Verify 404)
- [ ] Test Case C - Screenshot 1 (Login UI)
- [ ] Test Case C - Screenshot 2 (Token in localStorage)
- [ ] Test Case C - Screenshot 3 (Authorization header)
- [ ] Test Case C - Screenshot 4 (Create product)
- [ ] Test Case C - Screenshot 5 (Edit product)
- [ ] Test Case C - Screenshot 6 (Delete product)
- [ ] Test Case C - Screenshot 7 (Logout)

### Q&A Answers (PDF/Markdown)
- [ ] Q1: Mengapa JWT lebih baik (200+ kata)
- [ ] Q2: Mengapa secret di environment variable (200+ kata)
- [ ] Q3: Mengapa filter order penting (200+ kata)
- [ ] Q4: Mengapa /api/auth public, /api/products authenticated (200+ kata)
- [ ] Q5: Bagaimana verify Authorization header (200+ kata)

### Optional
- [ ] Demo video recording (3-5 menit)
- [ ] Code walkthrough document
- [ ] Additional security improvements

---

## ⏱️ Time Breakdown

| Phase | Duration | Tasks |
|-------|----------|-------|
| Understanding | 30 min | Read docs, understand architecture |
| Backend Impl | 50 min | JwtUtils, Filter, SecurityConfig |
| Frontend Impl | 30 min | Login, Token storage, Bearer token |
| Testing A | 20 min | 401 without/with invalid token |
| Testing B | 30 min | Login, CRUD with token |
| Testing C | 30 min | Browser full flow |
| Q&A Answers | 60 min | Write 5 answers (200+ words each) |
| Documentation | 20 min | Compile screenshots, format |
| **Total** | **~4.5 hours** | Complete assignment |

---

## 🛠️ Environment Setup

### Before Starting

1. **Set JWT_SECRET Environment Variable** (PowerShell)
   ```powershell
   # Generate or set secret (minimum 32 bytes, Base64 encoded)
   $env:JWT_SECRET="YourBase64Secret32ByteHere=="
   
   # Verify
   Write-Host $env:JWT_SECRET
   ```

2. **Ensure MySQL Running**
   ```powershell
   # Check database
   mysql -u root -p
   > USE catalog_db;
   > SHOW TABLES;
   ```

3. **Verify Project Structure**
   ```
   spring.catalog.api/
   ├── src/main/java/com/budiluhur/spring/catalog/api/
   │   ├── controller/
   │   │   ├── AuthController.java (should exist)
   │   │   └── ProductController.java
   │   ├── security/
   │   │   ├── JwtUtils.java (CREATE)
   │   │   └── JwtAuthenticationFilter.java (CREATE)
   │   ├── config/
   │   │   └── SecurityConfig.java (MODIFY)
   │   └── ...
   ├── frontend/
   │   ├── login.html (MODIFY)
   │   ├── login.js (MODIFY)
   │   ├── app.js (MODIFY)
   │   └── ...
   └── pom.xml (verify Spring Security & JJWT)
   ```

4. **Port Configuration**
   - Backend: `8081` (verify di application.properties)
   - Frontend Live Server: `5500` (or your configured port)
   - Ensure both are accessible

---

## 🎓 Learning Outcomes

Setelah menyelesaikan assignment, Anda akan bisa:

1. ✅ Explain JWT architecture dan benefits
2. ✅ Implement token generation dengan expiry
3. ✅ Create JWT filter untuk validate Bearer token
4. ✅ Configure Spring Security dengan stateless auth
5. ✅ Handle token storage di frontend localStorage
6. ✅ Send Authorization header di setiap API request
7. ✅ Test authentication dengan Postman & browser DevTools
8. ✅ Distinguish antara 401, 403, dan 404 responses
9. ✅ Implement logout mechanism
10. ✅ Understand stateless vs session-based auth

---

## 📚 Reference Materials

### JWT & Security
- 🔗 [JWT.io - JWT Introduction](https://jwt.io/)
- 🔗 [RFC 7519 - JSON Web Token (JWT)](https://tools.ietf.org/html/rfc7519)
- 🔗 [RFC 6750 - Bearer Token](https://tools.ietf.org/html/rfc6750)

### Spring Security
- 🔗 [Spring Security Official Docs](https://spring.io/projects/spring-security)
- 🔗 [Spring Security Architecture](https://spring.io/guides/topicals/spring-security-architecture)
- 🔗 [Custom Security Filter](https://spring.io/guides/gs/securing-web/)

### JJWT Library
- 🔗 [JJWT GitHub](https://github.com/jwtk/jjwt)
- 🔗 [JJWT Usage Examples](https://github.com/jwtk/jjwt#overview)

### Web Standards
- 🔗 [CORS Explained](https://developer.mozilla.org/en-US/docs/Web/HTTP/CORS)
- 🔗 [HTTP Authentication](https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication)

---

## 🆘 Support & Troubleshooting

### Common Issues

**Issue 1: `Could not resolve placeholder 'JWT_SECRET'`**
- **Cause**: Environment variable tidak di-set
- **Fix**: 
  ```powershell
  $env:JWT_SECRET="YourSecret12345678901234567890"
  ./mvnw.cmd spring-boot:run
  ```

**Issue 2: `WeakKeyException`**
- **Cause**: Secret kurang dari 32 bytes
- **Fix**: Generate 32+ byte secret dalam Base64

**Issue 3: Token tidak dikirim ke backend**
- **Cause**: Frontend requestApi function incomplete
- **Fix**: Verify localStorage.jwtToken ada isi, check Bearer header

**Issue 4: CORS error di browser**
- **Cause**: Backend tidak allow cross-origin
- **Fix**: Add `@CrossOrigin(origins = "*")` di controller

**Issue 5: 401 pada semua request meski token ada**
- **Cause**: Secret mismatch atau token expired
- **Fix**: Logout & login ulang, verify secret sama

### Getting Help

1. Check **ASSIGNMENT_WEEK12_JWT.md** → "🆘 Troubleshooting" section
2. Review **TESTING_GUIDE_WEEK12.md** → "Common Issues During Testing"
3. Check backend logs: `./mvnw.cmd spring-boot:run` output
4. Check browser console: F12 → Console tab
5. Check network requests: F12 → Network tab

---

## 📝 Submission Checklist

Before submitting, verify:

- [ ] All backend files implemented and working
- [ ] Frontend login & token storage functional
- [ ] All test cases passed with screenshots
- [ ] GitHub branch `week12-jwt` with all code
- [ ] Testing documentation in PDF/Markdown
- [ ] Q&A answers complete (5 questions, 200+ words each)
- [ ] Code follows conventions (clean, well-formatted)
- [ ] No hardcoded secrets in code
- [ ] Environment variable JWT_SECRET set properly

---

## 🎉 Success Criteria

Assignment dianggap **COMPLETE** jika:

✅ **Code**: Backend & Frontend fully implemented  
✅ **Testing**: All 3 test cases passed dengan evidence  
✅ **Documentation**: Screenshots & Q&A answers submitted  
✅ **Security**: No secrets hardcoded, proper env setup  
✅ **Quality**: Code clean, working, no errors  

---

**Last Updated:** 2024-12-08  
**Created by:** Copilot SDK  
**For:** Riskiana Academy  
**Course:** Spring Catalog API Development  

---

## 📞 Quick Links

| Resource | Link |
|----------|------|
| GitHub Repo | https://github.com/riskiana-academy/spring-catalog-api |
| Assignment Doc | ASSIGNMENT_WEEK12_JWT.md |
| Testing Guide | TESTING_GUIDE_WEEK12.md |
| Q&A Answers | QA_ANSWERS_WEEK12.md |
| Lab Guide | LAB_GUIDE_WEEK12.md |

**Selamat mengerjakan! 🚀**
