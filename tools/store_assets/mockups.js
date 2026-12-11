// Imagens de referência das telas do app (como capturas de tela), montadas a partir dos
// textos, dados e cores reais do app: res/values*/strings.xml, assets/elements e theme/Color.kt.
// Uso (na raiz): node tools/store_assets/mockups.js <pasta de saída>
// Sai em <pasta>/phone/<locale>/<tela>.png, no formato que generate.js espera.
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const ROOT = path.resolve(__dirname, '..', '..');
const OUT = path.resolve(process.argv[2] || '/tmp/store-shots');
const RES = path.join(ROOT, 'app/src/main/res');
const ASSETS = path.join(ROOT, 'app/src/main/assets/elements');

const LOCALES = {
  'en-US': { values: 'values', content: 'en', intl: 'en-US' },
  'pt-BR': { values: 'values-pt-rBR', content: 'pt-BR', intl: 'pt-BR' },
  'es-ES': { values: 'values-es', content: 'es', intl: 'es-ES' },
};

const base = JSON.parse(fs.readFileSync(path.join(ASSETS, 'elements.json'), 'utf8')).elements;

function loadStrings(dir) {
  const out = {};
  for (const d of ['values', dir]) {
    const xml = fs.readFileSync(path.join(RES, d, 'strings.xml'), 'utf8');
    for (const m of xml.matchAll(/<string name="([^"]+)"[^>]*>([\s\S]*?)<\/string>/g)) {
      out[m[1]] = m[2].replace(/\\'/g, "'").replace(/\\"/g, '"').replace(/&amp;/g, '&').replace(/&lt;/g, '<').replace(/&gt;/g, '>');
    }
  }
  return out;
}
const fmt = (s, ...a) => s.replace(/%(\d)\$[sd]/g, (_, i) => a[i - 1]);
const esc = (s) => String(s).replace(/&/g, '&amp;').replace(/</g, '&lt;');

// Cores: presentation/theme/Color.kt e Theme.kt
const CAT = {
  alkali_metal: ['#FFD6D1', '#7A2A22', 'AM'], alkaline_earth_metal: ['#FFE3C2', '#74430F', 'AEM'],
  transition_metal: ['#FFF1B8', '#615014', 'TM'], post_transition_metal: ['#D8E8D0', '#2F5326', 'OM'],
  metalloid: ['#C9EDE4', '#1C5A4E', 'MD'], nonmetal: ['#CFE6FF', '#1D4A76', 'NM'],
  halogen: ['#DCD6FF', '#3F3480', 'HA'], noble_gas: ['#F2D4F5', '#65286C', 'NG'],
  lanthanide: ['#FFD9E8', '#7A2048', 'LN'], actinide: ['#E4DCD3', '#55412F', 'AN'],
};
const CAT_ORDER = Object.keys(CAT);
const THEME = {
  light: { bg: '#F7F9FC', on: '#1A1C1E', onVar: '#42474E', variant: '#EEF2F6', primary: '#0B5C7F', onPrimary: '#F7F9FC',
    secContainer: '#FFDEA6', secondary: '#8A5A00', outline: '#72787E', outlineVar: '#C2C7CE', navBg: '#ECEEF2', catText: '#1A1C1E' },
  dark: { bg: '#0F1419', on: '#DDE3EA', onVar: '#C2C7CE', variant: '#1C2228', primary: '#8ACEF2', onPrimary: '#003547',
    secContainer: '#5C4200', secondary: '#FFC857', outline: '#8C9198', outlineVar: '#42474E', navBg: '#1B2026', catText: '#FDFCFF' },
};
const catColor = (c, dark) => (dark ? CAT[c][1] : CAT[c][0]);

