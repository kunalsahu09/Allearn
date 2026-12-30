export function splitSentences(text) {
  const cleaned = String(text || "").trim();
  if (!cleaned) return [];
  const out = [];
  let buf = "";
  for (let i = 0; i < cleaned.length; i++) {
    const ch = cleaned[i];
    if (ch === "\n") {
      const s = buf.trim();
      if (s) out.push(s);
      buf = "";
      continue;
    }
    buf += ch;
    const isBoundary =
      (ch === "." && (i === cleaned.length - 1 || /\s/.test(cleaned[i + 1]))) ||
      ch === "?" ||
      ch === "!" ||
      ch === "।" ||
      ch === "॥";
    if (isBoundary) {
      const s = buf.trim();
      if (s) out.push(s);
      buf = "";
    }
  }
  if (buf.trim()) out.push(buf.trim());
  return out;
}

/**
 * Converts scientific formulas, symbols, and units into speakable phrasing while
 * leaving on-screen English math notation untouched.
 */
export function prepareSpeechText(raw, lang = "hi") {
  let s = String(raw || "");
  if (lang === "hi") {
    s = s
      .replace(/v\s*=\s*f\s*[×x*]\s*λ/gi, "वी बराबर एफ गुणा लैम्ब्डा")
      .replace(/T\s*=\s*1\s*\/\s*f/gi, "टी बराबर एक बटे एफ")
      .replace(/d\s*=\s*\(v\s*[×x*]\s*t\)\s*\/\s*2/gi, "डी बराबर वी गुणा टी बटे दो")
      .replace(/∠i\s*=\s*∠r/gi, "आपतन कोण आई बराबर परावर्तन कोण आर")
      .replace(/λ/g, "लैम्ब्डा")
      .replace(/m\/s/gi, "मीटर प्रति सेकंड")
      .replace(/\bkHz\b/gi, "किलोहर्ट्ज़")
      .replace(/\bHz\b/gi, "हर्ट्ज़")
      .replace(/\bdB\b/g, "डेसिबल")
      .replace(/CO₂/g, "सी ओ टू")
      .replace(/O₂/g, "ओ टू")
      .replace(/H₂O/g, "एच टू ओ")
      .replace(/°C/g, "डिग्री सेल्सियस");
  } else {
    s = s
      .replace(/v\s*=\s*f\s*[×x*]\s*λ/gi, "v equals f times lambda")
      .replace(/T\s*=\s*1\s*\/\s*f/gi, "T equals 1 divided by f")
      .replace(/λ/g, "lambda")
      .replace(/m\/s/gi, "meters per second")
      .replace(/\bkHz\b/gi, "kilohertz")
      .replace(/\bHz\b/gi, "hertz")
      .replace(/\bdB\b/g, "decibels");
  }
  return s
    .replace(/[→⇒]/g, ", ")
    .replace(/⇄/g, " ")
    .replace(/∥/g, " parallel to ")
    .replace(/⊥/g, " perpendicular to ")
    .replace(/≈/g, lang === "hi" ? " लगभग " : " approximately ")
    .replace(/≥/g, lang === "hi" ? " कम से कम " : " at least ")
    .replace(/≤/g, lang === "hi" ? " अधिकतम " : " at most ")
    .replace(/∝/g, lang === "hi" ? " समानुपाती है " : " is proportional to ")
    .replace(/\s+/g, " ")
    .trim();
}

function scoreVoice(v, isHindi) {
  let score = 0;
  const lang = (v.lang || "").toLowerCase();
  const name = (v.name || "").toLowerCase();
  if (isHindi) {
    if (lang.startsWith("hi-in")) score += 40;
    else if (lang.startsWith("hi")) score += 25;
  } else {
    if (lang.startsWith("en-in")) score += 35;
    else if (lang.startsWith("en-")) score += 20;
  }
  if (name.includes("natural") || name.includes("neural") || name.includes("google")) score += 20;
  if (v.localService) score += 8;
  return score;
}

