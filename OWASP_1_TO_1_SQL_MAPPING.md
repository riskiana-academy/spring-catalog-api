# OWASP Security - 1:1 Mapping: SQL Query ke Java Spring Code

Panduan ini menunjukkan **korelasi langsung** antara SQL Query dan kode Java/Spring yang mengeksekusinya.

---

## 1. SIMPLE SELECT - Ambil User Berdasarkan ID

### SQL Query di Database
```sql
-- Langsung di MySQL/PostgreSQL/H2
SELECT * FROM users WHERE id = 5;

-- Hasil:
-- id | username | email           | password_hash
-- 5  | john     | john@email.com  | $2a$10$...
```

### ❌ Versi Rentan (Java)
```java
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    // ⚠️ JANGAN GUNAKAN INI!
    String sql = "SELECT * FROM users WHERE id = " + id;
    // Jika id = "5 OR 1=1", query menjadi: SELECT * FROM users WHERE id = 5 OR 1=1
    // Ini akan return SEMUA user, bukan hanya user dengan id 5!
    
    return jdbcTemplate.queryForObject(sql, User.class);
}
```

**Apa yang terjadi:**
```
Java: id = 5 OR 1=1
  ↓
SQL: SELECT * FROM users WHERE id = 5 OR 1=1
  ↓
Database: 1=1 itu TRUE, jadi return semua row
  ↓
Hasil: 100 user dikembalikan (bukannya 1 user)
```

### ✅ Versi Aman - Prepared Statement (JdbcTemplate)
```java
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    // ✅ BENAR: Gunakan ? untuk placeholder
    String sql = "SELECT * FROM users WHERE id = ?";
    
    return jdbcTemplate.queryForObject(sql, 
        new Object[] { id },  // Data dipisah dari query
        new BeanPropertyRowMapper<>(User.class)
    );
}
```

**Apa yang terjadi:**
```
Java: id = 5 OR 1=1
  ↓
Prepared Query Template: SELECT * FROM users WHERE id = ?
  ↓
Database: Kompile template terlebih dahulu
  ↓
Database: Sekarang terima data: "5 OR 1=1" sebagai TEXT BIASA
  ↓
Database: Cari WHERE id = "5 OR 1=1" (literal string)
  ↓
Hasil: Tidak ada yang cocok, query aman! ✅
```

### ✅ Versi Paling Aman - Spring Data JPA
```java
// Repository interface
public interface UserRepository extends JpaRepository<User, Long> {
}

// Controller
@GetMapping("/users/{id}")
public User getUser(@PathVariable Long id) {
    // ✅ TERBAIK: Spring Data JPA otomatis prepared statement
    return userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException("User tidak ditemukan"));
}
```

**Apa yang terjadi:**
```
Java: userRepository.findById(5)
  ↓
Spring: Konversi ke internal Prepared Statement
  ↓
SQL Template: SELECT u FROM User u WHERE u.id = ?
  ↓
Database: Eksekusi dengan data terpisah
  ↓
Hasil: Hanya user dengan id=5 yang kembali ✅
```

---

## 2. SEARCH dengan LIKE - Cari Produk Berdasarkan Nama

### SQL Query di Database
```sql
-- Cari semua produk yang namanya mengandung "laptop"
SELECT * FROM products WHERE name LIKE '%laptop%';

-- Hasil:
-- id | name            | category | price
-- 1  | Dell Laptop     | computer | 10000000
-- 2  | HP Laptop Gaming | computer | 15000000
-- 5  | Laptop Bag      | accessory | 500000
```

### ❌ Versi Rentan (Java)
```java
@GetMapping("/products/search")
public List<Product> searchProducts(@RequestParam String keyword) {
    // ⚠️ JANGAN GUNAKAN INI!
    String sql = "SELECT * FROM products WHERE name LIKE '%" + keyword + "%'";
    
    // Jika keyword = "%' OR '1'='1' -- "
    // SQL menjadi: SELECT * FROM products WHERE name LIKE '%' OR '1'='1' -- %'
    // Tanda -- = comment, jadi LIKE %' di-ignore
    // Hasilnya: Return SEMUA produk! 🔓
    
    return jdbcTemplate.query(sql, (rs, rowNum) -> 
        new Product(rs.getLong("id"), rs.getString("name"))
    );
}
```

### ✅ Versi Aman - Prepared Statement (JdbcTemplate)
```java
@GetMapping("/products/search")
public List<Product> searchProducts(@RequestParam String keyword) {
    // ✅ BENAR: Pakai ? untuk placeholder
    String sql = "SELECT * FROM products WHERE name LIKE ?";
    
    // Perhatian: LIKE perlu tanda %, tapi pattern-nya built di Java, bukan SQL
    String searchPattern = "%" + keyword + "%";
    
    return jdbcTemplate.query(sql,
        new Object[] { searchPattern },  // Pattern masuk sebagai data, bukan SQL
        (rs, rowNum) -> new Product(rs.getLong("id"), rs.getString("name"))
    );
}
```

