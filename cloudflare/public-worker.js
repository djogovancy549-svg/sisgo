/**
 * ==============================================================================
 * SISEKAR RSUD Aeramo - Worker Publik & Executive Dashboard (Cloudflare Workers)
 * Disesuaikan untuk: Code.gs (Portal Publik) + Aplikasi Android (SISEKAR Aeramo)
 * Runtime: Cloudflare Workers (ES Modules)
 * ==============================================================================
 * Bindings (wrangler.toml / Cloudflare Dashboard):
 *  - KV Namespace (opsional jika pakai PUBLIC_API_KEY di Secrets): LICENSE_KV
 *  - Secrets      : PUBLIC_API_KEY (atau pinHash di LICENSE_KV), GEMINI_API_KEY (opsional)
 *  - Env Vars     : PROJECT_ID (default: RSUD_AERAMO_SISEKAR)
 *                   GEMINI_MODEL (default: gemini-2.5-flash)
 *                   TZ (Asia/Makassar)
 */

const DEFAULTS = {
  PROJECT_ID: 'RSUD_AERAMO_SISEKAR',
  GEMINI_MODEL: 'gemini-2.5-flash',
  TZ: 'Asia/Makassar',
  NUM_Q: 9,
  MAX_BODY_BYTES: 5 * 1024 * 1024, // 5 MB payload guard
  MAX_ROWS: 5000,
};

const ASPEK_META = [
  { code: 'U1', key: 'q1', label: 'Persyaratan Pelayanan', publicLabel: 'Kejelasan Syarat Layanan' },
  { code: 'U2', key: 'q2', label: 'Prosedur Pelayanan', publicLabel: 'Kemudahan Alur Pelayanan' },
  { code: 'U3', key: 'q3', label: 'Waktu Pelayanan', publicLabel: 'Kecepatan Waktu Layanan' },
  { code: 'U4', key: 'q4', label: 'Biaya / Tarif Pelayanan', publicLabel: 'Kewajaran & Transparansi Biaya' },
  { code: 'U5', key: 'q5', label: 'Kompetensi / NAKES', publicLabel: 'Keahlian Dokter & Nakes' },
  { code: 'U6', key: 'q6', label: 'Pelayanan Informasi Medis', publicLabel: 'Kejelasan Informasi Medis' },
  { code: 'U7', key: 'q7', label: 'Perilaku & Keramahan Petugas', publicLabel: 'Keramahan & Empati Petugas' },
  { code: 'U8', key: 'q8', label: 'Fasilitas & Sarana Prasarana', publicLabel: 'Kenyamanan Fasilitas Ruang' },
  { code: 'U9', key: 'q9', label: 'Penanganan Keluhan', publicLabel: 'Respons Cepat Pengaduan' },
];

const SARAN_STRATEGIS = {
  q1: 'Sederhanakan persyaratan dan pasang infonya (poster/QR) di loket pendaftaran agar pasien tidak bolak-balik melengkapi berkas.',
  q2: 'Perjelas alur layanan bergambar dan optimalkan petugas pemandu di jam kunjungan padat.',
  q3: 'Pangkas titik antrean terpanjang, jaga ketepatan jadwal praktik, dan berikan estimasi waktu tunggu.',
  q4: 'Pertahankan transparansi rincian tarif sebelum tindakan melalui papan informasi dan kanal digital.',
  q5: 'Jaga konsistensi kompetensi klinis dan biasakan perkenalan serta komunikasi empatik kepada pasien.',
  q6: 'Sampaikan penjelasan diagnosis, obat, dan jadwal kontrol dengan bahasa sederhana yang mudah dipahami keluarga pasien.',
  q7: 'Lestarikan budaya 5S (Senyum, Salam, Sapa, Sopan, Santun) serta apresiasi berkala bagi unit teladan.',
  q8: 'Lakukan inspeksi rutin kebersihan ruang tunggu, toilet, dan kenyamanan fasilitas rawat inap/poli.',
  q9: 'Optimalkan kanal pengaduan QR/kotak saran dengan tindak lanjut cepat maksimal 3 hari kerja.',
};

