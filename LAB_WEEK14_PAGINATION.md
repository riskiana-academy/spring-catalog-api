# Hands-On Lab: Week 14 - Pagination with Sorting and Stream API

## Overview

Dalam lab ini, Anda akan mengimplementasikan server-side pagination dengan sorting pada aplikasi Spring Boot catalog. Anda akan belajar menggunakan Spring Data JPA's `Page` interface, `Pageable` parameter, dan Stream API untuk transformasi data.


## Lab Objectives

Setelah menyelesaikan lab ini, Anda dapat:
1. Membuat DTO untuk pagination response
2. Mengimplementasikan pagination di service layer dengan Spring Data JPA
3. Membuat REST endpoint yang support pagination dan sorting
4. Mengintegrasikan pagination di frontend dengan JavaScript
5. Menambahkan data seeding untuk demo pagination

## Prerequisite Setup

Pastikan Anda sudah:
1. Clone repository dan checkout ke branch `main`
2. Aplikasi sudah berjalan tanpa error
3. Familiar dengan struktur project (src/main/java, src/main/resources, public folder)
4. Maven dan Java sudah terinstall dengan benar

---

## Part 1: Create ProductResponse DTO

### Tujuan

Data Transfer Object (DTO) digunakan untuk transformasi data dari Entity ke response yang akan dikirim ke client. Pagination memerlukan DTO sederhana yang hanya berisi field-field yang diperlukan (id, name, price) tanpa relasi kompleks.

### Step 1.1: Buat File ProductResponse.java

Lokasi file: `src/main/java/com/budiluhur/springcatalog/api/dto/ProductResponse.java`

```java
package com.budiluhur.springcatalog.api.dto;

public class ProductResponse {
    private Long id;
    private String name;
    private Double price;

    public ProductResponse(Long id, String name, Double price) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Double getPrice() {
        return price;
    }
}
```

### Fungsi Kode:

- **Constructor**: Menerima tiga parameter (id, name, price) untuk menginisialisasi object
- **Getter methods**: Hanya menyediakan getter (read-only) untuk ketiga field
- **Tanpa setter**: Design pattern ini mencegah perubahan data setelah object dibuat
- **Tanpa relasi kompleks**: Berbeda dengan Product entity yang mungkin punya relasi ke Category/User, DTO ini hanya berisi data essensial

### Penjelasan Detail:

DTO berperan penting dalam pagination karena:
1. Mengurangi payload size - hanya mengirim field yang perlu
2. Mencegah lazy loading issue - tidak ada relasi yang dimuat
3. Memisahkan database model dari API contract - Anda bisa mengubah Product entity tanpa mempengaruhi API

---

## Part 2: Add Pagination Method to ProductService

### Tujuan

Service layer adalah tempat logic bisnis berada. Di sini kita akan menambahkan method `getProductsPaged()` yang menggunakan Spring Data JPA's `Page` interface untuk handle pagination, dan menggunakan Stream API untuk transformasi Entity ke DTO.

### Step 2.1: Tambahkan Import

Di file `src/main/java/com/budiluhur/springcatalog/api/service/ProductService.java`, tambahkan import berikut di bagian paling atas:

```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import com.budiluhur.springcatalog.api.dto.ProductResponse;
```

### Step 2.2: Tambahkan Method getProductsPaged()

Tambahkan method berikut di dalam class `ProductService`, sebaiknya setelah method `getProduct()`:

```java
public Page<ProductResponse> getProductsPaged(Pageable pageable) {
    return productRepository.findAll(pageable)
        .map(product -> new ProductResponse(
            product.getId(),
            product.getName(),
            product.getPrice()
        ));
}
```

### Fungsi Kode:

- **Parameter `Pageable`**: Object yang berisi informasi pagination (page number, size, sorting)
- **`productRepository.findAll(pageable)`**: Method dari Spring Data JPA yang otomatis menjalankan pagination query di database. Mengembalikan `Page<Product>` yang berisi:
  - Daftar products untuk halaman saat ini
  - Total jumlah halaman
  - Total jumlah elements
  - Current page number
  - Page size

