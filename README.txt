WEBSITE PENCATATAN & REKAP KEUANGAN TOKO SEMBAKO ANYAP (Java murni + database MySQL)
Kelompok DJR - Proyek PBO

Seluruh program ditulis dengan file .java biasa: tanpa framework. Data disimpan di database MySQL
(XAMPP). Tampilan: website desktop, dibuka di browser.

YANG DIBUTUHKAN
- JDK 11 atau lebih baru (cek: javac -version).
- XAMPP (modul MySQL) + phpMyAdmin.
- Driver MySQL: file mysql-connector-j-8.x.x.jar di folder lib/ (cara mengambilnya: lib/BACA_DULU.txt).

PERSIAPAN DATABASE (sekali saja)
1. XAMPP Control Panel -> Start modul MySQL (cukup MySQL; Apache tidak wajib).
2. Buka http://localhost/phpmyadmin -> tab "Impor" -> pilih database/db_toko_anyap.sql -> Kirim.
   (Tidak perlu membuat database dulu: file itu membuatnya sendiri.)
3. Jika user/password MySQL berbeda dari bawaan XAMPP, ubah db.user dan db.password di config.properties.

TANPA DATABASE? Ubah penyimpanan=file di config.properties. Data lalu disimpan di folder data/.

CARA MENJALANKAN
1. Windows: klik dua kali jalankan.bat      Linux/Mac: ./jalankan.sh
2. Buka http://localhost:8080 di browser.
3. Login: Username  anyap   Password  anyap123
   (Akun dan data contoh dibuat oleh file db_toko_anyap.sql. Mode file membuatnya otomatis.)

Mengganti alamat menjadi http://anyap-toko-sembako.test (tanpa :8080):
- Langkah lengkap dan pemecahan masalah: lihat PANDUAN_ALAMAT.txt.
- Hanya ingin menghilangkan :8080? Ubah web.port=80 di config.properties, lalu buka
  http://localhost atau http://anyap-toko-sembako.localhost (Apache XAMPP harus mati).

STRUKTUR (src/toko)
User.java          idUser, nama, password; login(), catatTransaksi(), catatPengeluaran()
Transaksi.java     induk transaksi
Pemasukan.java     turunan Transaksi (extends): uang masuk dari pelanggan
Pengeluaran.java   berdiri sendiri (uang keluar; punya jenis)
JenisPengeluaran   TOKO (keperluan toko) atau PRIBADI (keperluan pribadi)
RekapKeuangan.java totalPemasukan(), totalPengeluaranToko(), hitungLabaRugi()
Penyimpanan.java   antarmuka akses data
PenyimpananJdbc    simpan ke database MySQL;  PenyimpananFile = simpan ke file teks (mode file)
Sandi.java         hash password PBKDF2 (password tidak disimpan sebagai teks polos)
Aplikasi.java      server dan pembagian halaman;  Halaman.java = tampilan HTML
Main.java          titik awal;  Konfigurasi, Waktu, Uang, Html, Sesi = pembantu
public/style.css   gaya tampilan;  maskot.svg, logo.svg = maskot Anyap
public/app.js      JavaScript kecil, hanya merapikan angka (50000 -> 50.000) saat mengetik.
                   Semua logika dan pemeriksaan data tetap di Java.
database/          db_toko_anyap.sql: tabel user, transaksi, pengeluaran + view rekap_keuangan
lib/               taruh mysql-connector-j-8.x.x.jar di sini
data/              (hanya mode file) user.txt, transaksi.txt, pengeluaran.txt

ATURAN APLIKASI
- Catat Transaksi hanya mencatat UANG MASUK dari pelanggan (metode selalu Tunai).
- Catat Pengeluaran = uang keluar biasa, jenisnya dipilih: Keperluan Toko atau Keperluan Pribadi.
- Laba/rugi harian = pemasukan - pengeluaran TOKO. Pengeluaran pribadi tidak dihitung sebagai biaya usaha.
- Hapus data hanya untuk data HARI INI.
  Halaman Transaksi/Pengeluaran/Beranda hanya menampilkan hari ini; hari lain lewat Rekap Keuangan.
- Data contoh bertanggal 4 Desember 2026: lihat lewat Rekap Keuangan, pilih tanggal itu.
- ID memakai tanggal dan nomor urut harian: TRX-20261205-001, PGT-20261205-001 (pengeluaran toko), PGP-20261205-001 (pengeluaran pribadi).
  Nomor urut mulai 001 lagi tiap hari, dihitung terpisah per jenis.
- Rekap dan laba rugi (satu halaman Rekap Keuangan) tidak disimpan: dihitung dari tabel transaksi dan pengeluaran.
- Ingin mulai dari nol: impor ulang db_toko_anyap.sql (mode file: hapus folder data/).
- Website hanya bisa dibuka dari komputer ini (localhost). Form dilindungi token CSRF.
