# 📚 Week 12 JWT Assignment - Index & Submission Guide
## Panduan Lengkap untuk Upload ke E-Learning

---

## 🎯 Assignment Overview

**Judul:** Login dan Proteksi API dengan JWT  
**Minggu:** Week 12  
**Topik:** Authentication & Authorization  
**Durasi:** ~4-5 jam  
**GitHub Repo:** https://github.com/riskiana-academy/spring-catalog-api  

---

## 📄 Document Files Overview

### 1. **README_WEEK12_ASSIGNMENT.md** ⭐ START HERE
**Purpose:** Quick start guide & overview  
**Content:**
- 📦 Package contents summary
- 🎯 Quick start steps (5 phases)
- 📋 Deliverables checklist
- ⏱️ Time breakdown
- 🛠️ Environment setup

**Use when:** First time opening assignment

---

### 2. **ASSIGNMENT_WEEK12_JWT.md** ⭐ MAIN DOCUMENT
**Purpose:** Complete assignment specification  
**Content:**
- 📌 Assignment info & GitHub URL
- 🎯 Learning objectives (8 points)
- 📋 Requirements checklist
- 🛠️ Implementation guide (Part A: Backend, Part B: Frontend)
- 🧪 Testing instructions (Test A, B, C)
- 📝 7 Pertanyaan beserta tips jawaban
- 📊 Grading criteria & rubric
- 🆘 Troubleshooting guide

**Use when:** 
- Need complete assignment specification
- Want to understand what exactly needs to be done
- During implementation phase

**Key sections:**
```
Part A: Backend - Configure JWT, implement JwtUtils, Filter, SecurityConfig
Part B: Frontend - Implement login, token storage, Bearer token sending
Test A: Prove API rejects request tanpa/invalid token
Test B: Prove API accepts request dengan valid token (CRUD operations)
Test C: Browser testing full flow (login, CRUD, logout)
Q&A: 7 pertanyaan dengan tips jawaban
```

---

### 3. **LAB_GUIDE_WEEK12.md** 📖 REFERENCE
**Purpose:** Detailed technical implementation guide  
**Content:**
- 🎯 Praktik objectives (6 points)
- 📋 Persiapan requirements
- 🔄 Alur konsep (sequence diagram)
- 📖 Langkah-langkah implementasi (10 steps)
- 🧪 Testing instructions (browser & Postman)
- 🆘 Troubleshooting table
- 🔐 Security notes

**Use when:**
- Need detailed step-by-step implementation
- Want to understand JWT architecture
- Need code snippets & examples

**Benefits:**
- Complete code examples
- Detailed explanations
- Security considerations

---

### 4. **TESTING_GUIDE_WEEK12.md** 📸 SCREENSHOT GUIDE
**Purpose:** Step-by-step testing with screenshot examples  
**Content:**
- 🧪 Test Case A: 2 scenarios (without token, invalid token)
- ✅ Test Case B: 6 scenarios (login → CRUD)
- 🌐 Test Case C: 7 scenarios (browser full flow)
- 🎬 Video demo guide
- 🛠️ Common issues during testing
- 📊 Testing summary table

**Use when:**
- Doing testing phase
- Need to know what screenshots to take
- Unsure how to test specific scenario
- Want to verify correct behavior

**Key features:**
- ASCII mockups showing expected results
- Step-by-step Postman instructions
- cURL command examples
- Browser DevTools guidance
- Expected status codes & responses

---

### 5. **QA_ANSWERS_WEEK12.md** ✍️ Q&A REFERENCE
**Purpose:** Detailed answers untuk 5 pertanyaan assignment  
**Content:**
- Q1: Mengapa JWT lebih baik (stateless, distributed, mobile-friendly)
- Q2: Mengapa secret di environment variable (security, compliance)
- Q3: Mengapa filter order penting (authentication priority)
- Q4: Mengapa /auth public, /products authenticated (security model)
- Q5: Bagaimana verify Authorization header (DevTools, Postman, logging)

**Use when:**
- Writing Q&A answers
- Need understanding of key concepts
- Want detailed explanations with examples

**Each answer includes:**
- Main concept explanation
- Real-world examples
- Code snippets
- Comparison tables
- Security implications

---

## 🚀 How to Use This Package

### For Students Submitting Assignment

**1. Initial Setup (Day 1 - 30 min)**
```
1. Read: README_WEEK12_ASSIGNMENT.md
2. Understand: Assignment objectives & requirements
3. Setup: Environment variable JWT_SECRET
4. Verify: MySQL running, project structure ok
```

**2. Implementation (Day 2 - 3 hours)**
```
1. Follow: ASSIGNMENT_WEEK12_JWT.md → Part A (Backend)
2. Follow: ASSIGNMENT_WEEK12_JWT.md → Part B (Frontend)
3. Use: LAB_GUIDE_WEEK12.md for detailed code examples
4. Test: Each component during implementation
```

