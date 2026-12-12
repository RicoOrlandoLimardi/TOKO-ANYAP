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

  /* Pemilih tanggal buatan sendiri (bukan bawaan browser) di chip tanggal Rekap.
     Tanpa JavaScript, kolom tanggal bawaan browser tetap berfungsi (fallback). */
  var BULAN = ['Januari','Februari','Maret','April','Mei','Juni','Juli','Agustus','September','Oktober','November','Desember'];
  var HARI = ['Sen','Sel','Rab','Kam','Jum','Sab','Min'];
  var dua = function (n) { return (n < 10 ? '0' : '') + n; };
  var iso = function (y, m, d) { return y + '-' + dua(m + 1) + '-' + dua(d); };
  document.querySelectorAll('form[data-tanggal]').forEach(function (form) {
    var input = form.querySelector('input[type=date]');
    if (!input) { return; }
    var maks = input.getAttribute('max') || '9999-12-31', MIN = '2000-01-01';
    var pilih = input.value;
    var tampil = { y: +pilih.slice(0, 4), m: +pilih.slice(5, 7) - 1, mode: 'hari' };
    input.type = 'hidden';
    form.classList.add('kal-aktif');
    var pop = document.createElement('div');
    pop.className = 'kal'; pop.hidden = true;
    form.appendChild(pop);

    var gambar = function () {
      var y = tampil.y, m = tampil.m, h = '';
      var ada = function (aw, ak) { return aw >= MIN.slice(0, 7) && ak <= maks.slice(0, 7); };
      if (tampil.mode === 'hari') {
        var first = new Date(y, m, 1).getDay(), mulai = (first + 6) % 7, jumlah = new Date(y, m + 1, 0).getDate();
        h += '<div class="kal-h"><button type="button" class="kal-n" data-k="prev" aria-label="Bulan sebelumnya"' + (iso(y, m, 1) <= MIN ? ' disabled' : '') + '>&#8249;</button>'
          + '<button type="button" class="kal-t" data-k="bulan">' + BULAN[m] + ' ' + y + '</button>'
          + '<button type="button" class="kal-n" data-k="next" aria-label="Bulan berikutnya"' + (iso(y, m, jumlah) >= maks ? ' disabled' : '') + '>&#8250;</button></div>';
        h += '<div class="kal-g kal-hr">' + HARI.map(function (x) { return '<span>' + x + '</span>'; }).join('') + '</div><div class="kal-g">';
        for (var i = 0; i < mulai; i++) { h += '<span></span>'; }
        for (var d = 1; d <= jumlah; d++) {
          var t = iso(y, m, d), kls = 'kal-d' + (t === pilih ? ' on' : '') + (t === maks ? ' skrg' : '');
          h += '<button type="button" class="' + kls + '" data-t="' + t + '"' + (t > maks || t < MIN ? ' disabled' : '') + '>' + d + '</button>';
        }
        h += '</div><div class="kal-f"><button type="button" class="kal-skrg" data-t="' + maks + '">Hari ini</button></div>';
      } else if (tampil.mode === 'tahun') {
        var thnMin = +MIN.slice(0, 4), thnMaks = +maks.slice(0, 4), awal = thnMin + 12 * Math.floor((tampil.hal === undefined ? y - thnMin : tampil.hal * 12) / 12);
        if (tampil.hal !== undefined) { awal = thnMin + 12 * tampil.hal; }
        h += '<div class="kal-h"><button type="button" class="kal-n" data-k="hp" aria-label="12 tahun sebelumnya"' + (awal <= thnMin ? ' disabled' : '') + '>&#8249;</button>'
          + '<span class="kal-t kal-ty">' + awal + ' &ndash; ' + (awal + 11) + '</span>'
          + '<button type="button" class="kal-n" data-k="hn" aria-label="12 tahun berikutnya"' + (awal + 12 > thnMaks ? ' disabled' : '') + '>&#8250;</button></div><div class="kal-bln">';
        for (var t2 = awal; t2 < awal + 12; t2++) {
          h += '<button type="button" class="kal-b' + (t2 === +pilih.slice(0, 4) ? ' on' : '') + '" data-y="' + t2 + '"' + (t2 > thnMaks || t2 < thnMin ? ' disabled' : '') + '>' + t2 + '</button>';
        }
        h += '</div>';
      } else {
        h += '<div class="kal-h"><button type="button" class="kal-n" data-k="py" aria-label="Tahun sebelumnya"' + (y <= +MIN.slice(0, 4) ? ' disabled' : '') + '>&#8249;</button>'
          + '<button type="button" class="kal-t" data-k="tahun">' + y + '</button>'
          + '<button type="button" class="kal-n" data-k="ny" aria-label="Tahun berikutnya"' + (y >= +maks.slice(0, 4) ? ' disabled' : '') + '>&#8250;</button></div><div class="kal-bln">';
        for (var k = 0; k < 12; k++) {
          var pk = y + '-' + dua(k + 1), mati = pk > maks.slice(0, 7) || pk < MIN.slice(0, 7);
          h += '<button type="button" class="kal-b' + (pk === pilih.slice(0, 7) ? ' on' : '') + '" data-m="' + k + '"' + (mati ? ' disabled' : '') + '>' + BULAN[k].slice(0, 3) + '</button>';
        }
        h += '</div>';
      }
      pop.innerHTML = h;
    };
    var buka = function () { tampil.y = +pilih.slice(0, 4); tampil.m = +pilih.slice(5, 7) - 1; tampil.mode = 'hari'; tampil.hal = undefined; gambar(); pop.hidden = false; };
    var tutup = function () { pop.hidden = true; };

    form.addEventListener('click', function (ev) {
      ev.stopPropagation();   // supaya klik di dalam kalender (yang isinya digambar ulang) tidak dianggap klik di luar
      var el = ev.target.closest ? ev.target.closest('button, .kal') : null;
      if (!el || el.classList.contains('kal')) { if (!ev.target.closest('.kal')) { if (pop.hidden) { buka(); } else { tutup(); } } return; }
      ev.preventDefault();
      var k = el.getAttribute('data-k'), t = el.getAttribute('data-t'), m = el.getAttribute('data-m'), yy = el.getAttribute('data-y');
      if (t) { if (t !== pilih && t >= MIN && t <= maks) { input.value = t; form.submit(); } else { tutup(); } return; }
      if (k === 'prev') { tampil.m--; if (tampil.m < 0) { tampil.m = 11; tampil.y--; } }
      else if (k === 'next') { tampil.m++; if (tampil.m > 11) { tampil.m = 0; tampil.y++; } }
      else if (k === 'bulan') { tampil.mode = 'bulan'; }
      else if (k === 'tahun') { tampil.mode = 'tahun'; tampil.hal = Math.floor((tampil.y - 2000) / 12); }
      else if (k === 'hp') { tampil.hal--; }
      else if (k === 'hn') { tampil.hal++; }
      else if (yy !== null) { tampil.y = +yy; tampil.mode = 'bulan'; }
      else if (k === 'py') { tampil.y--; }
      else if (k === 'ny') { tampil.y++; }
      else if (m !== null) { tampil.m = +m; tampil.mode = 'hari'; }
      gambar();
    });
    document.addEventListener('click', function (ev) { if (!pop.hidden && !form.contains(ev.target)) { tutup(); } });
    document.addEventListener('keydown', function (ev) { if (ev.key === 'Escape') { tutup(); } });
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
      var idMasuk = kotak.querySelector('input[name=nomor]');
      if (idMasuk) { idMasuk.value = d.nomor; }
      tutupPopup();
      kotak.hidden = false;
      popupAktif = kotak;
      document.body.classList.add('pop-buka');
      var fokus = kotak.querySelector('[data-masuk]') || kotak.querySelector('.pop-bt[type=submit]');
      if (fokus) { fokus.focus(); if (fokus.setSelectionRange) { var n = fokus.value.length; fokus.setSelectionRange(n, n); } }   /* kursor di ujung kanan isi, tanpa blok */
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

  /* Ekspor Excel: pilihan Data dan Tahun berupa dropdown. Tanpa JavaScript, nilai awal (Bulanan, tahun ini) tetap terkirim. */
  var semuaDd = document.querySelectorAll('[data-ekspor] .dd');
  var tutupDd = function (kecuali) {
    semuaDd.forEach(function (dd) {
      if (dd === kecuali) { return; }
      dd.classList.remove('buka');
      dd.querySelector('.ddm').hidden = true;
      dd.querySelector('.sel').setAttribute('aria-expanded', 'false');
    });
  };
  semuaDd.forEach(function (dd) {
    var tombol = dd.querySelector('.sel'), menu = dd.querySelector('.ddm'), nilai = dd.querySelector('input[type=hidden]');
    tombol.addEventListener('click', function (ev) {
      ev.stopPropagation();
      if (dd.classList.contains('mati')) { return; }
      var buka = menu.hidden;
      tutupDd(dd);
      menu.hidden = !buka;
      dd.classList.toggle('buka', buka);
      tombol.setAttribute('aria-expanded', buka ? 'true' : 'false');
    });
    if (menu.classList.contains('thn')) {   /* pilihan tahun: kotak kalender 4 x 3 */
      var skrg = parseInt(menu.getAttribute('data-skrg'), 10), MIN = 2000;
      var mulai = MIN + 12 * Math.floor((skrg - MIN) / 12);   /* halaman tetap: 2000-2011, 2012-2023, 2024-2035, ... */
      var gambar = function () {
        var pilih = parseInt(nilai.value, 10);
        var h = '<div class="thn-head"><b>' + mulai + ' \u2013 ' + (mulai + 11) + '</b><span class="thn-nav">'
          + '<button type="button" data-p aria-label="Tahun sebelumnya"' + (mulai <= MIN ? ' disabled' : '') + '>\u2039</button>'
          + '<button type="button" data-n aria-label="Tahun berikutnya"' + (mulai + 12 > skrg ? ' disabled' : '') + '>\u203A</button></span></div><div class="thn-grid">';
        for (var y = mulai; y < mulai + 12; y++) {
          h += '<button type="button" class="thn-y' + (y === pilih ? ' on' : '') + (y === skrg ? ' ini' : '') + '" data-y="' + y + '"'
            + (y > skrg || y < MIN ? ' disabled' : '') + '>' + y + '</button>';
        }
        menu.innerHTML = h + '</div><div class="thn-foot"><button type="button" data-skrg>Tahun ini</button></div>';
      };
      var pilihTahun = function (y) {
        nilai.value = y;
        tombol.querySelector('b').textContent = y;
        tutupDd(null);
      };
      tombol.addEventListener('click', function () {
        var p = parseInt(nilai.value, 10);
        mulai = MIN + 12 * Math.floor((p - MIN) / 12);   /* halaman yang memuat tahun terpilih */
        gambar();
      });
      menu.addEventListener('click', function (ev) {
        ev.stopPropagation();
        var t = ev.target.closest('button');
        if (!t || t.disabled) { return; }
        if (t.hasAttribute('data-p')) { mulai = Math.max(MIN, mulai - 12); gambar(); }
        else if (t.hasAttribute('data-n')) { mulai = mulai + 12; gambar(); }
        else if (t.hasAttribute('data-skrg')) { pilihTahun(skrg); }
        else if (t.hasAttribute('data-y')) { pilihTahun(parseInt(t.getAttribute('data-y'), 10)); }
      });
    }
    menu.querySelectorAll('.mi').forEach(function (it) {
      it.addEventListener('click', function (ev) {
        ev.stopPropagation();
        nilai.value = it.getAttribute('data-nilai');
        tombol.querySelector('b').textContent = it.getAttribute('data-teks');
        menu.querySelectorAll('.mi').forEach(function (x) { x.classList.toggle('on', x === it); });
        tutupDd(null);
        if (nilai.name === 'data') {   // Tahunan memuat semua tahun: pilihan Tahun tidak dipakai
          var thn = document.querySelector('[data-ekspor] .dd[data-dd=tahun]');
          if (thn) { thn.classList.toggle('mati', nilai.value === 'tahunan'); }
        }
      });
    });
  });
  document.addEventListener('click', function () { tutupDd(null); });
  document.addEventListener('keydown', function (ev) { if (ev.key === 'Escape') { tutupDd(null); } });
})();

