# OWASP Security - Penjelasan Fundamental untuk Mahasiswa Beginner

## 📌 Prasyarat: Konsep Database Dasar

Sebelum memahami SQL Injection, pelajari dahulu:

### 1. Query SQL Standar
```sql
SELECT * FROM users WHERE username = 'john';
SELECT * FROM products WHERE category = 'electronics';
UPDATE users SET password = 'newpass' WHERE id = 5;
```

**Komponen Query:**
- `SELECT *` = Ambil semua kolom
- `FROM users` = Dari tabel "users"
- `WHERE username = 'john'` = Kondisi filter
- `'john'` = Nilai yang dicari (STRING, perlu tanda kutip)

---

## 🔴 CELAH #1: SQL INJECTION

### Apa itu SQL Injection?

**Definisi:** Penyerang memasukkan kode SQL berbahaya melalui input form untuk memanipulasi query database.

### Skenario: Vulnerability

```java
// ❌ KODE RENTAN - JANGAN GUNAKAN!
String username = request.getParameter("username"); // Dari form user
String password = request.getParameter("password");

// String concatenation (menggabung string langsung)
String query = "SELECT * FROM users WHERE username = '" + username + 
               "' AND password = '" + password + "'";

// Misal user memasukkan:
// username: admin' --
// password: anything

// Maka query menjadi:
// SELECT * FROM users WHERE username = 'admin' --' AND password = 'anything'
// Tanda -- = komentar, jadi password check di-ignore!
// HASILNYA: Bisa login sebagai admin TANPA password!
```

### Diagram: Cara Kerja SQL Injection

```
┌─────────────────────────────────┐
│   Input dari User (Form)        │
├─────────────────────────────────┤
│  Username: admin' --            │
│  Password: xxx                  │
└────────┬────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────────────┐
│   String Concatenation (BAHAYA!)                        │
├─────────────────────────────────────────────────────────┤
│  String query = "SELECT * FROM users WHERE            │
│                 username = '" + username + "' ..."    │
│                                                         │
│  Hasil: SELECT * FROM users WHERE                      │
│         username = 'admin' --' AND password = ...      │
└────────┬────────────────────────────────────────────────┘
         │
         ▼
┌─────────────────────────────────────────────────────────┐
│   Database Eksekusi Query                              │
├─────────────────────────────────────────────────────────┤
│  ✅ LOGIN BERHASIL (tanpa password!)                    │
│  Karena bagian "password" di-ignore (-- adalah comment) │
└─────────────────────────────────────────────────────────┘
```

### Contoh SQL Injection Lainnya

#### Attack 1: Bypass Authentication
```
Username: ' OR '1'='1
Password: anything

Query menjadi:
SELECT * FROM users WHERE username = '' OR '1'='1' AND password = 'anything'

Karena '1'='1' SELALU TRUE, query akan mengembalikan SEMUA user!
```

#### Attack 2: Extract Data (Union-based)
```
Username: ' UNION SELECT table_name FROM information_schema.tables --
Password: xxx

Ini bisa mengambil nama semua tabel di database!
```

#### Attack 3: Delete Data (Drop)
```
Username: '; DROP TABLE users; --
Password: xxx

Ini bisa MENGHAPUS seluruh tabel users!
```

---

## ✅ SOLUSI 1: Prepared Statement (Parameterized Query)

### Apa itu Prepared Statement?

**Definisi:** Query database yang memisahkan **struktur SQL** dari **data user**. Database tahu mana yang kode, mana yang data.

### Cara Kerja Prepared Statement

```
❌ TANPA Prepared Statement (Bahaya):
┌─────────┐
│ Input:  │ ──→ Langsung digabung ke query
│ 'admin' │     SELECT * FROM users WHERE username = 'admin'
└─────────┘

✅ DENGAN Prepared Statement (Aman):
┌─────────────────────────────────────────────────────────┐
│ Step 1: Template Query (SQL structure saja)             │
│         SELECT * FROM users WHERE username = ?          │
│         Tanda ? = placeholder untuk data, bukan SQL      │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Step 2: Database "kompile" template ini                │
│         Database tahu struktur query-nya                │
│         Database TAHU ? hanya bisa berisi DATA          │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Step 3: Masukkan data user                             │
│         Input: admin' OR '1'='1                        │
│         Database akan TREAT ini sebagai TEXT BIASA      │
│         Tidak akan diinterpretasi sebagai SQL CODE!    │
└──────────────────┬──────────────────────────────────────┘
                   │
                   ▼
┌─────────────────────────────────────────────────────────┐
│ Step 4: Eksekusi Query                                 │
│         SELECT * FROM users                             │
│         WHERE username = "admin' OR '1'='1"           │
│         (dicari username yang LITERAL "admin' OR...")  │
│         Tidak ada yang cocok = aman!                   │
└─────────────────────────────────────────────────────────┘
```

### Implementasi di Java Spring Boot

#### ❌ Versi Rentan (String Concatenation)
```java
@GetMapping("/search")
public List<User> search(@RequestParam String keyword) {
    // BAHAYA! Input langsung ditempel ke query
    String sql = "SELECT * FROM users WHERE name LIKE '%" + keyword + "%'";
    
    // Jika user input: %' OR '1'='1
    // Query menjadi: SELECT * FROM users WHERE name LIKE '%' OR '1'='1'%'
    // Ini akan return SEMUA user!
    
    return jdbcTemplate.query(sql, (rs, rowNum) -> 
        new User(rs.getLong("id"), rs.getString("name"))
    );
}
```