**3. Testing (Day 3 - 2 hours)**
```
1. Follow: TESTING_GUIDE_WEEK12.md → Test Case A (20 min)
   - Take 2 screenshots
   - Document results
   
2. Follow: TESTING_GUIDE_WEEK12.md → Test Case B (30 min)
   - Take 6 screenshots (B.1 to B.6)
   - Verify all CRUD operations
   
3. Follow: TESTING_GUIDE_WEEK12.md → Test Case C (30 min)
   - Take 7 screenshots (C.1 to C.7)
   - Test full browser flow
   
4. Compile: Screenshots into PDF/Markdown
```

**4. Q&A Answers (Day 4 - 1.5 hours)**
```
1. Read: QA_ANSWERS_WEEK12.md (all 5 answers)
2. Understand: Concepts & explanations
3. Write: Your own answers (200+ words each)
4. Include: Code examples from your implementation
5. Format: Markdown or PDF
```

**5. Submission (Day 5 - 1 hour)**
```
1. Git:
   - git checkout -b week12-jwt
   - git add . (all code changes)
   - git commit -m "feat: implement JWT auth..."
   - git push origin week12-jwt
   
2. Document:
   - Create: WEEK12_SUBMISSION.md or WEEK12_SUBMISSION.pdf
   - Include:
     - Testing screenshots
     - Q&A answers
     - Brief walkthrough
   
3. Upload to E-Learning:
   - Zip file containing:
     - WEEK12_SUBMISSION.pdf
     - GitHub branch link
     - Any additional files
```

---

### For Instructors

**1. Reviewing Submission**
```
Check:
- Backend: JwtUtils, Filter, SecurityConfig implemented correctly
- Frontend: Login, token storage, Bearer token sending working
- Testing: All test cases passed with evidence (screenshots)
- Q&A: 5 answers with explanations (200+ words each)
- Code quality: Clean, well-formatted, no hardcoded secrets
- Security: Proper environment variable usage
```

**Use grading criteria in ASSIGNMENT_WEEK12_JWT.md → Grading Criteria section**

**2. Reference Materials**
```
Use these files for:
- Creating rubric: See ASSIGNMENT_WEEK12_JWT.md → Grading Criteria
- Checking implementation: See LAB_GUIDE_WEEK12.md → Langkah-langkah
- Verifying testing: See TESTING_GUIDE_WEEK12.md → Expected Results
- Understanding concepts: See QA_ANSWERS_WEEK12.md → Detailed Explanations
```

---

## 📋 Content Summary

### Files in This Package

| File | Size | Purpose | Use For |
|------|------|---------|---------|
| README_WEEK12_ASSIGNMENT.md | ~12 KB | Overview & quick start | Getting started |
| ASSIGNMENT_WEEK12_JWT.md | ~20 KB | Main assignment spec | Implementation & submission |
| LAB_GUIDE_WEEK12.md | ~25 KB | Technical guide | Detailed implementation |
| TESTING_GUIDE_WEEK12.md | ~26 KB | Testing walkthrough | Testing phase & screenshots |
| QA_ANSWERS_WEEK12.md | ~15 KB | Q&A reference | Understanding concepts |

**Total:** ~98 KB of documentation

---

## ✅ Deliverables Checklist

### Code (Push to GitHub)
- [ ] JwtUtils.java - JWT token generation & validation
- [ ] JwtAuthenticationFilter.java - Bearer token filter
- [ ] SecurityConfig.java - Spring Security configuration
- [ ] application.properties - JWT_SECRET placeholder
- [ ] login.html - Login form UI
- [ ] login.js - Login handler & token storage
- [ ] app.js - requestApi helper with Bearer token

**Branch:** `week12-jwt` or `assignment/week12`

### Testing Documentation
- [ ] 2 screenshots for Test Case A
- [ ] 6 screenshots for Test Case B
- [ ] 7 screenshots for Test Case C
- [ ] Total: 15 screenshots in PDF/Markdown

### Q&A Answers
- [ ] Q1: JWT advantages (200+ words)
- [ ] Q2: Secret in environment variable (200+ words)
- [ ] Q3: Filter order importance (200+ words)
- [ ] Q4: Auth vs products authorization (200+ words)
- [ ] Q5: Verify Authorization header (200+ words)

### Documentation
- [ ] WEEK12_SUBMISSION.pdf or Markdown file
- [ ] Include all screenshots
- [ ] Include all Q&A answers
- [ ] Include GitHub branch link

---

## 🎓 Learning Path

**Prerequisites (before starting):**
- Week 10: Backend Catalog API (ProductController, entities)
- Week 11: Frontend Catalog (HTML, JavaScript)
- Understanding: HTTP, REST API, JSON

**During this assignment:**
1. JWT concepts & benefits
2. Token generation with JJWT library
3. Spring Security filters & authentication
4. Stateless architecture
5. Frontend token handling
6. API testing with Postman
7. Browser DevTools for debugging

**After this assignment:**
- Ready for refresh token implementation
- Ready for role-based access control (RBAC)
- Ready for API key authentication
- Understanding: Security best practices

---

## 🔗 GitHub Submission Format

