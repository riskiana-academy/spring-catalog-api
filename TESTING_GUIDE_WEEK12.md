# Testing Guide - Week 12 JWT Assignment
## Screenshots & Step-by-Step Instructions

---

## 🧪 Test Case A: API Rejects Requests Without Token

### Scenario A.1: Request WITHOUT Authorization Header

**Objective:** Prove that GET `/api/products` returns `401 Unauthorized` when no token is provided

#### Using Postman:

**Step 1:** Create new request
- Method: `GET`
- URL: `http://localhost:8081/api/products`

**Step 2:** Configure Authorization
- Tab: **Authorization**
- Type: Select **No Auth**
- This ensures no Authorization header is sent

**Step 3:** Send Request
- Click **Send**

**Expected Result Screenshot:**
```
┌─────────────────────────────────────────┐
│ Postman - Request                       │
├─────────────────────────────────────────┤
│ GET  http://localhost:8081/api/products │
│                                          │
│ Authorization: [No Auth selected]        │
│                                          │
│ ┌─ Response ──────────────────────────┐ │
│ │ Status: 401 Unauthorized            │ │
│ │ Time: 45ms                          │ │
│ │                                     │ │
│ │ Headers:                            │ │
│ │ Content-Type: application/json      │ │
│ │                                     │ │
│ │ Body:                               │ │
│ │ (empty or error message)            │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

#### Using cURL:

```powershell
# PowerShell command
curl -X GET "http://localhost:8081/api/products" `
     -H "Content-Type: application/json" `
     -v
```

**Expected Output:**
```
< HTTP/1.1 401 Unauthorized
< Content-Type: application/json
<
(empty body)
```

**What to Screenshot:**
1. Postman response showing Status: 401
2. Response headers tab
3. Empty response body
4. Timestamps

---

### Scenario A.2: Request WITH Invalid/Fake Token

**Objective:** Prove that invalid token also returns `401 Unauthorized`

#### Using Postman:

**Step 1:** Create new request (same as A.1)
- Method: `GET`
- URL: `http://localhost:8081/api/products`

**Step 2:** Configure Authorization
- Tab: **Authorization**
- Type: Select **Bearer Token**
- Token: `invalid-token-12345-xyz-fake`

**Step 3:** Send Request

**Expected Result Screenshot:**
```
┌─────────────────────────────────────────┐
│ Postman - Request                       │
├─────────────────────────────────────────┤
│ GET  http://localhost:8081/api/products │
│                                          │
│ Authorization: Bearer invalid-token-... │
│                                          │
│ ┌─ Response ──────────────────────────┐ │
│ │ Status: 401 Unauthorized            │ │
│ │ Time: 32ms                          │ │
│ │                                     │ │
│ │ Headers:                            │ │
│ │ Authorization: Bearer invalid-t...  │ │
│ │ Content-Type: application/json      │ │
│ │                                     │ │
│ │ Body:                               │ │
│ │ (empty or error message)            │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

#### Using cURL:

```powershell
# PowerShell command
curl -X GET "http://localhost:8081/api/products" `
     -H "Authorization: Bearer invalid-token-xyz" `
     -H "Content-Type: application/json" `
     -v
```

**Expected Output:**
```
< HTTP/1.1 401 Unauthorized
< Content-Type: application/json
< Authorization: Bearer invalid-token-xyz
<
(empty body)
```

---

### Scenario A.3: Comparison Table

| Scenario | Authorization Header | Status | Body | Proof |
|----------|----------------------|--------|------|-------|
| No Auth | ❌ Not Sent | 401 | Empty | Screenshot A.1 |
| Invalid Token | Bearer invalid-xyz | 401 | Empty | Screenshot A.2 |
| Valid Token | Bearer eyJ0eXA... | 200 | Products | Test Case B |

---

## ✅ Test Case B: API Accepts Requests With Valid Token

### Scenario B.1: Login and Get Token

**Objective:** Obtain valid JWT token from login endpoint

#### Using Postman:

**Step 1:** Create request
- Method: `POST`
- URL: `http://localhost:8081/api/auth/login`

