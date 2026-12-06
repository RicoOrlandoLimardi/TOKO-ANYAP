/* Hanya merapikan tampilan angka: 50000 -> 50.000 langsung saat diketik.
   Semua logika dan pemeriksaan data tetap di Java (server). */
(function () {
  'use strict';
  var titik = function (d) { return d.replace(/\B(?=(\d{3})+(?!\d))/g, '.'); };
  document.querySelectorAll('input[data-rupiah]').forEach(function (el) {
    var rapikan = function () {
      var kiri = el.value.slice(0, el.selectionStart || 0).replace(/\D/g, '').length; // jumlah angka di kiri kursor
      var d = el.value.replace(/\D/g, '').replace(/^0+(?=\d)/, '');
      el.value = d ? titik(d) : '';
      var pos = 0, hitung = 0;
      while (pos < el.value.length && hitung < kiri) { if (/\d/.test(el.value.charAt(pos))) { hitung++; } pos++; }
      if (el.setSelectionRange) { el.setSelectionRange(pos, pos); }
    };
    el.addEventListener('input', rapikan);
    if (el.value) { el.value = titik(el.value.replace(/\D/g, '')); }
  });

  /* Pilih tanggal di Rekap/Saldo: halaman langsung berganti, tanpa tombol.
     Hanya jika tanggalnya benar-benar berubah dan sudah lengkap (tahun >= 2000),
     supaya tidak memuat ulang saat tahun masih diketik. */
  document.querySelectorAll('form[data-tanggal]').forEach(function (form) {
    var input = form.querySelector('input[type=date]');
    if (!input) { return; }
    var awal = input.value;
    input.addEventListener('change', function () {
      if (input.value && input.value !== awal && input.value >= '2000-01-01') { form.submit(); }
    });
  });

  /* Klik di mana saja pada chip tanggal membuka pemilih tanggal. */
  document.querySelectorAll('form[data-tanggal] input[type=date]').forEach(function (input) {
    input.addEventListener('click', function () {
      try { if (input.showPicker) { input.showPicker(); } } catch (e) { /* browser lama: pemilih bawaan tetap berfungsi */ }
    });
  });

  /* Popup Ubah / Hapus: tombol pada baris tabel membawa data-*; popup diisi dari situ.
     Tanpa JavaScript, tombol Hapus tetap membuka halaman konfirmasi (/hapus). */
  var popupAktif = null;
  var tutupPopup = function () {
    if (popupAktif) { popupAktif.hidden = true; popupAktif = null; document.body.classList.remove('pop-buka'); }
  };
  document.addEventListener('click', function (ev) {
    var tombol = ev.target.closest ? ev.target.closest('[data-aksi]') : null;
    if (tombol) {
      var kotak = document.getElementById(tombol.getAttribute('data-aksi') === 'ubah' ? 'ov-ubah' : 'ov-hapus');
      if (!kotak) { return; }
      ev.preventDefault();
      var d = tombol.dataset;
      kotak.querySelectorAll('[data-isi]').forEach(function (el) { el.textContent = d[el.getAttribute('data-isi')] || ''; });
      kotak.querySelectorAll('[data-masuk]').forEach(function (el) {
        var v = d[el.getAttribute('data-masuk')] || '';
        el.value = el.hasAttribute('data-rupiah') ? titik(v.replace(/\D/g, '')) : v;
      });
      var idMasuk = kotak.querySelector('input[name=id]');
      if (idMasuk) { idMasuk.value = d.id; }
      tutupPopup();
      kotak.hidden = false;
      popupAktif = kotak;
      document.body.classList.add('pop-buka');
      var fokus = kotak.querySelector('[data-masuk]') || kotak.querySelector('.pop-bt[type=submit]');
      if (fokus) { fokus.focus(); if (fokus.select) { fokus.select(); } }
      return;
    }
    if (ev.target.closest && ev.target.closest('[data-tutup]')) { tutupPopup(); return; }
    if (ev.target.classList && ev.target.classList.contains('pop-ov')) { tutupPopup(); }
  });
  document.addEventListener('keydown', function (ev) { if (ev.key === 'Escape') { tutupPopup(); } });

  /* Pengeluaran: ID yang ditampilkan mengikuti jenis (PGT untuk toko, PGP untuk pribadi). */
  var pilJenis = document.getElementById('jenis'), kotakId = document.getElementById('id-pengeluaran');
  if (pilJenis && kotakId) {
    pilJenis.addEventListener('change', function () {
      kotakId.textContent = kotakId.getAttribute('data-id-' + pilJenis.value) || kotakId.textContent;
    });
  }
})();