// =============================================================================
// ENTRYPOINT WORKER PUBLIK
// =============================================================================
export default {
  async fetch(request, env, ctx) {
    if (request.method === 'OPTIONS') {
      return jsonResponse({ ok: true }, 204);
    }

    // Dukungan ping ringan via GET untuk pengecekan status worker
    if (request.method === 'GET') {
      const url = new URL(request.url);
      if (url.searchParams.get('action') === 'ping') {
        return jsonResponse({
          success: true,
          data: {
            status: 'online',
            service: 'public-sisekar-worker',
            projectId: env.PROJECT_ID || DEFAULTS.PROJECT_ID,
            serverTime: new Date().toISOString(),
          },
        });
      }
      return jsonResponse(
        {
          success: false,
          code: 'METHOD_NOT_ALLOWED',
          message: 'Gunakan metode POST JSON untuk mengakses endpoint Worker Publik.',
        },
        405
      );
    }

    if (request.method !== 'POST') {
      return jsonResponse(
        {
          success: false,
          code: 'METHOD_NOT_ALLOWED',
          message: 'Metode HTTP tidak diizinkan. Gunakan POST dengan payload JSON.',
        },
        405
      );
    }

    // 1. Validasi Kredensial Publik (X-Project-ID + X-Public-Key / X-Activation-PIN)
    const auth = await verifyPublicAccess(request, env);
    if (!auth.ok) {
      return jsonResponse(
        {
          success: false,
          code: auth.code,
          message: auth.message,
        },
        auth.status
      );
    }

    // 2. Validasi Content-Type & Ukuran Payload
    const contentType = request.headers.get('content-type') || '';
    if (!contentType.toLowerCase().includes('application/json')) {
      return jsonResponse(
        {
          success: false,
          code: 'INVALID_CONTENT_TYPE',
          message: 'Content-Type harus application/json.',
        },
        400
      );
    }

    const contentLength = Number(request.headers.get('content-length') || 0);
    if (contentLength > DEFAULTS.MAX_BODY_BYTES) {
      return jsonResponse(
        { success: false, code: 'PAYLOAD_TOO_LARGE', message: 'Ukuran payload melebihi batas maksimum.' },
        413
      );
    }

    let body;
    try {
      const rawText = await request.text();
      if (rawText.length > DEFAULTS.MAX_BODY_BYTES) {
        return jsonResponse(
          { success: false, code: 'PAYLOAD_TOO_LARGE', message: 'Ukuran payload melebihi batas maksimum.' },
          413
        );
      }
      body = JSON.parse(rawText);
    } catch {
      return jsonResponse(
        { success: false, code: 'INVALID_JSON', message: 'Body request bukan format JSON yang valid.' },
        400
      );
    }

    if (!body || typeof body !== 'object' || typeof body.action !== 'string') {
      return jsonResponse(
        { success: false, code: 'INVALID_PAYLOAD', message: 'Field "action" wajib disertakan.' },
        400
      );
    }

    const action = body.action.trim();
    const payload = body.payload && typeof body.payload === 'object' ? body.payload : {};

    // 3. Routing Action Khusus Portal Publik & Aplikasi Android (Zero PII)
    try {
      const result = await dispatchPublicAction(action, payload, env, auth.projectId);
      return jsonResponse({ success: true, data: result }, 200);
    } catch (err) {
      const status = err && err.statusCode ? err.statusCode : 500;
      const code = err && err.code ? err.code : 'INTERNAL_ERROR';
      return jsonResponse(
        {
          success: false,
          code,
          message: err && err.message ? err.message : 'Terjadi kesalahan pemrosesan di Worker Publik.',
        },
        status
      );
    }
  },
};

