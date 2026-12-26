export function splitSentences(text) {
  const cleaned = String(text || "").trim();
  if (!cleaned) return [];
  const out = [];
  let buf = "";
  for (let i = 0; i < cleaned.length; i++) {
    const ch = cleaned[i];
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

export class VoiceNarrator {
  constructor({ onStateChange }) {
    this.onStateChange = onStateChange;
    this.sentences = [];
    this.index = 0;
    this.rate = 0.95;
    this.lang = "hi";
    this.status = "idle"; // idle | speaking | paused | completed
    this.token = 0;
  }

  isSupported() {
    return typeof window !== "undefined" && "speechSynthesis" in window;
  }

  emit() {
    this.onStateChange({
      status: this.status,
      activeIndex: this.status === "speaking" || this.status === "paused" ? this.index : -1,
      rate: this.rate,
      supported: this.isSupported(),
      sentences: this.sentences,
    });
  }

  load(text, lang = "hi") {
    this.stop();
    this.lang = lang;
    this.sentences = splitSentences(text);
    this.index = 0;
    this.status = "idle";
    this.emit();
  }

  pickVoice() {
    if (!this.isSupported()) return null;
    const voices = window.speechSynthesis.getVoices();
    const targetPrefix = this.lang === "hi" ? "hi" : "en";
    return (
      voices.find((v) => v.lang.toLowerCase().startsWith(this.lang === "hi" ? "hi-in" : "en-in")) ||
      voices.find((v) => v.lang.toLowerCase().startsWith(targetPrefix)) ||
      null
    );
  }

  speakFrom(startIdx) {
    if (!this.isSupported() || this.sentences.length === 0) return;
    window.speechSynthesis.cancel();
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

      const utter = new SpeechSynthesisUtterance(this.sentences[idx]);
      utter.lang = this.lang === "hi" ? "hi-IN" : "en-US";
      utter.rate = this.rate;
      const v = this.pickVoice();
      if (v) utter.voice = v;

      utter.onend = () => {
        if (currentToken === this.token) speakNext(idx + 1);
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
    this.rate = this.rate === 0.8 ? 0.95 : this.rate === 0.95 ? 1.15 : 0.8;
    this.emit();
  }

  stop() {
    this.token++;
    if (this.isSupported()) window.speechSynthesis.cancel();
    this.status = "idle";
    this.index = 0;
    this.emit();
  }
}
