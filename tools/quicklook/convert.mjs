// Converts app/src/main/assets/models/dino.glb into USDZ files for iOS AR Quick Look.
//
//   cd tools/quicklook && npm ci && npx playwright install chromium && npm run convert
//
// Output: dist/quicklook/DinoRush-{XL,Indoor,Toy}.usdz (repo root)
//
// three.js' USDZExporter needs a browser (it uses <canvas> to re-encode textures),
// so this script serves the repo over a tiny local HTTP server and drives headless Chromium.

import { createServer } from 'node:http';
import { readFile, mkdir, writeFile, stat } from 'node:fs/promises';
import { extname, join, normalize, resolve, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { execFileSync } from 'node:child_process';
import { chromium } from 'playwright';

const ROOT = resolve(dirname(fileURLToPath(import.meta.url)), '..', '..');
const OUT = join(ROOT, 'dist', 'quicklook');
const SOURCE = join(ROOT, 'app', 'src', 'main', 'assets', 'models', 'dino.glb');
const LIGHT = join(OUT, 'dino-quicklook.glb');
const GLB = '/dist/quicklook/dino-quicklook.glb';
// USDZ must be stored uncompressed and three.js writes geometry as text,
// so the Quick Look copy is lighter than the app's model: half the triangles, 1536 px textures.
const SIMPLIFY_RATIO = '0.5';
export const MAX_TEXTURE = 1536;

export const SIZES = [
  { name: 'XL', heightM: 5.0 },
  { name: 'Indoor', heightM: 1.6 },
  { name: 'Toy', heightM: 0.3 }
];

const TYPES = { '.html': 'text/html', '.js': 'text/javascript', '.mjs': 'text/javascript', '.glb': 'model/gltf-binary' };

const server = createServer(async (req, res) => {
  try {
    const path = normalize(decodeURIComponent(new URL(req.url, 'http://x').pathname));
    const file = join(ROOT, path);
    if (!file.startsWith(ROOT)) throw new Error('outside root');
    const body = await readFile(file);
    res.writeHead(200, { 'Content-Type': TYPES[extname(file)] ?? 'application/octet-stream' });
    res.end(body);
  } catch {
    res.writeHead(404);
    res.end();
  }
});

await new Promise((ok) => server.listen(0, '127.0.0.1', ok));
const base = `http://127.0.0.1:${server.address().port}`;
await mkdir(OUT, { recursive: true });

const gltfTransform = join(ROOT, 'tools', 'quicklook', 'node_modules', '.bin', 'gltf-transform');
execFileSync(gltfTransform, ['simplify', SOURCE, LIGHT, '--ratio', SIMPLIFY_RATIO, '--error', '0.001'], { stdio: 'inherit' });

const browser = await chromium.launch(process.env.CHROMIUM_PATH ? { executablePath: process.env.CHROMIUM_PATH } : {});
try {
  const page = await browser.newPage();
  page.on('console', (m) => { if (m.type() === 'error') console.error('[browser]', m.text()); });
  await page.goto(`${base}/tools/quicklook/convert.html`);
  await page.waitForFunction(() => window.converterReady === true, null, { timeout: 60_000 });

  for (const { name, heightM } of SIZES) {
    const b64 = await page.evaluate(([url, h, t]) => window.convert(url, h, t), [`${base}${GLB}`, heightM, MAX_TEXTURE]);
    const target = join(OUT, `DinoRush-${name}.usdz`);
    await writeFile(target, Buffer.from(b64, 'base64'));
    const { size } = await stat(target);
    console.log(`✔ ${name.padEnd(6)} ${heightM.toFixed(1)} m  →  ${target}  (${(size / 1e6).toFixed(1)} MB)`);
  }
} finally {
  await browser.close();
  server.close();
}