// =============================================================================
// OTENTIKASI WORKER PUBLIK (MENDUKUNG SECRET ENV MAUPUN LICENSE_KV)
// =============================================================================
async function verifyPublicAccess(request, env) {
  const projectId = (request.headers.get('X-Project-ID') || '').trim();
  const incomingKey = (
    request.headers.get('X-Public-Key') ||
    request.headers.get('X-Activation-PIN') ||
    ''
  ).trim();

  if (!projectId || !incomingKey) {
    return {
      ok: false,
      status: 401,
      code: 'MISSING_CREDENTIALS',
      message: 'Header X-Project-ID dan X-Public-Key wajib disertakan.',
    };
  }

  if (!/^[a-zA-Z0-9._-]{3,80}$/.test(projectId)) {
    return {
      ok: false,
      status: 403,
      code: 'INVALID_PROJECT_ID',
      message: 'Format X-Project-ID tidak valid.',
    };
  }

  // Jalur 1: Validasi langsung terhadap Cloudflare Secrets (PUBLIC_API_KEY & PROJECT_ID)
  const expectedProjectId = (env.PROJECT_ID || DEFAULTS.PROJECT_ID).trim();
  const envPublicKey = (env.PUBLIC_API_KEY || '').trim();
  if (envPublicKey && projectId === expectedProjectId) {
    if (timingSafeEqualStr(incomingKey, envPublicKey)) {
      return { ok: true, projectId };
    }
  }

  // Jalur 2: Validasi terhadap LICENSE_KV (sama dengan arsitektur lisensi utama)
  if (env && env.LICENSE_KV) {
    let rawRecord = await env.LICENSE_KV.get(`license:${projectId}`);
    if (!rawRecord) rawRecord = await env.LICENSE_KV.get(projectId);

    if (rawRecord) {
      let license;
      try {
        license = JSON.parse(rawRecord);
      } catch {
        return { ok: false, status: 500, code: 'LICENSE_CORRUPT', message: 'Data lisensi di KV tidak valid.' };
      }

      let matched = false;
      if (typeof license.pinHash === 'string' && license.pinHash.trim()) {
        const hash = await sha256Hex(incomingKey);
        matched = timingSafeEqualStr(hash, license.pinHash.trim().toLowerCase());
      } else if (typeof license.publicKey === 'string' && license.publicKey.trim()) {
        matched = timingSafeEqualStr(incomingKey, license.publicKey.trim());
      } else if (typeof license.apiKey === 'string' && license.apiKey.trim()) {
        matched = timingSafeEqualStr(incomingKey, license.apiKey.trim());
      } else if (typeof license.activationPin === 'string' && license.activationPin.trim()) {
        matched = timingSafeEqualStr(incomingKey, license.activationPin.trim());
      }

      if (!matched) {
        return { ok: false, status: 403, code: 'INVALID_PUBLIC_KEY', message: 'X-Public-Key tidak valid.' };
      }

      const statusStr = String(license.status || (license.active === false ? 'DISABLED' : 'ACTIVE'))
        .toUpperCase()
        .trim();
      if (license.active === false || statusStr !== 'ACTIVE') {
        return {
          ok: false,
          status: 403,
          code: 'LICENSE_DISABLED',
          message: `Akses publik untuk "${projectId}" sedang dinonaktifkan.`,
        };
      }

      if (license.expiresAt) {
        const expMs = Date.parse(license.expiresAt);
        if (!Number.isNaN(expMs) && Date.now() > expMs) {
          return {
            ok: false,
            status: 403,
            code: 'LICENSE_EXPIRED',
            message: `Masa aktif layanan publik "${projectId}" telah berakhir pada ${license.expiresAt}.`,
          };
        }
      }

      return { ok: true, projectId };
    }
  }

  return {
    ok: false,
    status: 403,
    code: 'UNAUTHORIZED_PUBLIC_ACCESS',
    message: 'Kredensial Worker Publik tidak valid atau belum dikonfigurasi.',
  };
}

// =============================================================================
// ROUTER AKSI PUBLIK (ZERO PII)
// =============================================================================
async function dispatchPublicAction(action, payload, env, projectId) {
  switch (action) {
    case 'ping':
      return {
        status: 'online',
        service: 'public-sisekar-worker',
        projectId,
        serverTime: new Date().toISOString(),
      };

    case 'get_public_showcase':
      return computePublicShowcase(payload);

    case 'analyze_public_ai':
      return await analyzePublicAi(payload, env);

    default: {
      const err = new Error(`Aksi publik "${action}" tidak dikenali.`);
      err.statusCode = 400;
      err.code = 'UNKNOWN_ACTION';
      throw err;
    }
  }
}