- **`.map()` dengan lambda**: Stream API method yang:
  - Mengiterasi setiap Product dalam Page
  - Transformasi Product entity menjadi ProductResponse DTO
  - Mempertahankan pagination metadata (totalPages, totalElements, dll)
  - Mengembalikan `Page<ProductResponse>` (bukan List)

### Penjelasan Detail:

Mengapa menggunakan `Page.map()` bukan manual loop?
- **Otomatis mempertahankan metadata**: Map() tidak hanya transformasi data, tapi juga menjaga informasi pagination (totalElements, totalPages, currentPageNumber, dll)
- **Lazy evaluation**: Stream API hanya memproses data yang ada dalam Page saat ini, tidak keseluruhan data
- **Cleaner code**: Satu baris lebih elegant daripada loop manual dengan manual pagination reassembly

---

## Part 3: Add Pagination Endpoint to ProductController

### Tujuan

Controller layer menerima HTTP request dan mengembalikan response. Kita akan membuat endpoint `/api/v1/products/paged` yang menerima query parameters untuk pagination dan mengembalikan data dengan format JSON.

### Step 3.1: Tambahkan Import

Di file `src/main/java/com/budiluhur/springcatalog/api/controller/ProductController.java`, tambahkan:

```java
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import com.budiluhur.springcatalog.api.dto.ProductResponse;
```

### Step 3.2: Tambahkan Endpoint `/paged`

Lokasi: Tambahkan di dalam class `ProductController`, SEBELUM method `getProduct(@PathVariable Long id)`. Urutan ini penting!

```java
@GetMapping("/paged")
public Page<ProductResponse> getProductsPaged(
    @RequestParam(defaultValue = "0") int page,
    @RequestParam(defaultValue = "5") int size,
    @RequestParam(defaultValue = "name") String sortBy
) {
    Pageable pageable = PageRequest.of(page, size, Sort.by(sortBy).ascending());
    return productService.getProductsPaged(pageable);
}
```

### Fungsi Kode:

- **`@GetMapping("/paged")`**: Map HTTP GET request ke path `/api/v1/products/paged`

- **`@RequestParam` dengan `defaultValue`**: 
  - `page=0` - halaman pertama (0-indexed)
  - `size=5` - 5 products per halaman
  - `sortBy=name` - sort berdasarkan field "name"
  - Jika parameter tidak diberikan di URL, nilai default akan digunakan

- **`PageRequest.of(page, size, Sort)`**: Factory method yang membuat object `Pageable` yang berisi:
  - Page number (0-indexed)
  - Page size (berapa item per halaman)
  - Sort criteria dengan field name dan direction (ascending/descending)

- **Return type `Page<ProductResponse>`**: Spring automatically serializes ke JSON dengan format:
  ```json
  {
    "content": [ /* array of ProductResponse */ ],
    "pageable": { "pageNumber": 0, "pageSize": 5 },
    "totalElements": 25,
    "totalPages": 5,
    "number": 0,
    "size": 5
  }
  ```

### Penjelasan Detail - Urutan Endpoint Penting:

Endpoint `/paged` HARUS ditempatkan SEBELUM `/@PathVariable Long id` karena:
1. Jika `/paged` berada setelahnya, path `/paged` akan dianggap sebagai ID, bukan endpoint terpisah
2. Spring akan mencoba convert string "paged" menjadi Long ID dan gagal
3. Aturan umum: Specific routes (dengan static path) selalu SEBELUM generic routes (dengan variables)

### Expected URL Examples:

- `/api/v1/products/paged` → Page 0, 5 items, sort by name ascending
- `/api/v1/products/paged?page=1` → Page 1, 5 items per page
- `/api/v1/products/paged?page=1&size=10` → Page 1, 10 items per page
- `/api/v1/products/paged?page=0&size=10&sortBy=price` → Page 0, 10 items, sort by price