**Apa yang terjadi:**
```
Java Code:
  keyword = "%' OR '1'='1' -- "
  searchPattern = "%" + keyword + "%" = "%%' OR '1'='1' -- %"

Prepared Query:
  SQL Template: SELECT * FROM products WHERE name LIKE ?
  
Database:
  Kompile template dulu
  Terima parameter: "%%' OR '1'='1' -- %" sebagai TEXT
  
Eksekusi:
  Cari nama produk yang LITERAL mengandung: "%' OR '1'='1' -- %"
  
Hasil:
  Tidak ada produk dengan nama itu
  Query aman! ✅
```

### ✅ Versi Paling Aman - Spring Data JPA
```java
public interface ProductRepository extends JpaRepository<Product, Long> {
    // ✅ Method method ini OTOMATIS menggunakan Prepared Statement
    List<Product> findByNameContainingIgnoreCase(String keyword);
}

@GetMapping("/products/search")
public List<Product> searchProducts(@RequestParam String keyword) {
    // ✅ TERBAIK: Spring Data JPA handle semuanya
    return productRepository.findByNameContainingIgnoreCase(keyword);
}
```

---

## 3. LOGIN - Validasi Username & Password

### SQL Query di Database
```sql
-- Mencari user dengan username dan password yang cocok
SELECT * FROM users 
WHERE username = 'admin' AND password = '$2a$10$...';

-- Note: Password HARUS sudah di-hash dengan BCrypt!
```

### ❌ Versi Rentan (Java)
```java
@PostMapping("/login")
public AuthResponse login(@RequestBody LoginRequest request) {
    String username = request.getUsername();  // Dari JSON input user
    String password = request.getPassword();
    
    // ⚠️ JANGAN GUNAKAN INI!
    String sql = "SELECT * FROM users WHERE username = '" + username + 
                 "' AND password = '" + password + "'";
    
    // Jika user masukkan:
    // username: admin' --
    // password: xxx
    // SQL jadi: SELECT * FROM users WHERE username = 'admin' --' AND password = 'xxx'
    // Tanda -- = comment, jadi password check di-ignore!
    // Hasilnya: Login berhasil TANPA password! 🔓🔓🔓
    
    User user = jdbcTemplate.queryForObject(sql, User.class);
    return new AuthResponse(user.getId(), generateToken(user));
}
```

### ✅ Versi Aman - Prepared Statement + BCrypt
```java
@PostMapping("/login")
public AuthResponse login(@RequestBody LoginRequest request) {
    String username = request.getUsername();
    String plainPassword = request.getPassword();
    
    // Step 1: Ambil user HANYA berdasarkan username
    String sql = "SELECT * FROM users WHERE username = ?";
    User user = jdbcTemplate.queryForObject(sql,
        new Object[] { username },  // Prepared statement
        new BeanPropertyRowMapper<>(User.class)
    );
    
    // Step 2: Validasi password menggunakan BCrypt (tidak di-database)
    BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    if (!encoder.matches(plainPassword, user.getPasswordHash())) {
        throw new UnauthorizedException("Password salah");
    }
    
    return new AuthResponse(user.getId(), generateToken(user));
}
```

**Apa yang terjadi:**
```
Step 1 - Query:
  Input: username = "admin' --"
  SQL Template: SELECT * FROM users WHERE username = ?
  Database: Cari literal "admin' --"
  Hasil: Tidak ada user (karena tidak ada username yang seperti itu)
  
  → Atau Input: username = "admin" (normal)
  → Database: Cari username "admin"
  → Hasil: Ditemukan user admin

Step 2 - Password Check:
  password_input = "wrongpassword"
  password_hash di_database = "$2a$10$..."
  BCrypt: matches() return FALSE
  Hasil: Tolak login ❌
  
  → Atau Input: password = "correctpassword"
  → BCrypt: matches() return TRUE
  → Hasil: Login berhasil ✅
```

### ✅ Versi Paling Aman - Spring Security + Spring Data JPA
```java
// UserService
@Service
public class UserService implements UserDetailsService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;  // BCryptPasswordEncoder
    
    // Spring Security otomatis pakai method ini saat login
    @Override
    public UserDetails loadUserByUsername(String username) 
            throws UsernameNotFoundException {
        // ✅ Spring Data JPA = Prepared Statement otomatis
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User tidak ditemukan"));
    }
}

// Controller
@PostMapping("/login")
public AuthResponse login(@RequestBody LoginRequest request) {
    // Spring Security handle validation & password checking
    Authentication auth = authenticationManager.authenticate(
        new UsernamePasswordAuthenticationToken(
            request.getUsername(),
            request.getPassword()
        )
    );
    
    User user = (User) auth.getPrincipal();
    return new AuthResponse(user.getId(), generateToken(user));
}
```

---

## 4. UPDATE - Ubah Data User

### SQL Query di Database
```sql
-- Update nama user dengan ID tertentu
UPDATE users SET name = 'John Doe' WHERE id = 5;

-- Hasil: 1 row affected
```