// =============================================================================
// ENGINE AGREGASI ZERO-PII (SESUAI CODE.GS & ANDROID SISEKAR)
// =============================================================================
function computePublicShowcase(payload) {
  const unitFilter = sanitizeTextInput(String(payload.unitFilter || 'ALL'), 80) || 'ALL';
  const rawRows = Array.isArray(payload.rows) ? payload.rows : [];
  const rows = rawRows.slice(0, DEFAULTS.MAX_ROWS);
  const filterLower = unitFilter !== 'ALL' ? unitFilter.toLowerCase() : null;

  const N = DEFAULTS.NUM_Q;
  const sumQ = new Array(N).fill(0);
  const countQ = new Array(N).fill(0);
  const satisfiedQ = new Array(N).fill(0);

  let totalResponden = 0;
  let sumIkm = 0;
  let puasCount = 0;
  let q7Total = 0;
  let q7Satisfied = 0;

  const unitMap = new Map();
  const monthlyMap = new Map();
  const weeklyMap = new Map();

  for (let i = 0; i < rows.length; i++) {
    const r = rows[i];
    if (!Array.isArray(r) || r.length < 11) continue;

    // Abaikan jika baris kosong atau tanpa nilai unsur
    const qVals = [];
    for (let k = 0; k < N; k++) {
      const v = clampScore(r[10 + k]);
      qVals.push(v);
    }
    const activeQ = qVals.filter((v) => v > 0);
    const rowScore = clampScore(r[19]) || (activeQ.length ? activeQ.reduce((a, b) => a + b, 0) / activeQ.length : 0);
    if (rowScore <= 0 && activeQ.length === 0) continue;

    const rowIkm = clampIkm(r[20]) || (rowScore > 0 ? (rowScore / 4) * 100 : 0);
    const unitName = String(r[9] || 'Rawat Inap').trim() || 'Rawat Inap';
    const isPuas = rowScore >= 3.0;

    // Akumulasi peringkat seluruh unit (selalu dihitung agar dropdown & leaderboard lengkap)
    if (!unitMap.has(unitName)) {
      unitMap.set(unitName, { unit: unitName, responden: 0, sumIkm: 0, puas: 0 });
    }
    const uEntry = unitMap.get(unitName);
    uEntry.responden++;
    uEntry.sumIkm += rowIkm;
    if (isPuas) uEntry.puas++;

    // Terapkan filter unit jika dipilih spesifik
    if (filterLower) {
      const unitLower = unitName.toLowerCase();
      if (unitLower !== filterLower && !unitLower.includes(filterLower) && !filterLower.includes(unitLower)) {
        continue;
      }
    }

    totalResponden++;
    sumIkm += rowIkm;
    if (isPuas) puasCount++;

    for (let k = 0; k < N; k++) {
      const v = qVals[k];
      if (v > 0) {
        sumQ[k] += v;
        countQ[k]++;
        if (v >= 3.0) satisfiedQ[k]++;
      }
    }

    if (qVals[6] > 0) {
      q7Total++;
      if (qVals[6] >= 3.0) q7Satisfied++;
    }

    // Tren bulanan & mingguan dari kolom tanggal (r[2] atau r[0])
    const dateIso = normalizeDateIso(r[2] || r[0]);
    if (dateIso) {
      const monthKey = dateIso.slice(0, 7); // yyyy-MM
      if (!monthlyMap.has(monthKey)) {
        monthlyMap.set(monthKey, { key: monthKey, label: formatMonthLabel(monthKey), sumIkm: 0, responden: 0 });
      }
      const mEntry = monthlyMap.get(monthKey);
      mEntry.sumIkm += rowIkm;
      mEntry.responden++;

      const weekKey = getIsoWeekKey(dateIso);
      if (weekKey) {
        if (!weeklyMap.has(weekKey)) {
          weeklyMap.set(weekKey, { key: weekKey, label: formatWeekLabel(weekKey), sumIkm: 0, responden: 0 });
        }
        const wEntry = weeklyMap.get(weekKey);
        wEntry.sumIkm += rowIkm;
        wEntry.responden++;
      }
    }
  }

  const avgIkm = totalResponden > 0 ? round2(sumIkm / totalResponden) : 0;
  const { grade: mutuGrade, label: mutuLabel } = gradeFromIkm(avgIkm, totalResponden);
  const kepuasanRate = totalResponden > 0 ? Math.round((puasCount / totalResponden) * 100) : 0;
  const keramahanRate = q7Total > 0 ? Math.round((q7Satisfied / q7Total) * 100) : kepuasanRate;

  const unsurScores = ASPEK_META.map((meta, idx) => {
    const cnt = countQ[idx];
    const avgScore = cnt > 0 ? round2(sumQ[idx] / cnt) : 0;
    const ikmScore = avgScore > 0 ? round2((avgScore / 4) * 100) : 0;
    const satisfiedPct = cnt > 0 ? Math.round((satisfiedQ[idx] / cnt) * 100) : 0;
    return {
      code: meta.code,
      key: meta.key,
      label: meta.label,
      publicLabel: meta.publicLabel,
      avgScore,
      ikmScore,
      satisfiedPct,
    };
  });

  const top3Highlights = [...unsurScores]
    .filter((u) => u.avgScore > 0)
    .sort((a, b) => b.ikmScore - a.ikmScore || b.satisfiedPct - a.satisfiedPct)
    .slice(0, 3)
    .map((u) => ({
      code: u.code,
      publicLabel: u.publicLabel,
      avgScore: u.avgScore,
      satisfiedPct: u.satisfiedPct,
    }));

  const unitHighlights = Array.from(unitMap.values())
    .filter((u) => u.responden > 0)
    .map((u) => {
      const uIkm = round2(u.sumIkm / u.responden);
      const uGrade = gradeFromIkm(uIkm, u.responden).grade;
      return {
        unit: u.unit,
        responden: u.responden,
        avgIkm: uIkm,
        mutuGrade: uGrade,
        kepuasanRate: Math.round((u.puas / u.responden) * 100),
      };
    })
    .sort((a, b) => b.avgIkm - a.avgIkm || b.responden - a.responden);

  const availableUnits = unitHighlights.map((u) => u.unit).sort((a, b) => a.localeCompare(b, 'id'));
  const topUnit = unitHighlights.length
    ? {
        unit: unitHighlights[0].unit,
        avgIkm: unitHighlights[0].avgIkm,
        responden: unitHighlights[0].responden,
      }
    : null;

  const trendMonthly = Array.from(monthlyMap.values())
    .sort((a, b) => a.key.localeCompare(b.key))
    .slice(-12)
    .map((m) => ({
      label: m.label,
      avgIkm: m.responden > 0 ? round2(m.sumIkm / m.responden) : 0,
      responden: m.responden,
    }));

  const trendWeekly = Array.from(weeklyMap.values())
    .sort((a, b) => a.key.localeCompare(b.key))
    .slice(-8)
    .map((w) => ({
      label: w.label,
      avgIkm: w.responden > 0 ? round2(w.sumIkm / w.responden) : 0,
      responden: w.responden,
    }));

  const scopeText = unitFilter === 'ALL' ? 'seluruh layanan RSUD Aeramo' : `unit ${unitFilter}`;
  const sekarInsight =
    totalResponden > 0
      ? `Dari ${totalResponden} suara pasien terverifikasi pada ${scopeText}, RSUD Aeramo meraih IKM ${avgIkm.toFixed(
          2
        )} (Mutu ${mutuGrade} • ${mutuLabel}) dengan tingkat kepuasan ${kepuasanRate}% dan keramahan staf ${keramahanRate}%.`
      : 'RSUD Aeramo terus berkomitmen menghadirkan pelayanan kesehatan yang transparan, ramah, dan terukur bagi masyarakat Kabupaten Nagekeo.';

  return {
    unitFilter,
    totalResponden,
    avgIkm,
    mutuGrade,
    mutuLabel,
    kepuasanRate,
    keramahanRate,
    unsurScores,
    unitHighlights,
    availableUnits,
    top3Highlights,
    trendMonthly,
    trendWeekly,
    topUnit,
    sekarInsight,
    lastUpdated: formatWitaHuman(new Date()),
  };
}

