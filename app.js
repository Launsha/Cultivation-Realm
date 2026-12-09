(function () {
  "use strict";

  var KUNCI = "ranah.v2";
  var DEFAULT = {
    mode: "sistem", palet: "kabut", aksen: "judul",
    ukuran: 17, huruf: "standar", rapat: "nyaman", sudut: "sedang", geser: 100,
    tata: "tangga", terbalik: false,
    tampilNomor: true, tampilHan: true, tampilTahap: true, tampilAlias: true,
    tampilCiri: true, tampilKelompok: true, bukaSemua: false
  };

  var PALET = {
    kabut: { nama: "Kabut",
      terang: { bg: "#eef1f4", surf: "#ffffff", ink: "#1a2433", redup: "#55627a", garis: "#cdd5df", aksen: "#3d4fb8" },
      gelap:  { bg: "#141a24", surf: "#1e2636", ink: "#e6ebf2", redup: "#9aa7bd", garis: "#2f3b50", aksen: "#8c9bff" } },
    lumut: { nama: "Lumut",
      terang: { bg: "#edf1ec", surf: "#ffffff", ink: "#1c2a22", redup: "#566b5d", garis: "#cbd6cc", aksen: "#2e7d4f" },
      gelap:  { bg: "#121a15", surf: "#1c2820", ink: "#e4ede6", redup: "#9bb0a1", garis: "#2c3c31", aksen: "#6fcf97" } },
    anggur: { nama: "Anggur",
      terang: { bg: "#f1eef3", surf: "#ffffff", ink: "#2a1f33", redup: "#6d5c7a", garis: "#d6cddd", aksen: "#8a3fa6" },
      gelap:  { bg: "#181220", surf: "#241b2e", ink: "#ece4f2", redup: "#b3a2c2", garis: "#392a48", aksen: "#d19be6" } },
    batu: { nama: "Batu",
      terang: { bg: "#f0f0f0", surf: "#ffffff", ink: "#1f1f1f", redup: "#666666", garis: "#d4d4d4", aksen: "#444444" },
      gelap:  { bg: "#161616", surf: "#222222", ink: "#eaeaea", redup: "#a3a3a3", garis: "#343434", aksen: "#bdbdbd" } }
  };

  var S = muat();
  var semua = [];
  var aktif = 0;
  var modeNyata = "terang";

  var root = document.documentElement;
  var tabEl = document.getElementById("tab");
  var isiEl = document.getElementById("isi");
  var cariEl = document.getElementById("cari");
  var urutEl = document.getElementById("btnUrut");
  var lembar = document.getElementById("lembar");
  var tirai = document.getElementById("tirai");
  var btnPengaturan = document.getElementById("btnPengaturan");

  /* ---------- penyimpanan ---------- */
  function muat() {
    var s = {};
    var k;
    for (k in DEFAULT) { s[k] = DEFAULT[k]; }
    try {
      var tersimpan = JSON.parse(localStorage.getItem(KUNCI) || "{}");
      for (k in DEFAULT) {
        if (tersimpan[k] !== undefined && typeof tersimpan[k] === typeof DEFAULT[k]) { s[k] = tersimpan[k]; }
      }
    } catch (e) { /* tanpa penyimpanan, pakai bawaan */ }
    if (!PALET[s.palet]) { s.palet = DEFAULT.palet; }
    return s;
  }
  function simpan() {
    try { localStorage.setItem(KUNCI, JSON.stringify(S)); } catch (e) { /* abaikan */ }
  }

  /* ---------- warna ---------- */
  function rgb(hex) {
    var n = parseInt(hex.slice(1), 16);
    return [(n >> 16) & 255, (n >> 8) & 255, n & 255];
  }
  function campur(hex, dasar, t) {
    var a = rgb(hex), b = rgb(dasar);
    return [0, 1, 2].map(function (i) { return Math.round(a[i] * t + b[i] * (1 - t)); });
  }
  function css(c) { return "rgb(" + c[0] + "," + c[1] + "," + c[2] + ")"; }
  function teksUntuk(c) {
    var l = (0.299 * c[0] + 0.587 * c[1] + 0.114 * c[2]) / 255;
    return l > 0.58 ? "#111827" : "#ffffff";
  }
  function palet() { return PALET[S.palet][modeNyata]; }
  function warnaJudul(d) { return S.aksen === "judul" ? d.warna : palet().aksen; }

  function terapkan() {
    var sistemGelap = window.matchMedia && window.matchMedia("(prefers-color-scheme: dark)").matches;
    modeNyata = S.mode === "sistem" ? (sistemGelap ? "gelap" : "terang") : S.mode;
    var p = palet();
    root.style.setProperty("--bg", p.bg);
    root.style.setProperty("--surf", p.surf);
    root.style.setProperty("--ink", p.ink);
    root.style.setProperty("--redup", p.redup);
    root.style.setProperty("--garis", p.garis);
    root.style.setProperty("--aksen", p.aksen);
    root.style.fontSize = S.ukuran + "px";
    root.setAttribute("data-font", S.huruf);
    root.setAttribute("data-rapat", S.rapat);
    root.setAttribute("data-sudut", S.sudut);
    var meta = document.querySelector('meta[name="theme-color"]');
    if (meta) { meta.setAttribute("content", p.bg); }
  }

  /* ---------- pembantu DOM ---------- */
  function el(tag, kelas, teks) {
    var e = document.createElement(tag);
    if (kelas) { e.className = kelas; }
    if (teks !== undefined) { e.textContent = teks; }
    return e;
  }
  function tandai(induk, teks, tokens) {
    var low = teks.toLowerCase(), pos = 0;
    while (pos < teks.length) {
      var dekat = -1, panjang = 0, i, idx;
      for (i = 0; i < tokens.length; i++) {
        idx = low.indexOf(tokens[i], pos);
        if (idx !== -1 && (dekat === -1 || idx < dekat || (idx === dekat && tokens[i].length > panjang))) {
          dekat = idx; panjang = tokens[i].length;
        }
      }
      if (dekat === -1) { induk.appendChild(document.createTextNode(teks.slice(pos))); break; }
      if (dekat > pos) { induk.appendChild(document.createTextNode(teks.slice(pos, dekat))); }
      var m = document.createElement("mark");
      m.textContent = teks.slice(dekat, dekat + panjang);
      induk.appendChild(m);
      pos = dekat + panjang;
    }
  }

  /* ---------- tab ---------- */
  function gambarTab() {
    tabEl.innerHTML = "";
    semua.forEach(function (d, i) {
      var b = el("button", "", d.judul);
      b.type = "button";
      b.setAttribute("role", "tab");
      b.setAttribute("aria-selected", i === aktif ? "true" : "false");
      if (i === aktif) {
        var w = rgb(warnaJudul(d));
        b.style.background = warnaJudul(d);
        b.style.color = teksUntuk(w);
      }
      b.addEventListener("click", function () {
        aktif = i;
        cariEl.value = "";
        try { history.replaceState(null, "", "#" + d.id); } catch (e) { /* abaikan */ }
        gambar();
      });
      tabEl.appendChild(b);
    });
  }

  /* ---------- tampilan judul ---------- */
  function baris(d, r, i, n) {
    var p = n > 1 ? i / (n - 1) : 1;
    var dasar = palet().bg;
    var campuran = campur(warnaJudul(d), dasar, 0.14 + p * 0.78);
    var li = el("li", "anak");
    li.setAttribute("data-i", String(i));
    li.style.setProperty("--c", css(campuran));
    li.style.setProperty("--t", teksUntuk(campuran));
    if (S.tata === "tangga") {
      var maks = Math.min(window.innerWidth * 0.12, 90) * (S.geser / 100);
      li.style.marginLeft = Math.round(p * maks) + "px";
    }

    var rinci = el("div", "rincian");
    if (S.tampilTahap && r.tahap) {
      var p1 = el("p");
      p1.appendChild(el("span", "label", "Tahap: "));
      p1.appendChild(document.createTextNode(r.tahap));
      rinci.appendChild(p1);
    }
    if (S.tampilCiri && r.ciri) { rinci.appendChild(el("p", "", r.ciri)); }
    if (S.tampilAlias && r.alias && r.alias.length) {
      var p2 = el("p");
      p2.appendChild(el("span", "label", "Nama lain: "));
      p2.appendChild(document.createTextNode(r.alias.join(", ")));
      rinci.appendChild(p2);
    }
    if (S.tampilCiri && r.catatan) { rinci.appendChild(el("p", "", r.catatan)); }

    var punyaIsi = rinci.childNodes.length > 0;
    var wadah = punyaIsi ? document.createElement("details") : el("div");
    wadah.className = "baris";
    if (punyaIsi && S.bukaSemua) { wadah.open = true; }

    var ring = punyaIsi ? document.createElement("summary") : el("div");
    ring.className = "ringkas";
    if (S.tampilNomor) { ring.appendChild(el("span", "no", String(i + 1))); }
    ring.appendChild(el("span", "nama", r.nama));
    if (S.tampilHan && r.han) { ring.appendChild(el("span", "han", r.han)); }
    wadah.appendChild(ring);
    if (punyaIsi) { wadah.appendChild(rinci); }
    li.appendChild(wadah);
    return li;
  }

  function gambarJudul() {
    var d = semua[aktif];
    var n = d.ranah.length;
    isiEl.innerHTML = "";
    isiEl.style.setProperty("--warna", warnaJudul(d));

    var kepala = el("div", "kepala");
    kepala.appendChild(el("h2", "", d.judul));
    kepala.appendChild(el("p", "asli", d.judulAsli));
    var st = el("p", "status");
    var lengkap = d.status === "lengkap";
    var lc = el("span", "lencana", lengkap ? "Lengkap" : "Belum lengkap");
    lc.style.background = lengkap ? warnaJudul(d) : "transparent";
    lc.style.color = lengkap ? teksUntuk(rgb(warnaJudul(d))) : palet().ink;
    lc.style.border = lengkap ? "2px solid transparent" : "2px solid " + palet().garis;
    st.appendChild(lc);
    st.appendChild(document.createTextNode(d.catatanStatus || ""));
    kepala.appendChild(st);
    isiEl.appendChild(kepala);

    isiEl.appendChild(el("p", "jumlah", n + " ranah"));

    var daftar = el("ol", "tangga");
    daftar.setAttribute("data-tata", S.tata);
    var urut = [], i;
    for (i = 0; i < n; i++) { urut.push(i); }
    if (S.terbalik) { urut.reverse(); }

    var terakhir = null;
    urut.forEach(function (idx) {
      var r = d.ranah[idx];
      if (S.tampilKelompok && r.kelompok && r.kelompok !== terakhir) {
        var kh = el("li", "kelompok", r.kelompok);
        daftar.appendChild(kh);
        terakhir = r.kelompok;
      }
      daftar.appendChild(baris(d, r, idx, n));
    });
    isiEl.appendChild(daftar);

    if (d.sumber && d.sumber.length) {
      var sb = el("div", "sumber");
      sb.appendChild(el("p", "", "Sumber data (wiki penggemar, bukan sumber resmi):"));
      var ul = el("ul");
      d.sumber.forEach(function (s) { ul.appendChild(el("li", "", s)); });
      sb.appendChild(ul);
      isiEl.appendChild(sb);
    }
  }

  /* ---------- pencarian ---------- */
  function cocok(d, r, tokens) {
    var gabung = [d.judul, r.nama, r.han || "", (r.alias || []).join(" "), r.ciri || "", r.catatan || "", r.tahap || "", r.kelompok || ""].join(" ").toLowerCase();
    return tokens.every(function (t) { return gabung.indexOf(t) !== -1; });
  }
  function cuplikan(r, tokens) {
    var bidang = [["Nama lain", (r.alias || []).join(", ")], ["Ciri", r.ciri || ""], ["Catatan", r.catatan || ""], ["Tahap", r.tahap || ""], ["Kelompok", r.kelompok || ""]];
    for (var i = 0; i < bidang.length; i++) {
      var low = bidang[i][1].toLowerCase();
      for (var j = 0; j < tokens.length; j++) {
        var idx = low.indexOf(tokens[j]);
        if (idx !== -1) {
          var mulai = Math.max(0, idx - 40);
          var potong = bidang[i][1].slice(mulai, mulai + 140);
          return { label: bidang[i][0], teks: (mulai > 0 ? "…" : "") + potong + (mulai + 140 < bidang[i][1].length ? "…" : "") };
        }
      }
    }
    return null;
  }

  function gambarHasil(q) {
    var tokens = q.toLowerCase().split(/\s+/).filter(function (t) { return t.length > 0; });
    var temu = [];
    semua.forEach(function (d, ti) {
      d.ranah.forEach(function (r, ri) {
        if (cocok(d, r, tokens)) { temu.push({ d: d, r: r, ti: ti, ri: ri }); }
      });
    });
    isiEl.innerHTML = "";
    isiEl.appendChild(el("p", "jumlah", temu.length + " hasil untuk \u201c" + q + "\u201d"));
    if (!temu.length) {
      isiEl.appendChild(el("p", "pesan", "Tidak ada ranah yang cocok. Coba kata lain, nama lain dalam bahasa Inggris, atau tulisan Han."));
      return;
    }
    var ul = el("ul", "hasil");
    temu.forEach(function (h) {
      var li = el("li");
      var b = el("button");
      b.type = "button";
      var n = h.d.ranah.length;
      var p = n > 1 ? h.ri / (n - 1) : 1;
      b.style.setProperty("--c", css(campur(warnaJudul(h.d), palet().bg, 0.14 + p * 0.78)));
      b.appendChild(el("div", "judul-kecil", h.d.judul + ", ranah ke-" + (h.ri + 1)));
      var nm = el("div", "baris-nama");
      tandai(nm, h.r.nama, tokens);
      if (h.r.han) {
        nm.appendChild(document.createTextNode("  "));
        tandai(nm, h.r.han, tokens);
      }
      b.appendChild(nm);
      var cp = cuplikan(h.r, tokens);
      if (cp) {
        var c = el("div", "cuplikan");
        c.appendChild(document.createTextNode(cp.label + ": "));
        tandai(c, cp.teks, tokens);
        b.appendChild(c);
      }
      b.addEventListener("click", function () { bukaRanah(h.ti, h.ri); });
      li.appendChild(b);
      ul.appendChild(li);
    });
    isiEl.appendChild(ul);
  }

  function bukaRanah(ti, ri) {
    aktif = ti;
    cariEl.value = "";
    try { history.replaceState(null, "", "#" + semua[ti].id); } catch (e) { /* abaikan */ }
    gambar();
    var target = isiEl.querySelector('[data-i="' + ri + '"]');
    if (!target) { return; }
    var det = target.querySelector("details");
    if (det) { det.open = true; }
    target.scrollIntoView();
    window.scrollBy(0, -70);
    target.classList.add("sorot");
    setTimeout(function () { target.classList.remove("sorot"); }, 1800);
  }

  /* ---------- gambar semua ---------- */
  function gambar() {
    gambarTab();
    urutEl.textContent = S.terbalik ? "Urutan: tertinggi di atas" : "Urutan: terendah di atas";
    var q = cariEl.value.trim();
    if (q) { gambarHasil(q); } else { gambarJudul(); }
  }

  /* ---------- pengaturan ---------- */
  function sinkron() {
    var segs = document.querySelectorAll(".seg[data-key]");
    Array.prototype.forEach.call(segs, function (seg) {
      var k = seg.getAttribute("data-key");
      Array.prototype.forEach.call(seg.querySelectorAll("button"), function (b) {
        b.setAttribute("aria-pressed", String(S[k] === b.getAttribute("data-val")));
      });
    });
    var ins = document.querySelectorAll("input[data-key]");
    Array.prototype.forEach.call(ins, function (inp) {
      var k = inp.getAttribute("data-key");
      if (inp.type === "checkbox") { inp.checked = !!S[k]; } else { inp.value = S[k]; }
    });
    document.getElementById("outUkuran").textContent = S.ukuran + " px";
    document.getElementById("outGeser").textContent = S.geser + "%";
  }

  function bangunPalet() {
    var seg = document.getElementById("segPalet");
    Object.keys(PALET).forEach(function (k) {
      var b = el("button");
      b.type = "button";
      b.setAttribute("data-val", k);
      var sw = el("span", "sw");
      sw.style.background = PALET[k].terang.aksen;
      b.appendChild(sw);
      b.appendChild(document.createTextNode(PALET[k].nama));
      seg.appendChild(b);
    });
  }

  function ubah(k, v) {
    S[k] = v;
    simpan();
    terapkan();
    sinkron();
    gambar();
  }

  function pasangKontrol() {
    Array.prototype.forEach.call(document.querySelectorAll(".seg[data-key]"), function (seg) {
      var k = seg.getAttribute("data-key");
      Array.prototype.forEach.call(seg.querySelectorAll("button"), function (b) {
        b.addEventListener("click", function () { ubah(k, b.getAttribute("data-val")); });
      });
    });
    Array.prototype.forEach.call(document.querySelectorAll("input[data-key]"), function (inp) {
      var k = inp.getAttribute("data-key");
      if (inp.type === "checkbox") {
        inp.addEventListener("change", function () { ubah(k, inp.checked); });
      } else {
        inp.addEventListener("input", function () { ubah(k, Number(inp.value)); });
      }
    });
    document.getElementById("btnReset").addEventListener("click", function () {
      var k;
      for (k in DEFAULT) { S[k] = DEFAULT[k]; }
      simpan(); terapkan(); sinkron(); gambar();
    });
    urutEl.addEventListener("click", function () { ubah("terbalik", !S.terbalik); });
  }

  /* lembar pengaturan: buka, tutup, fokus */
  function bukaLembar() {
    lembar.classList.add("buka");
    tirai.classList.add("buka");
    lembar.setAttribute("aria-hidden", "false");
    document.body.classList.add("terkunci");
    document.getElementById("btnTutup").focus();
  }
  function tutupLembar() {
    lembar.classList.remove("buka");
    tirai.classList.remove("buka");
    lembar.setAttribute("aria-hidden", "true");
    document.body.classList.remove("terkunci");
    btnPengaturan.focus();
  }
  btnPengaturan.addEventListener("click", bukaLembar);
  document.getElementById("btnTutup").addEventListener("click", tutupLembar);
  tirai.addEventListener("click", tutupLembar);
  document.addEventListener("keydown", function (e) {
    if (!lembar.classList.contains("buka")) { return; }
    if (e.key === "Escape") { tutupLembar(); return; }
    if (e.key === "Tab") {
      var fokus = lembar.querySelectorAll("button, input");
      if (!fokus.length) { return; }
      var awal = fokus[0], akhir = fokus[fokus.length - 1];
      if (e.shiftKey && document.activeElement === awal) { e.preventDefault(); akhir.focus(); }
      else if (!e.shiftKey && document.activeElement === akhir) { e.preventDefault(); awal.focus(); }
    }
  });

  /* pencarian: tunda sedikit agar ringan di HP */
  var tunda = null;
  cariEl.addEventListener("input", function () {
    clearTimeout(tunda);
    tunda = setTimeout(gambar, 120);
  });

  /* ikut mode sistem */
  if (window.matchMedia) {
    var mq = window.matchMedia("(prefers-color-scheme: dark)");
    var saatBerubah = function () { if (S.mode === "sistem") { terapkan(); gambar(); } };
    if (mq.addEventListener) { mq.addEventListener("change", saatBerubah); }
    else if (mq.addListener) { mq.addListener(saatBerubah); }
  }

  /* hitung ulang geseran tangga saat layar diputar */
  var tundaUkuran = null;
  window.addEventListener("resize", function () {
    if (S.tata !== "tangga" || !semua.length) { return; }
    clearTimeout(tundaUkuran);
    tundaUkuran = setTimeout(gambar, 200);
  });

  /* ---------- mulai ---------- */
  function gagal(pesan) {
    isiEl.innerHTML = "";
    isiEl.appendChild(el("p", "pesan", pesan));
  }

  bangunPalet();
  pasangKontrol();
  terapkan();
  sinkron();

  fetch("daftar.json")
    .then(function (r) { return r.json(); })
    .then(function (berkas) {
      return Promise.all(berkas.map(function (f) {
        return fetch(f).then(function (r) { return r.json(); });
      }));
    })
    .then(function (data) {
      semua = data;
      var h = location.hash.replace("#", "");
      for (var i = 0; i < semua.length; i++) { if (semua[i].id === h) { aktif = i; } }
      gambar();
    })
    .catch(function () {
      gagal("Data tidak bisa dimuat. Pastikan semua file (daftar.json dan file .json tiap judul) ada di folder yang sama dengan index.html, lalu buka lewat alamat GitHub Pages, bukan langsung dari penyimpanan HP.");
    });
})();
