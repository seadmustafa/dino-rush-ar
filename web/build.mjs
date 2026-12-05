// Builds the static web AR site into dist/web (repo root), ready for GitHub Pages.
//   cd web && npm ci && npm run build
import { cp, mkdir, rm, writeFile, stat } from 'node:fs/promises';
import { execFileSync } from 'node:child_process';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const WEB = dirname(fileURLToPath(import.meta.url));
const ROOT = resolve(WEB, '..');
const OUT = join(ROOT, 'dist', 'web');
const NM = join(WEB, 'node_modules');

const copy = (from, to) => cp(from, join(OUT, to), { recursive: true });

await rm(OUT, { recursive: true, force: true });
await mkdir(join(OUT, 'assets'), { recursive: true });

// 1. App source
await cp(join(WEB, 'src'), OUT, { recursive: true });

// 2. three.js: only the modules the app imports, keeping their relative paths
for (const f of [
  'build/three.module.js',
  'examples/jsm/loaders/GLTFLoader.js',
  'examples/jsm/utils/BufferGeometryUtils.js',
  'examples/jsm/libs/meshopt_decoder.module.js',
  'examples/jsm/environments/RoomEnvironment.js',
  'LICENSE'
]) await copy(join(NM, 'three', f), join('vendor/three', f));

// 3. 8th Wall engine binary, unmodified, with its license (attribution requirement)
await copy(join(NM, '@8thwall', 'engine-binary', 'dist'), 'external/xr');

// 4. Web-optimized model: 50 % triangles, meshopt geometry, 1024 px WebP textures (16 MB → < 1 MB)
execFileSync(join(NM, '.bin', 'gltf-transform'), [
  'optimize', join(ROOT, 'app/src/main/assets/models/dino.glb'), join(OUT, 'assets/dino.glb'),
  '--compress', 'meshopt', '--texture-compress', 'webp', '--texture-size', '1024',
  '--simplify-ratio', '0.5', '--simplify-error', '0.001'
], { stdio: 'inherit' });

// 5. Sounds and artwork shared with the Android app
await copy(join(ROOT, 'app/src/main/res/raw/roar.wav'), 'assets/roar.wav');
await copy(join(ROOT, 'app/src/main/res/raw/step.wav'), 'assets/step.wav');
await copy(join(ROOT, 'app/src/main/assets/dino_hero.png'), 'assets/dino_hero.png');
await copy(join(ROOT, 'app/src/main/res/mipmap-xxxhdpi/ic_launcher.png'), 'assets/icon.png');
await copy(join(ROOT, 'docs/banner.png'), 'assets/og.png');

// 6. GitHub Pages: serve files as-is
await writeFile(join(OUT, '.nojekyll'), '');

const { size } = await stat(join(OUT, 'assets/dino.glb'));
console.log(`✔ Built ${OUT}  (model ${(size / 1024).toFixed(0)} KB)`);