// =============================================================================
// ENGINE PRESENTASI & ANALISIS AI PUBLIK (GEMINI API + SMART FALLBACK)
// =============================================================================
async function analyzePublicAi(payload, env) {
  const summary = payload.summary && typeof payload.summary === 'object' ? payload.summary : {};
  const topic = sanitizeTextInput(String(payload.topic || 'executive'), 32).toLowerCase() || 'executive';
  const customQuestion = sanitizeTextInput(String(payload.customQuestion || ''), 220);

  const ikm = Number(summary.avgIkm || 0);
  const responden = Number(summary.totalResponden || 0);
  const trendMonthly = Array.isArray(summary.trendMonthly) ? summary.trendMonthly : [];
  const trendDelta =
    trendMonthly.length >= 2
      ? round2(Number(trendMonthly[trendMonthly.length - 1].avgIkm || 0) - Number(trendMonthly[trendMonthly.length - 2].avgIkm || 0))
      : 0;

  const metricsSnapshot = {
    ikm,
    mutuGrade: String(summary.mutuGrade || '-'),
    mutuLabel: String(summary.mutuLabel || '-'),
    kepuasanRate: Number(summary.kepuasanRate || 0),
    keramahanRate: Number(summary.keramahanRate || 0),
    responden,
    gapToA: round2(Math.max(0, 88.31 - ikm)),
    trendDelta,
    topUnitName: summary.topUnit && summary.topUnit.unit ? String(summary.topUnit.unit) : '-',
    topUnitIkm: summary.topUnit && summary.topUnit.avgIkm ? Number(summary.topUnit.avgIkm) : 0,
  };

  // Gunakan Gemini API apabila GEMINI_API_KEY diatur di Cloudflare Secrets
  const apiKey = env && env.GEMINI_API_KEY ? String(env.GEMINI_API_KEY).trim() : '';
  if (apiKey && responden > 0) {
    try {
      const geminiRes = await callPublicGemini({
        apiKey,
        model: (env && env.GEMINI_MODEL) || DEFAULTS.GEMINI_MODEL,
        summary,
        topic,
        customQuestion,
        metricsSnapshot,
      });
      if (geminiRes) return geminiRes;
    } catch {
      // Fallback mulus ke Smart Engine deterministik jika Gemini timeout/limit
    }
  }

  return buildSmartPublicAnalysis(summary, topic, customQuestion, metricsSnapshot);
}