export class VoiceNarrator {
  constructor({ onStateChange }) {
    this.onStateChange = onStateChange;
    this.sentences = [];
    this.index = 0;
    this.rate = 0.92;
    this.lang = "hi";
    this.status = "idle"; // idle | speaking | paused | completed
    this.token = 0;
    this.pauseTimer = null;
    this.activeVoiceName = "";
  }

  isSupported() {
    return typeof window !== "undefined" && "speechSynthesis" in window;
  }

  pickVoice() {
    if (!this.isSupported()) return null;
    const isHindi = this.lang === "hi";
    const voices = window.speechSynthesis.getVoices();
    const candidates = voices
      .filter((v) => (v.lang || "").toLowerCase().startsWith(isHindi ? "hi" : "en"))
      .sort((a, b) => scoreVoice(b, isHindi) - scoreVoice(a, isHindi));
    const best = candidates[0] || null;
    this.activeVoiceName = best ? best.name : "";
    return best;
  }

  emit() {
    this.onStateChange({
      status: this.status,
      activeIndex: this.status === "speaking" || this.status === "paused" ? this.index : -1,
      rate: this.rate,
      supported: this.isSupported(),
      sentences: this.sentences,
      activeVoiceName: this.activeVoiceName,
    });
  }

  load(text, lang = "hi") {
    this.stop();
    this.lang = lang;
    this.sentences = splitSentences(text);
    this.index = 0;
    this.status = "idle";
    this.pickVoice();
    this.emit();
  }

  speakFrom(startIdx) {
    if (!this.isSupported() || this.sentences.length === 0) return;
    window.speechSynthesis.cancel();
    if (this.pauseTimer) {
      clearTimeout(this.pauseTimer);
      this.pauseTimer = null;
    }
    const currentToken = ++this.token;
    this.index = startIdx;
    this.status = "speaking";
    this.emit();

    const speakNext = (idx) => {
      if (currentToken !== this.token) return;
      if (idx >= this.sentences.length) {
        this.status = "completed";
        this.index = 0;
        this.emit();
        return;
      }
      this.index = idx;
      this.status = "speaking";
      this.emit();

      const prepared = prepareSpeechText(this.sentences[idx], this.lang);
      const utter = new SpeechSynthesisUtterance(prepared);
      utter.lang = this.lang === "hi" ? "hi-IN" : "en-US";
      utter.rate = this.rate;
      utter.pitch = 0.98;
      const v = this.pickVoice();
      if (v) utter.voice = v;

      utter.onend = () => {
        if (currentToken !== this.token) return;
        // Brief natural teacher pause between sentences
        this.pauseTimer = setTimeout(() => {
          this.pauseTimer = null;
          speakNext(idx + 1);
        }, 320);
      };
      utter.onerror = () => {
        if (currentToken === this.token) {
          this.status = "idle";
          this.emit();
        }
      };
      window.speechSynthesis.speak(utter);
    };

    speakNext(startIdx);
  }

  play() {
    this.speakFrom(0);
  }

  pause() {
    if (!this.isSupported() || this.status !== "speaking") return;
    this.token++;
    if (this.pauseTimer) {
      clearTimeout(this.pauseTimer);
      this.pauseTimer = null;
    }
    window.speechSynthesis.cancel();
    this.status = "paused";
    this.emit();
  }

  resume() {
    if (this.status !== "paused") return;
    this.speakFrom(this.index);
  }

  replay() {
    this.speakFrom(0);
  }

  cycleRate() {
    this.rate = this.rate === 0.8 ? 0.92 : this.rate === 0.92 ? 1.1 : 0.8;
    this.emit();
  }

  stop() {
    this.token++;
    if (this.pauseTimer) {
      clearTimeout(this.pauseTimer);
      this.pauseTimer = null;
    }
    if (this.isSupported()) window.speechSynthesis.cancel();
    this.status = "idle";
    this.index = 0;
    this.emit();
  }
}