const ICON = {
  home: 'M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z',
  star: 'M12 17.27L18.18 21l-1.64-7.03L22 9.24l-7.19-.61L12 2 9.19 8.63 2 9.24l5.46 4.73L5.82 21z',
  settings: 'M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z',
  search: 'M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.010 14 9.5 11.99 14 9.5 14z',
  list: 'M3 13h2v-2H3v2zm0 4h2v-2H3v2zm0-8h2V7H3v2zm4 4h14v-2H7v2zm0 4h14v-2H7v2zM7 7v2h14V7H7z',
  heart: 'M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z',
  left: 'M15.41 16.59L10.83 12l4.58-4.59L14 6l-6 6 6 6 1.41-1.41z',
  right: 'M8.59 16.59L13.17 12 8.59 7.41 10 6l6 6-6 6-1.41-1.41z',
  back: 'M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z',
  wifi: 'M1 9l2 2c4.97-4.97 13.03-4.97 18 0l2-2C16.93 2.93 7.08 2.93 1 9zm8 8l3 3 3-3c-1.65-1.66-4.34-1.66-6 0zm-4-4l2 2c2.76-2.76 7.24-2.76 10 0l2-2C15.14 9.14 8.87 9.14 5 13z',
  battery: 'M15.67 4H14V2h-4v2H8.33C7.6 4 7 4.6 7 5.33v15.33C7 21.4 7.6 22 8.33 22h7.33c.74 0 1.34-.6 1.34-1.33V5.33C17 4.6 16.4 4 15.67 4z',
};
const icon = (name, color, size = 24) =>
  `<svg width="${size}" height="${size}" viewBox="0 0 24 24"><path fill="${color}" d="${ICON[name]}"/></svg>`;

function data(loc) {
  const L = LOCALES[loc];
  const s = loadStrings(L.values);
  const i18n = JSON.parse(fs.readFileSync(path.join(ASSETS, 'i18n', L.content + '.json'), 'utf8')).elements;
  const nf = (v, d) => new Intl.NumberFormat(L.intl, { maximumFractionDigits: d }).format(v);
  const els = base.map((e) => ({ ...e, ...(i18n[e.atomicNumber] || {}) }));
  const catLabel = (c) => s['category_' + c];
  return { s, els, nf, catLabel, intl: L.intl };
}

function frame(t, body, navSelected) {
  const nav = [['home', 'nav_table'], ['star', 'nav_quiz'], ['settings', 'nav_settings']];
  return `<html><head><style>
    * { margin:0; padding:0; box-sizing:border-box; }
    body { width:412px; height:892px; background:${t.bg}; color:${t.on}; font-family:'Roboto','Inter',sans-serif; overflow:hidden; display:flex; flex-direction:column; }
    .status { height:28px; display:flex; align-items:center; justify-content:space-between; padding:0 20px 0 24px; font-size:14px; font-weight:500; flex:none; }
    .content { flex:1; overflow:hidden; position:relative; }
    .nav { height:80px; background:${t.navBg}; display:flex; flex:none; }
    .nav div { flex:1; display:flex; flex-direction:column; align-items:center; padding-top:12px; gap:4px; font-size:12px; font-weight:500; color:${t.onVar}; }
    .nav .pill { width:64px; height:32px; border-radius:16px; display:flex; align-items:center; justify-content:center; }
    .nav .sel { color:${t.on}; }
    .nav .sel .pill { background:${t.secContainer}; }
    .gesture { height:24px; background:${t.navBg}; display:flex; justify-content:center; align-items:center; flex:none; }
    .gesture span { width:108px; height:4px; border-radius:2px; background:${t.on}; opacity:.6; }
  </style></head><body>
    <div class="status"><span>10:00</span><span style="display:flex;gap:4px">${icon('wifi', t.on, 17)}${icon('battery', t.on, 17)}</span></div>
    <div class="content">${body}</div>
    <div class="nav">${nav.map(([ic, key], i) => `<div class="${i === navSelected ? 'sel' : ''}"><span class="pill">${icon(ic, i === navSelected ? t.on : t.onVar)}</span>${esc(D.s[key])}</div>`).join('')}</div>
    <div class="gesture"><span></span></div>
  </body></html>`;
}

let D; // dados do idioma atual

