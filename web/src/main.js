// Dino Rush AR: web edition.
// AR mode:      8th Wall engine (SLAM world tracking) + three.js, in iPhone Safari and Android Chrome.
// Preview mode: plain three.js scene for desktops or phones without camera/motion access.

import * as THREE from 'three';
import { GLTFLoader } from 'three/addons/loaders/GLTFLoader.js';
import { MeshoptDecoder } from 'three/addons/libs/meshopt_decoder.module.js';
import { RoomEnvironment } from 'three/addons/environments/RoomEnvironment.js';
import { Dino, SIZES, SIZE_ORDER } from './dino.js';
import { Sfx } from './audio.js';

window.THREE = THREE; // XR8.Threejs builds its scene from window.THREE

const $ = (id) => document.getElementById(id);
const canvas = $('scene');
const CAMERA_HEIGHT = 1.4; // metres: initial phone height for responsive-scale tracking

// ---------------------------------------------------------------- state
const sfx = new Sfx();
const app = {
  mode: null,            // 'AR' | 'PREVIEW'
  phase: 'WELCOME',      // WELCOME | PLACE | REVEAL | LIVE | SHARE
  tool: 'PATH',
  size: 'XL',
  groundHit: null,
  tracking: 'NORMAL',
  distance: 0,
  shotUrl: null,
  ui: {}                 // last rendered strings (avoid DOM churn every frame)
};
let world = null;        // { scene, camera, renderer, dino, ... }

// ---------------------------------------------------------------- loading
const loader = new GLTFLoader();
loader.setMeshoptDecoder(MeshoptDecoder);
const modelReady = loader.loadAsync('./assets/dino.glb').then((g) => g.scene);
const xrReady = new Promise((resolve) => {
  if (window.XR8) resolve(window.XR8);
  else window.addEventListener('xrloaded', () => resolve(window.XR8), { once: true });
});

modelReady
  .then(() => { $('btn-start').disabled = false; $('btn-start').textContent = 'Start AR'; })
  .catch((e) => showError('The dinosaur failed to load', `Check your connection and reload the page. (${e.message})`, false));

// ---------------------------------------------------------------- ui helpers
const show = (id, on = true) => $(id).classList.toggle('hidden', !on);
const setText = (id, text) => { if (app.ui[id] !== text) { app.ui[id] = text; $(id).textContent = text; } };

function setPhase(phase) {
  app.phase = phase;
  show('welcome', phase === 'WELCOME');
  show('hud', phase !== 'WELCOME' && phase !== 'SHARE');
  show('place', phase === 'PLACE');
  show('reveal', phase === 'REVEAL');
  show('live', phase === 'LIVE');
  show('share', phase === 'SHARE');
  show('safety', phase === 'LIVE' && app.mode === 'AR');
  show('preview-badge', app.mode === 'PREVIEW' && phase !== 'SHARE');
  if (world) world.reticle.visible = false;
}

function showError(title, text, allowPreview = true) {
  show('loading', false);
  $('error-title').textContent = title;
  $('error-text').textContent = text;
  show('btn-error-preview', allowPreview);
  show('error', true);
}

function setSize(key) {
  app.size = key;
  if (world) world.dino.size = key;
  document.querySelectorAll('.segmented button').forEach((b) => b.setAttribute('aria-checked', String(b.dataset.size === key)));
  $('size-info').textContent = SIZES[key].info;
  $('tool-size-label').textContent = SIZES[key].label;
  show('xl-warning', key === 'XL');
}

function setTool(tool) {
  app.tool = tool;
  document.querySelectorAll('.tool').forEach((b) => b.classList.toggle('on', b.dataset.tool === tool));
}