**Step 2:** Set body
- Tab: **Body**
- Type: **raw** → **JSON**
- Paste:
```json
{
  "username": "admin",
  "password": "password123"
}
```

**Step 3:** Send Request

**Expected Response Screenshot:**
```
┌─────────────────────────────────────────┐
│ Postman - Login Request                 │
├─────────────────────────────────────────┤
│ POST http://localhost:8081/api/auth/... │
│                                          │
│ Body (raw, JSON):                       │
│ {                                        │
│   "username": "admin",                  │
│   "password": "password123"             │
│ }                                        │
│                                          │
│ ┌─ Response ──────────────────────────┐ │
│ │ Status: 200 OK                      │ │
│ │ Time: 215ms                         │ │
│ │                                     │ │
│ │ Body:                               │ │
│ │ {                                   │ │
│ │   "token": "eyJ0eXAiOiJKV1QiLCJ... │ │
│ │   "tokenType": "Bearer"             │ │
│ │ }                                   │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

**Save Token in Postman:**
- Copy token value dari response
- Atau gunakan Scripts untuk auto-capture:
```javascript
pm.environment.set("jwtToken", pm.response.json().token);
```

#### Using cURL:

```powershell
# PowerShell command
$response = curl -X POST "http://localhost:8081/api/auth/login" `
                 -H "Content-Type: application/json" `
                 -d '{"username":"admin","password":"password123"}' `
                 -s | ConvertFrom-Json

$token = $response.token
Write-Host "Token: $token"
```

**Expected Output:**
```
Token: eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsImlhdCI6MTcwMzEwMzIwMCwiZXhwIjoxNzAzMTA2ODAwfQ.SIGNATURE
```

---

### Scenario B.2: GET Products with Valid Token

**Objective:** Prove that GET `/api/products` returns `200 OK` with products list when valid token is provided

#### Using Postman:

**Step 1:** Create request
- Method: `GET`
- URL: `http://localhost:8081/api/products`

**Step 2:** Configure Authorization
- Tab: **Authorization**
- Type: **Bearer Token**
- Token: `{{jwtToken}}` (or paste actual token from B.1)

**Step 3:** Send Request

**Expected Response Screenshot:**
```
┌─────────────────────────────────────────┐
│ Postman - GET Products                  │
├─────────────────────────────────────────┤
│ GET  http://localhost:8081/api/products │
│                                          │
│ Headers:                                │
│ Authorization: Bearer eyJ0eXAi...       │
│ Content-Type: application/json          │
│                                          │
│ ┌─ Response ──────────────────────────┐ │
│ │ Status: 200 OK                      │ │
│ │ Time: 89ms                          │ │
│ │ Size: 2.3 kB                        │ │
│ │                                     │ │
│ │ Body:                               │ │
│ │ [                                   │ │
│ │   {                                 │ │
│ │     "id": "PRD001",                 │ │
│ │     "name": "Product Name",         │ │
│ │     "price": 50000                  │ │
│ │   },                                │ │
│ │   ...                               │ │
│ │ ]                                   │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

**Key Points to Screenshot:**
1. Authorization header with Bearer token
2. Status 200 OK
3. Response body with products array
4. Product details (id, name, price)

---

### Scenario B.3: POST Create Product

**Objective:** Create new product using POST with valid token

#### Using Postman:

**Step 1:** Create request
- Method: `POST`
- URL: `http://localhost:8081/api/products`

**Step 2:** Set Authorization
- Tab: **Authorization**
- Type: **Bearer Token**
- Token: `{{jwtToken}}`

**Step 3:** Set Body
- Tab: **Body**
- Type: **raw** → **JSON**
- Paste:
```json
{
  "id": "TEST-JWT-001",
  "name": "JWT Test Product",
  "price": 50000
}
```

**Step 4:** Send Request

