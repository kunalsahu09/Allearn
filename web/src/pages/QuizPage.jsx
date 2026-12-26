import React, { useState } from "react";
import { Link } from "react-router-dom";
import { ArrowLeft, ArrowRight, CheckCircle2, Home, RotateCcw, XCircle } from "lucide-react";

export default function QuizPage({ lang, course, onRevise }) {
  const questions = course?.quiz || [];
  const [idx, setIdx] = useState(0);
  const [selected, setSelected] = useState(null);
  const [answered, setAnswered] = useState(false);
  const [score, setScore] = useState(0);
  const [finished, setFinished] = useState(false);

  if (!course || questions.length === 0) {
    return (
      <div className="card" style={{ textAlign: "center", padding: 36 }}>
        <h3>{lang === "hi" ? "अभी कोई क्विज़ उपलब्ध नहीं है" : "No quiz loaded yet"}</h3>
        <Link to="/" className="btn-primary" style={{ textDecoration: "none" }}>
          <Home size={16} />
          {lang === "hi" ? "होम पर लौटें" : "Back to Home"}
        </Link>
      </div>
    );
  }

  const q = questions[idx];

  const handleSelect = (optIdx) => {
    if (answered) return;
    setSelected(optIdx);
    setAnswered(true);
    if (optIdx === q.correctIndex) {
      setScore((s) => s + 1);
    }
  };

  const handleNext = () => {
    if (idx + 1 >= questions.length) {
      setFinished(true);
    } else {
      setIdx((i) => i + 1);
      setSelected(null);
      setAnswered(false);
    }
  };

  const handleRestart = () => {
    setIdx(0);
    setSelected(null);
    setAnswered(false);
    setScore(0);
    setFinished(false);
  };

  if (finished) {
    const pct = Math.round((score / questions.length) * 100);
    return (
      <div className="card" style={{ textAlign: "center", padding: "32px 20px" }}>
        <img
          src="/images/quiz-trophy.jpg"
          alt="Quiz score trophy"
          style={{ width: 120, height: 120, borderRadius: 24, objectFit: "cover", marginBottom: 14 }}
        />
        <h2 style={{ margin: "0 0 6px" }}>
          {lang === "hi" ? "क्विज़ पूरा हुआ!" : "Quiz Complete!"}
        </h2>
        <p style={{ fontSize: "1.6rem", fontWeight: 800, color: "var(--primary)", margin: "6px 0" }}>
          {score} / {questions.length} ({pct}%)
        </p>
        <p style={{ color: "var(--text-muted)", marginBottom: 20 }}>
          {pct >= 80
            ? lang === "hi"
              ? "शाबाश! आपने इस विषय को बहुत अच्छे से समझा।"
              : "Great job! You mastered this topic."
            : lang === "hi"
              ? "अच्छा प्रयास! एक बार फिर पाठ दोहराकर कोशिश करें।"
              : "Good effort! Revise the lesson and try again."}
        </p>
        <div style={{ display: "flex", gap: 10, justifyContent: "center", flexWrap: "wrap" }}>
          <button type="button" className="btn-outline" onClick={handleRestart}>
            <RotateCcw size={16} />
            {lang === "hi" ? "फिर से खेलें" : "Retry Quiz"}
          </button>
          <button type="button" className="btn-primary" onClick={onRevise}>
            <ArrowLeft size={16} />
            {lang === "hi" ? "विषय दोहराएँ" : "Revise This Topic"}
          </button>
          <Link to="/" className="btn-tertiary" style={{ textDecoration: "none" }}>
            <Home size={16} />
            {lang === "hi" ? "होम" : "Back to Home"}
          </Link>
        </div>
      </div>
    );
  }

  return (
    <div className="card-stack">
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 10 }}>
        <button type="button" className="btn-outline" style={{ minHeight: 42 }} onClick={onRevise}>
          <ArrowLeft size={16} />
          {lang === "hi" ? "पाठ पर लौटें" : "Back to Lesson"}
        </button>
        <span className="badge badge-primary">
          {lang === "hi" ? `प्रश्न ${idx + 1} / ${questions.length}` : `Question ${idx + 1} of ${questions.length}`}
        </span>
      </div>

      {/* Progress Bar */}
      <div style={{ height: 8, background: "var(--surface-high)", borderRadius: 999, overflow: "hidden" }}>
        <div
          style={{
            height: "100%",
            width: `${((idx + (answered ? 1 : 0)) / questions.length) * 100}%`,
            background: "var(--primary)",
            transition: "width 0.25s ease",
          }}
        />
      </div>

      <section className="card card-stack" style={{ gap: 12 }}>
        <div style={{ fontSize: "0.82rem", color: "var(--text-muted)", fontWeight: 600 }}>
          {course.topicTitle}
        </div>
        <h2 style={{ margin: 0, fontSize: "1.2rem" }}>{q.question}</h2>

        <div className="card-stack" style={{ gap: 8 }}>
          {(q.options || []).map((opt, optIdx) => {
            let cls = "option-btn";
            if (answered) {
              if (optIdx === q.correctIndex) cls += " correct";
              else if (optIdx === selected) cls += " wrong";
            } else if (optIdx === selected) {
              cls += " selected";
            }
            return (
              <button
                key={optIdx}
                type="button"
                className={cls}
                onClick={() => handleSelect(optIdx)}
                data-testid={`quiz-option-${optIdx}`}
              >
                <span style={{ fontWeight: 800, minWidth: 22 }}>
                  {String.fromCharCode(65 + optIdx)}.
                </span>
                <span style={{ flex: 1 }}>{opt}</span>
                {answered && optIdx === q.correctIndex && <CheckCircle2 size={20} color="var(--success)" />}
                {answered && optIdx === selected && optIdx !== q.correctIndex && (
                  <XCircle size={20} color="var(--error)" />
                )}
              </button>
            );
          })}
        </div>

        {answered && (
          <div className={`notice ${selected === q.correctIndex ? "" : "warn"}`}>
            <div>
              <strong>
                {selected === q.correctIndex
                  ? lang === "hi"
                    ? "सही उत्तर! 🎉"
                    : "Correct!"
                  : lang === "hi"
                    ? "सही उत्तर नीचे देखें"
                    : "Not quite right"}
              </strong>
              <div style={{ marginTop: 4 }}>{q.explanation}</div>
            </div>
          </div>
        )}

        {answered && (
          <button
            type="button"
            className="btn-primary"
            style={{ alignSelf: "flex-end" }}
            onClick={handleNext}
            data-testid="quiz-next-btn"
          >
            {idx + 1 >= questions.length
              ? lang === "hi"
                ? "परिणाम देखें"
                : "See Final Score"
              : lang === "hi"
                ? "अगला प्रश्न"
                : "Next Question"}
            <ArrowRight size={16} />
          </button>
        )}
      </section>
    </div>
  );
}
