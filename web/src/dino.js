// Procedural T-Rex controller: a port of DinoController.kt from the Android app.
// The GLB is a static mesh (no skeleton, no clips), so the reveal, hop-run gait,
// breathing idle and roar are all transform animation on two nodes:
//   rig (position + heading + tilt)  →  body (scale)
// The model faces -Z and its feet sit at y = 0. Height at scale 1 is 0.836 m.

import * as THREE from 'three';

export const MODEL_HEIGHT = 0.836;
const REVEAL_TIME = 2.2;
const ROAR_TIME = 1.3;
const DEG = Math.PI / 180;

export const SIZES = {
  XL: { label: 'XL', info: 'XL · 5 m tall', height: 5.0, speed: 3.2 },
  INDOOR: { label: 'Indoor', info: '1.6 m tall', height: 1.6, speed: 1.3 },
  TOY: { label: 'Toy', info: '30 cm tall', height: 0.3, speed: 0.35 }
};
export const SIZE_ORDER = ['XL', 'INDOOR', 'TOY'];

export const yawTowards = (dx, dz) => Math.atan2(-dx, -dz);

function lerpAngle(a, b, t) {
  let d = (b - a) % (Math.PI * 2);
  if (d > Math.PI) d -= Math.PI * 2;
  if (d < -Math.PI) d += Math.PI * 2;
  return a + d * t;
}

function easeOutBack(u) {
  const c1 = 1.70158;
  const c3 = c1 + 1;
  const x = u - 1;
  return 1 + c3 * x * x * x + c1 * x * x;
}

export class Dino {
  /**
   * @param {THREE.Object3D} model loaded glTF scene
   * @param {{roar:(v:number)=>void, step:(v:number,pitch:number)=>void, rumble:()=>void}} fx
   */
  constructor(model, fx) {
    this.fx = fx;
    this.rig = new THREE.Group();
    this.body = new THREE.Group();
    this.body.add(model);
    this.rig.add(this.body);
    this.rig.visible = false;

    this.materials = [];
    model.traverse((o) => {
      if (o.isMesh) {
        o.castShadow = true;
        o.receiveShadow = true;
        (Array.isArray(o.material) ? o.material : [o.material]).forEach((m) => this.materials.push(m));
      }
    });

    this.state = 'HIDDEN';
    this.size = 'XL';
    this.onRevealDone = null;
    this.base = new THREE.Vector3();
    this.ox = 0; this.oz = 0;
    this.heading = 0;
    this.scaleNow = SIZES[this.size].height / MODEL_HEIGHT;
    this.revealT = 0; this.roarT = 0; this.gait = 0; this.moveAmt = 0; this.clock = 0;
    this.path = [];
  }

  get spec() { return SIZES[this.size]; }
  get queued() { return this.path.length; }
  get position() { return new THREE.Vector3(this.base.x + this.ox, this.base.y, this.base.z + this.oz); }

  setGhost(on) {
    this.materials.forEach((m) => {
      m.transparent = on;
      m.opacity = on ? 0.55 : 1;
      m.needsUpdate = true;
    });
  }

  showPreview(point, camPos) {
    if (this.state !== 'PREVIEW') this.setGhost(true);
    this.state = 'PREVIEW';
    this.base.copy(point);
    this.ox = 0; this.oz = 0;
    this.heading = yawTowards(camPos.x - point.x, camPos.z - point.z);
    this.rig.visible = true;
  }

  hidePreview() {
    if (this.state === 'PREVIEW') { this.state = 'HIDDEN'; this.rig.visible = false; }
  }

  place(point, camPos) {
    this.setGhost(false);
    this.base.copy(point);
    this.ox = 0; this.oz = 0;
    this.heading = yawTowards(camPos.x - point.x, camPos.z - point.z);
    this.path = [];
    this.revealT = 0;
    this.state = 'REVEAL';
    this.rig.visible = true;
    this.fx.rumble();
  }

  skipReveal() { if (this.state === 'REVEAL') this.revealT = REVEAL_TIME; }

  roar(distance = 2) {
    if (this.state !== 'LIVE') return;
    this.roarT = ROAR_TIME;
    this.fx.roar(this.volumeFor(distance));
  }