function cell(e, size, t, dark, { dimmed = false, fav = false } = {}) {
  const k = size / 64;
  const fg = dark ? '#FDFCFF' : '#1A1C1E';
  const mass = e.atomicMassIsMassNumber ? `[${D.nf(e.atomicMass, 0)}]` : D.nf(e.atomicMass, 3);
  return `<div style="width:${size}px;height:${size}px;border-radius:8px;background:${catColor(e.category, dark)};color:${fg};opacity:${dimmed ? 0.25 : 1};
      padding:${3 * k}px;display:flex;flex-direction:column;align-items:center;justify-content:space-between;overflow:hidden;flex:none">
    <div style="width:100%;display:flex;justify-content:space-between;font-size:${9 * k}px;line-height:1"><span>${e.atomicNumber}</span><span style="font-size:${8 * k}px">${fav ? '★ ' : ''}${CAT[e.category][2]}</span></div>
    <div style="font-size:${18 * k}px;font-weight:700;line-height:1">${e.symbol}</div>
    <div style="font-size:${7.5 * k}px;line-height:1.1;max-width:100%;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${esc(e.name)}</div>
    <div style="font-size:${7.5 * k}px;line-height:1.1">${mass}</div>
  </div>`;
}

function pos(e) {
  if (e.atomicNumber >= 57 && e.atomicNumber <= 71) return [9, e.atomicNumber - 57 + 3];
  if (e.atomicNumber >= 89 && e.atomicNumber <= 103) return [10, e.atomicNumber - 89 + 3];
  return [e.period, e.group];
}

function searchBar(t, query = '') {
  return `<div style="display:flex;align-items:center;padding:8px 8px 0 16px;gap:4px">
    <div style="flex:1;height:56px;border:1px solid ${t.outline};border-radius:4px;display:flex;align-items:center;gap:12px;padding:0 12px;color:${t.onVar};font-size:16px;white-space:nowrap;overflow:hidden">
      ${icon('search', t.onVar)}<span style="overflow:hidden;text-overflow:ellipsis;${query ? 'color:' + t.on : ''}">${esc(query || D.s.table_search_hint)}</span></div>
    <div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${icon('list', t.onVar)}</div>
    <div style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${icon('heart', t.onVar)}</div>
  </div>`;
}

function swatch(c, dark, size = 20) {
  return `<span style="width:${size}px;height:${size}px;border-radius:4px;background:${catColor(c, dark)};color:${dark ? '#FDFCFF' : '#1A1C1E'};font-size:8px;font-weight:700;display:inline-flex;align-items:center;justify-content:center;flex:none">${CAT[c][2]}</span>`;
}

function legend(t, dark, highlighted) {
  return `<div style="padding-top:4px"><div style="font-size:12px;font-weight:500;padding:0 16px">${esc(D.s.table_legend)}</div>
    <div style="display:flex;gap:6px;padding:4px 12px;white-space:nowrap;overflow:hidden">
    ${CAT_ORDER.map((c) => `<div style="height:40px;display:flex;align-items:center;gap:4px;padding:0 6px;font-size:12px;font-weight:500;border-radius:8px;${c === highlighted ? `border:2px solid ${t.primary}` : ''}">${swatch(c, dark)}${esc(D.catLabel(c))}</div>`).join('')}
    </div></div>`;
}

function grid(t, dark, size, opts = {}) {
  const gap = 3;
  let rows = '';
  for (let r = 1; r <= 10; r++) {
    if (r === 8) { rows += `<div style="height:${size / 3}px"></div>`; continue; }
    let row = '';
    for (let c = 1; c <= 18; c++) {
      const e = D.els.find((x) => { const [pr, pc] = pos(x); return pr === r && pc === c; });
      if (e) row += cell(e, size, t, dark, { dimmed: opts.dim ? opts.dim(e) : false, fav: (opts.favs || []).includes(e.atomicNumber) });
      else if ((r === 6 || r === 7) && c === 3) row += `<div style="width:${size}px;height:${size}px;border:1px solid ${t.outline};border-radius:8px;display:flex;align-items:center;justify-content:center;font-size:${10 * size / 64}px;color:${t.onVar};flex:none">${r === 6 ? '57–71' : '89–103'}</div>`;
      else row += `<div style="width:${size}px;height:${size}px;flex:none"></div>`;
    }
    rows += `<div style="display:flex;gap:${gap}px">${row}</div>`;
  }
  return `<div style="padding:8px 16px;display:flex;flex-direction:column;gap:${gap}px">${rows}</div>`;
}

