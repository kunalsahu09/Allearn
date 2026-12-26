import React, { useRef, useState } from "react";
import { AlertTriangle, CheckCircle2, FileText, FileUp, Loader2, Sparkles } from "lucide-react";
import { analyzeUploadedPdf, fileToBase64, isWebAiConfigured } from "../services/aiService";

export default function PdfUploadPage({ lang, session, onStartTopic }) {
  const inputRef = useRef(null);
  const [selectedFile, setSelectedFile] = useState(null);
  const [analyzing, setAnalyzing] = useState(false);
  const [error, setError] = useState("");
  const [analysis, setAnalysis] = useState(null);

  const aiReady = isWebAiConfigured();

  const handleFileChange = (e) => {
    const file = e.target.files?.[0];
    if (!file) return;
    if (file.type !== "application/pdf" && !file.name.toLowerCase().endsWith(".pdf")) {
      setError(lang === "hi" ? "कृपया केवल PDF फ़ाइल चुनें।" : "Please select a valid PDF file.");
      return;
    }
    if (file.size > 15 * 1024 * 1024) {
      setError(
        lang === "hi"
          ? "ब्राउज़र विश्लेषण के लिए PDF 15 MB से छोटी होनी चाहिए।"
          : "Please choose a PDF smaller than 15 MB for browser analysis."
      );
      return;
    }
    setError("");
    setAnalysis(null);
    setSelectedFile(file);
  };

  const handleAnalyze = async () => {
    if (!selectedFile) return;
    setAnalyzing(true);
    setError("");
    try {
      const pdfBase64 = await fileToBase64(selectedFile);
      const result = await analyzeUploadedPdf({ file: selectedFile, pdfBase64, language: lang });
      setAnalysis(result);
    } catch (err) {
      setError(err.message || (lang === "hi" ? "PDF विश्लेषण विफल रहा।" : "Failed to analyze PDF."));
    } finally {
      setAnalyzing(false);
    }
  };

  return (
    <div className="card-stack">
      <section className="card card-stack" style={{ gap: 14 }}>
        <div>
          <h2 style={{ margin: 0, fontSize: "1.25rem" }}>
            <FileUp size={20} style={{ verticalAlign: "middle", marginRight: 8, color: "var(--tertiary)" }} />
            {lang === "hi" ? "NCERT PDF अपलोड और अध्याय वाचक" : "NCERT PDF Upload & Chapter Reader"}
          </h2>
          <p style={{ margin: "4px 0 0", fontSize: "0.86rem", color: "var(--text-muted)" }}>
            {lang === "hi"
              ? "अपनी कक्षा की NCERT PDF चुनें। AI सीधे PDF पढ़कर सटीक अध्याय व टॉपिक निकालेगा।"
              : "Pick an NCERT textbook PDF. AI reads the PDF directly to extract exact chapters & topics without inventing content."}
          </p>
        </div>

        {!aiReady && (
          <div className="notice warn">
            <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
            <span>
              {lang === "hi"
                ? "PDF AI विश्लेषण के लिए web/.env में अपने पब्लिक VITE_FIREBASE_* मान जोड़ें (Firebase Console → Web App)।"
                : "Add your public VITE_FIREBASE_* values in web/.env (Firebase Console → Web App) to enable live PDF analysis."}
            </span>
          </div>
        )}

        <div
          style={{
            border: "2px dashed var(--outline)",
            borderRadius: "var(--radius-lg)",
            padding: 28,
            textAlign: "center",
            background: "var(--surface-variant)",
          }}
        >
          <input
            ref={inputRef}
            type="file"
            accept="application/pdf,.pdf"
            onChange={handleFileChange}
            style={{ display: "none" }}
            data-testid="pdf-file-input"
          />
          <FileText size={34} style={{ color: "var(--primary)", marginBottom: 8 }} />
          <div style={{ fontWeight: 700, marginBottom: 6 }}>
            {selectedFile
              ? selectedFile.name
              : lang === "hi"
                ? "कोई PDF फ़ाइल चुनें (अधिकतम 15 MB)"
                : "Select a textbook PDF file (up to 15 MB)"}
          </div>
          {selectedFile && (
            <div style={{ fontSize: "0.82rem", color: "var(--text-muted)", marginBottom: 12 }}>
              {Math.max(1, Math.round(selectedFile.size / 1024))} KB
            </div>
          )}
          <div style={{ display: "flex", gap: 10, justifyContent: "center", flexWrap: "wrap" }}>
            <button type="button" className="btn-outline" onClick={() => inputRef.current?.click()}>
              <FileUp size={16} />
              {selectedFile
                ? lang === "hi"
                  ? "दूसरी PDF चुनें"
                  : "Change PDF"
                : lang === "hi"
                  ? "PDF चुनें"
                  : "Choose PDF"}
            </button>
            <button
              type="button"
              className="btn-tertiary"
              disabled={!selectedFile || analyzing}
              onClick={handleAnalyze}
              data-testid="analyze-pdf-btn"
            >
              {analyzing ? <Loader2 size={16} className="spin" /> : <Sparkles size={16} />}
              {analyzing
                ? lang === "hi"
                  ? "PDF पढ़ रहे हैं..."
                  : "Analyzing PDF..."
                : lang === "hi"
                  ? "AI से अध्याय निकालें"
                  : "Extract Chapters with AI"}
            </button>
          </div>
        </div>

        {error && (
          <div className="notice error" role="alert">
            <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
            <span>{error}</span>
          </div>
        )}
      </section>

      {analysis && (
        <section className="card card-stack" style={{ gap: 12 }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 8 }}>
            <div>
              <span className="badge badge-success" style={{ marginBottom: 6 }}>
                <CheckCircle2 size={13} />
                {lang === "hi" ? "PDF सफलतापूर्वक पढ़ी गई" : "PDF Read Successfully"}
              </span>
              <h3 style={{ margin: 0 }}>{analysis.detectedBookTitle || analysis.fileName}</h3>
              <span style={{ fontSize: "0.82rem", color: "var(--text-muted)" }}>
                Class {analysis.detectedClassLevel || "—"} • {analysis.detectedSubject || "science"} • {analysis.sizeKb} KB
              </span>
            </div>
          </div>

          <div className="card-stack" style={{ gap: 10 }}>
            {(analysis.chapters || []).map((ch) => (
              <div key={`${ch.number}_${ch.title}`} className="chapter-card" style={{ padding: 14 }}>
                <div style={{ fontSize: "0.75rem", fontWeight: 700, color: "var(--primary)" }}>
                  {lang === "hi" ? `अध्याय ${ch.number}` : `Chapter ${ch.number}`}
                </div>
                <div style={{ fontWeight: 700, marginBottom: 8 }}>{ch.title}</div>
                <div className="chip-wrap">
                  {(ch.topics || [ch.title]).map((topic) => (
                    <button
                      key={topic}
                      type="button"
                      className="chip active"
                      onClick={() =>
                        onStartTopic({
                          topicQuery: `${topic} (from PDF: ${analysis.detectedBookTitle || analysis.fileName}, Chapter ${ch.number}: ${ch.title})`,
                          subject: analysis.detectedSubject || "science",
                          pdfBase64: analysis.pdfBase64,
                          curriculumContext: {
                            academicSession: session,
                            classLevel: analysis.detectedClassLevel,
                            textbookTitle: analysis.detectedBookTitle || analysis.fileName,
                            chapterTitle: `Ch ${ch.number}: ${ch.title}`,
                          },
                        })
                      }
                    >
                      <Sparkles size={13} />
                      {topic}
                    </button>
                  ))}
                </div>
              </div>
            ))}
          </div>
        </section>
      )}
    </div>
  );
}