---

## Part 4: Update Frontend JavaScript (app.js)

### Tujuan

Frontend perlu mengambil data dari endpoint `/paged` dan menampilkan hasil pagination serta tombol navigasi untuk berpindah halaman. Kita akan menambahkan dua fungsi utama: `loadProductsPaged()` untuk fetch data dan `renderPaginationUI()` untuk render pagination controls.

### Step 4.1: Tambahkan Fungsi loadProductsPaged()

Lokasi file: `public/app.js`

Tambahkan fungsi berikut (sebaiknya setelah fungsi `loadProducts()`):

```javascript
function loadProductsPaged(page = 0, size = 5, sortBy = 'name') {
    const url = `/api/v1/products/paged?page=${page}&size=${size}&sortBy=${sortBy}`;
    
    fetch(url)
        .then(response => response.json())
        .then(data => {
            renderProducts(data.content);
            renderPaginationUI(data);
        })
        .catch(error => console.error('Error loading products:', error));
}
```

### Fungsi Kode:

- **Parameter `page`, `size`, `sortBy`**: Menerima nilai pagination dari user
  - Default: page 0 (halaman pertama), size 5 (5 items per halaman), sortBy 'name'

- **Template URL**: Membangun URL dengan query parameters
  - Contoh hasil: `/api/v1/products/paged?page=0&size=5&sortBy=name`

- **`fetch(url)`**: Melakukan HTTP GET request ke backend

- **`.then(response => response.json())`**: Convert response ke JSON object

- **`renderProducts(data.content)`**: 
  - `data.content` berisi array dari ProductResponse objects
  - Gunakan function `renderProducts()` yang sudah ada untuk menampilkan products
  - Function ini akan replace daftar products yang sudah ditampilkan sebelumnya

- **`renderPaginationUI(data)`**: 
  - Mengirimkan seluruh `data` object yang berisi pagination metadata
  - `data.number` = current page number
  - `data.totalPages` = total jumlah halaman
  - `data.totalElements` = total jumlah products

- **`.catch()`**: Handle error jika fetch gagal

### Step 4.2: Tambahkan Fungsi renderPaginationUI()

Tambahkan fungsi berikut setelah `loadProductsPaged()`:

```javascript
function renderPaginationUI(data) {
    const currentPage = data.number;
    const totalPages = data.totalPages;
    const totalElements = data.totalElements;
    
    const paginationNav = document.getElementById('paginationNav');
    paginationNav.innerHTML = '';
    
    const prevBtn = document.createElement('button');
    prevBtn.textContent = 'Previous';
    prevBtn.disabled = currentPage === 0;
    prevBtn.onclick = () => {
        if (currentPage > 0) loadProductsPaged(currentPage - 1);
    };
    paginationNav.appendChild(prevBtn);
    
    const pageInfo = document.createElement('span');
    pageInfo.textContent = `Page ${currentPage + 1} of ${totalPages} (Total: ${totalElements} items)`;
    pageInfo.style.marginLeft = '10px';
    pageInfo.style.marginRight = '10px';
    paginationNav.appendChild(pageInfo);
    
    const nextBtn = document.createElement('button');
    nextBtn.textContent = 'Next';
    nextBtn.disabled = currentPage === totalPages - 1;
    nextBtn.onclick = () => {
        if (currentPage < totalPages - 1) loadProductsPaged(currentPage + 1);
    };
    paginationNav.appendChild(nextBtn);
}
```

### Fungsi Kode:

- **Ekstrak pagination data**: Ambil informasi dari response object
  - `currentPage` = halaman saat ini (0-indexed dari backend)
  - `totalPages` = berapa halaman total
  - `totalElements` = total products

- **`document.getElementById('paginationNav')`**: Ambil HTML element dengan id `paginationNav` (akan dibuat di part 5)

