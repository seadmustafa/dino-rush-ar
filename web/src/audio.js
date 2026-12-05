// Sound + haptics. Web Audio must be unlocked from a user gesture (iOS Safari),
// so call `unlock()` inside the Start button's click handler.

export class Sfx {
  constructor() {
    this.ctx = null;
    this.buffers = {};
    this.enabled = true;
  }

  async unlock() {
    if (!this.ctx) {
      const Ctx = window.AudioContext || window.webkitAudioContext;
      if (!Ctx) return;
      this.ctx = new Ctx();
    }
    if (this.ctx.state === 'suspended') await this.ctx.resume();
    // Play a silent buffer: required once on older iOS to fully unlock output.
    const silent = this.ctx.createBuffer(1, 1, 22050);
    const src = this.ctx.createBufferSource();
    src.buffer = silent;
    src.connect(this.ctx.destination);
    src.start(0);
    await Promise.all([this.load('roar', './assets/roar.wav'), this.load('step', './assets/step.wav')]);
  }

  async load(name, url) {
    if (this.buffers[name] || !this.ctx) return;
    try {
      const data = await (await fetch(url)).arrayBuffer();
      this.buffers[name] = await new Promise((ok, fail) => this.ctx.decodeAudioData(data, ok, fail));
    } catch (e) {
      console.warn('sound failed to load', name, e);
    }
  }

  play(name, volume = 1, rate = 1) {
    if (!this.enabled || !this.ctx || !this.buffers[name]) return;
    const src = this.ctx.createBufferSource();
    src.buffer = this.buffers[name];
    src.playbackRate.value = Math.min(2, Math.max(0.5, rate));
    const gain = this.ctx.createGain();
    gain.gain.value = volume;
    src.connect(gain).connect(this.ctx.destination);
    src.start();
  }

  vibrate(pattern) {
    if (this.enabled && navigator.vibrate) navigator.vibrate(pattern); // Android only; iOS ignores it
  }

  // Interface used by Dino
  roar = (v) => { this.play('roar', v); this.vibrate([120, 60, 420]); };
  step = (v, pitch) => { this.play('step', v, pitch); if (v > 0.15) this.vibrate(40); };
  rumble = () => this.vibrate([90, 70, 110, 60, 160, 50, 260]);
}
