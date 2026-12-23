# Analisis awal demo OWASP Basic

Sumber: [OWASP Basic: Web Security dengan Spring Boot](./owasp_basic_web_security_dengan_spring_boot.md).
Branch: `feature/owasp-security-implementation`.

**Status: analisis awal. Implementasi demo dan perbaikannya belum dibuat atau diuji.**

Dokumen sebelumnya mencantumkan sejumlah fitur dan file yang belum ada. Klaim tersebut
telah dihapus agar tidak disalahartikan sebagai implementasi yang sudah selesai.

## Temuan awal terhadap materi

1. **Broken Access Control / IDOR:** API produk mensyaratkan JWT, tetapi produk belum
   memiliki pemilik dan aplikasi hanya menyediakan satu akun hardcoded. Perlu contoh
   dengan dua pengguna dan data milik masing-masing untuk mendemonstrasikan IDOR.
   Jangan mengasumsikan produk katalog yang ada bersifat privat.
2. **Password:** login membandingkan password plaintext hardcoded; belum ada
   penyimpanan akun maupun penggunaan BCrypt.
3. **SQL injection:** akses produk menggunakan Spring Data JPA, bukan query hasil
   penggabungan string. Belum ada endpoint pencarian yang cocok untuk demo payload.
4. **XSS:** nama dan ID produk pada tabel frontend sudah ditampilkan dengan
   `textContent`; input berbahaya tetap perlu ditampilkan sebagai teks, bukan dieksekusi.
5. **Security misconfiguration:** controller mengizinkan CORS dari semua origin;
   konfigurasi JWT memiliki default untuk development. Ada handler untuk error
   validasi dan resource tidak ditemukan, tetapi belum ada demo keamanan menyeluruh.
   Frontend menyimpan token di `localStorage`, dengan risiko bila terjadi XSS.

## Batasan

Kelima topik di atas adalah bahan analisis, bukan jaminan keamanan aplikasi secara
menyeluruh. CSRF, rate limiting, refresh token, RBAC, dan cakupan seluruh OWASP Top 10
belum diimplementasikan sebagai bagian dari pekerjaan ini.