- **`paginationNav.innerHTML = ''`**: Clear semua child elements sebelum render ulang

- **Previous Button**:
  - Text: "Previous"
  - Disabled ketika `currentPage === 0` (tidak bisa ke halaman negatif)
  - onclick: Kurangi halaman (currentPage - 1) dan load products
  - Hanya execute jika currentPage > 0

- **Page Info Span**:
  - Menampilkan text seperti "Page 1 of 5 (Total: 25 items)"
  - `currentPage + 1` karena display untuk user (1-indexed), tapi backend 0-indexed
  - Added margin untuk spacing

- **Next Button**:
  - Text: "Next"
  - Disabled ketika sudah di halaman terakhir: `currentPage === totalPages - 1`
  - onclick: Tambah halaman (currentPage + 1) dan load products
  - Hanya execute jika currentPage < totalPages - 1

### Step 4.3: Panggil loadProductsPaged() Saat Page Load

Cari fungsi `window.onload` atau di event listener yang load products saat halaman pertama kali di-load, dan ubah `loadProducts()` menjadi `loadProductsPaged()`:

```javascript
window.onload = function() {
    loadProductsPaged();
    loadCategories();
};
```

### Penjelasan Detail:

Mengapa separate render functions?
1. **Single Responsibility**: `loadProductsPaged()` hanya untuk fetch data, `renderPaginationUI()` hanya untuk render pagination buttons
2. **Reusable**: Fungsi pagination buttons bisa di-reuse untuk different data sources
3. **Maintainability**: Lebih mudah debug jika ada masalah dengan pagination vs products display

---

## Part 5: Update HTML File (index.html)

### Tujuan

Menambahkan HTML element dan CSS styling untuk pagination controls yang akan dikontrol oleh JavaScript.

### Step 5.1: Tambahkan Pagination Navigation Div

Lokasi file: `public/index.html`

Cari tag `</table>` yang menutup products table, dan tambahkan kode berikut setelahnya:

```html
</table>

<nav id="paginationNav" style="margin-top: 20px; text-align: center;">
    <!-- Pagination buttons akan di-generate oleh JavaScript -->
</nav>
```

### Fungsi HTML:

- **`<nav>` element**: Semantic HTML5 element untuk navigation section
- **`id="paginationNav"`**: ID yang di-reference oleh JavaScript function `renderPaginationUI()`
- **`style` attribute**: 
  - `margin-top: 20px` - spasi di atas pagination controls
  - `text-align: center` - center align buttons dan text

- **Comment**: Menjelaskan bahwa content akan di-generate oleh JavaScript

### Step 5.2: Tambahkan CSS Styling untuk Pagination

Lokasi file: `public/index.html`, di dalam tag `<style>` atau `<head>`

Tambahkan styling berikut:

```css
#paginationNav {
    margin-top: 20px;
    padding: 15px;
    display: flex;
    justify-content: center;
    align-items: center;
    gap: 10px;
    background-color: #f5f5f5;
    border-radius: 4px;
}

#paginationNav button {
    padding: 8px 16px;
    background-color: #007bff;
    color: white;
    border: none;
    border-radius: 4px;
    cursor: pointer;
    font-size: 14px;
}

#paginationNav button:hover:not(:disabled) {
    background-color: #0056b3;
}

#paginationNav button:disabled {
    background-color: #ccc;
    cursor: not-allowed;
}

#paginationNav span {
    font-weight: bold;
    color: #333;
}
```

### Fungsi CSS:

- **`#paginationNav`**:
  - `display: flex` - menggunakan flexbox untuk layout
  - `justify-content: center` - center buttons horizontally
  - `align-items: center` - center items vertically
  - `gap: 10px` - space antara items (previous button, text, next button)
  - `background-color: #f5f5f5` - light gray background
  - `border-radius: 4px` - rounded corners

