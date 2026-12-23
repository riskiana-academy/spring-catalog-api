---
title: "OWASP Basic: Web Security dengan Spring Boot"
subtitle: "Mata Kuliah Java Spring Boot — Untuk Mahasiswa Pemula"
---

# Slide 1: OWASP Basic: Web Security untuk Pemula
**Mata Kuliah Java Spring Boot**

Mengenal 5 celah keamanan paling umum dan cara menambalnya langsung di Spring Boot.

---

# Slide 2: Pola Pikir Keamanan

> “Jangan pernah percaya input dari user.”

Menyembunyikan tombol dengan class `d-none` di Bootstrap **tidak membuat API aman**. Validasi dan otorisasi wajib dilakukan di sisi backend (Spring Boot).

---

# Slide 3: 5 Celah OWASP yang Dibahas

1. **Broken Access Control** — Akses data milik user lain.
2. **Cryptographic Failures** — Password tersimpan tanpa hashing.
3. **SQL Injection** — Manipulasi query lewat input teks.
4. **Cross-Site Scripting (XSS)** — Sisipan script berbahaya di browser.
5. **Security Misconfiguration** — Bocornya error, CORS terlalu terbuka, dan *secret key*.

---

# Slide 4: 1. Broken Access Control (IDOR)

### Kasus Rentan
User A mengganti URL dari `/orders/101` menjadi `/orders/102` untuk melihat data milik User B.

### Solusi Spring Boot
Selalu cek kepemilikan data berdasarkan user yang sedang login.

```java
public Order getOrder(Long id, String username) {
    Order order = repo.findById(id).orElseThrow();
    if (!order.getOwner().equals(username)) {
        throw new AccessDeniedException("Ditolak!");
    }
    return order;
}
```

---

# Slide 5: 2. Cryptographic Failures

* **Hindari Plaintext:** Database bocor langsung membuka seluruh akun user.
* **Pakai BCrypt:** Gunakan `BCryptPasswordEncoder` bawaan Spring Security untuk *hashing* password.
* **Gunakan DTO:** Jangan pernah mengirim *field* password dalam *response* JSON.

---

# Slide 6: 3. SQL Injection

### Rentan (String Concatenation)
```java
String sql = "SELECT * FROM users WHERE name = '" + input + "'";
// Jika input: ' OR '1'='1
```

### Aman (Spring Data JPA)
```java
// Otomatis menggunakan Prepared Statement
Optional<User> findByName(String name);

// Atau gunakan named parameter (:param) di @Query
@Query("SELECT u FROM User u WHERE u.name = :n")
```

---

# Slide 7: 4. Cross-Site Scripting (XSS) di JavaScript

Input berbahaya seperti `<img src=x onerror=alert('XSS')>` dapat ikut dieksekusi di browser user lain jika tidak di-*escape*.

### Bahaya di JavaScript
```javascript
el.innerHTML = data.komentar;
```

### Aman di JavaScript
```javascript
el.textContent = data.komentar;
```

---

# Slide 8: 5. Security Misconfiguration & CORS

* **Batasi CORS:** Gunakan `@CrossOrigin(origins = "http://localhost:5500")`, bukan `"*"`.
* **Sembunyikan Stack Trace:** Pakai `@RestControllerAdvice` untuk pesan error yang rapi dan aman.
* **Jangan Hardcode Secret:** Simpan password database dan *secret key* di *environment variable*.
* **Validasi Input & Token:** Pakai `@Valid` di DTO dan waspadai risiko penyimpanan token di `localStorage`.

---

# Slide 9: Sesi Live Demo: Hack & Fix

1. **01 — Show the Bug:** Lihat kode yang rentan.
2. **02 — Hack It:** Uji serang lewat Postman atau browser.
3. **03 — Fix It:** Tambal celah dengan fitur Spring Boot.

---

# Slide 10: Terima Kasih!

Ada pertanyaan atau ingin langsung mulai *live demo*?