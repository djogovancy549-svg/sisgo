/**
 * ==============================================================================
 * SISEKAR Aeramo (sisgo-public) - Laman Antarmuka Download APK (Cloudflare Worker)
 * ==============================================================================
 * Cara pakai:
 *  1. Buka Cloudflare Dashboard -> Workers & Pages -> Create Worker (atau edit worker unduhan).
 *  2. Tempel seluruh isi file ini ke worker tersebut lalu klik Deploy.
 *  3. Tidak perlu Secrets, KV Namespace, maupun Env Vars khusus.
 *
 * PERHATIAN:
 *  Sesuaikan bagian nama repository GitHub ("sisgo-public") pada DEFAULT_APK_URL di bawah
 *  jika nama repository GitHub Anda berbeda. Nama file rilis sudah disesuaikan dengan workflow:
 *  "sisgo-public.apk" (.github/workflows/blank.yml).
 */

const DEFAULT_APK_URL =
  "https://github.com/djogovancy549-svg/sisgo-public/releases/latest/download/sisgo-public.apk";

export default {
  async fetch(request, env) {
    const url = new URL(request.url);
    const candidateApkUrl = (env && env.APK_URL ? String(env.APK_URL).trim() : "") || DEFAULT_APK_URL;
    const apkUrl = /^https:\/\/[a-zA-Z0-9.-]+/.test(candidateApkUrl) ? candidateApkUrl : DEFAULT_APK_URL;

    if (request.method !== "GET" && request.method !== "HEAD") {
      return new Response("Method Not Allowed", {
        status: 405,
        headers: {
          "content-type": "text/plain; charset=UTF-8",
          "x-content-type-options": "nosniff",
          "x-frame-options": "DENY"
        }
      });
    }

    // Endpoint langsung untuk mengunduh APK sisgo-public.apk
    if (url.pathname === "/download") {
      return new Response(null, {
        status: 302,
        headers: {
          Location: apkUrl,
          "Cache-Control": "no-store",
          "Strict-Transport-Security": "max-age=31536000; includeSubDomains; preload",
          "X-Content-Type-Options": "nosniff",
          "Referrer-Policy": "no-referrer"
        }
      });
    }

    const html = `<!DOCTYPE html>
<html lang="id">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <meta name="theme-color" content="#1e1b4b" />
  <title>SISEKAR Aeramo — Portal Publik &amp; Dashboard IKM RSUD Aeramo</title>
  <meta name="description" content="Unduh APK SISEKAR Aeramo (sisgo-public): Portal Publik dan Executive Dashboard Indeks Kepuasan Masyarakat RSUD Aeramo, Kabupaten Nagekeo." />
  <link rel="preconnect" href="https://fonts.googleapis.com" />
  <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet" />
  <style>
    :root {
      --p900: #1e1b4b; --p800: #312e81; --p700: #4338ca; --p500: #06b6d4;
      --emerald: #10b981; --mint: #a5f3fc; --amber: #fbbf24;
      --ink: #0f172a; --muted: #64748b; --line: #e2e8f0; --bg: #f4f7fc; --card: #ffffff;
    }
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html { scroll-behavior: smooth; }
    body { font-family: "Plus Jakarta Sans", system-ui, sans-serif; background: var(--bg); color: var(--ink); line-height: 1.6; -webkit-font-smoothing: antialiased; }
    a { color: inherit; }
    .container { max-width: 1120px; margin: 0 auto; padding: 0 20px; }

    nav { position: absolute; top: 0; left: 0; right: 0; z-index: 10; padding: 20px 0; }
    nav .container { display: flex; align-items: center; justify-content: space-between; gap: 12px; }
    .brand { display: flex; align-items: center; gap: 10px; color: #fff; text-decoration: none; font-weight: 800; font-size: 20px; }
    .brand-logo { width: 40px; height: 40px; border-radius: 12px; background: linear-gradient(135deg, var(--mint), #fff); display: grid; place-items: center; color: var(--p800); box-shadow: 0 6px 18px rgba(0,0,0,.18); }
    .nav-cta { color: #fff; text-decoration: none; font-size: 14px; font-weight: 600; padding: 9px 18px; border-radius: 999px; border: 1px solid rgba(255,255,255,.35); background: rgba(255,255,255,.1); backdrop-filter: blur(8px); }

    .hero { position: relative; overflow: hidden; color: #fff; padding: 120px 0 140px;
      background: radial-gradient(1100px 600px at 85% -10%, rgba(165,243,252,.28), transparent 60%),
        linear-gradient(140deg, var(--p900), var(--p700) 55%, var(--p500)); }
    .hero-grid { display: grid; grid-template-columns: 1.15fr .85fr; gap: 48px; align-items: center; }
    .pill { display: inline-block; background: rgba(255,255,255,.14); border: 1px solid rgba(255,255,255,.24); padding: 6px 14px; border-radius: 999px; font-size: 13px; font-weight: 600; margin-bottom: 22px; }
    .hero h1 { font-size: clamp(32px, 5vw, 54px); line-height: 1.08; font-weight: 800; letter-spacing: -1.2px; margin-bottom: 18px; }
    .hero h1 .hl { color: var(--mint); }
    .lead { font-size: 17px; opacity: .92; max-width: 530px; margin-bottom: 30px; }
    .cta-row { display: flex; flex-wrap: wrap; gap: 12px; margin-bottom: 30px; }
    .btn-primary { display: inline-flex; align-items: center; justify-content: center; gap: 10px; background: #fff; color: var(--p800); text-decoration: none; font-weight: 700; font-size: 16px; padding: 15px 26px; border-radius: 16px; box-shadow: 0 14px 34px rgba(0,0,0,.22); transition: transform .2s; }
    .btn-primary:hover { transform: translateY(-2px); }
    .btn-ghost { display: inline-flex; align-items: center; justify-content: center; color: #fff; text-decoration: none; font-weight: 600; padding: 15px 20px; border-radius: 16px; border: 1px solid rgba(255,255,255,.35); }
    .hero-meta { display: flex; flex-wrap: wrap; gap: 22px; font-size: 13px; opacity: .9; }

    .phone-wrap { display: flex; justify-content: center; }
    .phone { width: 274px; height: 556px; border-radius: 42px; background: #090d1f; padding: 12px; box-shadow: 0 40px 80px rgba(0,0,0,.42); animation: float 6s ease-in-out infinite; }
    @keyframes float { 0%,100% { transform: rotate(-3.5deg) translateY(0); } 50% { transform: rotate(-3.5deg) translateY(-12px); } }
    .screen { width: 100%; height: 100%; border-radius: 32px; overflow: hidden; background: var(--bg); color: var(--ink); }
    .app-head { background: linear-gradient(140deg, var(--p900), var(--p700) 60%, var(--p500)); color: #fff; padding: 34px 16px 48px; }
    .app-head small { font-size: 10px; opacity: .86; display: block; }
    .app-head h4 { font-size: 16px; font-weight: 800; }
    .app-body { padding: 0 12px; margin-top: -32px; display: flex; flex-direction: column; gap: 9px; }
    .app-card { background: #fff; border-radius: 14px; padding: 11px 12px; box-shadow: 0 6px 16px rgba(15,23,42,.07); font-size: 10.5px; }
    .ikm-card small { color: var(--muted); font-size: 9.5px; }
    .ikm-card b { display: block; font-size: 24px; color: var(--p700); line-height: 1.15; margin: 2px 0; }
    .row { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
    .row b { font-size: 11px; display: block; }
    .row span { color: var(--muted); font-size: 9.5px; }
    .row .tag { font-size: 9px; font-weight: 700; padding: 3px 8px; border-radius: 999px; }
    .row .tag.ok { background: #dcfce7; color: #166534; }
    .row .tag.info { background: #e0f2fe; color: #075985; }
    .app-fab { background: linear-gradient(135deg, var(--p700), var(--p500)); color: #fff; border-radius: 12px; text-align: center; font-weight: 700; font-size: 11px; padding: 10px; }

    section { padding: 90px 0; }
    .eyebrow { color: var(--p700); font-weight: 700; font-size: 13px; letter-spacing: 1.5px; text-transform: uppercase; margin-bottom: 10px; }
    .sec-title { font-size: clamp(26px, 3.6vw, 38px); font-weight: 800; letter-spacing: -.8px; line-height: 1.15; margin-bottom: 14px; }
    .sec-lead { color: var(--muted); max-width: 600px; }
    .center { text-align: center; }
    .center .sec-lead { margin: 0 auto; }

    .stats { position: relative; z-index: 2; margin-top: -70px; background: var(--card); border-radius: 24px; padding: 28px; display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; box-shadow: 0 24px 60px rgba(49,46,129,.12); }
    .stat { text-align: center; }
    .stat b { display: block; font-size: 24px; font-weight: 800; color: var(--p700); }
    .stat span { font-size: 13px; color: var(--muted); }

    .features { display: grid; grid-template-columns: repeat(3, 1fr); gap: 20px; margin-top: 48px; }
    .feature { background: var(--card); border: 1px solid var(--line); border-radius: 22px; padding: 26px; transition: transform .25s, box-shadow .25s; }
    .feature:hover { transform: translateY(-4px); box-shadow: 0 20px 44px rgba(49,46,129,.1); }
    .f-ic { width: 50px; height: 50px; border-radius: 15px; display: grid; place-items: center; margin-bottom: 18px; background: #e0e7ff; font-size: 24px; }
    .feature h3 { font-size: 17px; margin-bottom: 6px; }
    .feature p, .step p { color: var(--muted); font-size: 14px; }

    .steps-sec { background: linear-gradient(180deg, #e5ecfb, var(--bg)); }
    .steps-grid { display: grid; grid-template-columns: .9fr 1.1fr; gap: 48px; }
    .steps { display: flex; flex-direction: column; gap: 14px; }
    .step { display: flex; gap: 16px; background: var(--card); border: 1px solid var(--line); border-radius: 18px; padding: 18px 20px; }
    .step-n { flex: none; width: 38px; height: 38px; border-radius: 12px; background: var(--p700); color: #fff; font-weight: 800; display: grid; place-items: center; }
    .note { margin-top: 20px; background: #ecfdf5; border: 1px solid #a7f3d0; color: #065f46; padding: 14px 16px; border-radius: 14px; font-size: 13.5px; }

    .dl-card { background: linear-gradient(140deg, var(--p900), var(--p700) 60%, var(--p500)); color: #fff; border-radius: 28px; padding: 48px; display: grid; grid-template-columns: 1.2fr .8fr; gap: 30px; align-items: center; }
    .dl-card h2 { font-size: clamp(24px, 3.2vw, 34px); line-height: 1.15; margin-bottom: 10px; }
    .dl-card p { opacity: .88; margin-bottom: 24px; }
    .meta-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 10px; }
    .meta-box { background: rgba(255,255,255,.1); border: 1px solid rgba(255,255,255,.18); border-radius: 14px; padding: 12px 14px; }
    .meta-box small { display: block; font-size: 10.5px; font-weight: 700; letter-spacing: 1px; opacity: .75; }

    .faq { max-width: 760px; margin: 40px auto 0; display: flex; flex-direction: column; gap: 12px; }
    details { background: var(--card); border: 1px solid var(--line); border-radius: 16px; padding: 18px 22px; }
    summary { cursor: pointer; font-weight: 700; font-size: 15px; }
    details p { color: var(--muted); font-size: 14px; margin-top: 10px; }

    footer { background: var(--p900); color: rgba(255,255,255,.78); padding: 40px 0; font-size: 13px; }
    footer .container { display: flex; flex-wrap: wrap; justify-content: space-between; align-items: center; gap: 16px; }

    .reveal { opacity: 0; transform: translateY(24px); transition: opacity .7s, transform .7s; }
    .reveal.in { opacity: 1; transform: none; }

    /* SPLASH */
    body.locked { overflow: hidden; height: 100vh; }
    .splash { position: fixed; inset: 0; z-index: 100; display: flex; flex-direction: column; align-items: center; justify-content: center; text-align: center; color: #fff; padding: 24px;
      background: radial-gradient(700px 500px at 50% 40%, rgba(165,243,252,.25), transparent 65%), linear-gradient(160deg, var(--p900), var(--p800) 50%, var(--p700));
      transition: opacity .8s, transform .8s, visibility .8s; }
    .splash.leave { opacity: 0; transform: scale(1.1); visibility: hidden; pointer-events: none; }
    .logo-wrap { position: relative; width: 150px; height: 150px; display: grid; place-items: center; margin-bottom: 28px; }
    .ring { position: absolute; inset: 0; border-radius: 50%; border: 2px solid rgba(165,243,252,.55); animation: ripple 2.4s ease-out infinite; }
    .ring:nth-child(2) { animation-delay: .8s; }
    .ring:nth-child(3) { animation-delay: 1.6s; }
    @keyframes ripple { 0% { transform: scale(.55); opacity: 1; } 100% { transform: scale(1.5); opacity: 0; } }
    .splash-logo { position: relative; width: 96px; height: 96px; border-radius: 28px; background: linear-gradient(135deg, var(--mint), #fff); color: var(--p800); display: grid; place-items: center; animation: pop .9s cubic-bezier(.34,1.56,.64,1) both; }
    @keyframes pop { 0% { transform: scale(0) rotate(-25deg); } 100% { transform: scale(1); } }
    .splash-title { font-size: clamp(28px, 8.5vw, 50px); font-weight: 800; line-height: 1.05; margin-bottom: 12px; }
    .splash-title span { display: inline-block; animation: letter .6s cubic-bezier(.34,1.56,.64,1) both; }
    .splash-title span.accent { color: var(--amber); }
    @keyframes letter { 0% { transform: translateY(36px); opacity: 0; } 100% { transform: none; opacity: 1; } }
    .splash-tag { font-size: 15px; opacity: .88; max-width: 340px; }
    .splash-action { position: relative; margin-top: 38px; width: 100%; max-width: 300px; height: 64px; }
    .loader, .splash-btn { position: absolute; left: 0; right: 0; transition: opacity .5s, transform .5s; }
    .loader { top: 10px; }
    .loader-bar { height: 6px; border-radius: 999px; background: rgba(255,255,255,.15); overflow: hidden; }
    .loader-bar i { display: block; height: 100%; width: 0; background: var(--mint); animation: load 2.2s ease .3s forwards; }
    @keyframes load { to { width: 100%; } }
    .loader-text { margin-top: 12px; font-size: 13px; opacity: .78; }
    .splash-btn { top: 0; height: 58px; border: none; border-radius: 18px; cursor: pointer; background: #fff; color: var(--p800); font: 700 17px "Plus Jakarta Sans", system-ui, sans-serif; opacity: 0; transform: translateY(20px); pointer-events: none; }
    .splash.ready .loader { opacity: 0; }
    .splash.ready .splash-btn { opacity: 1; transform: none; pointer-events: auto; }
    .page { transition: opacity .9s, transform .9s; }
    body.locked .page { opacity: 0; transform: translateY(30px); }

    @media (max-width: 900px) {
      .hero { padding: 104px 0 120px; }
      .hero-grid, .steps-grid, .dl-card { grid-template-columns: 1fr; }
      .hero-grid, .dl-card { text-align: center; }
      .lead { margin-left: auto; margin-right: auto; }
      .cta-row, .hero-meta { justify-content: center; }
      .features, .stats { grid-template-columns: 1fr 1fr; }
    }
    @media (max-width: 560px) {
      .container { padding: 0 16px; }
      .features, .meta-grid { grid-template-columns: 1fr; }
      section { padding: 64px 0; }
      .phone { width: 244px; height: 496px; }
      .btn-primary, .btn-ghost { width: 100%; }
      .dl-card { padding: 34px 22px; }
      .brand { font-size: 17px; }
    }
    @media (prefers-reduced-motion: reduce) {
      *, *::before, *::after { animation: none !important; transition: none !important; }
      .reveal { opacity: 1; transform: none; }
    }
  </style>
  <noscript><style>.splash { display: none; } body.locked { overflow: auto; height: auto; } body.locked .page, .reveal { opacity: 1; transform: none; }</style></noscript>
</head>
<body class="locked">

  <svg width="0" height="0" style="position:absolute">
    <symbol id="logo" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.1" stroke-linecap="round" stroke-linejoin="round">
      <path d="M3 3v18h18"/><path d="M7 15l4-4 4 3 5-6"/><circle cx="20" cy="8" r="1.5"/>
    </symbol>
  </svg>

  <div class="splash" id="splash">
    <div class="logo-wrap">
      <div class="ring"></div><div class="ring"></div><div class="ring"></div>
      <div class="splash-logo"><svg width="48" height="48"><use href="#logo"/></svg></div>
    </div>
    <div class="splash-title" aria-label="SISEKAR Aeramo">
      <span>S</span><span>I</span><span>S</span><span>E</span><span>K</span><span>A</span><span>R</span>
      <span> </span>
      <span class="accent">A</span><span class="accent">e</span><span class="accent">r</span><span class="accent">a</span><span class="accent">m</span><span class="accent">o</span>
    </div>
    <p class="splash-tag">Portal Publik &amp; Executive Dashboard IKM RSUD Aeramo</p>
    <div class="splash-action">
      <div class="loader">
        <div class="loader-bar"><i></i></div>
        <div class="loader-text">Menyiapkan Portal Unduhan…</div>
      </div>
      <button class="splash-btn" id="enterBtn" type="button">Buka Portal Unduhan →</button>
    </div>
  </div>

  <div class="page">

  <nav>
    <div class="container">
      <a class="brand" href="/"><span class="brand-logo"><svg width="22" height="22"><use href="#logo"/></svg></span>SISEKAR Aeramo</a>
      <a class="nav-cta" href="#unduh">Unduh APK</a>
    </div>
  </nav>

  <header class="hero">
    <div class="container hero-grid">
      <div>
        <div class="pill">🏥 Transparansi Mutu · RSUD Aeramo Kab. Nagekeo</div>
        <h1>Indeks Kepuasan Publik<br /><span class="hl">Langsung di Genggaman.</span></h1>
        <p class="lead">SISEKAR Aeramo (sisgo-public) menghadirkan portal transparansi Indeks Kepuasan Masyarakat dan Executive Dashboard RSUD Aeramo secara real-time untuk masyarakat dan pimpinan.</p>
        <div class="cta-row">
          <a class="btn-primary" href="/download">⬇ Download APK</a>
          <a class="btn-ghost" href="#fitur">Lihat Fitur</a>
        </div>
        <div class="hero-meta"><div>✓ Langsung terhubung tanpa login</div><div>📊 9 Unsur Pelayanan &amp; Radar</div><div>🔒 Zero PII (Privasi Terjaga)</div></div>
      </div>

      <div class="phone-wrap">
        <div class="phone" aria-label="Contoh tampilan aplikasi SISEKAR Aeramo">
          <div class="screen">
            <div class="app-head"><small>Portal Publik &amp; Pimpinan</small><h4>SISEKAR Aeramo</h4></div>
            <div class="app-body">
              <div class="app-card ikm-card"><small>Skor Indeks Kepuasan (IKM)</small><b>91,40</b><small>Mutu A · Sangat Baik</small></div>
              <div class="app-card row"><div><b>Tingkat Kepuasan</b><span>Hasil survei tervalidasi</span></div><span class="tag ok">94,2%</span></div>
              <div class="app-card row"><div><b>Unit Unggulan</b><span>Poli Penyakit Dalam</span></div><span class="tag info">93,8 IKM</span></div>
              <div class="app-card row"><div><b>Analisis Presentasi</b><span>Narasi &amp; Suara Eksekutif</span></div><span class="tag ok">Aktif</span></div>
              <div class="app-fab">Cetak Laporan PDF A4</div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </header>

  <div class="container">
    <div class="stats reveal">
      <div class="stat"><b>Real-Time</b><span>Sinkronisasi IKM</span></div>
      <div class="stat"><b>9 Unsur</b><span>Grafik Batang &amp; Radar</span></div>
      <div class="stat"><b>Zero PII</b><span>Tanpa Data Pribadi</span></div>
      <div class="stat"><b>PDF A4</b><span>Siap Cetak Pimpinan</span></div>
    </div>
  </div>

  <section id="fitur">
    <div class="container">
      <div class="center reveal">
        <div class="eyebrow">Fitur Unggulan</div>
        <h2 class="sec-title">Transparan bagi publik, tajam bagi pimpinan</h2>
        <p class="sec-lead">Dirancang khusus untuk memantau mutu pelayanan rumah sakit dengan tampilan modern dan mudah dipahami.</p>
      </div>
      <div class="features">
        <div class="feature reveal"><div class="f-ic">📈</div><h3>IKM &amp; Mutu Real-Time</h3><p>Pantau capaian IKM, jumlah responden, persentase kepuasan, dan kategori mutu pelayanan.</p></div>
        <div class="feature reveal"><div class="f-ic">🕸️</div><h3>Grafik Batang &amp; Radar 9 Unsur</h3><p>Evaluasi kekuatan dan area perbaikan dari U1 hingga U9 secara interaktif.</p></div>
        <div class="feature reveal"><div class="f-ic">🏥</div><h3>Filter &amp; Peringkat Unit</h3><p>Bandingkan capaian IKM antar instalasi dan unit layanan RSUD Aeramo dalam satu klik.</p></div>
        <div class="feature reveal"><div class="f-ic">🎙️</div><h3>Presentasi &amp; Narator Suara</h3><p>Mode presentasi eksekutif dengan slide animasi serta pembacaaan narasi otomatis berbahasa Indonesia.</p></div>
        <div class="feature reveal"><div class="f-ic">📄</div><h3>Ekspor &amp; Cetak PDF A4</h3><p>Buat ringkasan laporan eksekutif ukuran A4 untuk langsung dicetak atau dibagikan.</p></div>
        <div class="feature reveal"><div class="f-ic">🛡️</div><h3>Aman &amp; Tanpa PII</h3><p>Seluruh nama pasien, nomor kontak, dan masukan mentah disaring agar privasi selalu terlindungi.</p></div>
      </div>
    </div>
  </section>

  <section class="steps-sec" id="cara-instal">
    <div class="container steps-grid">
      <div class="reveal">
        <div class="eyebrow">Panduan Instalasi</div>
        <h2 class="sec-title">Pasang SISEKAR Aeramo dalam 4 langkah</h2>
        <p class="sec-lead">Aplikasi dibagikan langsung sebagai file APK resmi RSUD Aeramo untuk perangkat Android.</p>
        <div class="note">ℹ️ Aplikasi ini otomatis terhubung ke server data publik RSUD Aeramo begitu dibuka — tidak perlu login atau memasukkan link tambahan.</div>
      </div>
      <div class="steps">
        <div class="step reveal"><div class="step-n">1</div><div><h4>Unduh file APK</h4><p>Ketuk tombol <strong>Download APK</strong> untuk mengunduh <strong>sisgo-public.apk</strong>.</p></div></div>
        <div class="step reveal"><div class="step-n">2</div><div><h4>Pasang aplikasi</h4><p>Buka file <strong>sisgo-public.apk</strong>. Jika diminta, aktifkan <strong>Izinkan dari sumber ini</strong> lalu tekan <strong>Instal</strong>.</p></div></div>
        <div class="step reveal"><div class="step-n">3</div><div><h4>Buka langsung tanpa pengaturan</h4><p>Buka SISEKAR Aeramo, aplikasi langsung menyinkronkan data IKM terbaru secara otomatis.</p></div></div>
        <div class="step reveal"><div class="step-n">4</div><div><h4>Eksplorasi Dashboard &amp; PDF</h4><p>Gunakan menu samping untuk memfilter unit, membuka presentasi eksekutif, atau mencetak PDF A4.</p></div></div>
      </div>
    </div>
  </section>

  <section id="unduh">
    <div class="container">
      <div class="dl-card reveal">
        <div>
          <h2>Pelayanan Prima, Transparan &amp; Terukur.</h2>
          <p>Unduh aplikasi SISEKAR Aeramo (sisgo-public) versi terbaru untuk memantau indeks kepuasan masyarakat RSUD Aeramo.</p>
          <a class="btn-primary" href="/download">⬇ Download sisgo-public.apk</a>
        </div>
        <div class="meta-grid">
          <div class="meta-box"><small>PLATFORM</small><strong>Android 7.0+</strong></div>
          <div class="meta-box"><small>FILE APK</small><strong>sisgo-public.apk</strong></div>
          <div class="meta-box"><small>AKSES</small><strong>Publik &amp; Pimpinan</strong></div>
          <div class="meta-box"><small>INSTANSI</small><strong>RSUD Aeramo</strong></div>
        </div>
      </div>
    </div>
  </section>

  <section style="padding-top: 0;">
    <div class="container">
      <div class="center reveal">
        <div class="eyebrow">FAQ</div>
        <h2 class="sec-title">Pertanyaan yang sering diajukan</h2>
      </div>
      <div class="faq">
        <details class="reveal"><summary>Apa itu SISEKAR Aeramo (sisgo-public)?</summary><p>Aplikasi portal publik dan executive dashboard untuk menampilkan Indeks Kepuasan Masyarakat (IKM) RSUD Aeramo, Kabupaten Nagekeo secara transparan.</p></details>
        <details class="reveal"><summary>Apakah perlu login atau mengisi link server?</summary><p>Tidak perlu. Aplikasi ini khusus untuk publik dan pimpinan tinggi serta sudah terhubung otomatis ke server data begitu dibuka.</p></details>
        <details class="reveal"><summary>Apakah data pribadi pasien ditampilkan di aplikasi?</summary><p>Tidak. Sistem menerapkan prinsip Zero PII sehingga hanya ringkasan statistik, skor unsur, tren, dan peringkat unit yang ditampilkan.</p></details>
        <details class="reveal"><summary>Mengapa data belum muncul saat pertama kali dibuka?</summary><p>Pastikan koneksi internet HP aktif, lalu tekan tombol Muat Ulang atau tarik layar untuk menyinkronkan data terbaru.</p></details>
      </div>
    </div>
  </section>

  <footer>
    <div class="container">
      <a class="brand" href="/"><span class="brand-logo"><svg width="20" height="20"><use href="#logo"/></svg></span>SISEKAR Aeramo</a>
      <span>Portal Publik &amp; Executive Dashboard · RSUD Aeramo Kab. Nagekeo</span>
      <span>© <span id="yr"></span> RSUD Aeramo</span>
    </div>
  </footer>

  </div>

  <script>
    document.getElementById("yr").textContent = new Date().getFullYear();

    (function () {
      var splash = document.getElementById("splash");
      var btn = document.getElementById("enterBtn");
      var letters = document.querySelectorAll(".splash-title span");
      for (var i = 0; i < letters.length; i++) letters[i].style.animationDelay = (0.35 + i * 0.06) + "s";

      setTimeout(function () { splash.classList.add("ready"); }, 2600);

      btn.addEventListener("click", function () {
        splash.classList.add("leave");
        document.body.classList.remove("locked");
        window.scrollTo(0, 0);
        setTimeout(function () { splash.remove(); }, 900);
      });
    })();

    var els = document.querySelectorAll(".reveal");
    if ("IntersectionObserver" in window) {
      var io = new IntersectionObserver(function (entries) {
        entries.forEach(function (e) {
          if (e.isIntersecting) { e.target.classList.add("in"); io.unobserve(e.target); }
        });
      }, { threshold: 0.12 });
      els.forEach(function (el) { io.observe(el); });
    } else {
      els.forEach(function (el) { el.classList.add("in"); });
    }
  </script>
</body>
</html>`;

    return new Response(html, {
      headers: {
        "content-type": "text/html; charset=UTF-8",
        "strict-transport-security": "max-age=31536000; includeSubDomains; preload",
        "x-content-type-options": "nosniff",
        "x-frame-options": "DENY",
        "referrer-policy": "no-referrer",
        "permissions-policy": "camera=(), microphone=(), geolocation=()",
        "content-security-policy":
          "default-src 'self'; style-src 'self' 'unsafe-inline' https://fonts.googleapis.com; font-src https://fonts.gstatic.com; script-src 'self' 'unsafe-inline'; img-src 'self' data:; frame-ancestors 'none'; base-uri 'self'"
      }
    });
  }
};
