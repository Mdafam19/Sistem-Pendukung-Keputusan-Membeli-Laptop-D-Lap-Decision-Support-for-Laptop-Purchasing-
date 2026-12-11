# D-LAP — Sistem Pendukung Keputusan Pemilihan Laptop

## 1. Deskripsi Aplikasi & Masalah yang Diselesaikan
**D-LAP** adalah aplikasi desktop berbasis Java Swing untuk membantu pengguna memilih laptop sesuai kebutuhan secara objektif berdasarkan kriteria *cost* (harga) dan *benefit* (performa, daya tahan baterai, dan portabilitas) menggunakan metode **SAW (Simple Additive Weighting)** dan **WP (Weighted Product)**, dilengkapi filter merek, tampilan langkah perhitungan, riwayat perangkingan, serta ekspor/impor CSV.

## 2. Arsitektur & Penerapan Prinsip PBO
Proyek ini disusun dengan pendekatan **MVC-DAO** ke dalam 6 package (`model`, `eksepsi`, `basisdata`, `kontrol`, `gui`, dan `dlap`):
- **Enkapsulasi**: Atribut utama entitas bersifat `private` dengan akses getter/setter terkendali.
- **Pewarisan & Polimorfisme**: Kelas abstrak `KomponenLaptop` diturunkan menjadi `LaptopKinerja` dan `LaptopPortabel` yang meng-override `getKategoriRekomendasi()` dan `hitungPenyesuaianKategori()` tanpa `instanceof` pada perulangan koleksi.
- **Strategy Pattern**: `StrategiPenilaian` diimplementasikan oleh `StrategiSAW` dan `StrategiWP` sehingga algoritma perhitungan dapat diganti tanpa mengubah GUI maupun DAO.
- **Eksepsi Kustom**: `DlapException` diturunkan menjadi `InputTidakValidException`, `DataLaptopException`, dan `BasisDataException`.

## 3. Cara Menyiapkan Basis Data & Menjalankan Aplikasi
1. Pastikan **JDK 17+** dan **MySQL** aktif.
2. Jalankan skrip SQL untuk membuat database `dlap_db`, tabel (`kriteria`, `laptop`, `riwayat_perangkingan`), dan data awal laptop.
3. Sesuaikan konfigurasi koneksi pada `src/basisdata/KoneksiBasisData.java` bila diperlukan, pastikan driver MySQL Connector/J terpasang di **Libraries**, lalu jalankan `dlap.Main` di NetBeans atau jalankan file JAR hasil build:
   ```bash
   java -jar dist/DLAP.jar