// ---------------------------------------------------------------- world
function buildWorld(scene, camera, renderer, model) {
  renderer.outputColorSpace = THREE.SRGBColorSpace;
  renderer.toneMapping = THREE.ACESFilmicToneMapping;
  renderer.toneMappingExposure = 1.0;
  renderer.shadowMap.enabled = true;
  renderer.shadowMap.type = THREE.PCFSoftShadowMap;

  // Image-based lighting for believable PBR reflections
  const pmrem = new THREE.PMREMGenerator(renderer);
  scene.environment = pmrem.fromScene(new RoomEnvironment(), 0.04).texture;
  scene.environmentIntensity = 0.7;
  pmrem.dispose();

  const hemi = new THREE.HemisphereLight(0xffffff, 0x3a4a2a, 0.9);
  scene.add(hemi);
  const sun = new THREE.DirectionalLight(0xffffff, 2.0);
  sun.castShadow = true;
  sun.shadow.mapSize.set(2048, 2048);
  sun.shadow.bias = -0.0004;
  sun.shadow.normalBias = 0.02;
  scene.add(sun, sun.target);

  // Invisible floor that only shows the dinosaur's shadow
  const catcher = new THREE.Mesh(
    new THREE.PlaneGeometry(400, 400),
    app.mode === 'AR'
      ? new THREE.ShadowMaterial({ opacity: 0.38 })
      : new THREE.MeshStandardMaterial({ color: 0x6e8a48, roughness: 1 })
  );
  catcher.rotation.x = -Math.PI / 2;
  catcher.receiveShadow = true;
  scene.add(catcher);

  // Placement reticle
  const reticle = new THREE.Group();
  const ring = new THREE.Mesh(new THREE.RingGeometry(0.16, 0.2, 48), new THREE.MeshBasicMaterial({ color: 0xc6f24e }));
  const dot = new THREE.Mesh(new THREE.CircleGeometry(0.12, 32), new THREE.MeshBasicMaterial({ color: 0xc6f24e, transparent: true, opacity: 0.3 }));
  [ring, dot].forEach((m) => { m.rotation.x = -Math.PI / 2; reticle.add(m); });
  reticle.position.y = 0.003;
  reticle.visible = false;
  scene.add(reticle);

  const dino = new Dino(model, sfx);
  dino.size = app.size;
  dino.onRevealDone = () => setPhase('LIVE');
  scene.add(dino.rig);

  world = {
    scene, camera, renderer, dino, hemi, sun, reticle,
    ground: new THREE.Plane(new THREE.Vector3(0, 1, 0), 0),
    raycaster: new THREE.Raycaster(),
    camPos: new THREE.Vector3(),
    lastTime: performance.now(),
    exposure: 0
  };
}

/** Ray from a screen point (normalized device coords) to the floor plane y = 0. */
function groundAt(ndcX, ndcY) {
  const { raycaster, camera, ground } = world;
  raycaster.setFromCamera({ x: ndcX, y: ndcY }, camera);
  const p = new THREE.Vector3();
  if (!raycaster.ray.intersectPlane(ground, p)) return null;
  if (p.distanceTo(camera.position) > 60) return null;
  return p;
}