#### ✅ Versi Aman (Prepared Statement - Explicit)
```java
@GetMapping("/search")
public List<User> search(@RequestParam String keyword) {
    // Gunakan ? sebagai placeholder
    String sql = "SELECT * FROM users WHERE name LIKE ?";
    
    // Prepared statement: database tahu ? hanya bisa berisi DATA
    return jdbcTemplate.query(sql, 
        new Object[] { "%" + keyword + "%" },  // Data dipisah dari query
        (rs, rowNum) -> new User(rs.getLong("id"), rs.getString("name"))
    );
}
```

**Penjelasan:**
- `?` = placeholder untuk data (bukan SQL code)
- `new Object[] { "%" + keyword + "%" }` = data yang aman dimasukkan ke placeholder
- Database engine tahu `?` hanya bisa berisi text, bukan SQL commands
- Bahkan jika keyword = `' OR '1'='1`, database akan cari literal string itu, bukan jalankan SQL

#### ✅ Versi Paling Aman (Spring Data JPA)
```java
// Interface repository - Spring automatically menggunakan Prepared Statement!
public interface UserRepository extends JpaRepository<User, Long> {
    // Spring Data JPA otomatis menggunakan Prepared Statement
    List<User> findByNameContainingIgnoreCase(String keyword);
    
    Optional<User> findByUsername(String username);
}

@GetMapping("/search")
public List<User> search(@RequestParam String keyword) {
    // Spring Data JPA handles prepared statement automatically
    return userRepository.findByNameContainingIgnoreCase(keyword);
}
```

**Keuntungan:**
- ✅ Tidak perlu tulis SQL manual
- ✅ Spring otomatis handle Prepared Statement
- ✅ Lebih readable dan maintainable
- ✅ Paling aman dari SQL injection

#### ✅ Jika Harus Tulis SQL Manual (@Query)
```java
public interface UserRepository extends JpaRepository<User, Long> {
    // Gunakan named parameters (:name) instead of ?
    @Query("SELECT u FROM User u WHERE u.name LIKE %:keyword%")
    List<User> searchByKeyword(@Param("keyword") String keyword);
    
    // Named query - Spring handle prepared statement
    @Query("SELECT u FROM User u WHERE u.username = :username")
    Optional<User> findByUsername(@Param("username") String username);
}
```

**Penjelasan:**
- `:keyword` = named parameter (lebih readable dari `?`)
- `@Param("keyword")` = mapping parameter
- Spring otomatis convert ke Prepared Statement
- Database tahu `:keyword` hanya bisa berisi data

---

## Tabel Perbandingan: Prepared Statement vs Tanpa

| Aspek | Tanpa Prepared Statement | Dengan Prepared Statement |
|-------|--------------------------|--------------------------|
| **Syntax** | `"SELECT * WHERE id = '" + id + "'"` | `"SELECT * WHERE id = ?"` atau `:id` |
| **Data Handling** | Dicampur dengan SQL code | Dipisah sebagai parameter |
| **Keamanan** | 🔴 RENTAN SQL Injection | ✅ AMAN |
| **Performance** | Lebih lambat (compile setiap kali) | Lebih cepat (pre-compiled) |
| **Spring Data JPA** | N/A (tidak direkomendasikan) | ✅ Semua method otomatis pakai ini |
| **Contoh Aman** | Tidak ada | Semua contoh di atas |

---

## 🔒 Testing SQL Injection Prevention

```java
@SpringBootTest
class SqlInjectionTests {
    
    @Autowired
    private UserRepository userRepository;
    
    @Test
    void shouldNotAllowSqlInjectionAttack() {
        // SQL Injection attempt
        String maliciousInput = "' OR '1'='1";
        
        // Jika menggunakan Prepared Statement, ini tidak akan match
        List<User> results = userRepository
            .findByNameContainingIgnoreCase(maliciousInput);
        
        // Harus empty (tidak ada user dengan nama literal "' OR '1'='1")
        assertEquals(0, results.size());
    }
    
    @Test
    void shouldNotAllowDropTableAttack() {
        String dropTableAttempt = "'; DROP TABLE users; --";
        
        List<User> results = userRepository
            .findByNameContainingIgnoreCase(dropTableAttempt);
        
        // Tabel users masih ada (tidak terhapus)
        assertEquals(0, results.size());
        
        // Verify tabel masih exist
        long totalUsers = userRepository.count();
        // Tidak akan throw exception karena tabel tidak di-drop
    }
}
```

---

## 📚 Kesimpulan SQL Injection Prevention

✅ **ALWAYS gunakan:**
1. **Spring Data JPA methods** (1st choice)
   ```java
   userRepository.findByUsername(username);
   ```

2. **@Query dengan named parameters** (2nd choice)
   ```java
   @Query("SELECT u FROM User u WHERE u.username = :username")
   Optional<User> findByUsername(@Param("username") String username);
   ```

3. **JdbcTemplate dengan prepared statement** (3rd choice)
   ```java
   jdbcTemplate.query("SELECT * FROM users WHERE id = ?", 
       new Object[] { userId });
   ```

❌ **NEVER gunakan:**
1. String concatenation untuk query
   ```java
   "SELECT * FROM users WHERE id = '" + userId + "'"
   ```

2. String format untuk query
   ```java
   String.format("SELECT * FROM users WHERE id = '%s'", userId)
   ```

3. Query builder tanpa prepared statement
   ```java
   "SELECT * FROM users WHERE " + whereClause  // BAHAYA!
   ```

---

## 1️⃣:1️⃣ Mapping Query ke Code - Contoh Lengkap

Bagian ini akan dijelaskan di file terpisah: `OWASP_CONCEPT_1_SQL_INJECTION.md`
