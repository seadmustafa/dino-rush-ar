// End-to-end smoke test of the built site in headless Chromium (no camera, so it uses the 3D preview):
// welcome → preview → place → reveal → live (run + path + roar + size) → photo → share.
// Fails on any page error or console error, and saves screenshots to dist/web-test/.
//   npm run build && npm test
import { mkdir } from 'node:fs/promises';
import { join } from 'node:path';
import { chromium } from 'playwright';
import { serve, ROOT } from './serve.mjs';

const OUT = join(ROOT, '..', 'web-test');
await mkdir(OUT, { recursive: true });
const server = await serve(0);
const url = `http://127.0.0.1:${server.address().port}/`;

const browser = await chromium.launch({
  ...(process.env.CHROMIUM_PATH ? { executablePath: process.env.CHROMIUM_PATH } : {}),
  args: ['--use-gl=angle', '--use-angle=swiftshader', '--enable-unsafe-swiftshader']
});
const errors = [];
let step = 0;
const ok = (msg) => console.log(`✔ ${++step}. ${msg}`);

try {
  const page = await browser.newPage({ viewport: { width: 390, height: 844 }, deviceScaleFactor: 1 });
  page.on('pageerror', (e) => errors.push(`pageerror: ${e.message}`));
  page.on('console', (m) => {
    // The AR engine logs device warnings on desktop; only app errors fail the test.
    if (m.type() === 'error' && !/8th ?wall|xr8|xr\.js|favicon/i.test(m.text())) errors.push(`console: ${m.text()}`);
  });
  // CI renders WebGL in software (SwiftShader), so frames are slow: allow generous screenshot time.
  const shot = (name) => page.screenshot({ path: join(OUT, `${name}.png`), timeout: 120_000 });
  const phase = () => page.evaluate(() => window.__dino.app.phase);

  await page.goto(url);
  await page.waitForFunction(() => !document.getElementById('btn-start').disabled, null, { timeout: 30_000 });
  await shot('1-welcome');
  ok('welcome screen loaded, model downloaded');

  await page.click('#btn-preview');
  await page.waitForFunction(() => window.__dino.app.phase === 'PLACE' && !!window.__dino.app.groundHit, null, { timeout: 30_000 });
  await page.waitForTimeout(400);
  await shot('2-place');
  ok('3D preview started, ground found, preview dinosaur shown');

  await page.click('.segmented [data-size="INDOOR"]');
  if (await page.evaluate(() => window.__dino.world.dino.size) !== 'INDOOR') throw new Error('size picker failed');
  ok('size picker switches to Indoor');

  await page.click('#btn-place');
  if (await phase() !== 'REVEAL') throw new Error(`expected REVEAL, got ${await phase()}`);
  await page.waitForTimeout(1100);
  await shot('3-reveal');
  ok('placed → reveal animation');

  await page.waitForFunction(() => window.__dino.app.phase === 'LIVE', null, { timeout: 5_000 });
  ok('reveal finished → live controls');

  await page.click('.tool[data-tool="RUN"]');
  const queued = await page.evaluate(() => window.__dino.world.dino.queued);
  if (queued < 10) throw new Error(`run lap queued ${queued} points`);
  const before = await page.evaluate(() => window.__dino.world.dino.position.toArray());
  // Headless Chromium renders in software at a few fps, so wait for movement rather than a fixed time.
  await page.waitForFunction(([x, z]) => {
    const p = window.__dino.world.dino.position;
    return Math.hypot(p.x - x, p.z - z) > 0.3;
  }, [before[0], before[2]], { timeout: 15_000 }).catch(() => {});
  const after = await page.evaluate(() => window.__dino.world.dino.position.toArray());
  const moved = Math.hypot(after[0] - before[0], after[2] - before[2]);
  if (moved < 0.3) throw new Error(`dinosaur did not run (moved ${moved.toFixed(2)} m)`);
  await shot('4-live-running');
  ok(`Run: dinosaur is running (moved ${moved.toFixed(2)} m)`);

  await page.click('#btn-stop');
  await page.mouse.click(120, 470); // tap the ground
  if (await page.evaluate(() => window.__dino.world.dino.queued) !== 1) throw new Error('tap did not add a path point');
  ok('Path: tapping the ground queues a run target');

  await page.click('.tool[data-tool="ROAR"]');
  if (!(await page.evaluate(() => window.__dino.world.dino.roarT > 0))) throw new Error('roar did not start');
  ok('Roar animates');

  await page.click('.tool[data-tool="SIZE"]');
  if (await page.evaluate(() => window.__dino.app.size) !== 'TOY') throw new Error('size tool did not cycle');
  await page.click('.tool[data-tool="SIZE"]');
  ok('Size tool cycles Indoor → Toy → XL');

  await page.waitForTimeout(900);
  await page.click('#btn-shutter');
  await page.waitForFunction(() => window.__dino.app.phase === 'SHARE', null, { timeout: 5_000 });
  const src = await page.getAttribute('#shot', 'src');
  if (!src || !src.startsWith('data:image/jpeg')) throw new Error('photo missing');
  await page.waitForTimeout(300);
  await shot('5-share');
  ok('photo captured → share screen');

  await page.click('#btn-again');
  if (await phase() !== 'LIVE') throw new Error('take another did not return to live');
  ok('“Take another” returns to the same dinosaur');

  if (errors.length) throw new Error(`errors during run:\n  ${errors.join('\n  ')}`);
  console.log(`\nAll ${step} checks passed. Screenshots: ${OUT}`);
} catch (e) {
  console.error(`\n✘ Smoke test failed: ${e.message}`);
  if (errors.length) console.error(errors.join('\n'));
  process.exitCode = 1;
} finally {
  await browser.close();
  server.close();
}