  addWaypoint(point) {
    if (this.state === 'LIVE') this.path.push([point.x - this.base.x, point.z - this.base.z]);
  }

  clearPath() { this.path = []; }

  /** A lap around a circle in front of the dinosaur. */
  runLoop() {
    if (this.state !== 'LIVE') return;
    this.path = [];
    const r = Math.max(1.0, this.spec.height * 1.3);
    const cx = this.ox - Math.sin(this.heading) * r;
    const cz = this.oz - Math.cos(this.heading) * r;
    const a0 = Math.atan2(this.ox - cx, this.oz - cz);
    for (let i = 1; i <= 12; i++) {
      const a = a0 + (i * Math.PI * 2) / 12;
      this.path.push([cx + r * Math.sin(a), cz + r * Math.cos(a)]);
    }
  }

  volumeFor(dist) { return Math.min(1, Math.max(0.12, (1.6 * this.spec.height) / Math.max(dist, 0.3))); }

  /** Call every frame. Returns the camera → dinosaur distance in metres. */
  update(dt, camPos) {
    if (this.state === 'HIDDEN') return 0;
    this.clock += dt;
    const spec = this.spec;
    const h = spec.height;
    const target = h / MODEL_HEIGHT;
    this.scaleNow += (target - this.scaleNow) * Math.min(1, dt * 5);

    let s = this.scaleNow;
    let pitch = 0, roll = 0, hop = 0;
    const px = this.base.x + this.ox;
    const pz = this.base.z + this.oz;
    const dist = Math.hypot(camPos.x - px, camPos.z - pz);

    if (this.state === 'REVEAL') {
      this.revealT += dt;
      const u = Math.min(1, Math.max(0, (this.revealT - 0.45) / 1.3));
      s = this.scaleNow * Math.max(0.001, easeOutBack(u));
      roll = Math.sin(this.revealT * 55) * 6 * DEG * (1 - u);
      pitch = Math.sin(this.revealT * 41) * 3 * DEG * (1 - u);
      if (this.revealT >= REVEAL_TIME) {
        this.state = 'LIVE';
        this.roarT = ROAR_TIME;
        this.fx.roar(this.volumeFor(dist));
        if (this.onRevealDone) this.onRevealDone();
      }
    } else if (this.state === 'LIVE') {
      let moving = false;
      const next = this.path[0];
      if (next) {
        const dx = next[0] - this.ox;
        const dz = next[1] - this.oz;
        const d = Math.hypot(dx, dz);
        if (d < 0.06 * h + 0.03) {
          this.path.shift();
        } else {
          moving = true;
          const step = Math.min(d, spec.speed * dt);
          this.ox += (dx / d) * step;
          this.oz += (dz / d) * step;
          this.heading = lerpAngle(this.heading, yawTowards(dx, dz), Math.min(1, dt * 7));
          const before = Math.sin(this.gait);
          this.gait += (dt * spec.speed / (0.45 * h)) * Math.PI;
          const after = Math.sin(this.gait);
          if (before * after <= 0) this.fx.step(this.volumeFor(dist), 1.25 - h * 0.1);
        }
      }
      this.moveAmt += ((moving ? 1 : 0) - this.moveAmt) * Math.min(1, dt * 6);
      hop = Math.abs(Math.sin(this.gait)) * 0.07 * h * this.moveAmt;
      roll += Math.sin(this.gait) * 7 * DEG * this.moveAmt;
      pitch -= 7 * DEG * this.moveAmt; // lean into the run
    }

    if (this.roarT > 0) {
      this.roarT = Math.max(0, this.roarT - dt);
      const k = Math.sin(Math.PI * (1 - this.roarT / ROAR_TIME));
      pitch += 16 * DEG * k; // head up
      s *= 1 + 0.05 * k;
    }

    const breathe = 1 + 0.014 * Math.sin(this.clock * 2.3);
    this.rig.position.set(px, this.base.y + hop, pz);
    this.rig.rotation.set(pitch, this.heading, roll, 'YXZ');
    this.body.scale.set(s, s * breathe, s);
    return dist;
  }
}