async function callPublicGemini({ apiKey, model, summary, topic, customQuestion, metricsSnapshot }) {
  const endpoint = `https://generativelanguage.googleapis.com/v1beta/models/${encodeURIComponent(
    model
  )}:generateContent`;

  const systemInstruction =
    'Kamu adalah asisten paparan eksekutif Portal Publik SISEKAR RSUD Aeramo Kabupaten Nagekeo (Zero PII, standar PermenPAN-RB No. 14/2017). ' +
    'Jawab HANYA dalam format JSON valid tanpa markdown dengan struktur persis: ' +
    '{"headline":"string","narrative":"string","strengths":["string"],"recommendations":["string"]}. ' +
    'Bahasa Indonesia elegan, singkat, membanggakan daerah Nagekeo, dan wajib menyebut angka nyata dari ringkasan data.';

  const userPrompt = JSON.stringify({
    topic,
    customQuestion,
    unitFilter: summary.unitFilter || 'ALL',
    metricsSnapshot,
    unsurScores: summary.unsurScores || [],
    unitHighlights: (summary.unitHighlights || []).slice(0, 5),
  });

  const res = await fetch(endpoint, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'x-goog-api-key': apiKey,
    },
    body: JSON.stringify({
      systemInstruction: { parts: [{ text: systemInstruction }] },
      contents: [{ role: 'user', parts: [{ text: userPrompt }] }],
      generationConfig: {
        temperature: 0.4,
        responseMimeType: 'application/json',
      },
    }),
  });

  if (!res.ok) return null;
  const json = await res.json();
  const text = json?.candidates?.[0]?.content?.parts?.[0]?.text;
  if (!text) return null;

  const parsed = JSON.parse(text);
  return {
    mode: 'Gemini AI • SISEKAR Publik',
    headline: String(parsed.headline || 'Ringkasan Kinerja RSUD Aeramo').slice(0, 140),
    narrative: String(parsed.narrative || summary.sekarInsight || '').slice(0, 600),
    strengths: Array.isArray(parsed.strengths) ? parsed.strengths.slice(0, 3).map(String) : [],
    recommendations: Array.isArray(parsed.recommendations) ? parsed.recommendations.slice(0, 3).map(String) : [],
    metricsSnapshot,
  };
}

