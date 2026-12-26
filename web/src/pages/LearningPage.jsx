import React, { useEffect, useMemo, useRef, useState } from "react";
import { Link } from "react-router-dom";
import {
  AlertTriangle,
  ArrowLeft,
  ArrowRight,
  BookOpen,
  ClipboardCheck,
  Gauge,
  Lightbulb,
  Loader2,
  Pause,
  Play,
  RotateCcw,
  Sparkles,
  Volume2,
} from "lucide-react";
import AnimationStage from "../components/AnimationStage";
import { ANIMATION_TEMPLATES, getSubjectMeta } from "../data/curriculumData";
import { VoiceNarrator, splitSentences } from "../services/voiceService";

export default function LearningPage({
  lang,
  course,
  loading,
  error,
  previewTopic,
  onStartQuiz,
  onRetry,
}) {
  const [stepIdx, setStepIdx] = useState(0);
  const [voiceState, setVoiceState] = useState({
    status: "idle",
    activeIndex: -1,
    rate: 0.95,
    supported: true,
  });

  const narratorRef = useRef(null);
  if (!narratorRef.current) {
    narratorRef.current = new VoiceNarrator({
      onStateChange: (next) => setVoiceState(next),
    });
  }

  useEffect(() => {
    setStepIdx(0);
  }, [course?.id]);

  const lessons = course?.lessons || [];
  const activeLesson = lessons[stepIdx] || null;
  const sentences = useMemo(
    () => (activeLesson ? splitSentences(activeLesson.explanation) : []),
    [activeLesson]
  );

  useEffect(() => {
    const narrator = narratorRef.current;
    if (activeLesson?.explanation) {
      narrator.load(activeLesson.explanation, course?.language || lang);
    } else {
      narrator.stop();
    }
    return () => {
      narrator.stop();
    };
  }, [activeLesson?.explanation, course?.language, lang]);

  // Loading view
  if (loading) {
    return (
      <div className="card" style={{ textAlign: "center", padding: "48px 20px" }}>
        <Loader2 size={36} className="spin" style={{ color: "var(--primary)", marginBottom: 12 }} />
        <h2 style={{ margin: "0 0 6px" }}>
          {lang === "hi" ? "AI शिक्षक आपका पाठ तैयार कर रहे हैं..." : "AI Teacher is preparing your lesson..."}
        </h2>
        <p style={{ margin: 0, color: "var(--text-muted)", fontSize: "0.9rem" }}>
          {lang === "hi"
            ? "एनीमेशन, सरल व्याख्या और 5-MCQ क्विज़ बन रहे हैं।"
            : "Generating interactive animation notes, simple explanation & 5-question quiz."}
        </p>
      </div>
    );
  }

  // Standalone Animation Lab preview mode
  if (!course && previewTopic) {
    const meta = getSubjectMeta(previewTopic.subject);
    return (
      <div className="card-stack">
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 8 }}>
          <Link to="/" className="btn-outline" style={{ textDecoration: "none", minHeight: 42 }}>
            <ArrowLeft size={16} />
            {lang === "hi" ? "होम पर लौटें" : "Back to Home"}
          </Link>
          <span className="badge badge-primary">{lang === "hi" ? meta.hi : meta.en}</span>
        </div>

        <section className="card card-stack" style={{ gap: 12 }}>
          <div>
            <span className="badge badge-tertiary" style={{ marginBottom: 6 }}>
              {lang === "hi" ? "लाइव एनीमेशन प्रीव्यू" : "Live Animation Preview"}
            </span>
            <h2 style={{ margin: 0 }}>{lang === "hi" ? previewTopic.hi : previewTopic.en}</h2>
            <p style={{ margin: "4px 0 0", fontSize: "0.86rem", color: "var(--text-muted)" }}>
              {ANIMATION_TEMPLATES[previewTopic.template]?.[lang] || ""}
            </p>
          </div>
          <AnimationStage
            template={previewTopic.template}
            visualTitle={lang === "hi" ? previewTopic.hi : previewTopic.en}
            lang={lang}
          />
        </section>

        <div className="notice">
          <Sparkles size={18} style={{ flexShrink: 0, marginTop: 2, color: "var(--primary)" }} />
          <div style={{ flex: 1 }}>
            {lang === "hi"
              ? "पूरे हिंदी पाठ, वॉयस नैरेशन और क्विज़ के लिए Firebase Web कॉन्फ़िगरेशन जोड़ने के बाद 'AI पाठ' पर टैप करें।"
              : "To unlock full step-by-step AI explanations, Hindi voice narration & 5-MCQ quiz, connect your Firebase Web App in web/.env."}
          </div>
        </div>
      </div>
    );
  }

  // Error view (still allows previewing the matching animation!)
  if (error) {
    return (
      <div className="card-stack">
        <div className="notice error" role="alert">
          <AlertTriangle size={20} style={{ flexShrink: 0, marginTop: 2 }} />
          <div>
            <strong>{lang === "hi" ? "AI पाठ लोड नहीं हो सका" : "Could not generate AI lesson"}</strong>
            <div style={{ fontSize: "0.86rem", marginTop: 4 }}>{error}</div>
          </div>
        </div>
        {previewTopic?.template && (
          <section className="card card-stack" style={{ gap: 10 }}>
            <h3 style={{ margin: 0 }}>
              {lang === "hi" ? "एनीमेशन लैब प्रीव्यू देखें" : "Interactive Animation Preview"}
            </h3>
            <AnimationStage
              template={previewTopic.template}
              visualTitle={previewTopic.hi || previewTopic.en || previewTopic.topicQuery}
              lang={lang}
            />
          </section>
        )}
        <div style={{ display: "flex", gap: 10, flexWrap: "wrap" }}>
          <Link to="/" className="btn-outline" style={{ textDecoration: "none" }}>
            <ArrowLeft size={16} />
            {lang === "hi" ? "होम पर लौटें" : "Back to Home"}
          </Link>
          {onRetry && (
            <button type="button" className="btn-primary" onClick={onRetry}>
              <RotateCcw size={16} />
              {lang === "hi" ? "फिर से कोशिश करें" : "Try Again"}
            </button>
          )}
        </div>
      </div>
    );
  }

  if (!course || !activeLesson) {
    return (
      <div className="card" style={{ textAlign: "center", padding: 36 }}>
        <h3>{lang === "hi" ? "कोई पाठ चुना नहीं गया है" : "No active lesson selected"}</h3>
        <Link to="/" className="btn-primary" style={{ textDecoration: "none" }}>
          {lang === "hi" ? "विषय खोजें" : "Explore Topics"}
        </Link>
      </div>
    );
  }

  const meta = getSubjectMeta(course.subject);
  const voice = narratorRef.current;

  return (
    <div className="card-stack">
      {/* Header Row */}
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 10 }}>
        <Link to="/" className="btn-outline" style={{ textDecoration: "none", minHeight: 42 }}>
          <ArrowLeft size={16} />
          {lang === "hi" ? "होम" : "Home"}
        </Link>
        <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
          <span className="badge badge-primary">{lang === "hi" ? meta.hi : meta.en}</span>
          {course.difficultyLevel && <span className="badge">{course.difficultyLevel}</span>}
          {course.estimatedMinutes && (
            <span className="badge">~{course.estimatedMinutes} min</span>
          )}
        </div>
      </div>

      {/* Topic Title & Curriculum Context */}
      <section className="card">
        {course.curriculumContext && (
          <span className="badge badge-tertiary" style={{ marginBottom: 8 }}>
            <BookOpen size={13} />
            {[
              course.curriculumContext.academicSession,
              course.curriculumContext.classLevel ? `Class ${course.curriculumContext.classLevel}` : "",
              course.curriculumContext.textbookTitle,
              course.curriculumContext.chapterTitle,
            ]
              .filter(Boolean)
              .join(" • ")}
          </span>
        )}
        <h2 style={{ margin: "0 0 4px", fontSize: "1.4rem" }}>{course.topicTitle}</h2>
        {course.topicTitleEnglish && course.topicTitleEnglish !== course.topicTitle && (
          <p style={{ margin: 0, fontSize: "0.86rem", color: "var(--text-muted)" }}>
            {course.topicTitleEnglish}
          </p>
        )}
      </section>

      {/* Interactive Animation Stage */}
      <section className="card">
        <AnimationStage
          template={course.visualSpec?.animationTemplate || "DYNAMIC_FLOW_DIAGRAM"}
          visualTitle={course.visualSpec?.visualTitle}
          visualRelationLabel={course.visualSpec?.visualRelationLabel}
          nodes={course.visualSpec?.visualNodes || []}
          lang={lang}
          initialFocusIndex={activeLesson.visualFocusIndex || 0}
        />
      </section>

      {/* Voice Narrator Card */}
      <section className="voice-card">
        <div className="voice-header">
          <img src="/images/teacher-avatar.jpg" alt="AI teacher avatar" className="avatar" />
          <div style={{ flex: 1 }}>
            <strong style={{ display: "block", fontSize: "0.95rem" }}>
              <Volume2 size={15} style={{ verticalAlign: "middle", marginRight: 5 }} />
              {lang === "hi" ? "हिंदी वॉयस शिक्षक" : "Voice Teacher"}
            </strong>
            <span style={{ fontSize: "0.8rem", opacity: 0.85 }}>
              {voiceState.status === "speaking"
                ? lang === "hi"
                  ? "बोल रहे हैं..."
                  : "Speaking..."
                : voiceState.status === "paused"
                  ? lang === "hi"
                    ? "रोका गया"
                    : "Paused"
                  : lang === "hi"
                    ? "सरल आवाज़ में सुनें और वाक्य हाइलाइट देखें"
                    : "Listen with live sentence highlighting"}
            </span>
          </div>
          <button
            type="button"
            className="chip"
            onClick={() => voice.cycleRate()}
            title="Speech speed"
          >
            <Gauge size={14} />
            {voiceState.rate}x
          </button>
        </div>

        <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
          {voiceState.status === "speaking" ? (
            <button type="button" className="btn-primary" style={{ minHeight: 42 }} onClick={() => voice.pause()}>
              <Pause size={16} />
              {lang === "hi" ? "रोकें" : "Pause"}
            </button>
          ) : voiceState.status === "paused" ? (
            <button type="button" className="btn-primary" style={{ minHeight: 42 }} onClick={() => voice.resume()}>
              <Play size={16} />
              {lang === "hi" ? "जारी रखें" : "Resume"}
            </button>
          ) : (
            <button
              type="button"
              className="btn-primary"
              style={{ minHeight: 42 }}
              disabled={!voiceState.supported}
              onClick={() => voice.play()}
              data-testid="voice-play-btn"
            >
              <Play size={16} />
              {lang === "hi" ? "सुनें (Play)" : "Play"}
            </button>
          )}
          <button
            type="button"
            className="btn-outline"
            style={{ minHeight: 42 }}
            disabled={!voiceState.supported}
            onClick={() => voice.replay()}
          >
            <RotateCcw size={16} />
            {lang === "hi" ? "दोहराएँ" : "Replay"}
          </button>
        </div>
        {!voiceState.supported && (
          <div style={{ fontSize: "0.78rem", color: "var(--error)" }}>
            {lang === "hi"
              ? "आपका ब्राउज़र Web Speech API का समर्थन नहीं करता।"
              : "Your browser does not support Web Speech synthesis."}
          </div>
        )}
      </section>

      {/* Step Selector Pills */}
      <div className="chip-row" aria-label="Lesson steps">
        {lessons.map((l, idx) => (
          <button
            key={l.stepNumber || idx}
            type="button"
            className={`chip ${stepIdx === idx ? "active" : ""}`}
            onClick={() => setStepIdx(idx)}
          >
            {lang === "hi" ? `चरण ${idx + 1}` : `Step ${idx + 1}`}: {l.title}
          </button>
        ))}
      </div>

      {/* Active Lesson Content */}
      <section className="card card-stack" style={{ gap: 14 }}>
        <h3 style={{ margin: 0, fontSize: "1.15rem" }}>
          {activeLesson.stepNumber || stepIdx + 1}. {activeLesson.title}
        </h3>

        {activeLesson.learningObjective && (
          <div className="notice" style={{ padding: "10px 14px" }}>
            <Sparkles size={16} style={{ color: "var(--primary)", flexShrink: 0, marginTop: 2 }} />
            <div>
              <strong>{lang === "hi" ? "सीखने का उद्देश्य: " : "Learning Objective: "}</strong>
              {activeLesson.learningObjective}
            </div>
          </div>
        )}

        <div>
          {sentences.map((s, idx) => (
            <p
              key={idx}
              className={`sentence ${voiceState.activeIndex === idx ? "active" : ""}`}
              style={{ fontSize: "0.97rem", lineHeight: 1.68 }}
            >
              {s}
            </p>
          ))}
        </div>

        {activeLesson.textbookDefinition && (
          <div
            style={{
              background: "var(--primary-container)",
              color: "var(--on-primary-container)",
              borderRadius: 14,
              padding: 14,
            }}
          >
            <strong style={{ display: "block", fontSize: "0.82rem", marginBottom: 4 }}>
              {lang === "hi" ? "पाठ्यपुस्तक परिभाषा" : "Textbook Definition"}
            </strong>
            <div>{activeLesson.textbookDefinition}</div>
          </div>
        )}

        {activeLesson.formulaOrEquation && (
          <div
            className="mono"
            style={{
              background: "var(--surface-high)",
              borderRadius: 14,
              padding: "12px 16px",
              fontWeight: 700,
              textAlign: "center",
              fontSize: "1.02rem",
              border: "1px solid var(--outline-variant)",
            }}
          >
            {activeLesson.formulaOrEquation}
          </div>
        )}

        {activeLesson.importantPoints?.length > 0 && (
          <div>
            <h4 style={{ margin: "0 0 6px" }}>
              {lang === "hi" ? "मुख्य बिंदु" : "Key Takeaways"}
            </h4>
            <ul style={{ margin: 0, paddingLeft: 20, display: "flex", flexDirection: "column", gap: 4 }}>
              {activeLesson.importantPoints.map((pt, i) => (
                <li key={i}>{pt}</li>
              ))}
            </ul>
          </div>
        )}

        {activeLesson.realLifeExample && (
          <div
            style={{
              background: "var(--secondary-container)",
              color: "var(--on-secondary-container)",
              borderRadius: 14,
              padding: 14,
            }}
          >
            <strong style={{ display: "flex", alignItems: "center", gap: 6, marginBottom: 4 }}>
              <Lightbulb size={16} />
              {lang === "hi" ? "रोज़मर्रा की ज़िंदगी का उदाहरण" : "Real-Life Example"}
            </strong>
            <div>{activeLesson.realLifeExample}</div>
          </div>
        )}

        {activeLesson.keywords?.length > 0 && (
          <div>
            <h4 style={{ margin: "0 0 8px" }}>
              {lang === "hi" ? "कठिन शब्द और अर्थ" : "Key Terms"}
            </h4>
            <div className="form-grid">
              {activeLesson.keywords.map((kw, i) => (
                <div
                  key={i}
                  style={{
                    background: "var(--surface-variant)",
                    borderRadius: 12,
                    padding: 10,
                  }}
                >
                  <strong style={{ color: "var(--primary)", display: "block", fontSize: "0.9rem" }}>
                    {kw.term}
                  </strong>
                  <span style={{ fontSize: "0.84rem" }}>{kw.meaning}</span>
                </div>
              ))}
            </div>
          </div>
        )}

        {activeLesson.additionalKnowledge && (
          <div
            style={{
              background: "var(--tertiary-container)",
              color: "var(--on-tertiary-container)",
              borderRadius: 14,
              padding: 14,
            }}
          >
            <strong style={{ display: "block", fontSize: "0.82rem", marginBottom: 4 }}>
              {lang === "hi" ? "पाठ्यपुस्तक से परे (अतिरिक्त जानकारी)" : "Beyond the Textbook"}
            </strong>
            <div>{activeLesson.additionalKnowledge}</div>
          </div>
        )}

        {/* Step Navigation */}
        <div style={{ display: "flex", justifyContent: "space-between", gap: 10, paddingTop: 6 }}>
          <button
            type="button"
            className="btn-outline"
            disabled={stepIdx === 0}
            onClick={() => setStepIdx((i) => Math.max(0, i - 1))}
          >
            <ArrowLeft size={16} />
            {lang === "hi" ? "पिछला चरण" : "Previous"}
          </button>
          {stepIdx < lessons.length - 1 ? (
            <button
              type="button"
              className="btn-primary"
              onClick={() => setStepIdx((i) => Math.min(lessons.length - 1, i + 1))}
            >
              {lang === "hi" ? "अगला चरण" : "Next Step"}
              <ArrowRight size={16} />
            </button>
          ) : (
            <button type="button" className="btn-tertiary" onClick={onStartQuiz} data-testid="start-quiz-btn">
              <ClipboardCheck size={17} />
              {lang === "hi" ? "क्विज़ शुरू करें" : "Start Quiz"}
            </button>
          )}
        </div>
      </section>

      {/* Summary Card */}
      {course.shortSummary && (
        <section className="summary-card">
          <h3 style={{ margin: "0 0 8px" }}>{lang === "hi" ? "संक्षिप्त सारांश" : "Lesson Summary"}</h3>
          <p style={{ margin: 0, lineHeight: 1.65 }}>{course.shortSummary}</p>
          {course.quiz?.length > 0 && (
            <button
              type="button"
              className="btn-outline"
              style={{ marginTop: 14, background: "#ffffff", color: "#14182c" }}
              onClick={onStartQuiz}
            >
              <ClipboardCheck size={16} />
              {lang === "hi" ? `${course.quiz.length} प्रश्नों की परीक्षा दें` : `Take ${course.quiz.length}-Question Quiz`}
            </button>
          )}
        </section>
      )}
    </div>
  );
}