function frame() {
  const now = performance.now();
  const dt = Math.min(0.1, (now - world.lastTime) / 1000);
  world.lastTime = now;
  const { camera, dino, reticle, sun, hemi } = world;
  world.camPos.copy(camera.position);

  if (app.phase === 'PLACE') {
    let hit = app.tracking === 'LIMITED' ? null : groundAt(0, 0);
    if (hit) {
      // Keep big dinosaurs far enough away to fit on screen (XL needs about 6 m).
      const minDist = SIZES[app.size].height * 1.2;
      const flat = new THREE.Vector3(hit.x - camera.position.x, 0, hit.z - camera.position.z);
      const d = flat.length();
      if (d > 0.001 && d < minDist) hit.addScaledVector(flat.normalize(), minDist - d);
    }
    app.groundHit = hit;
    reticle.visible = !!hit;
    if (hit) {
      reticle.position.set(hit.x, 0.003, hit.z);
      reticle.scale.setScalar(Math.max(1, SIZES[app.size].height * 0.35));
      dino.showPreview(hit, world.camPos);
    } else {
      dino.hidePreview();
    }
    const btn = $('btn-place');
    btn.disabled = !hit;
    setText('btn-place', hit ? 'Place T‑Rex here' : 'Point at the floor');
    setText('status', app.tracking === 'LIMITED' ? 'Move your phone slowly…' : hit ? '✓ Ground found' : 'Point at the floor');
  }

  app.distance = dino.update(dt, world.camPos);

  // Keep the shadow camera wrapped around the dinosaur at any size
  const h = SIZES[app.size].height;
  const p = dino.position;
  sun.position.set(p.x + 1.6 * h, p.y + 4 * h, p.z + 1.2 * h);
  sun.target.position.copy(p);
  const cam = sun.shadow.camera;
  const r = Math.max(1, h * 1.6);
  if (cam.right !== r) {
    cam.left = -r; cam.right = r; cam.top = r; cam.bottom = -r;
    cam.near = 0.05; cam.far = h * 12 + 5;
    cam.updateProjectionMatrix();
  }

  // Room-matched brightness (8th Wall light estimation, exposure ≈ -1…1)
  const k = THREE.MathUtils.clamp(1 + world.exposure, 0.45, 1.6);
  sun.intensity = 2.0 * k;
  hemi.intensity = 0.9 * k;

  if (app.phase === 'REVEAL') setText('status', 'Something’s coming…');
  if (app.phase === 'LIVE') {
    setText('status', `${app.distance.toFixed(1)} m away · ${SIZES[app.size].label}`);
    const q = dino.queued;
    setText('hint', app.tool === 'ROAR'
      ? 'Tap anywhere to roar'
      : q > 0 ? `Running to ${q} spot${q === 1 ? '' : 's'} · tap to add more` : 'Tap the ground: it runs to each spot');
    show('btn-stop', q > 0);
  }
}

// ---------------------------------------------------------------- AR mode (8th Wall)
function fitCanvas() {
  const dpr = Math.min(window.devicePixelRatio || 1, 2);
  canvas.width = Math.round(window.innerWidth * dpr);
  canvas.height = Math.round(window.innerHeight * dpr);
}

async function askMotionPermission() {
  for (const E of [window.DeviceMotionEvent, window.DeviceOrientationEvent]) {
    if (E && typeof E.requestPermission === 'function') {
      try { if ((await E.requestPermission()) !== 'granted') return false; } catch { return false; }
    }
  }
  return true;
}

async function startAR() {
  // Both permission prompts must start inside the tap (iOS rule), before any other await.
  const motion = askMotionPermission();
  const audio = sfx.unlock().catch(() => {});
  show('loading', true);
  setText('loading-text', 'Starting the camera…');
  if (!(await motion)) {
    return showError('Motion access is needed', 'AR uses your phone’s motion sensors. Reload the page and tap “Allow” when asked.');
  }
  await audio;

  const timeout = new Promise((_, fail) => setTimeout(() => fail(new Error('timeout')), 25000));
  let XR8, model;
  try {
    [XR8, model] = await Promise.race([Promise.all([xrReady, modelReady]), timeout]);
  } catch {
    return showError('AR engine didn’t load', 'Check your connection and reload the page.');
  }

  app.mode = 'AR';
  fitCanvas();
  window.addEventListener('resize', fitCanvas);

  XR8.XrController.configure({ scale: 'responsive', enableLighting: true });
  XR8.CanvasScreenshot.configure({ maxDimension: 1920, jpgCompression: 90 });
  XR8.addCameraPipelineModules([
    XR8.GlTextureRenderer.pipelineModule(),   // draws the camera feed
    XR8.Threejs.pipelineModule(),             // three.js scene driven by tracking
    XR8.XrController.pipelineModule(),        // 6DoF SLAM world tracking
    XR8.CanvasScreenshot.pipelineModule(),    // photo capture
    {
      name: 'dino-rush',
      onStart: () => {
        const { scene, camera, renderer } = XR8.Threejs.xrScene();
        buildWorld(scene, camera, renderer, model);
        camera.position.set(0, CAMERA_HEIGHT, 0);
        XR8.XrController.updateCameraProjectionMatrix({ origin: camera.position, facing: camera.quaternion });
        show('loading', false);
        setPhase('PLACE');
      },
      onUpdate: ({ processCpuResult }) => {
        const reality = processCpuResult && processCpuResult.reality;
        if (reality) {
          if (reality.trackingStatus) app.tracking = reality.trackingStatus;
          if (reality.lighting && typeof reality.lighting.exposure === 'number') world.exposure = reality.lighting.exposure;
        }
        if (world) frame();
      },
      onCameraStatusChange: ({ status }) => {
        if (status === 'requesting') setText('loading-text', 'Allow camera access to continue…');
        if (status === 'failed') {
          showError('Camera access was blocked', 'Allow the camera for this site (iPhone: Settings › Apps › Safari › Camera), then reload the page.');
        }
      },
      onException: (e) => {
        console.error(e);
        showError('AR isn’t supported here', 'Open this page in Safari on iPhone or Chrome on Android. You can still try the 3D preview.');
      }
    }
  ]);

  try {
    XR8.run({
      canvas,
      webgl2: true,
      allowedDevices: XR8.XrConfig.device().MOBILE_AND_HEADSETS
    });
  } catch (e) {
    console.error(e);
    showError('AR isn’t supported here', 'Open this page in Safari on iPhone or Chrome on Android. You can still try the 3D preview.');
  }
}