**Expected Response Screenshot:**
```
┌─────────────────────────────────────────┐
│ Postman - POST Create Product           │
├─────────────────────────────────────────┤
│ POST http://localhost:8081/api/products │
│                                          │
│ Headers:                                │
│ Authorization: Bearer eyJ0eXAi...       │
│ Content-Type: application/json          │
│                                          │
│ Body:                                   │
│ {                                        │
│   "id": "TEST-JWT-001",                 │
│   "name": "JWT Test Product",           │
│   "price": 50000                        │
│ }                                        │
│                                          │
│ ┌─ Response ──────────────────────────┐ │
│ │ Status: 201 Created                 │ │
│ │ Time: 142ms                         │ │
│ │                                     │ │
│ │ Body:                               │ │
│ │ {                                   │ │
│ │   "id": "TEST-JWT-001",             │ │
│ │   "name": "JWT Test Product",       │ │
│ │   "price": 50000                    │ │
│ │ }                                   │ │
│ └─────────────────────────────────────┘ │
└─────────────────────────────────────────┘
```

**Key Points:**
- Status MUST be `201 Created`, not `200 OK`
- Response shows created product

---

### Scenario B.4: PUT Update Product

**Objective:** Update product using PUT with valid token

#### Using Postman:

**Step 1:** Create request
- Method: `PUT`
- URL: `http://localhost:8081/api/products/TEST-JWT-001`

**Step 2:** Set Authorization
- Same as previous requests: Bearer Token with `{{jwtToken}}`

**Step 3:** Set Body
- Tab: **Body**
- Type: **raw** → **JSON**
- Paste:
```json
{
  "name": "JWT Test Product - Updated",
  "price": 75000
}
```

**Step 4:** Send Request

**Expected Response Screenshot:**
```
┌──────────────────────────────────────────┐
│ Postman - PUT Update Product             │
├──────────────────────────────────────────┤
│ PUT  http://localhost:8081/api/products/ │
│      TEST-JWT-001                        │
│                                           │
│ Body:                                    │
│ {                                         │
│   "name": "JWT Test Product - Updated",  │
│   "price": 75000                         │
│ }                                         │
│                                           │
│ ┌─ Response ──────────────────────────┐  │
│ │ Status: 200 OK                      │  │
│ │ Time: 98ms                          │  │
│ │                                     │  │
│ │ Body:                               │  │
│ │ {                                   │  │
│ │   "id": "TEST-JWT-001",             │  │
│ │   "name": "JWT Test Product - U...", │  │
│ │   "price": 75000                    │  │
│ │ }                                   │  │
│ └─────────────────────────────────────┘  │
└──────────────────────────────────────────┘
```

**Key Points:**
- Status `200 OK`
- Product name and price updated
- ID unchanged

---

### Scenario B.5: DELETE Product

**Objective:** Delete product using DELETE with valid token

#### Using Postman:

**Step 1:** Create request
- Method: `DELETE`
- URL: `http://localhost:8081/api/products/TEST-JWT-001`

**Step 2:** Set Authorization
- Bearer Token with `{{jwtToken}}`

