import React, { useState } from "react";
import { PlusCircle, Settings2, Trash2 } from "lucide-react";
import { ACADEMIC_SESSIONS, ANIMATION_TEMPLATES, CBSE_CLASSES, SUBJECTS, getSubjectMeta } from "../data/curriculumData";

export default function AdminSyllabusPage({ lang, customSyllabus, onAddEntry, onDeleteEntry }) {
  const [session, setSession] = useState(ACADEMIC_SESSIONS[0]);
  const [classLevel, setClassLevel] = useState(9);
  const [subject, setSubject] = useState("science");
  const [bookTitle, setBookTitle] = useState("");
  const [chapterNumber, setChapterNumber] = useState("1");
  const [chapterTitle, setChapterTitle] = useState("");
  const [topicTitle, setTopicTitle] = useState("");
  const [template, setTemplate] = useState("DYNAMIC_FLOW_DIAGRAM");

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!bookTitle.trim() || !chapterTitle.trim() || !topicTitle.trim()) return;
    onAddEntry({
      session,
      classLevel: Number(classLevel),
      subject,
      bookTitle: bookTitle.trim(),
      chapterNumber: Number(chapterNumber) || 1,
      chapterTitle: chapterTitle.trim(),
      topicTitle: topicTitle.trim(),
      template,
    });
    setChapterTitle("");
    setTopicTitle("");
  };

  return (
    <div className="card-stack">
      <section className="card card-stack" style={{ gap: 14 }}>
        <div>
          <h2 style={{ margin: 0, fontSize: "1.25rem" }}>
            <Settings2 size={20} style={{ verticalAlign: "middle", marginRight: 8, color: "var(--primary)" }} />
            {lang === "hi" ? "सिलेबस और पाठ्यपुस्तक प्रबंधन" : "Admin Syllabus Manager"}
          </h2>
          <p style={{ margin: "4px 0 0", fontSize: "0.84rem", color: "var(--text-muted)" }}>
            {lang === "hi"
              ? "2026–27 या 2027–28 के लिए नई NCERT पुस्तकें और अध्याय जोड़ें। ये आपके ब्राउज़र में सहेजे जाते हैं और CBSE ब्राउज़र में तुरंत दिखते हैं।"
              : "Add updated NCERT textbooks, chapters & topics for 2026–27 or 2027–28. Stored locally in your browser and shown immediately inside the CBSE Curriculum browser."}
          </p>
        </div>

        <form onSubmit={handleSubmit} className="card-stack" style={{ gap: 12 }}>
          <div className="form-grid">
            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "शैक्षणिक सत्र" : "Academic Session"}
              <select className="input" value={session} onChange={(e) => setSession(e.target.value)}>
                {ACADEMIC_SESSIONS.map((s) => (
                  <option key={s} value={s}>{s}</option>
                ))}
              </select>
            </label>

            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "कक्षा" : "Class"}
              <select className="input" value={classLevel} onChange={(e) => setClassLevel(e.target.value)}>
                {CBSE_CLASSES.map((c) => (
                  <option key={c} value={c}>{lang === "hi" ? `कक्षा ${c}` : `Class ${c}`}</option>
                ))}
              </select>
            </label>

            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "विषय" : "Subject"}
              <select className="input" value={subject} onChange={(e) => setSubject(e.target.value)}>
                {SUBJECTS.filter((s) => s.id !== "all").map((s) => (
                  <option key={s.id} value={s.id}>{lang === "hi" ? s.hi : s.en}</option>
                ))}
              </select>
            </label>

            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "एनीमेशन प्रकार" : "Animation Template"}
              <select className="input" value={template} onChange={(e) => setTemplate(e.target.value)}>
                {Object.entries(ANIMATION_TEMPLATES).map(([k, v]) => (
                  <option key={k} value={k}>{lang === "hi" ? v.hi : v.en}</option>
                ))}
              </select>
            </label>
          </div>

          <div className="form-grid">
            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "पुस्तक का नाम" : "Textbook Name"}
              <input
                className="input"
                value={bookTitle}
                onChange={(e) => setBookTitle(e.target.value)}
                placeholder={lang === "hi" ? "जैसे: Kaveri" : "e.g. Kaveri"}
                required
              />
            </label>

            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "अध्याय संख्या" : "Chapter No."}
              <input
                type="number"
                min="1"
                className="input"
                value={chapterNumber}
                onChange={(e) => setChapterNumber(e.target.value)}
                required
              />
            </label>
          </div>

          <div className="form-grid">
            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "अध्याय का नाम" : "Chapter Title"}
              <input
                className="input"
                value={chapterTitle}
                onChange={(e) => setChapterTitle(e.target.value)}
                placeholder={lang === "hi" ? "जैसे: The Road Not Taken" : "e.g. The Road Not Taken"}
                required
              />
            </label>

            <label style={{ display: "flex", flexDirection: "column", gap: 4, fontSize: "0.82rem", fontWeight: 600 }}>
              {lang === "hi" ? "टॉपिक का नाम" : "Topic Title"}
              <input
                className="input"
                value={topicTitle}
                onChange={(e) => setTopicTitle(e.target.value)}
                placeholder={lang === "hi" ? "जैसे: Poetic Devices & Theme" : "e.g. Poetic Devices & Theme"}
                required
              />
            </label>
          </div>

          <button type="submit" className="btn-primary" style={{ alignSelf: "flex-start" }}>
            <PlusCircle size={17} />
            {lang === "hi" ? "सिलेबस में जोड़ें" : "Add to Syllabus"}
          </button>
        </form>
      </section>

      <section className="card card-stack" style={{ gap: 10 }}>
        <h3 style={{ margin: 0, fontSize: "1.05rem" }}>
          {lang === "hi" ? "जोड़ी गई पुस्तकें" : "Saved Custom Textbooks"} ({customSyllabus.length})
        </h3>
        {customSyllabus.length === 0 ? (
          <p style={{ margin: 0, color: "var(--text-muted)", fontSize: "0.88rem" }}>
            {lang === "hi" ? "अभी कोई कस्टम पुस्तक नहीं जोड़ी गई है।" : "No custom textbooks added yet."}
          </p>
        ) : (
          customSyllabus.map((book) => {
            const meta = getSubjectMeta(book.subject);
            return (
              <div
                key={book.id}
                style={{
                  border: "1px solid var(--outline-variant)",
                  borderRadius: 14,
                  padding: 14,
                  display: "flex",
                  justifyContent: "space-between",
                  alignItems: "flex-start",
                  gap: 10,
                }}
              >
                <div>
                  <span className="badge badge-tertiary" style={{ marginBottom: 4 }}>
                    {book.session} • Class {book.classLevel} • {lang === "hi" ? meta.hi : meta.en}
                  </span>
                  <div style={{ fontWeight: 700 }}>{book.title}</div>
                  <div style={{ fontSize: "0.82rem", color: "var(--text-muted)" }}>
                    {book.chapters.length} {lang === "hi" ? "अध्याय" : "chapter(s)"}
                  </div>
                </div>
                <button
                  type="button"
                  className="icon-btn"
                  aria-label="Delete custom textbook"
                  onClick={() => onDeleteEntry(book.id)}
                >
                  <Trash2 size={16} />
                </button>
              </div>
            );
          })
        )}
      </section>
    </div>
  );
}
