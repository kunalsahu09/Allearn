import React, { useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { BookOpen, CheckCircle2, ChevronDown, ChevronUp, FileUp, Info, Sparkles } from "lucide-react";
import {
  ACADEMIC_SESSIONS,
  ANIMATION_TEMPLATES,
  CBSE_CLASSES,
  OFFICIAL_CBSE_TEXTBOOKS,
  getSubjectMeta,
  subjectsForClass,
} from "../data/curriculumData";

export default function CurriculumPage({
  lang,
  session,
  onSessionChange,
  classLevel,
  onClassChange,
  customSyllabus,
  onStartTopic,
}) {
  const availableSubjects = useMemo(() => subjectsForClass(classLevel), [classLevel]);
  const [selectedSubject, setSelectedSubject] = useState(availableSubjects[0]);
  const [expandedChapter, setExpandedChapter] = useState(null);

  const activeSubject = availableSubjects.includes(selectedSubject) ? selectedSubject : availableSubjects[0];

  const textbooks = useMemo(() => {
    const base = OFFICIAL_CBSE_TEXTBOOKS.filter(
      (b) => b.classLevel === classLevel && b.subject === activeSubject
    );
    const customBooks = customSyllabus
      .filter((b) => b.session === session && b.classLevel === classLevel && b.subject === activeSubject)
      .map((b) => ({ ...b, isCustom: true, chaptersVerified: true }));
    return [...base, ...customBooks];
  }, [classLevel, activeSubject, customSyllabus, session]);

  return (
    <div className="card-stack">
      <section className="card card-stack" style={{ gap: 14 }}>
        <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", flexWrap: "wrap", gap: 10 }}>
          <div>
            <h2 style={{ margin: 0, fontSize: "1.25rem" }}>
              <BookOpen size={20} style={{ verticalAlign: "middle", marginRight: 8, color: "var(--primary)" }} />
              {lang === "hi" ? "CBSE पाठ्यक्रम ब्राउज़र" : "CBSE Curriculum Browser"}
            </h2>
            <p style={{ margin: "4px 0 0", fontSize: "0.84rem", color: "var(--text-muted)" }}>
              {lang === "hi"
                ? "कक्षा, विषय, NCERT पुस्तक और अध्याय चुनें — बिना काल्पनिक अध्याय जोड़े।"
                : "Select class, subject, NCERT textbook & verified chapter."}
            </p>
          </div>
          <div className="chip-wrap" aria-label="Academic session">
            {ACADEMIC_SESSIONS.map((s) => (
              <button
                key={s}
                type="button"
                className={`chip ${session === s ? "active" : ""}`}
                onClick={() => onSessionChange(s)}
              >
                {s}
              </button>
            ))}
          </div>
        </div>

        {/* Class 6–12 */}
        <div>
          <div style={{ fontSize: "0.8rem", fontWeight: 700, color: "var(--text-muted)", marginBottom: 6 }}>
            {lang === "hi" ? "कक्षा चुनें (6–12)" : "Select Class (6–12)"}
          </div>
          <div className="chip-row">
            {CBSE_CLASSES.map((cls) => (
              <button
                key={cls}
                type="button"
                className={`chip ${classLevel === cls ? "active" : ""}`}
                onClick={() => {
                  onClassChange(cls);
                  setExpandedChapter(null);
                }}
              >
                {lang === "hi" ? `कक्षा ${cls}` : `Class ${cls}`}
              </button>
            ))}
          </div>
        </div>

        {/* Subjects */}
        <div>
          <div style={{ fontSize: "0.8rem", fontWeight: 700, color: "var(--text-muted)", marginBottom: 6 }}>
            {lang === "hi" ? "आधिकारिक विषय" : "Official Subjects"}
          </div>
          <div className="chip-row">
            {availableSubjects.map((subjId) => {
              const meta = getSubjectMeta(subjId);
              return (
                <button
                  key={subjId}
                  type="button"
                  className={`chip ${activeSubject === subjId ? "active" : ""}`}
                  onClick={() => {
                    setSelectedSubject(subjId);
                    setExpandedChapter(null);
                  }}
                >
                  {lang === "hi" ? meta.hi : meta.en}
                </button>
              );
            })}
          </div>
        </div>
      </section>

      {/* Textbooks */}
      {textbooks.length === 0 ? (
        <div className="notice">
          <Info size={18} />
          <span>
            {lang === "hi"
              ? "इस कक्षा व विषय के लिए कोई पुस्तक नहीं मिली। आप PDF अपलोड या सिलेबस प्रबंधन से जोड़ सकते हैं।"
              : "No textbooks configured yet for this class/subject. Upload a PDF or add one in Admin Syllabus."}
          </span>
        </div>
      ) : (
        textbooks.map((book) => (
          <section key={book.id} className="card card-stack" style={{ gap: 12 }}>
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", flexWrap: "wrap", gap: 8 }}>
              <div>
                <h3 style={{ margin: 0, fontSize: "1.1rem" }}>{book.title}</h3>
                <span style={{ fontSize: "0.8rem", color: "var(--text-muted)" }}>
                  {book.editionNote || `Session ${session}`}
                </span>
              </div>
              <div style={{ display: "flex", gap: 6, flexWrap: "wrap" }}>
                {book.isNewNcfEdition && (
                  <span className="badge badge-primary">
                    {lang === "hi" ? "नया NCF संस्करण" : "New NCF Edition"}
                  </span>
                )}
                {book.isCustom ? (
                  <span className="badge badge-tertiary">{lang === "hi" ? "कस्टम सिलेबस" : "Custom"}</span>
                ) : book.chaptersVerified ? (
                  <span className="badge badge-success">
                    <CheckCircle2 size={13} />
                    {lang === "hi" ? "सत्यापित अध्याय" : "Verified Chapters"}
                  </span>
                ) : (
                  <span className="badge badge-warn">
                    {lang === "hi" ? "PDF अपलोड आवश्यक" : "Upload PDF to verify"}
                  </span>
                )}
              </div>
            </div>

            {!book.chaptersVerified || book.chapters.length === 0 ? (
              <div className="notice warn" style={{ justifyContent: "space-between", alignItems: "center", flexWrap: "wrap" }}>
                <div style={{ display: "flex", gap: 10, alignItems: "flex-start", flex: 1 }}>
                  <Info size={18} style={{ flexShrink: 0, marginTop: 2 }} />
                  <span>
                    {book.verificationNote ||
                      (lang === "hi"
                        ? "सटीकता के लिए कृपया अपनी आधिकारिक NCERT PDF अपलोड करें।"
                        : "To avoid invented chapters, upload your official NCERT PDF to read exact chapters.")}
                  </span>
                </div>
                <Link to="/pdf" className="btn-outline" style={{ textDecoration: "none", minHeight: 42 }}>
                  <FileUp size={16} />
                  {lang === "hi" ? "PDF अपलोड करें" : "Upload PDF"}
                </Link>
              </div>
            ) : (
              <div className="card-stack" style={{ gap: 8 }}>
                {book.chapters.map((ch) => {
                  const key = `${book.id}_${ch.number}_${ch.title}`;
                  const isOpen = expandedChapter === key;
                  return (
                    <div key={key} className="chapter-card">
                      <button
                        type="button"
                        className="chapter-header"
                        onClick={() => setExpandedChapter(isOpen ? null : key)}
                      >
                        <div>
                          <div style={{ fontSize: "0.75rem", color: "var(--primary)", fontWeight: 700 }}>
                            {lang === "hi" ? `अध्याय ${ch.number}` : `Chapter ${ch.number}`}
                            {ch.strand ? ` • ${ch.strand}` : ""}
                          </div>
                          <div style={{ fontWeight: 700, fontSize: "0.95rem" }}>{ch.title}</div>
                        </div>
                        {isOpen ? <ChevronUp size={18} /> : <ChevronDown size={18} />}
                      </button>

                      {isOpen && (
                        <div className="chapter-body">
                          {(ch.topics || []).map((topic) => {
                            const tTitle = typeof topic === "string" ? topic : topic.title;
                            const tpl = typeof topic === "string" ? "DYNAMIC_FLOW_DIAGRAM" : topic.template || "DYNAMIC_FLOW_DIAGRAM";
                            return (
                              <div
                                key={tTitle}
                                style={{
                                  display: "flex",
                                  alignItems: "center",
                                  justifyContent: "space-between",
                                  gap: 10,
                                  flexWrap: "wrap",
                                  padding: "10px 12px",
                                  borderRadius: 12,
                                  background: "var(--surface-variant)",
                                }}
                              >
                                <div>
                                  <div style={{ fontWeight: 600, fontSize: "0.9rem" }}>{tTitle}</div>
                                  <div style={{ fontSize: "0.75rem", color: "var(--text-muted)" }}>
                                    {ANIMATION_TEMPLATES[tpl]?.[lang] || ""}
                                  </div>
                                </div>
                                <button
                                  type="button"
                                  className="btn-primary"
                                  style={{ minHeight: 40, padding: "8px 14px", fontSize: "0.84rem" }}
                                  onClick={() =>
                                    onStartTopic({
                                      topicQuery: `${tTitle} (${book.title}, Chapter ${ch.number}: ${ch.title})`,
                                      subject: book.subject,
                                      fallbackTemplate: tpl,
                                      curriculumContext: {
                                        academicSession: session,
                                        classLevel: book.classLevel,
                                        textbookTitle: book.title,
                                        chapterTitle: `Ch ${ch.number}: ${ch.title}`,
                                      },
                                    })
                                  }
                                >
                                  <Sparkles size={14} />
                                  {lang === "hi" ? "एनीमेशन के साथ सीखें" : "Learn with Animation"}
                                </button>
                              </div>
                            );
                          })}
                        </div>
                      )}
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        ))
      )}
    </div>
  );
}
