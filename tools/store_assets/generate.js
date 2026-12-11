// Gera as imagens da ficha da Play Store em fastlane/metadata/android/<locale>/images.
// Uso (na raiz do repositório): node tools/store_assets/generate.js [pasta das capturas]
// A pasta das capturas tem phone/<locale>/<tela>.png (veja mockups.js e fastlane/README.md).
// Sem ela, gera só o ícone e a imagem de destaque.
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');

const ROOT = path.resolve(__dirname, '..', '..');
const OUT = path.join(ROOT, 'fastlane', 'metadata', 'android');
const shotsDir = process.argv[2] ? path.resolve(process.argv[2]) : null;
const captions = JSON.parse(fs.readFileSync(path.join(__dirname, 'captions.json'), 'utf8'));
const iconSvg = fs.readFileSync(path.join(__dirname, 'icon.svg'), 'utf8');
const elements = JSON.parse(fs.readFileSync(path.join(ROOT, 'app/src/main/assets/elements/elements.json'), 'utf8')).elements;

// Cores das categorias (tema claro), iguais a presentation/theme/Color.kt.
const CATEGORY = {
  alkali_metal: '#FFD6D1', alkaline_earth_metal: '#FFE3C2', transition_metal: '#FFF1B8',
  post_transition_metal: '#D8E8D0', metalloid: '#C9EDE4', nonmetal: '#CFE6FF', halogen: '#DCD6FF',
  noble_gas: '#F2D4F5', lanthanide: '#FFD9E8', actinide: '#E4DCD3',
};

const BASE_CSS = `
  * { margin: 0; padding: 0; box-sizing: border-box; }
  body { font-family: 'Inter', sans-serif; color: #fff; overflow: hidden; }
  .bg { position: absolute; inset: 0; background: linear-gradient(135deg, #0B5C7F 0%, #0B3D5C 55%, #001F2A 100%); }
  .glow { position: absolute; border-radius: 50%; filter: blur(60px); opacity: .35; }
`;

function iconImg(size, radius) {
  const uri = 'data:image/svg+xml;base64,' + Buffer.from(iconSvg).toString('base64');
  return `<img src="${uri}" style="width:${size}px;height:${size}px;border-radius:${radius}px;box-shadow:0 8px 24px rgba(0,0,0,.35)">`;
}

function tableHtml(cell, gap) {
  const pos = (e) => {
    if (e.atomicNumber >= 57 && e.atomicNumber <= 71) return [e.atomicNumber - 57 + 3, 9];
    if (e.atomicNumber >= 89 && e.atomicNumber <= 103) return [e.atomicNumber - 89 + 3, 10];
    return [e.group, e.period];
  };
  const step = cell + gap;
  const tiles = elements.map((e) => {
    const [col, row] = pos(e);
    const top = (row - 1) * step + (row >= 9 ? cell * 0.45 : 0);
    return `<div class="t" style="left:${(col - 1) * step}px;top:${top}px;background:${CATEGORY[e.category]}">${e.symbol}</div>`;
  }).join('');
  const w = 18 * step - gap, h = 10 * step - gap + cell * 0.45;
  return { html: `<div class="tbl" style="width:${w}px;height:${h}px">${tiles}</div>`, w, h };
}

async function render(page, html, w, h, file) {
  await page.setViewportSize({ width: w, height: h });
  await page.setContent(html, { waitUntil: 'load' });
  await page.evaluate(() => document.fonts.ready);
  fs.mkdirSync(path.dirname(file), { recursive: true });
  await page.screenshot({ path: file, type: 'png', omitBackground: false });
  console.log('ok', path.relative(ROOT, file));
}

function featureHtml(loc) {
  const c = captions[loc];
  const t = tableHtml(25, 3);
  return `<html><head><style>${BASE_CSS}
    .left { position:absolute; left:56px; top:0; bottom:0; width:400px; display:flex; flex-direction:column; justify-content:center; }
    h1 { font-family:'Inter Display','Inter'; font-weight:800; font-size:50px; line-height:1.02; letter-spacing:-1px; margin-top:22px; }
    p { font-size:21px; line-height:1.35; color:#C3E8FF; margin-top:14px; font-weight:500; }
    .chips { display:flex; gap:8px; margin-top:20px; flex-wrap:wrap; }
    .chip { background:rgba(255,200,87,.16); border:1.5px solid #FFC857; color:#FFDEA6; padding:6px 12px; border-radius:999px; font-size:15px; font-weight:600; }
    .tbl { position:absolute; right:40px; top:50%; transform:translateY(-50%) rotate(-4deg); }
    .t { position:absolute; width:25px; height:25px; border-radius:5px; color:#1A1C1E; font-size:10.5px; font-weight:700; display:flex; align-items:center; justify-content:center; }
  </style></head><body>
    <div class="bg"></div>
    <div class="glow" style="width:380px;height:380px;right:120px;top:60px;background:#8ACEF2"></div>
    <div class="left">${iconImg(92, 22)}<h1>Periodic<br>Explorer</h1><p>${c.tagline}</p>
      <div class="chips">${c.chips.map((x) => `<span class="chip">${x}</span>`).join('')}</div></div>
    ${t.html}
  </body></html>`;
}

function imgUri(file) {
  return 'data:image/png;base64,' + fs.readFileSync(file).toString('base64');
}

function phoneHtml(title, sub, shot) {
  return `<html><head><style>${BASE_CSS}
    .cap { position:absolute; left:70px; right:70px; top:110px; text-align:center; }
    h1 { font-family:'Inter Display','Inter'; font-weight:800; font-size:84px; line-height:1.05; letter-spacing:-1.5px; }
    p { font-size:42px; color:#C3E8FF; margin-top:22px; font-weight:500; line-height:1.25; }
    .dev { position:absolute; left:50%; top:470px; transform:translateX(-50%); padding:18px; background:#0F1419; border-radius:72px; box-shadow:0 30px 80px rgba(0,0,0,.5); border:3px solid #2A3540; }
    .dev img { display:block; width:620px; border-radius:56px; }
  </style></head><body>
    <div class="bg"></div>
    <div class="glow" style="width:700px;height:700px;left:190px;top:700px;background:#8ACEF2"></div>
    <div class="cap"><h1>${title}</h1><p>${sub}</p></div>
    <div class="dev"><img src="${imgUri(shot)}"></div>
  </body></html>`;
}

(async () => {
  const browser = await chromium.launch();
  const page = await browser.newPage({ deviceScaleFactor: 1 });
  for (const loc of Object.keys(captions)) {
    const imgs = path.join(OUT, loc, 'images');
    await render(page, `<html><body style="margin:0">${iconSvg.replace('width="512" height="512"', 'width="512" height="512" style="display:block"')}</body></html>`, 512, 512, path.join(imgs, 'icon.png'));
    await render(page, featureHtml(loc), 1024, 500, path.join(imgs, 'featureGraphic.png'));
    if (!shotsDir) continue;
    let i = 1;
    for (const [key, [title, sub]] of Object.entries(captions[loc].shots)) {
      const phone = path.join(shotsDir, 'phone', loc, key + '.png');
      if (fs.existsSync(phone)) await render(page, phoneHtml(title, sub, phone), 1080, 1920, path.join(imgs, 'phoneScreenshots', `${i}_${key}.png`));
      i++;
    }
  }
  await browser.close();
})();