function buildSmartPublicAnalysis(summary, topic, customQuestion, metricsSnapshot) {
  const unitFilter = String(summary.unitFilter || 'ALL');
  const scope = unitFilter === 'ALL' ? 'Seluruh Unit Layanan RSUD Aeramo' : unitFilter;
  const unsurs = Array.isArray(summary.unsurScores) ? summary.unsurScores : [];
  const sorted = [...unsurs].filter((u) => Number(u.ikmScore) > 0).sort((a, b) => b.ikmScore - a.ikmScore);
  const strongest = sorted[0];
  const weakest = sorted[sorted.length - 1];
  const units = Array.isArray(summary.unitHighlights) ? summary.unitHighlights : [];

  if (metricsSnapshot.responden === 0) {
    return {
      mode: 'Smart Engine SISEKAR',
      headline: 'Menunggu Data Survei Terverifikasi',
      narrative: `Belum ada data survei pada cakupan ${scope}. Data akan otomatis teragregasi begitu survei masuk.`,
      strengths: ['Sistem mematuhi Zero PII sesuai PermenPAN-RB No. 14 Tahun 2017.'],
      recommendations: ['Ajak pasien mengisi survei kepuasan setelah menerima layanan di RSUD Aeramo.'],
      metricsSnapshot,
    };
  }

  if (topic === 'promo') {
    return {
      mode: 'Promosi RSUD Aeramo Nagekeo',
      headline: 'RSUD Aeramo: Kebanggaan Masyarakat Kabupaten Nagekeo',
      narrative: `Dari ${metricsSnapshot.responden} suara pasien pada ${scope}, kepuasan mencapai ${metricsSnapshot.kepuasanRate}% dan keramahan staf ${metricsSnapshot.keramahanRate}% dengan predikat Mutu ${metricsSnapshot.mutuGrade} (${metricsSnapshot.mutuLabel}).`,
      strengths: [
        `${metricsSnapshot.kepuasanRate}% pasien menyatakan Puas dan Sangat Puas.`,
        `Keramahan dan empati tenaga medis diapresiasi ${metricsSnapshot.keramahanRate}% responden.`,
        strongest ? `Keunggulan tertinggi: ${strongest.code} (${strongest.publicLabel}) skor ${Number(strongest.avgScore).toFixed(2)}/4.00.` : 'Standar pelayanan terus ditingkatkan.',
      ],
      recommendations: [
        'Transparansi mutu publik real-time sebagai wujud akuntabilitas bagi masyarakat Nagekeo.',
        'Transformasi digital pelayanan kesehatan yang ramah budaya lokal.',
      ],
      metricsSnapshot,
    };
  }

  if (topic === 'improvement') {
    return {
      mode: 'Strategi Akselerasi Mutu A',
      headline: metricsSnapshot.gapToA > 0 ? 'Peta Jalan Menuju Mutu A (88,31)' : 'Pertahankan Predikat Mutu A (Sangat Baik)',
      narrative:
        metricsSnapshot.gapToA > 0
          ? `Dibutuhkan kenaikan +${metricsSnapshot.gapToA.toFixed(2)} poin IKM untuk menembus ambang batas Mutu A (88,31).`
          : 'RSUD Aeramo telah melampaui ambang batas Mutu A (88,31). Fokus kini menjaga konsistensi di semua unit.',
      strengths: sorted.slice(0, 3).map((u) => `${u.code} • ${u.publicLabel}: IKM ${Number(u.ikmScore).toFixed(2)} (${u.satisfiedPct}% puas)`),
      recommendations: [
        weakest ? `${weakest.code} (${weakest.publicLabel}): ${SARAN_STRATEGIS[weakest.key] || 'Evaluasi berkala SOP unit.'}` : 'Evaluasi berkala indikator layanan.',
        `Replika praktik terbaik ${metricsSnapshot.topUnitName} ke seluruh instalasi dan poliklinik.`,
      ],
      metricsSnapshot,
    };
  }

  if (topic === 'units') {
    return {
      mode: 'Evaluasi Kinerja Unit',
      headline: 'Peringkat & Apresiasi Unit Layanan RSUD Aeramo',
      narrative: `Terdapat ${units.length} unit layanan terukur dengan ${metricsSnapshot.topUnitName} memimpin di peringkat #1 (IKM ${Number(metricsSnapshot.topUnitIkm).toFixed(2)}).`,
      strengths: units.slice(0, 3).map((u, idx) => `Peringkat #${idx + 1}: ${u.unit} — IKM ${Number(u.avgIkm).toFixed(2)} (Mutu ${u.mutuGrade})`),
      recommendations: [
        `Apresiasi pimpinan untuk tim ${metricsSnapshot.topUnitName} atas dedikasi pelayanan prima.`,
        units.length > 1 ? `Pendampingan mutu bagi ${units[units.length - 1].unit} (IKM ${Number(units[units.length - 1].avgIkm).toFixed(2)}).` : 'Pertahankan konsistensi layanan.',
      ],
      metricsSnapshot,
    };
  }

  const customNote = customQuestion ? ` Menjawab pertanyaan "${customQuestion}": ` : '';
  return {
    mode: 'Smart Engine SISEKAR',
    headline: `Skor IKM ${scope}: ${metricsSnapshot.ikm.toFixed(2)} (Mutu ${metricsSnapshot.mutuGrade})`,
    narrative: `${customNote}Berdasarkan ${metricsSnapshot.responden} responden terverifikasi, RSUD Aeramo meraih IKM ${metricsSnapshot.ikm.toFixed(
      2
    )} (${metricsSnapshot.mutuLabel}) dengan tren bulanan ${metricsSnapshot.trendDelta >= 0 ? '+' : ''}${metricsSnapshot.trendDelta.toFixed(2)} poin.`,
    strengths: [
      strongest ? `Aspek terkuat: ${strongest.code} ${strongest.publicLabel} (${strongest.satisfiedPct}% puas).` : 'Kualitas layanan terjaga.',
      `Tingkat kepuasan pasien ${metricsSnapshot.kepuasanRate}% dan keramahan staf ${metricsSnapshot.keramahanRate}%.`,
    ],
    recommendations: [
      weakest ? `Prioritas penguatan: ${weakest.code} (${weakest.publicLabel}, IKM ${Number(weakest.ikmScore).toFixed(2)}).` : 'Jaga konsistensi seluruh unsur.',
      metricsSnapshot.gapToA > 0 ? `Target Mutu A terpaut ${metricsSnapshot.gapToA.toFixed(2)} poin lagi.` : 'Pertahankan standar Mutu A untuk masyarakat Nagekeo.',
    ],
    metricsSnapshot,
  };
}

// =============================================================================
// HELPERS & FORMATTING (TIMEZONE WITA / UTC+8)
// =============================================================================
function clampScore(v) {
  const n = Number(v);
  if (!Number.isFinite(n) || n <= 0) return 0;
  return Math.min(4, Math.max(0, n));
}

function clampIkm(v) {
  const n = Number(v);
  if (!Number.isFinite(n) || n <= 0) return 0;
  return Math.min(100, Math.max(0, n));
}

function round2(n) {
  return Number(Number(n || 0).toFixed(2));
}

function gradeFromIkm(ikm, responden) {
  if (!responden || responden <= 0 || ikm <= 0) return { grade: '-', label: 'Belum Ada Data' };
  if (ikm >= 88.31) return { grade: 'A', label: 'Sangat Baik' };
  if (ikm >= 76.61) return { grade: 'B', label: 'Baik' };
  if (ikm >= 65.0) return { grade: 'C', label: 'Kurang Baik' };
  return { grade: 'D', label: 'Tidak Baik' };
}