**Step 3:** No Body (DELETE doesn't need body)

**Step 4:** Send Request

**Expected Response Screenshot:**
```
┌──────────────────────────────────────────┐
│ Postman - DELETE Product                 │
├──────────────────────────────────────────┤
│ DELETE http://localhost:8081/api/products/│
│        TEST-JWT-001                      │
│                                           │
│ No Body                                   │
│                                           │
│ ┌─ Response ──────────────────────────┐  │
│ │ Status: 204 No Content              │  │
│ │ Time: 76ms                          │  │
│ │                                     │  │
│ │ Body:                               │  │
│ │ (empty - this is correct)           │  │
│ └─────────────────────────────────────┘  │
└──────────────────────────────────────────┘
```

**Key Points:**
- Status MUST be `204 No Content`, not `200 OK`
- Body is empty (this is correct behavior)

---

### Scenario B.6: Verify Product Deleted

**Objective:** Confirm product no longer exists

#### Using Postman:

**Step 1:** Create request
- Method: `GET`
- URL: `http://localhost:8081/api/products/TEST-JWT-001`

**Step 2:** Set Authorization
- Bearer Token

**Step 3:** Send Request

**Expected Response Screenshot:**
```
┌──────────────────────────────────────────┐
│ Postman - Verify Delete                  │
├──────────────────────────────────────────┤
│ GET  http://localhost:8081/api/products/ │
│      TEST-JWT-001                        │
│                                           │
│ ┌─ Response ──────────────────────────┐  │
│ │ Status: 404 Not Found               │  │
│ │ Time: 45ms                          │  │
│ │                                     │  │
│ │ Body:                               │  │
│ │ (empty or not found message)        │  │
│ └─────────────────────────────────────┘  │
└──────────────────────────────────────────┘
```

**Key Points:**
- Status `404 Not Found` confirms deletion
- Product can no longer be accessed

---

### Scenario B.7: Summary Table

| Operation | Method | URL | Token | Status | Body |
|-----------|--------|-----|-------|--------|------|
| Login | POST | `/api/auth/login` | ❌ No | 200 | JWT token |
| Get List | GET | `/api/products` | ✅ Yes | 200 | Products[] |
| Create | POST | `/api/products` | ✅ Yes | 201 | Created product |
| Update | PUT | `/api/products/{id}` | ✅ Yes | 200 | Updated product |
| Delete | DELETE | `/api/products/{id}` | ✅ Yes | 204 | Empty |
| Verify Delete | GET | `/api/products/{id}` | ✅ Yes | 404 | Not found |

---

## 🌐 Test Case C: Browser Testing (Frontend Integration)

### Scenario C.1: Login Flow

**Objective:** Test login through browser UI

#### Steps:

1. **Open Login Page**
   - URL: `http://localhost:5500/frontend/login.html`
   - (If using different port, adjust accordingly)

2. **Fill Login Form**
   - Username input: `admin`
   - Password input: `password123`

3. **Click Login Button**

**Expected Result Screenshot:**
```
┌─────────────────────────────────────┐
│ Browser - Login Page                │
├─────────────────────────────────────┤
│ 🏷️ Catalog API - Login              │
│                                      │
│ ┌──────────────────────────────────┐│
│ │ Username: [admin_______]         ││
│ │                                  ││
│ │ Password: [•••••••••••••]        ││
│ │                                  ││
│ │       [Login Button]             ││
│ │                                  ││
│ │ ✓ Message: (if success)          ││
│ └──────────────────────────────────┘│
└─────────────────────────────────────┘
     ↓ Click Login
┌─────────────────────────────────────┐
│ Browser - Catalog Page              │
├─────────────────────────────────────┤
│ 🏷️ Catalog API                      │
│                                      │
│ [Keluar] [Tambah Produk]            │
│                                      │
│ ┌─ Products Table ──────────────────┐│
│ │ ID | Name | Price | Actions       ││
│ │ ---|------|-------|----------     ││
│ │ PRD001 | Product | 50000 | Edit.. ││
│ └──────────────────────────────────┘│
└─────────────────────────────────────┘
```

**Key Points to Screenshot:**
1. Login form dengan credentials
2. Page navigation setelah login
3. Catalog page dengan products

---

### Scenario C.2: Check Token in Local Storage

**Objective:** Verify JWT token is stored in localStorage

#### Steps:

1. **After successful login, open DevTools**
   - Press `F12` or `Ctrl+Shift+I`

2. **Navigate to Local Storage**
   - Tab: **Application** (or **Storage** in some browsers)
   - Left sidebar: **Local Storage**
   - Click: `http://localhost:5500`

3. **Verify jwtToken**
   - Look for key: `jwtToken`
   - Value should be: `eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9...`

**Expected Result Screenshot:**
```
┌────────────────────────────────────────┐
│ DevTools - Application Tab             │
├────────────────────────────────────────┤
│ 📁 Local Storage                       │
│   └─ http://localhost:5500             │
│                                         │
│ Key              │ Value               │
│ ─────────────────┼──────────────────── │
│ jwtToken         │ eyJ0eXAiOiJKV1Q... │
│                  │                     │
└────────────────────────────────────────┘
```

**Key Points:**
1. Local Storage key is `jwtToken`
2. Value starts with `eyJ0` (Base64 for `{"typ"`)
3. Very long string (JWT token)

---

### Scenario C.3: Verify Authorization Header in Network

**Objective:** Confirm Authorization header is sent in API requests

#### Steps:

1. **Stay in DevTools, switch to Network tab**
   - Tab: **Network**

2. **Perform an action**
   - Click: "Tambah Produk" (Add Product)
   - Or: Edit/Delete existing product
   - This will make API calls

3. **Find request to /api/products**
   - In Network tab, look for request URL containing `/api/products`
   - Should be POST if adding product

4. **Click on request and check Headers**
   - Tab: **Request Headers** (or **Headers**)
   - Scroll down to find: `Authorization: Bearer eyJ...`

**Expected Result Screenshot:**
```
┌────────────────────────────────────────┐
│ DevTools - Network Tab                 │
├────────────────────────────────────────┤
│ ✓ POST  api/products         201   2kB │
│ ✓ GET   api/products         200   5kB │
│ ✓ PUT   api/products/PRD001  200   1kB │
│                                         │
│ Selected: POST api/products             │
│ ┌──────────────────────────────────────┐│
│ │ Request Headers                      ││
│ │                                      ││
│ │ POST /api/products HTTP/1.1          ││
│ │ Host: localhost:8081                 ││
│ │ Content-Type: application/json       ││
│ │ Authorization: Bearer eyJ0eXAi...    ││  ← KEY!
│ │                                      ││
│ │ Request Body                         ││
│ │ {                                    ││
│ │   "id": "PRD-NEW",                   ││
│ │   "name": "New Product",             ││
│ │   "price": 100000                    ││
│ │ }                                    ││
│ └──────────────────────────────────────┘│
└────────────────────────────────────────┘
```

**Key Points to Screenshot:**
1. Authorization header present
2. Format: `Bearer {token}`
3. Token starts with `eyJ0`
4. POST/PUT/DELETE requests all have this header

---

### Scenario C.4: Create Product via UI

**Objective:** Add new product through web UI and verify success

#### Steps:

1. **Click "Tambah Produk" button**
   - Opens modal/form

2. **Fill product details**
   - ID: `TEST-UI-001`
   - Name: `UI Test Product`
   - Price: `99999`

3. **Submit form**

4. **Verify in products table**
   - New product appears
   - Details match input

**Expected Result Screenshot:**
```
┌────────────────────────────────────┐
│ Browser - Products Table           │
├────────────────────────────────────┤
│ [Keluar] [Tambah Produk]           │
│                                     │
│ ┌─ Products ──────────────────────┐│
│ │ ID | Name | Price | Edit Delete ││
│ │──────────────────────────────── │
│ │ TEST-UI-001 │ UI Test │ 99,999   ││  ← NEW!
│ │ PRD001      │ Product │ 50,000   ││
│ │ PRD002      │ Product │ 75,000   ││
│ └────────────────────────────────┘│
│                                     │
│ ✓ Success: Product added           │
└────────────────────────────────────┘
```

---

### Scenario C.5: Edit Product via UI

**Objective:** Modify product details through web UI

#### Steps:

1. **Find the product created in C.4**
2. **Click Edit button**
3. **Modify details**
   - Name: Change to `UI Test Product - Updated`
   - Price: Change to `150000`
4. **Submit form**
5. **Verify in table**

**Expected Result Screenshot:**
```
┌────────────────────────────────────┐
│ Browser - Products Table           │
├────────────────────────────────────┤
│                                     │
│ ┌─ Products ──────────────────────┐│
│ │ ID | Name | Price | Edit Delete ││
│ │────────────────────────────────│
│ │ TEST-UI-001 │ UI Test │ 150,000  ││  ← UPDATED!
│ │ PRD001      │ Product │ 50,000   ││
│ └────────────────────────────────┘│
│                                     │
│ ✓ Success: Product updated         │
└────────────────────────────────────┘
```

---

### Scenario C.6: Delete Product via UI

**Objective:** Remove product through web UI

#### Steps:

1. **Find the updated product from C.5**
2. **Click Delete button**
3. **Confirm deletion**
4. **Verify product removed from table**

**Expected Result Screenshot:**
```
┌────────────────────────────────────┐
│ Browser - Products Table           │
├────────────────────────────────────┤
│                                     │
│ ┌─ Products ──────────────────────┐│
│ │ ID | Name | Price | Edit Delete ││
│ │────────────────────────────────│
│ │ PRD001 │ Product │ 50,000       ││
│ │ PRD002 │ Product │ 75,000       ││
│ │                                  ││  ← DELETED!
│ └────────────────────────────────┘│
│                                     │
│ ✓ Success: Product deleted         │
└────────────────────────────────────┘
```

---

### Scenario C.7: Logout and Verify Token Removal

**Objective:** Test logout functionality and token cleanup

#### Steps:

1. **Click "Keluar" (Logout) button**
   - Top right of page

2. **Page redirects to login**

3. **Open DevTools → Local Storage**
   - Check `jwtToken` key
   - Should be **empty or removed**

4. **Try accessing catalog directly**
   - Open URL: `http://localhost:5500/frontend/index.html`
   - Should redirect back to login.html

**Expected Result Screenshots:**

**After Logout - Local Storage:**
```
┌────────────────────────────────────────┐
│ DevTools - Local Storage               │
├────────────────────────────────────────┤
│ 📁 Local Storage                       │
│   └─ http://localhost:5500             │
│                                         │
│ Key              │ Value               │
│ ─────────────────┼──────────────────── │
│ (empty)          │                     │
│                                         │
│ ✓ jwtToken removed/cleared             │
└────────────────────────────────────────┘
```

**Direct Access to Catalog (No Token):**
```
Current URL: http://localhost:5500/frontend/index.html
Redirected to: http://localhost:5500/frontend/login.html

(This proves client-side protection works)
```

---

## 📊 Testing Summary Table

| Test Case | Scenario | Expected Result | Screenshot |
|-----------|----------|-----------------|-----------|
| **A** | No Auth | 401 | ✓ Required |
| **A** | Invalid Token | 401 | ✓ Required |
| **B** | Login | 200 + Token | ✓ Required |
| **B** | GET Products | 200 + Products[] | ✓ Required |
| **B** | POST Create | 201 + Created | ✓ Required |
| **B** | PUT Update | 200 + Updated | ✓ Required |
| **B** | DELETE | 204 Empty | ✓ Required |
| **B** | Verify Delete | 404 Not Found | ✓ Required |
| **C** | Login UI | Redirect to Catalog | ✓ Required |
| **C** | Token in Storage | jwtToken key with value | ✓ Required |
| **C** | Authorization Header | Bearer {token} present | ✓ Required |
| **C** | Create via UI | Product appears | ✓ Required |
| **C** | Edit via UI | Product updated | ✓ Required |
| **C** | Delete via UI | Product removed | ✓ Required |
| **C** | Logout | Redirect to login | ✓ Required |
| **C** | Token cleared | jwtToken empty | ✓ Required |

---

## 🎬 Video Demo Guide

**If creating demo video, include these segments:**

1. **[0:00-0:30]** Login Flow
   - Open login page
   - Enter credentials
   - Click login
   - Show redirect to catalog

2. **[0:30-1:00]** Token Verification
   - Open DevTools
   - Show Local Storage with jwtToken
   - Show Network tab with Authorization header

3. **[1:00-2:00]** CRUD Operations
   - Add product (show 201)
   - Edit product (show 200)
   - Delete product (show 204)
   - Verify deleted (show 404)

4. **[2:00-2:30]** Logout
   - Click logout
   - Show redirect to login
   - Show token removed from Local Storage

5. **[2:30-3:00]** Security Test
   - Try accessing catalog without token
   - Show redirect to login
   - Show 401 on API without token (DevTools)

---

## 🛠️ Common Issues During Testing

| Issue | Root Cause | Solution |
|-------|-----------|----------|
| Token not saved after login | Frontend not reading response | Check `localStorage.setItem` in login.js |
| Authorization header not sent | `requestApi` function incomplete | Verify Bearer token header addition |
| 403 Forbidden on /products | CORS issue, not auth issue | Check `@CrossOrigin` and `.cors()` |
| 302 Redirect instead of 401 | Old form-login enabled | Disable form login in SecurityConfig |
| Token in screenshot is too long | Use crop tools to focus on header value | Acceptable to blur/truncate token in docs |
| Can access catalog without login | Frontend redirect missing | Add localStorage check at app.js load |

---

**Happy Testing! 🎉**

If screenshots are clearer with actual browser/Postman output, embed them directly into this guide or link them from `/images/` folder.
