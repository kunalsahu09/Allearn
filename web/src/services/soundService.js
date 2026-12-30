// Lightweight procedural Web Audio API sound engine for LearnVisually AI Web.
// Produces gentle, copyright-free educational cues with zero paid services or heavy audio files.

class WebSoundEngine {
  constructor() {
    this.ctx = null;
    this.enabled = true;
    this.volume = 0.65;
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

  setEnabled(flag) {
    this.enabled = Boolean(flag);
  }

  setVolume(vol) {
    this.volume = Math.max(0, Math.min(1, Number(vol) || 0));
  }

  playTone(freqStart, freqEnd, durationSec, type = "sine", gainScale = 0.35, delaySec = 0) {
    const ctx = this.ensureContext();
    if (!ctx || !this.enabled || this.volume <= 0.01) return false;
    try {
      const now = ctx.currentTime + delaySec;
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(freqStart, now);
      if (freqEnd !== freqStart) {
        osc.frequency.exponentialRampToValueAtTime(Math.max(30, freqEnd), now + durationSec);
      }
      const peak = Math.max(0.001, this.volume * gainScale);
      gain.gain.setValueAtTime(0.0001, now);
      gain.gain.linearRampToValueAtTime(peak, now + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.0001, now + durationSec);

      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now);
      osc.stop(now + durationSec + 0.03);
      return true;
    } catch {
      return false;
    }
  }

  play(cue, minIntervalMs = 240) {
    if (!this.enabled || this.volume <= 0.01) return false;
    const now = Date.now();
    if (now - (this.lastPlayedByCue[cue] || 0) < minIntervalMs) return false;
    this.lastPlayedByCue[cue] = now;

    switch (cue) {
      case "ECHO_PING":
      case "TEST":
        this.playTone(660, 660, 0.14, "sine", 0.36, 0);
        return this.playTone(660, 520, 0.18, "sine", 0.22, 0.19);
      case "WAVE_PULSE":
        return this.playTone(260, 390, 0.22, "sine", 0.26, 0);
      case "SOUND_VIBRATION":
        return this.playTone(220, 226, 0.24, "triangle", 0.22, 0);
      case "PENDULUM_TICK":
        return this.playTone(540, 420, 0.06, "triangle", 0.26, 0);
      case "FREE_FALL_SWEEP":
        return this.playTone(520, 180, 0.32, "sine", 0.26, 0);
      case "ELECTRIC_HUM":
        return this.playTone(150, 154, 0.20, "sine", 0.18, 0);
      default:
        return this.playTone(523.25, 659.25, 0.16, "sine", 0.24, 0);
    }
  }

  testSound() {
    if (!this.enabled) {
      return { ok: false, message: "SFX is muted. Unmute to test sound." };
    }
    const ok = this.play("TEST", 0);
    return ok
      ? { ok: true, message: "Test echo ping sent via Web Audio API." }
      : { ok: false, message: "Browser blocked audio or Web Audio is unavailable." };
  }
}

export const webSoundEngine = new WebSoundEngine();