```bash
# Create new branch
git checkout -b week12-jwt

# Make your changes
# - Implement backend (JwtUtils, Filter, SecurityConfig)
# - Implement frontend (login, app.js with Bearer token)
# - Test everything

# Commit with proper message
git commit -m "feat: implement JWT authentication for catalog API

- Add JwtUtils for token generation and validation
- Implement JwtAuthenticationFilter for Bearer token verification
- Configure Spring Security with stateless authentication
- Integrate JWT token handling in frontend
- Add login and logout functionality
- Protect /api/products endpoints with authentication

Co-authored-by: Copilot <223556219+Copilot@users.noreply.github.com>"

# Push to remote
git push origin week12-jwt

# Create Pull Request on GitHub (optional but recommended)
```

**Repository:** https://github.com/riskiana-academy/spring-catalog-api

---

## ⏰ Time Management

| Phase | Time | Tasks |
|-------|------|-------|
| **Preparation** | 30 min | Setup, read docs |
| **Backend** | 50 min | JwtUtils, Filter, SecurityConfig |
| **Frontend** | 30 min | Login, token storage, Bearer |
| **Testing** | 100 min | Test A, B, C with screenshots |
| **Q&A** | 60 min | Write 5 answers |
| **Documentation** | 20 min | Compile & format |
| **Submission** | 20 min | Git push & upload |
| **Total** | **~310 min (5 hours)** | Complete assignment |

**Recommendation:** Spread across 2-3 days for better learning

---

## 🎯 Success Criteria

Your assignment will be graded based on:

1. **Backend Implementation (25%)**
   - JwtUtils correctly generates/validates tokens
   - Filter properly extracts Bearer token
   - SecurityConfig properly protects endpoints

2. **Frontend Integration (20%)**
   - Login page works
   - Token stored in localStorage
   - Bearer token sent on every request

3. **Test Case A (15%)**
   - Proof: 401 without token
   - Proof: 401 with invalid token
   - Screenshots showing correct behavior

4. **Test Case B (15%)**
   - Proof: All CRUD operations work with token
   - Login returns 200 + token
   - POST returns 201
   - PUT returns 200
   - DELETE returns 204
   - Screenshots showing correct responses

5. **Q&A Answers (15%)**
   - 5 answers provided
   - Minimum 200 words each
   - Demonstrates understanding
   - Includes relevant examples

6. **Code Quality (10%)**
   - Clean code
   - Proper naming conventions
   - No hardcoded secrets
   - Proper error handling

---

## 🆘 If You Get Stuck

**Problem: Don't know where to start**
→ Read: README_WEEK12_ASSIGNMENT.md → Quick Start Guide

**Problem: Understand JWT concepts**
→ Read: QA_ANSWERS_WEEK12.md → Q1 (JWT advantages)

**Problem: Stuck on implementation**
→ Read: LAB_GUIDE_WEEK12.md → Langkah-langkah (step by step)

**Problem: Testing not working**
→ Read: TESTING_GUIDE_WEEK12.md → Expected results

**Problem: 401 errors everywhere**
→ Read: ASSIGNMENT_WEEK12_JWT.md → Troubleshooting section

**Problem: Can't answer Q&A**
→ Read: QA_ANSWERS_WEEK12.md → Use as reference & modify

---

## 📞 Support Resources

| Resource | Link/Location |
|----------|---|
| GitHub Repository | https://github.com/riskiana-academy/spring-catalog-api |
| JWT Official | https://jwt.io/ |
| Spring Security Docs | https://spring.io/projects/spring-security |
| JJWT Library | https://github.com/jwtk/jjwt |
| MDN - HTTP Auth | https://developer.mozilla.org/en-US/docs/Web/HTTP/Authentication |

---

## 📝 Notes for E-Learning Submission

**What to upload to e-learning platform:**

```
week12-jwt-assignment.zip (or folder)
├── WEEK12_SUBMISSION.pdf (or Markdown)
│   ├── Testing Screenshots (Test A, B, C)
│   ├── Q&A Answers (5 questions)
│   └── Brief Summary
│
├── GitHub_Branch_Link.txt
│   └── https://github.com/riskiana-academy/spring-catalog-api/tree/week12-jwt
│
└── Optional:
    ├── Demo_Video.mp4 (3-5 minutes)
    └── Additional_Notes.txt
```

**E-Learning Metadata:**
- **Title:** Week 12 JWT Assignment - Spring Catalog API
- **Category:** Authentication & Security
- **Due Date:** [Set by instructor]
- **Points:** [Set by instructor]

---

**Version:** 1.0  
**Created:** 2024-12-08  
**Last Updated:** 2024-12-08  
**Author:** Copilot SDK  
**For:** Riskiana Academy  

---

## Quick Navigation

| Need | File | Section |
|------|------|---------|
| Get started | README_WEEK12_ASSIGNMENT.md | Quick Start Guide |
| Full specs | ASSIGNMENT_WEEK12_JWT.md | Entire document |
| Implementation help | LAB_GUIDE_WEEK12.md | Langkah-langkah |
| Testing help | TESTING_GUIDE_WEEK12.md | Test Cases A, B, C |
| Understanding concepts | QA_ANSWERS_WEEK12.md | All 5 answers |

**📌 All files are in:** `C:\data\lecture\week10\spring.catalog.api\`

🚀 **Selamat mengerjakan! Good luck with your assignment!**