function zoom(t, pct) {
  return `<div style="display:flex;align-items:center;padding:0 8px;color:${t.primary};font-weight:500;font-size:14px">
    <span style="padding:10px 12px;font-size:20px">−</span><span style="padding:10px 12px">${pct}%</span><span style="padding:10px 12px;font-size:20px">+</span></div>`;
}

function tableScreen(dark) {
  const t = THEME[dark ? 'dark' : 'light'];
  const body = searchBar(t) + legend(t, dark) + zoom(t, 80) + grid(t, dark, 51.2, { favs: [6, 79] });
  return frame(t, body, 0);
}

function filtersScreen() {
  const t = THEME.light;
  const chip = (label, selected, lead = '') => `<span style="height:32px;display:inline-flex;align-items:center;gap:8px;padding:0 12px 0 ${lead ? 8 : 12}px;border-radius:8px;font-size:14px;font-weight:500;margin:0 8px 8px 0;
      ${selected ? `background:#C3E8FF;color:#001F2A` : `border:1px solid ${t.outline};color:${t.onVar}`}">${selected ? '✓ ' : ''}${lead}${esc(label)}</span>`;
  const sel = ['alkali_metal', 'noble_gas'];
  const panel = `<div style="padding:8px 16px">
    <div style="font-size:14px;font-weight:500;margin-bottom:6px">${esc(D.s.filter_family)}</div>
    <div>${CAT_ORDER.map((c) => chip(D.catLabel(c), sel.includes(c), swatch(c, false, 16))).join('')}</div>
    <div style="font-size:14px;font-weight:500;margin:4px 0 6px">${esc(D.s.filter_state)}</div>
    <div>${['state_solid', 'state_liquid', 'state_gas', 'state_unknown'].map((k) => chip(D.s[k], false)).join('')}</div>
    <div style="color:${t.primary};font-size:14px;font-weight:500;padding:8px 0">${esc(D.s.table_all_elements)}</div>
    <div style="height:1px;background:${t.outlineVar}"></div></div>`;
  const body = searchBar(t) + panel + zoom(t, 80) + grid(t, false, 51.2, { dim: (e) => !sel.includes(e.category) });
  return frame(t, body, 0);
}

function detailScreen(z) {
  const t = THEME.light;
  const e = D.els.find((x) => x.atomicNumber === z);
  const s = D.s;
  const sup = (c) => c.split(' ').map((tk) => tk.replace(/^(\d[spdf])(\d+)$/, (_, a, b) => a + [...b].map((d) => '⁰¹²³⁴⁵⁶⁷⁸⁹'[d]).join(''))).join(' ');
  const temp = (k) => `${D.nf(k, 2)} K (${D.nf(Math.round((k - 273.15) * 100) / 100, 2)} °C)`;
  const row = (label, value) => `<div><div style="font-size:12px;font-weight:500;color:${t.onVar}">${esc(label)}</div><div style="font-size:16px">${esc(value)}</div><div style="height:1px;background:${t.outlineVar};margin-top:6px"></div></div>`;
  const section = (title, inner) => `<div style="background:${t.variant};border-radius:12px;padding:16px;display:flex;flex-direction:column;gap:8px"><div style="font-size:16px;font-weight:500;color:${t.primary}">${esc(title)}</div>${inner}</div>`;
  const para = (title, text) => `<div><div style="font-size:14px;font-weight:600">${esc(title)}</div><div style="font-size:14px;line-height:1.43">${esc(text)}</div></div>`;
  const body = `
    <div style="height:64px;display:flex;align-items:center;gap:8px;padding:0 4px"><span style="width:48px;height:48px;display:flex;align-items:center;justify-content:center">${icon('back', t.on)}</span><span style="font-size:22px">${esc(e.name)}</span></div>
    <div style="padding:16px;display:flex;flex-direction:column;gap:12px">
      <div style="display:flex;align-items:center;gap:16px">
        <div style="width:88px;height:88px;border-radius:12px;background:${catColor(e.category, false)};padding:8px;display:flex;flex-direction:column">
          <span style="font-size:12px;font-weight:500">${e.atomicNumber}</span><span style="font-size:28px;font-weight:700;text-align:center">${e.symbol}</span></div>
        <div><div style="font-size:24px">${esc(e.name)}</div><div style="font-size:14px">${esc(D.catLabel(e.category))}</div></div>
      </div>
      <div style="display:flex;align-items:center;margin:-4px 0">
        <span style="padding:12px">${icon('left', t.on)}</span><span style="padding:12px">${icon('right', t.on)}</span><span style="flex:1"></span><span style="padding:12px">${icon('heart', t.secondary)}</span></div>
      ${section(s.detail_section_general, row(s.detail_atomic_number, e.atomicNumber) + row(s.detail_atomic_mass, D.nf(e.atomicMass, 3)) + row(s.detail_category, D.catLabel(e.category)) + row(s.detail_electron_configuration, sup(e.electronConfiguration)))}
      ${section(s.detail_section_physical, row(s.detail_melting_point, temp(e.meltingPointK)) + row(s.detail_appearance, e.appearance))}
      ${section(s.detail_section_education, para(s.detail_uses, e.uses) + para(s.detail_curiosity, e.curiosity) + para(s.detail_everyday, e.everyday))}
    </div>`;
  return frame(t, body, 0);
}