// ---------------------------------------------------------------- Preview mode (no camera)
async function startPreview() {
  show('error', false);
  show('loading', true);
  setText('loading-text', 'Loading the dinosaur…');
  sfx.unlock().catch(() => {});
  let model;
  try { model = await modelReady; } catch { return; }

  app.mode = 'PREVIEW';
  const renderer = new THREE.WebGLRenderer({ canvas, antialias: true, preserveDrawingBuffer: true });
  // Automated tests render in software: keep them light.
  renderer.setPixelRatio(navigator.webdriver ? 1 : Math.min(window.devicePixelRatio || 1, 2));
  const scene = new THREE.Scene();
  scene.background = new THREE.Color(0xbfd0d8);
  scene.fog = new THREE.Fog(0xbfd0d8, 30, 120);
  const camera = new THREE.PerspectiveCamera(60, 1, 0.01, 1000);
  camera.position.set(0, CAMERA_HEIGHT, 0);
  const look = { yaw: 0, pitch: -0.26 };
  const applyLook = () => camera.rotation.set(look.pitch, look.yaw, 0, 'YXZ');
  applyLook();

  const resize = () => {
    renderer.setSize(window.innerWidth, window.innerHeight, false);
    camera.aspect = window.innerWidth / window.innerHeight;
    camera.updateProjectionMatrix();
  };
  resize();
  window.addEventListener('resize', resize);

  buildWorld(scene, camera, renderer, model);
  const grid = new THREE.GridHelper(80, 80, 0x557040, 0x5d7a45);
  grid.position.y = 0.002;
  scene.add(grid);

  // Drag to look around
  canvas.addEventListener('pointermove', (e) => {
    if (!drag || e.pointerType === 'mouse' && e.buttons === 0) return;
    look.yaw -= e.movementX * 0.004;
    look.pitch = THREE.MathUtils.clamp(look.pitch - e.movementY * 0.004, -1.3, 0.2);
    applyLook();
  });

  renderer.setAnimationLoop(() => { frame(); renderer.render(scene, camera); });
  world.previewRenderer = renderer;
  show('loading', false);
  setPhase('PLACE');
}

// ---------------------------------------------------------------- input
let drag = null;
canvas.addEventListener('pointerdown', (e) => { drag = { x: e.clientX, y: e.clientY, moved: false }; });
canvas.addEventListener('pointermove', (e) => {
  if (drag && Math.hypot(e.clientX - drag.x, e.clientY - drag.y) > 10) drag.moved = true;
});
canvas.addEventListener('pointerup', (e) => {
  const wasTap = drag && !drag.moved;
  drag = null;
  if (!wasTap || !world) return;
  const ndcX = (e.clientX / window.innerWidth) * 2 - 1;
  const ndcY = -(e.clientY / window.innerHeight) * 2 + 1;
  if (app.phase === 'PLACE' && app.groundHit) return placeDino();
  if (app.phase === 'LIVE') {
    if (app.tool === 'ROAR') return world.dino.roar(app.distance);
    const p = groundAt(ndcX, ndcY);
    if (p) world.dino.addWaypoint(p);
  }
});