- **`#paginationNav button`**:
  - `padding: 8px 16px` - internal spacing dalam button
  - `background-color: #007bff` - blue color
  - `color: white` - white text
  - `border: none` - remove default border
  - `cursor: pointer` - change mouse cursor to hand

- **`#paginationNav button:hover:not(:disabled)`**:
  - `:hover` - ketika mouse hover di button
  - `:not(:disabled)` - tapi hanya jika button tidak disabled
  - `background-color: #0056b3` - darker blue on hover

- **`#paginationNav button:disabled`**:
  - `background-color: #ccc` - gray color untuk disabled button
  - `cursor: not-allowed` - ubah mouse cursor to indicate action not allowed

- **`#paginationNav span`**:
  - Styling untuk page info text (Page X of Y)
  - `font-weight: bold` - tebalkan text
  - `color: #333` - dark gray color

### Penjelasan Detail - Layout dengan Flexbox:

Flexbox digunakan karena:
1. **Responsive**: Automatically adjust jika screen size berubah
2. **Easy alignment**: Hanya perlu 2 property (justify-content, align-items) untuk center
3. **Flexible spacing**: `gap` property membuat spacing consistent antara items

Urutan dalam flex container: `[Previous Button] [Page Info] [Next Button]`

---

## Part 6: Add Data Seeding for Demo

### Tujuan

Untuk demo pagination, kita perlu minimal 25 products. Kita akan menambahkan `CommandLineRunner` bean di `Application.java` yang otomatis membuat 25 products saat aplikasi startup.

### Step 6.1: Tambahkan Import

Di file `src/main/java/com/budiluhur/springcatalog/api/Application.java`, tambahkan:

```java
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import com.budiluhur.springcatalog.api.model.Product;
import com.budiluhur.springcatalog.api.repository.ProductRepository;
```

### Step 6.2: Tambahkan CommandLineRunner Bean

Tambahkan method berikut di dalam class `Application`, sebagai method terpisah (tidak di dalam `main()` method):

```java
@Bean
public CommandLineRunner seedData(ProductRepository productRepository) {
    return args -> {
        productRepository.deleteAll();
        
        Product[] products = {
            new Product(null, "Laptop ASUS ROG Gaming", 15000000D, "Powerful gaming laptop with RTX 4080"),
            new Product(null, "iPhone 15 Pro Max", 20000000D, "Latest Apple smartphone with A17 Pro chip"),
            new Product(null, "Samsung Galaxy S24 Ultra", 18000000D, "Flagship Android phone with S Pen support"),
            new Product(null, "iPad Pro 12.9", 12000000D, "High-performance tablet with M2 chip"),
            new Product(null, "MacBook Pro 16 M3", 25000000D, "Professional laptop for content creators"),
            new Product(null, "Dell XPS 15", 16000000D, "Ultrabook with Intel Core i7 and RTX 4050"),
            new Product(null, "Sony WH-1000XM5", 4500000D, "Premium noise-canceling headphones"),
            new Product(null, "AirPods Pro Max", 7999000D, "Apple premium over-ear headphones"),
            new Product(null, "Samsung Galaxy Watch6", 3000000D, "Smartwatch with health monitoring features"),
            new Product(null, "Apple Watch Ultra", 11999000D, "Rugged smartwatch for outdoor enthusiasts"),
            new Product(null, "GoPro Hero 12 Black", 7000000D, "4K action camera with great stabilization"),
            new Product(null, "DJI Air 3S", 8500000D, "Professional drone with 48MP camera"),
            new Product(null, "Nikon Z9", 29000000D, "Flagship mirrorless camera for professionals"),
            new Product(null, "Canon EOS R5", 24000000D, "High-resolution mirrorless camera"),
            new Product(null, "LG OLED55G3", 18000000D, "55-inch OLED TV with Evo panel"),
            new Product(null, "Samsung QN98QN900D", 32000000D, "98-inch Neo QLED TV for large spaces"),
            new Product(null, "Sony A95L OLED", 22000000D, "55-inch premium OLED TV with XR processor"),
            new Product(null, "Bose QuietComfort 45", 3500000D, "Comfortable noise-canceling headphones"),
            new Product(null, "Logitech MX Master 3S", 1200000D, "Professional wireless mouse"),
            new Product(null, "Corsair K95 Platinum XT", 2500000D, "Mechanical gaming keyboard with RGB"),
            new Product(null, "Razer DeathAdder V3", 1500000D, "High-precision gaming mouse"),
            new Product(null, "BenQ EW3480U", 5000000D, "34-inch ultrawide monitor for productivity"),
            new Product(null, "LG UltraWide 38UP550", 8000000D, "38-inch curved ultrawide monitor"),
            new Product(null, "ASUS ProArt PA308QV", 6500000D, "30-inch color-accurate monitor for professionals"),
            new Product(null, "Elgato Stream Deck XL", 2800000D, "Customizable control surface for streamers")
        };
        
        for (Product product : products) {
            productRepository.save(product);
        }
    };
}
```