### ❌ Versi Rentan (Java)
```java
@PutMapping("/users/{id}")
public void updateUser(@PathVariable Long id, 
                       @RequestBody UpdateUserRequest request) {
    String newName = request.getName();
    
    // ⚠️ JANGAN GUNAKAN INI!
    String sql = "UPDATE users SET name = '" + newName + 
                 "' WHERE id = " + id;
    
    // Jika user masukkan:
    // newName = "John', password = 'hacked' WHERE 1=1 -- "
    // SQL jadi: UPDATE users SET name = 'John', password = 'hacked' WHERE 1=1 -- ' WHERE id = 5
    // Tanda -- = comment, jadi WHERE id = 5 di-ignore
    // Hasilnya: Password SEMUA user ter-update! 🔓
    
    jdbcTemplate.update(sql);
}
```

### ✅ Versi Aman - Prepared Statement (JdbcTemplate)
```java
@PutMapping("/users/{id}")
public void updateUser(@PathVariable Long id, 
                       @RequestBody UpdateUserRequest request) {
    String newName = request.getName();
    
    // ✅ BENAR: Pakai ? untuk placeholder
    String sql = "UPDATE users SET name = ? WHERE id = ?";
    
    jdbcTemplate.update(sql, 
        new Object[] { newName, id }  // Data dipisah dari SQL structure
    );
}
```

### ✅ Versi Paling Aman - Spring Data JPA
```java
// Entity
@Entity
public class User {
    @Id
    private Long id;
    private String name;
    private String email;
}

// Repository
public interface UserRepository extends JpaRepository<User, Long> {
}

// Controller
@PutMapping("/users/{id}")
public User updateUser(@PathVariable Long id, 
                      @RequestBody UpdateUserRequest request) {
    // ✅ TERBAIK: JPA handle prepared statement
    User user = userRepository.findById(id)
        .orElseThrow(() -> new UserNotFoundException());
    
    user.setName(request.getName());
    return userRepository.save(user);  // Otomatis UPDATE
}
```

---

## 5. DELETE - Hapus Data

### SQL Query di Database
```sql
-- Hapus user dengan ID tertentu
DELETE FROM users WHERE id = 5;

-- Hasil: 1 row affected
```

### ❌ Versi Rentan (Java)
```java
@DeleteMapping("/users/{id}")
public void deleteUser(@PathVariable Long id) {
    // ⚠️ JANGAN GUNAKAN INI!
    String sql = "DELETE FROM users WHERE id = " + id;
    
    // Jika user masukkan:
    // id = "1 OR 1=1" (via URL manipulation)
    // SQL jadi: DELETE FROM users WHERE id = 1 OR 1=1
    // Karena 1=1 itu TRUE, semua user akan di-delete! 🔓
    
    jdbcTemplate.update(sql);
}
```

### ✅ Versi Aman - Prepared Statement (JdbcTemplate)
```java
@DeleteMapping("/users/{id}")
public void deleteUser(@PathVariable Long id) {
    // ✅ BENAR: Pakai ? untuk placeholder
    String sql = "DELETE FROM users WHERE id = ?";
    
    jdbcTemplate.update(sql, new Object[] { id });
}
```

### ✅ Versi Paling Aman - Spring Data JPA
```java
@DeleteMapping("/users/{id}")
public void deleteUser(@PathVariable Long id) {
    // ✅ TERBAIK: Spring Data JPA handle prepared statement
    userRepository.deleteById(id);
}
```

---

## 📊 Tabel Ringkasan: Input ke SQL

| Skenario | Input User | ❌ Query Rentan | ✅ Query Aman (Prepared) |
|----------|-----------|-----------------|--------------------------|
| **Search** | `%' OR '1'='1` | Jalankan OR condition | Cari literal string |
| **Login** | `admin' --` | Bypass password check | Cari username literal |
| **Update** | `hacked', password='x` | Update multiple fields | Update field saja |
| **Delete** | `1 OR 1=1` | Delete semua row | Delete hanya id tertentu |
| **ID** | `5 OR 1=1` | Return semua user | Return user id=5 saja |

---

## 🎯 Kesimpulan

**Always gunakan SALAH SATU dari:**

1. **Spring Data JPA** (REKOMENDASI - Paling Aman & Mudah)
   ```java
   userRepository.findByUsername(username);
   ```

2. **@Query dengan Named Parameters** (Jika perlu custom query)
   ```java
   @Query("SELECT u FROM User u WHERE u.username = :username")
   Optional<User> findByUsername(@Param("username") String username);
   ```

3. **JdbcTemplate dengan Prepared Statement** (Low-level access)
   ```java
   jdbcTemplate.query("SELECT * WHERE id = ?", new Object[] { id });
   ```

**NEVER gunakan:**
- String concatenation: `"... WHERE id = " + userId`
- String.format: `String.format("... WHERE id = %s", userId)`
- Query builder tanpa prepared statement

---

## 📚 Referensi

- [OWASP - SQL Injection](https://owasp.org/www-community/attacks/SQL_Injection)
- [CWE-89: SQL Injection](https://cwe.mitre.org/data/definitions/89.html)
- [Spring Data JPA Documentation](https://spring.io/projects/spring-data-jpa)
- [Spring Security - Password Encoding](https://spring.io/guides/gs/securing-web/)
