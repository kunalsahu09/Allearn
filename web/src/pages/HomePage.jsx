import React, { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { AlertTriangle, BookOpen, Clock, FileUp, Play, Search, Sparkles } from "lucide-react";
import { ANIMATION_TEMPLATES, POPULAR_TOPICS, SUBJECTS, getSubjectMeta } from "../data/curriculumData";
import { isWebAiConfigured } from "../services/aiService";

export default function HomePage({ lang, recentLessons, onStartTopic, onPreviewAnimation }) {
  const [query, setQuery] = useState("");
  const [selectedSubject, setSelectedSubject] = useState("all");
  const aiReady = isWebAiConfigured();

  const filteredTopics = useMemo(() => {
    if (selectedSubject === "all") return POPULAR_TOPICS;
    return POPULAR_TOPICS.filter((t) => t.subject === selectedSubject);
  }, [selectedSubject]);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!query.trim()) return;
    onStartTopic({
      topicQuery: query.trim(),
      subject: selectedSubject === "all" ? "science" : selectedSubject,
    });
  };

  return (
    <div className="card-stack">
      {/* Hero Banner */}
      <section className="hero">
        <img src="/images/hero-learning.jpg" alt="LearnVisually AI interactive visual classroom" />
        <div className="hero-overlay" />
        <div className="hero-content">
          <span className="hero-badge">
            {lang === "hi" ? "CBSE 2026–27 नया पाठ्यक्रम" : "CBSE 2026–27 Curriculum"}
          </span>
          <h2 className="hero-title">
            {lang === "hi"
              ? "कोई भी विषय सीखें, एनीमेशन और हिंदी आवाज़ के साथ"
              : "Learn any topic visually in simple Hindi & English"}
          </h2>
          <p className="hero-sub">
            {lang === "hi"
              ? "कक्षा 6 से 12 तक NCERT पाठ, लाइव एनीमेशन, हिंदी वॉयस शिक्षक और इंटरैक्टिव क्विज़।"
              : "Classes 6–12 NCERT chapters, live interactive animations, voice narration & MCQ quizzes."}
          </p>
        </div>
      </section>

      {/* AI Setup Notice (only when public Firebase Web config is not yet added) */}
      {!aiReady && (
        <div className="notice warn" role="status" data-testid="ai-config-notice">
          <AlertTriangle size={18} style={{ flexShrink: 0, marginTop: 2 }} />
          <div>
            <strong>
              {lang === "hi"
                ? "AI शिक्षण के लिए Firebase Web कॉन्फ़िगरेशन जोड़ें"
                : "Connect Firebase Web config for live AI lessons"}
            </strong>
            <div style={{ fontSize: "0.82rem", marginTop: 3 }}>
              {lang === "hi"
                ? "आप अभी भी सभी एनीमेशन, CBSE 2026–27 सिलेबस और सिलेबस प्रबंधन इस्तेमाल कर सकते हैं। लाइव AI पाठ व PDF पढ़ने के लिए Firebase Console से Web App बनाकर web/.env में VITE_FIREBASE_* जोड़ें।"
                : "You can already browse the CBSE 2026–27 syllabus and run all 11 interactive animations. To generate live AI lessons & analyze PDFs, add your public VITE_FIREBASE_* values in web/.env (free Spark tier supported)."}
            </div>
          </div>
        </div>
      )}

      {/* Quick Actions */}
      <div className="quick-grid">
        <Link to="/curriculum" className="quick-card primary-tint" data-testid="quick-curriculum-card">
          <div className="quick-icon">
            <BookOpen size={20} />
          </div>
          <strong>{lang === "hi" ? "CBSE 2026–27 पाठ्यक्रम" : "CBSE 2026–27 Syllabus"}</strong>
          <span>
            {lang === "hi"
              ? "कक्षा 6–12 • नई NCERT पुस्तकें और अध्याय"
              : "Classes 6–12 • Official NCERT textbooks & chapters"}
          </span>
        </Link>

        <Link to="/pdf" className="quick-card tertiary-tint" data-testid="quick-pdf-card">
          <div className="quick-icon">
            <FileUp size={20} />
          </div>
          <strong>{lang === "hi" ? "NCERT PDF अपलोड करें" : "Upload NCERT PDF"}</strong>
          <span>
            {lang === "hi"
              ? "अपनी किताब से सीधे अध्याय और एनिमेटेड पाठ बनाएँ"
              : "Read textbook PDFs & generate accurate chapter lessons"}
          </span>
        </Link>

        <Link to="/classroom" className="quick-card primary-tint" data-testid="quick-3d-classroom-card">
          <div className="quick-icon">
            <Sparkles size={20} />
          </div>
          <strong>{lang === "hi" ? "3D Bell Jar साउंड लैब" : "3D Bell Jar Sound Lab"}</strong>
          <span>
            {lang === "hi"
              ? "8 दृश्य • असली WebGL 3D, Vacuum प्रयोग और हिंदी आवाज़"
              : "8 Scenes • Real Three.js 3D, vacuum fade & Hindi voice"}
          </span>
        </Link>
      </div>

      {/* Topic Search Card */}
      <section className="card">
        <h3 style={{ margin: "0 0 10px", fontSize: "1.05rem" }}>
          {lang === "hi" ? "कोई भी शैक्षिक विषय खोजें" : "Enter any topic to learn"}
        </h3>
        <form onSubmit={handleSubmit} className="card-stack" style={{ gap: 10 }}>
          <div className="search-row">
            <div style={{ position: "relative", flex: 1 }}>
              <input
                type="text"
                className="input"
                value={query}
                onChange={(e) => setQuery(e.target.value)}
                placeholder={
                  lang === "hi"
                    ? "जैसे: न्यूटन का तीसरा नियम, मानव हृदय, ज्वालामुखी..."
                    : "e.g. Newton's Third Law, Human Heart, Volcano..."
                }
                aria-label={lang === "hi" ? "विषय का नाम लिखें" : "Enter educational topic"}
                data-testid="topic-search-input"
              />
            </div>
            <button
              type="submit"
              className="btn-primary"
              disabled={!query.trim()}
              data-testid="start-learning-btn"
            >
              <Sparkles size={17} />
              {lang === "hi" ? "सीखना शुरू करें" : "Start Learning"}
            </button>
          </div>

          <div className="chip-row" aria-label="Subject filter">
            {SUBJECTS.map((subj) => (
              <button
                key={subj.id}
                type="button"
                className={`chip ${selectedSubject === subj.id ? "active" : ""}`}
                onClick={() => setSelectedSubject(subj.id)}
              >
                {lang === "hi" ? subj.hi : subj.en}
              </button>
            ))}
          </div>
        </form>
      </section>

      {/* Recently Studied */}
      {recentLessons.length > 0 && (
        <section className="card-stack" style={{ gap: 10 }}>
          <div className="section-header">
            <h3>
              <Clock size={16} style={{ verticalAlign: "middle", marginRight: 6 }} />
              {lang === "hi" ? "हाल ही में पढ़े गए पाठ" : "Recently Studied"}
            </h3>
          </div>
          <div className="topic-grid">
            {recentLessons.slice(0, 4).map((lesson) => {
              const meta = getSubjectMeta(lesson.subject);
              return (
                <button
                  key={lesson.id}
                  type="button"
                  className="topic-card"
                  onClick={() => onStartTopic({ savedCourse: lesson })}
                >
                  <span className="badge badge-primary">{lang === "hi" ? meta.hi : meta.en}</span>
                  <strong>{lesson.topicTitle}</strong>
                  <span style={{ fontSize: "0.78rem", color: "var(--text-muted)" }}>
                    {ANIMATION_TEMPLATES[lesson.visualSpec?.animationTemplate]?.[lang] || ""}
                  </span>
                </button>
              );
            })}
          </div>
        </section>
      )}

      {/* Popular Beginner Topics */}
      <section className="card-stack" style={{ gap: 10 }}>
        <div className="section-header">
          <h3>{lang === "hi" ? "लोकप्रिय विषय (एनीमेशन के साथ)" : "Suggested Topics with Animations"}</h3>
          <span style={{ fontSize: "0.8rem", color: "var(--text-muted)" }}>
            <Search size={13} style={{ verticalAlign: "middle", marginRight: 4 }} />
            {filteredTopics.length} {lang === "hi" ? "विषय" : "topics"}
          </span>
        </div>

        <div className="topic-grid">
          {filteredTopics.map((topic) => {
            const meta = getSubjectMeta(topic.subject);
            const animName = ANIMATION_TEMPLATES[topic.template]?.[lang] || "";
            return (
              <div key={topic.query} className="topic-card">
                <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", gap: 6 }}>
                  <span className="badge" style={{ background: `${meta.color}22`, color: meta.color }}>
                    {lang === "hi" ? meta.hi : meta.en}
                  </span>
                </div>
                <strong style={{ fontSize: "1rem" }}>{lang === "hi" ? topic.hi : topic.en}</strong>
                <span style={{ fontSize: "0.78rem", color: "var(--text-muted)" }}>{animName}</span>
                <div style={{ display: "flex", gap: 8, marginTop: "auto", paddingTop: 6 }}>
                  <button
                    type="button"
                    className="btn-primary"
                    style={{ flex: 1, padding: "8px 10px", fontSize: "0.82rem", minHeight: 40 }}
                    onClick={() =>
                      onStartTopic({
                        topicQuery: topic.query,
                        subject: topic.subject,
                        fallbackTemplate: topic.template,
                      })
                    }
                  >
                    <Sparkles size={14} />
                    {lang === "hi" ? "AI पाठ" : "AI Lesson"}
                  </button>
                  <button
                    type="button"
                    className="btn-outline"
                    style={{ padding: "8px 10px", fontSize: "0.82rem", minHeight: 40 }}
                    onClick={() => onPreviewAnimation(topic)}
                    title={lang === "hi" ? "एनीमेशन देखें" : "Preview Animation"}
                  >
                    <Play size={14} />
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