### Fungsi Kode:

- **`@Bean`**: Annotation yang menandai method ini sebagai Spring Bean (akan di-manage oleh Spring container)

- **`CommandLineRunner`**: Interface yang memiliki method `run()` yang dipanggil otomatis saat aplikasi startup, setelah semua beans terinisialisasi

- **Parameter `ProductRepository productRepository`**: Spring akan inject ProductRepository dependency

- **Return `args -> { ... }`**: Lambda expression yang implement CommandLineRunner.run() method

- **`productRepository.deleteAll()`**: 
  - Menghapus semua products yang sudah ada di database
  - Ini memastikan fresh data setiap kali aplikasi restart
  - Penting untuk demo/development (jangan pakai di production!)

- **`Product[]` array**: Array dari 25 Product objects
  - Parameter: `new Product(null, name, price, description)`
  - `null` untuk ID karena database akan auto-generate
  - Setiap product punya name, price (dalam Rupiah), dan description

- **`for` loop**: Iterasi setiap product dan save ke database menggunakan repository

### Product Seeding Data Explanation:

Data yang di-seed berisi 25 products dari kategori elektronik/tech:
- Laptops: 4 items (ASUS, MacBook, Dell, etc)
- Smartphones: 2 items (iPhone, Samsung)
- Tablets: 1 item (iPad)
- Smartwatches: 2 items (Samsung, Apple)
- Headphones: 3 items (Sony, AirPods, Bose)
- Cameras: 4 items (GoPro, DJI, Nikon, Canon)
- TVs: 3 items (LG, Samsung, Sony)
- Monitors: 3 items (BenQ, LG, ASUS)
- Accessories: 3 items (Mouse, Keyboard, Stream Deck)

Dengan 25 items dan default page size 5, akan menghasilkan 5 pages untuk demo pagination.

### Penjelasan Detail - Mengapa deleteAll()?

Alternatif: Check jika sudah ada data (`if (count == 0)`)
Masalah dengan check:
- Jika ada 10 products sebelumnya dan Anda restart app, hanya akan ada 10 products (tidak di-update)
- Kalau Anda update seed data (tambah 5 products baru), tidak akan berpengaruh

Solusi: `deleteAll()` sebelum insert
- Setiap startup, semua products dihapus dan 25 products baru di-create
- Jadi selalu exactly 25 products dengan data terbaru
- Safe untuk development/demo, tapi JANGAN pakai di production!

Production approach: Gunakan Liquibase atau Flyway migration scripts yang lebih sophisticated

---

## Part 7: Testing & Verification

### Step 7.1: Compile Aplikasi

```bash
mvn clean compile
```

Pastikan compile berhasil tanpa error.

### Step 7.2: Run Aplikasi

```bash
mvn spring-boot:run
```

Atau dari IDE, run Application.java main class.