/* Popup "isian belum diisi": ditutup lewat tombol, klik latar, atau Esc; lalu kolom yang kosong difokuskan. */
(function () {
  var ov = document.getElementById('ov-wajib');
  if (!ov) { return; }
  var tutup = function () {
    if (ov.hidden) { return; }
    ov.hidden = true;
    var el = document.getElementById(ov.getAttribute('data-fokus'));
    if (el) { el.focus(); }
  };
  ov.addEventListener('click', function (ev) { if (ev.target === ov || (ev.target.closest && ev.target.closest('[data-tutup-wajib]'))) { tutup(); } });
  document.addEventListener('keydown', function (ev) { if (ev.key === 'Escape' || ev.key === 'Enter') { if (!ov.hidden) { ev.preventDefault(); tutup(); } } });
  var b = ov.querySelector('[data-tutup-wajib]'); if (b) { b.focus(); }
})();

/* Rekap: tabel Pemasukan dan Pengeluaran dibagi per halaman, maksimal 5 baris tiap halaman. */
(function () {
  var PER = 5;
  document.querySelectorAll('.rekap .tbl-scroll').forEach(function (wrap) {
    var tabel = wrap.querySelector('table');
    if (!tabel) { return; }
    var baris = Array.prototype.slice.call(tabel.querySelectorAll('tr')).filter(function (tr) { return !tr.querySelector('th') && !tr.querySelector('td.empty'); });
    if (baris.length <= PER) { return; }
    var total = Math.ceil(baris.length / PER), hal = 1;
    var bar = document.createElement('div'); bar.className = 'pager';
    wrap.parentNode.insertBefore(bar, wrap.nextSibling);
    var tinggiAwal = 0;
    var tombol = function (teks, p, kls, mati) {
      return '<button type="button" class="pg-b' + (kls ? ' ' + kls : '') + '" data-p="' + p + '"' + (mati ? ' disabled' : '') + '>' + teks + '</button>';
    };
    var gambar = function () {
      baris.forEach(function (tr, i) { tr.hidden = !(i >= (hal - 1) * PER && i < hal * PER); });
      var dari = (hal - 1) * PER + 1, sampai = Math.min(hal * PER, baris.length);
      var h = tombol('&#8249;', hal - 1, '', hal === 1);
      var tampil = [];
      for (var p = 1; p <= total; p++) { if (p === 1 || p === total || Math.abs(p - hal) <= 1) { tampil.push(p); } }
      var sebelum = 0;
      tampil.forEach(function (p) {
        if (sebelum && p - sebelum > 1) { h += '<span class="pg-dot">&hellip;</span>'; }
        h += tombol(p, p, p === hal ? 'on' : '', false); sebelum = p;
      });
      h += tombol('&#8250;', hal + 1, '', hal === total);
      bar.innerHTML = '<span class="pg-info">' + dari + '&ndash;' + sampai + ' dari ' + baris.length + '</span><div class="pg-btns">' + h + '</div>';
    };
    bar.addEventListener('click', function (ev) {
      var b = ev.target.closest ? ev.target.closest('[data-p]') : null;
      if (!b || b.disabled) { return; }
      hal = Math.max(1, Math.min(total, +b.getAttribute('data-p')));
      gambar();
    });
    gambar();
    wrap.style.minHeight = wrap.offsetHeight + 'px';   /* tinggi tetap walau halaman terakhir lebih pendek */
  });
})();