WEBSITE PENCATATAN & REKAP KEUANGAN TOKO SEMBAKO ANYAP (Java murni, tanpa database)
Kelompok DJR - Proyek PBO

Seluruh program ditulis dengan file .java biasa: tanpa JavaScript, tanpa framework,
tanpa database. Data disimpan di file teks pada folder data/ (dibuat otomatis).
Tampilan: website desktop, dibuka di browser.

YANG DIBUTUHKAN
- Hanya JDK 11 atau lebih baru (cek: javac -version). Tidak perlu XAMPP / MySQL / library tambahan.

CARA MENJALANKAN
1. Windows: klik dua kali jalankan.bat      Linux/Mac: ./jalankan.sh
2. Buka http://localhost:8080 di browser.
3. Login: Username  anyap   Password  anyap123
   (Pertama kali dijalankan, akun dan data contoh dibuat otomatis.)

Mengganti alamat menjadi http://anyap-toko-sembako.test (tanpa :8080):
- Langkah lengkap dan pemecahan masalah: lihat PANDUAN_ALAMAT.txt.
- Hanya ingin menghilangkan :8080? Ubah web.port=80 di config.properties, lalu buka
  http://localhost atau http://anyap-toko-sembako.localhost (Apache XAMPP harus mati).

STRUKTUR (src/toko)
User.java          idUser, nama, password; login(), catatTransaksi(), catatPengeluaran()
Transaksi.java     induk transaksi
Pemasukan.java     turunan Transaksi (extends): uang masuk dari pelanggan
Pengeluaran.java   berdiri sendiri (uang kembalian ke pelanggan)
RekapKeuangan.java totalPemasukan(), totalPengeluaran(), hitungSaldo()
Penyimpanan.java   antarmuka akses data;  PenyimpananFile.java = simpan ke file teks
Sandi.java         hash password PBKDF2 (password tidak disimpan sebagai teks polos)
Aplikasi.java      server dan pembagian halaman;  Halaman.java = tampilan HTML
Main.java          titik awal;  Konfigurasi, Waktu, Uang, Html, Sesi = pembantu
public/style.css   gaya tampilan;  maskot.svg, logo.svg = maskot Anyap
public/app.js      JavaScript kecil, hanya merapikan angka (50000 -> 50.000) saat mengetik.
                   Semua logika dan pemeriksaan data tetap di Java.
data/              (otomatis) user.txt, transaksi.txt, pengeluaran.txt

ATURAN APLIKASI
- Catat Transaksi hanya mencatat UANG MASUK dari pelanggan (metode selalu Tunai).
- Uang kembalian ke pelanggan dicatat sendiri lewat Catat Pengeluaran.
- Hapus data hanya untuk data HARI INI.
  Halaman Transaksi/Pengeluaran/Beranda hanya menampilkan hari ini; hari lain lewat Rekap/Saldo.
- Data contoh dibuat bertanggal KEMARIN: lihat lewat Rekap Harian, pilih tanggal kemarin.
- Ingin mulai dari nol: hentikan program, hapus folder data/, jalankan lagi.
- Website hanya bisa dibuka dari komputer ini (localhost). Form dilindungi token CSRF.