Tunggu hingga Anda melihat:
```
Started Application in X.XXX seconds
```

Dan di log harus ada indikasi bahwa 25 products sudah di-seed (atau minimal tidak ada error).

### Step 7.3: Test di Browser

1. Buka browser dan navigasi ke `http://localhost:8080`
2. Halaman harus menampilkan 5 products (page 1) dan pagination controls:
   - Previous button (disabled karena di halaman pertama)
   - Text "Page 1 of 5 (Total: 25 items)"
   - Next button (enabled)

3. Test pagination:
   - Click "Next" button, harus menampilkan products 6-10 dan text "Page 2 of 5"
   - Previous button sekarang enabled
   - Lanjut click Next hingga page 5 (last page)
   - Next button harus disabled di page 5

### Step 7.4: Test di API (Optional)

Gunakan curl atau Postman untuk test API endpoint langsung:

```bash
curl "http://localhost:8080/api/v1/products/paged"
curl "http://localhost:8080/api/v1/products/paged?page=0&size=10"
curl "http://localhost:8080/api/v1/products/paged?page=1&size=5&sortBy=price"
```

Expected response format:
```json
{
  "content": [
    {"id": 1, "name": "Laptop ASUS ROG Gaming", "price": 15000000},
    {"id": 2, "name": "iPhone 15 Pro Max", "price": 20000000},
    ...
  ],
  "pageable": {...},
  "totalElements": 25,
  "totalPages": 5,
  "number": 0,
  "size": 5
}
```

### Expected Behavior Checklist:

- [ ] 25 products sudah di-seed (cek di halaman pertama + pagination info)
- [ ] Previous button disabled di halaman 1
- [ ] Next button disabled di halaman 5
- [ ] Clicking next/previous mengubah halaman dan products yang ditampilkan
- [ ] Page counter di-update dengan benar (Page X of 5)
- [ ] Total items count menunjukkan 25
- [ ] API endpoint `/paged` mengembalikan JSON dengan pagination metadata

---

## Optional Challenges (For Advanced Students)

### Challenge 1: Implement Sort Direction Toggle

Tambahkan dropdown atau toggle untuk memilih ascending/descending order:

```javascript
loadProductsPaged(page = 0, size = 5, sortBy = 'name', direction = 'asc')
```

Update controller untuk menerima parameter `direction`:
```java
Sort.by(direction.equalsIgnoreCase("desc") ? Sort.Direction.DESC : Sort.Direction.ASC, sortBy)
```

### Challenge 2: Add Page Size Selector

Buat dropdown untuk memilih berapa items per halaman (5, 10, 25):

```html
<select id="pageSizeSelect" onchange="changePageSize()">
    <option value="5">5 items</option>
    <option value="10">10 items</option>
    <option value="25">25 items</option>
</select>
```

### Challenge 3: Input Validation

Add validation di controller untuk memastikan:
- page >= 0
- size > 0 dan <= 50
- sortBy hanya accept nama column yang valid

Throw BadRequest exception jika invalid input.

### Challenge 4: Add Direct Page Navigation

Tambahkan input field untuk user bisa directly input halaman yang ingin dituju:

```html
<input type="number" id="pageInput" min="1" placeholder="Go to page...">
<button onclick="goToPage()">Go</button>
```

---

## Summary

Setelah menyelesaikan lab ini, Anda telah:
1. Membuat DTO untuk transformasi data Entity ke response
2. Mengimplementasikan pagination di service layer dengan `Page` dan `Pageable`
3. Membuat REST endpoint dengan query parameters
4. Mengintegrasikan pagination di frontend dengan JavaScript
5. Menambahkan pagination UI dengan HTML/CSS
6. Melakukan data seeding dengan CommandLineRunner

Konsep-konsep ini adalah foundation untuk implementing pagination di aplikasi Spring Boot production-ready. Kembangkan lebih lanjut dengan challenges di atas untuk skill yang lebih advanced!