function normalizeDateIso(v) {
  if (!v) return '';
  const s = String(v).trim();
  const m = /^(\d{4}-\d{2}-\d{2})/.exec(s);
  if (m) return m[1];
  const d = new Date(s);
  if (Number.isNaN(d.getTime())) return '';
  const wita = new Date(d.getTime() + 8 * 3600 * 1000);
  return `${wita.getUTCFullYear()}-${String(wita.getUTCMonth() + 1).padStart(2, '0')}-${String(wita.getUTCDate()).padStart(2, '0')}`;
}

function formatMonthLabel(yyyyMm) {
  const [y, m] = yyyyMm.split('-');
  const shortMonths = ['Jan', 'Feb', 'Mar', 'Apr', 'Mei', 'Jun', 'Jul', 'Agu', 'Sep', 'Okt', 'Nov', 'Des'];
  const idx = Number(m) - 1;
  return idx >= 0 && idx < 12 ? `${shortMonths[idx]} ${y}` : yyyyMm;
}

function getIsoWeekKey(dateIso) {
  const [y, m, d] = dateIso.split('-').map(Number);
  if (!y || !m || !d) return '';
  const dt = new Date(Date.UTC(y, m - 1, d));
  const dayNum = dt.getUTCDay() || 7;
  dt.setUTCDate(dt.getUTCDate() + 4 - dayNum);
  const yearStart = new Date(Date.UTC(dt.getUTCFullYear(), 0, 1));
  const weekNo = Math.ceil(((dt - yearStart) / 86400000 + 1) / 7);
  return `${dt.getUTCFullYear()}-W${String(weekNo).padStart(2, '0')}`;
}

function formatWeekLabel(weekKey) {
  const parts = weekKey.split('-W');
  return parts.length === 2 ? `Mgg ${Number(parts[1])}` : weekKey;
}

function formatWitaHuman(d) {
  const months = [
    'Januari', 'Februari', 'Maret', 'April', 'Mei', 'Juni',
    'Juli', 'Agustus', 'September', 'Oktober', 'November', 'Desember',
  ];
  const wita = new Date(d.getTime() + 8 * 3600 * 1000);
  const dd = String(wita.getUTCDate()).padStart(2, '0');
  const mm = months[wita.getUTCMonth()];
  const yyyy = wita.getUTCFullYear();
  const hh = String(wita.getUTCHours()).padStart(2, '0');
  const min = String(wita.getUTCMinutes()).padStart(2, '0');
  return `${dd} ${mm} ${yyyy}, ${hh}:${min} WITA`;
}

async function sha256Hex(str) {
  const buf = await crypto.subtle.digest('SHA-256', new TextEncoder().encode(str));
  return Array.from(new Uint8Array(buf))
    .map((b) => b.toString(16).padStart(2, '0'))
    .join('');
}

function timingSafeEqualStr(a, b) {
  const ba = new TextEncoder().encode(String(a || ''));
  const bb = new TextEncoder().encode(String(b || ''));
  const maxLen = Math.max(ba.length, bb.length);
  let diff = ba.length ^ bb.length;
  for (let i = 0; i < maxLen; i++) {
    diff |= (ba[i % (ba.length || 1)] || 0) ^ (bb[i % (bb.length || 1)] || 0);
  }
  return diff === 0;
}

function sanitizeTextInput(str, maxLen = 220) {
  return String(str || '')
    .replace(/[\u0000-\u001F\u007F]/g, ' ')
    .replace(/<[^>]*>/g, ' ')
    .replace(/(?:javascript|vbscript|data)\s*:/gi, '')
    .replace(/\s{2,}/g, ' ')
    .trim()
    .slice(0, maxLen);
}

function jsonResponse(data, status = 200) {
  return new Response(JSON.stringify(data), {
    status,
    headers: {
      'Content-Type': 'application/json; charset=utf-8',
      'Cache-Control': 'no-store',
      'Strict-Transport-Security': 'max-age=31536000; includeSubDomains; preload',
      'X-Content-Type-Options': 'nosniff',
      'X-Frame-Options': 'DENY',
      'Referrer-Policy': 'no-referrer',
      'Permissions-Policy': 'camera=(), microphone=(), geolocation=()',
      'Content-Security-Policy': "default-src 'none'; frame-ancestors 'none'",
      'Access-Control-Allow-Origin': '*',
      'Access-Control-Allow-Methods': 'GET, POST, OPTIONS',
      'Access-Control-Allow-Headers': 'Content-Type, X-Project-ID, X-Public-Key, X-Activation-PIN',
    },
  });
}
