// Procedural Web Audio API sound effects engine for LearnVisually AI Web.
// Includes metallic Electric Bell synthesis, Vacuum Pump suction, Echo Ping, Wave Pulse,
// dynamic gainMultiplier fading (for Bell Jar vacuum experiments), and honest AudioContext diagnostics.

class WebSoundEngine {
  constructor() {
    this.ctx = null;
    this.enabled = true;
    this.volume = 0.78;
    this.lastPlayedByCue = {};
  }

  ensureContext() {
    if (typeof window === "undefined") return null;
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) return null;
    if (!this.ctx) {
      this.ctx = new AudioCtx();
    }
    if (this.ctx.state === "suspended") {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  getDiagnostics() {
    if (typeof window === "undefined") {
      return { supported: false, state: "unavailable", sampleRate: 0 };
    }
    const AudioCtx = window.AudioContext || window.webkitAudioContext;
    if (!AudioCtx) {
      return { supported: false, state: "unsupported", sampleRate: 0 };
    }
    return {
      supported: true,
      state: this.ctx ? this.ctx.state : "not-started (tap Test Sound)",
      sampleRate: this.ctx ? this.ctx.sampleRate : 0,
      enabled: this.enabled,
      volumePct: Math.round(this.volume * 100),
    };
  }

  setEnabled(flag) {
    this.enabled = Boolean(flag);
  }

  setVolume(vol) {
    this.volume = Math.max(0, Math.min(1, Number(vol) || 0));
  }

  playTone(freqStart, freqEnd, durationSec, type = "sine", gainScale = 0.35, delaySec = 0) {
    const ctx = this.ensureContext();
    if (!ctx || !this.enabled || this.volume <= 0.01 || gainScale <= 0.004) return false;
    try {
      const now = ctx.currentTime + delaySec;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freqStart, now);
      if (freqEnd !== freqStart) {
        osc.frequency.exponentialRampToValueAtTime(Math.max(30, freqEnd), now + durationSec);
      }
      const peak = Math.max(0.001, Math.min(0.85, this.volume * gainScale));
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.linearRampToValueAtTime(peak, now + 0.01);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);

      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now);
      osc.stop(now + durationSec + 0.04);
      return true;
    } catch {
      return false;
    }
  }

  playElectricBell(gainMultiplier = 1) {
    const g = Math.max(0, Math.min(1, gainMultiplier));
    if (g <= 0.02) return false;
    const ctx = this.ensureContext();
    if (!ctx || !this.enabled || this.volume <= 0.01) return false;
    try {
      const partials = [
        [988, 0.30],
        [1976, 0.18],
        [2728, 0.12],
        [4020, 0.08],
      ];
      // 4 crisp hammer strikes spaced 85 ms apart
      for (let s = 0; s < 4; s++) {
        const delay = s * 0.085;
        partials.forEach(([freq, weight]) => {
          this.playTone(freq, freq * 0.996, 0.14, "sine", weight * g * 1.1, delay);
        });
      }
      return true;
    } catch {
      return false;
    }
  }

  playVacuumPump(gainMultiplier = 1) {
    const ctx = this.ensureContext();
    if (!ctx || !this.enabled || this.volume <= 0.01) return false;
    try {
      const now = ctx.currentTime;
      const dur = 0.42;
      const buf = ctx.createBuffer(1, Math.round(ctx.sampleRate * dur), ctx.sampleRate);
      const data = buf.getChannelData(0);
      let prev = 0;
      for (let i = 0; i < data.length; i++) {
        const white = Math.random() * 2 - 1;
        prev += 0.18 * (white - prev);
        data[i] = prev * Math.sin((Math.PI * i) / data.length);
      }
      const src = ctx.createBufferSource();
      src.buffer = buf;
      const gain = ctx.createGain();
      gain.gain.value = Math.max(0.001, this.volume * 0.28 * gainMultiplier);
      src.connect(gain);
      gain.connect(ctx.destination);
      src.start(now);
      return this.playTone(76, 68, dur, "triangle", 0.18 * gainMultiplier, 0);
    } catch {
      return false;
    }
  }

  play(cue, minIntervalMs = 220, gainMultiplier = 1) {
    if (!this.enabled || this.volume <= 0.01 || gainMultiplier <= 0.02) return false;
    const now = Date.now();
    if (now - (this.lastPlayedByCue[cue] || 0) < minIntervalMs) return false;
    this.lastPlayedByCue[cue] = now;

    switch (cue) {
      case "ELECTRIC_BELL":
      case "TEST":
        return this.playElectricBell(gainMultiplier);
      case "VACUUM_PUMP":
        return this.playVacuumPump(gainMultiplier);
      case "ECHO_PING":
        this.playTone(660, 660, 0.14, "sine", 0.36 * gainMultiplier, 0);
        return this.playTone(660, 520, 0.18, "sine", 0.22 * gainMultiplier, 0.20);
      case "WAVE_PULSE":
        return this.playTone(290, 430, 0.24, "sine", 0.28 * gainMultiplier, 0);
      case "SOUND_VIBRATION":
        return this.playTone(220, 226, 0.26, "triangle", 0.24 * gainMultiplier, 0);
      case "PENDULUM_TICK":
        return this.playTone(540, 420, 0.07, "triangle", 0.28 * gainMultiplier, 0);
      case "FREE_FALL_SWEEP":
        return this.playTone(520, 180, 0.34, "sine", 0.28 * gainMultiplier, 0);
      case "ELECTRIC_HUM":
        return this.playTone(150, 154, 0.22, "sine", 0.20 * gainMultiplier, 0);
      default:
        return this.playTone(523.25, 659.25, 0.18, "sine", 0.26 * gainMultiplier, 0);
    }
  }

  testSound() {
    const ctx = this.ensureContext();
    if (!ctx) {
      return { ok: false, message: "Web Audio API is not supported in this browser." };
    }
    if (!this.enabled) {
      return { ok: false, message: "SFX is muted. Unmute to test sound." };
    }
    const ok = this.play("TEST", 0, 1);
    return ok
      ? { ok: true, message: `Electric bell test sent (AudioContext: ${ctx.state}, ${ctx.sampleRate} Hz).` }
      : { ok: false, message: `Audio blocked (AudioContext: ${ctx.state}). Tap again or check tab mute.` };
  }
}

export const webSoundEngine = new WebSoundEngine();