function placeDino() {
  if (!app.groundHit) return;
  world.reticle.visible = false;
  world.dino.place(app.groundHit, world.camPos);
  setPhase('REVEAL');
}

function takePhoto() {
  show('flash', true);
  setTimeout(() => show('flash', false), 160);
  const done = (url) => { app.shotUrl = url; $('shot').src = url; $('btn-download').href = url; setPhase('SHARE'); };
  if (app.mode === 'AR') {
    window.XR8.CanvasScreenshot.takeScreenshot()
      .then((b64) => done(b64.startsWith('data:') ? b64 : `data:image/jpeg;base64,${b64}`))
      .catch(() => alert('Couldn’t take the photo, please try again.'));
  } else {
    done(canvas.toDataURL('image/jpeg', 0.92));
  }
}

async function sharePhoto() {
  if (!app.shotUrl) return;
  const blob = await (await fetch(app.shotUrl)).blob();
  const file = new File([blob], 'dino-rush.jpg', { type: 'image/jpeg' });
  if (navigator.canShare && navigator.canShare({ files: [file] })) {
    try { await navigator.share({ files: [file], title: 'Dino Rush AR' }); } catch { /* cancelled */ }
  } else {
    $('btn-download').click();
  }
}

// ---------------------------------------------------------------- buttons
$('btn-start').addEventListener('click', startAR);
$('btn-preview').addEventListener('click', startPreview);
$('btn-error-preview').addEventListener('click', () => {
  if (app.mode === 'AR') { sessionStorage.setItem('dino-preview', '1'); location.reload(); } else startPreview();
});
$('btn-error-back').addEventListener('click', () => location.reload());
$('btn-close').addEventListener('click', () => location.reload());
$('btn-place').addEventListener('click', placeDino);
$('btn-skip').addEventListener('click', () => world && world.dino.skipReveal());
$('btn-shutter').addEventListener('click', takePhoto);
$('btn-share').addEventListener('click', sharePhoto);
$('btn-share-back').addEventListener('click', () => setPhase('LIVE'));
$('btn-again').addEventListener('click', () => setPhase('LIVE'));
$('btn-stop').addEventListener('click', () => world && world.dino.clearPath());
$('btn-recenter').addEventListener('click', () => {
  if (app.mode === 'AR') window.XR8.XrController.recenter();
  world.dino.clearPath();
  setPhase('PLACE');
});
$('btn-sound').addEventListener('click', () => {
  sfx.enabled = !sfx.enabled;
  $('btn-sound').setAttribute('aria-pressed', String(sfx.enabled));
  $('btn-sound').setAttribute('aria-label', sfx.enabled ? 'Sound on' : 'Sound off');
});
document.querySelectorAll('.segmented button').forEach((b) => b.addEventListener('click', () => setSize(b.dataset.size)));
document.querySelectorAll('.tool').forEach((b) => b.addEventListener('click', () => {
  const t = b.dataset.tool;
  if (t === 'ROAR') { setTool('ROAR'); world.dino.roar(app.distance); }
  if (t === 'PATH') setTool('PATH');
  if (t === 'SIZE') setSize(SIZE_ORDER[(SIZE_ORDER.indexOf(app.size) + 1) % SIZE_ORDER.length]);
  if (t === 'RUN') { setTool('PATH'); world.dino.runLoop(); }
}));

setSize('XL');
setPhase('WELCOME');
if (sessionStorage.getItem('dino-preview')) { sessionStorage.removeItem('dino-preview'); startPreview(); }

// Debug hook for automated smoke tests
window.__dino = { app, get world() { return world; }, setSize, placeDino, takePhoto };