function quizScreen(dark) {
  const t = THEME[dark ? 'dark' : 'light'];
  const s = D.s;
  const ne = D.els.find((x) => x.atomicNumber === 10);
  const options = ['halogen', 'noble_gas', 'nonmetal', 'alkali_metal'];
  const correct = 1;
  const green = '#1B7F3B', red = '#B3261E';
  const opt = (c, i) => `<div style="min-height:56px;border-radius:28px;border:${i === correct ? `3px solid ${green}` : `1px solid ${t.outline}`};display:flex;align-items:center;padding:0 24px;font-size:16px;color:${t.on}">${i === correct ? '✓ ' : ''}${esc(D.catLabel(c))}</div>`;
  const body = `<div style="padding:16px;display:flex;flex-direction:column;gap:12px">
    <div style="display:flex;font-size:14px;font-weight:500"><span style="flex:1">${esc(fmt(s.quiz_question_progress, 4, 10))}</span><span>${esc(fmt(s.quiz_score, 40))}</span></div>
    <div style="height:4px;border-radius:2px;background:${dark ? '#003547' : '#C3E8FF'}"><div style="width:40%;height:4px;border-radius:2px;background:${t.primary}"></div></div>
    <div style="font-size:16px;font-weight:500;color:${t.primary}">${esc(fmt(s.quiz_time_left, 12))}</div>
    <div style="font-size:22px;line-height:1.27">${esc(fmt(s.q_category_of_element, ne.name))}</div>
    <div style="display:flex;flex-direction:column;gap:8px">${options.map(opt).join('')}</div>
    <div style="background:${t.variant};border-radius:12px;padding:12px">
      <div style="color:${green};font-weight:700;font-size:16px">${esc(s.quiz_correct)}</div>
      <div style="font-size:14px;line-height:1.43">${esc(fmt(s.e_category, ne.name, ne.symbol, D.catLabel('noble_gas')))}</div></div>
    <div style="height:52px;border-radius:26px;background:${t.primary};color:${t.onPrimary};display:flex;align-items:center;justify-content:center;font-size:14px;font-weight:500">${esc(s.quiz_next)}</div>
    <div style="text-align:center;color:${t.primary};font-size:14px;font-weight:500;padding:10px">${esc(s.quiz_quit)}</div>
  </div>`;
  return frame(t, body, 1);
}

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: 412, height: 892 }, deviceScaleFactor: 2.625 });
  for (const loc of Object.keys(LOCALES)) {
    D = data(loc);
    const screens = {
      '01_table': tableScreen(false),
      '02_detail': detailScreen(6),
      '03_filters': filtersScreen(),
      '04_quiz': quizScreen(false),
      '06_table_dark': tableScreen(true),
    };
    const dir = path.join(OUT, 'phone', loc);
    fs.mkdirSync(dir, { recursive: true });
    for (const [k, html] of Object.entries(screens)) {
      await page.setContent(html, { waitUntil: 'load' });
      await page.evaluate(() => document.fonts.ready);
      await page.screenshot({ path: path.join(dir, k + '.png') });
      console.log('ok', loc, k);
    }
  }
  await browser.close();
})();
