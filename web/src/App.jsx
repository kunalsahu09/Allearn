import React, { useEffect, useState } from "react";
import { BrowserRouter, Navigate, Route, Routes, useNavigate } from "react-router-dom";
import Layout from "./components/Layout";
import HomePage from "./pages/HomePage";
import CurriculumPage from "./pages/CurriculumPage";
import PdfUploadPage from "./pages/PdfUploadPage";
import AdminSyllabusPage from "./pages/AdminSyllabusPage";
import LearningPage from "./pages/LearningPage";
import QuizPage from "./pages/QuizPage";
import BellJar3DClassroom from "./components/BellJar3DClassroom";
import { ACADEMIC_SESSIONS } from "./data/curriculumData";
import { generateTopicCourse } from "./services/aiService";

function readStorage(key, fallback) {
  try {
    const raw = localStorage.getItem(key);
    return raw ? JSON.parse(raw) : fallback;
  } catch {
    return fallback;
  }
}

function AppShell() {
  const navigate = useNavigate();

  const [lang, setLang] = useState(() => readStorage("lv_lang", "hi"));
  const [theme, setTheme] = useState(() => readStorage("lv_theme", "light"));
  const [session, setSession] = useState(() => readStorage("lv_session", ACADEMIC_SESSIONS[0]));
  const [classLevel, setClassLevel] = useState(() => readStorage("lv_class", 9));
  const [recentLessons, setRecentLessons] = useState(() => readStorage("lv_recent", []));
  const [customSyllabus, setCustomSyllabus] = useState(() => readStorage("lv_custom_syllabus", []));

  const [activeCourse, setActiveCourse] = useState(null);
  const [previewTopic, setPreviewTopic] = useState(null);
  const [lastRequest, setLastRequest] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem("lv_theme", JSON.stringify(theme));
  }, [theme]);

  useEffect(() => {
    localStorage.setItem("lv_lang", JSON.stringify(lang));
  }, [lang]);

  useEffect(() => {
    localStorage.setItem("lv_session", JSON.stringify(session));
  }, [session]);

  useEffect(() => {
    localStorage.setItem("lv_class", JSON.stringify(classLevel));
  }, [classLevel]);

  useEffect(() => {
    localStorage.setItem("lv_recent", JSON.stringify(recentLessons));
  }, [recentLessons]);

  useEffect(() => {
    localStorage.setItem("lv_custom_syllabus", JSON.stringify(customSyllabus));
  }, [customSyllabus]);

  const saveRecent = (course) => {
    setRecentLessons((prev) => {
      const next = [course, ...prev.filter((c) => c.id !== course.id)].slice(0, 10);
      return next;
    });
  };

  const handleStartTopic = async (req) => {
    if (req.savedCourse) {
      setActiveCourse(req.savedCourse);
      setPreviewTopic(null);
      setError("");
      setLoading(false);
      navigate("/learn");
      return;
    }

    setLastRequest(req);
    setActiveCourse(null);
    setPreviewTopic(
      req.fallbackTemplate
        ? {
            en: req.topicQuery,
            hi: req.topicQuery,
            topicQuery: req.topicQuery,
            subject: req.subject,
            template: req.fallbackTemplate,
          }
        : null
    );
    setError("");
    setLoading(true);
    navigate("/learn");

    try {
      const generated = await generateTopicCourse({
        topicQuery: req.topicQuery,
        subject: req.subject,
        language: lang,
        curriculumContext: req.curriculumContext || null,
        pdfBase64: req.pdfBase64 || null,
      });
      setActiveCourse(generated);
      saveRecent(generated);
    } catch (err) {
      setError(err.message || "Failed to generate lesson.");
    } finally {
      setLoading(false);
    }
  };

  const handlePreviewAnimation = (topic) => {
    setActiveCourse(null);
    setError("");
    setLoading(false);
    setPreviewTopic(topic);
    navigate("/learn");
  };

  const handleAddCustomSyllabus = (entry) => {
    setCustomSyllabus((prev) => {
      const existingIdx = prev.findIndex(
        (b) =>
          b.session === entry.session &&
          b.classLevel === entry.classLevel &&
          b.subject === entry.subject &&
          b.title.toLowerCase() === entry.bookTitle.toLowerCase()
      );
      if (existingIdx >= 0) {
        const copy = [...prev];
        const book = { ...copy[existingIdx] };
        const chapters = [...book.chapters];
        const chIdx = chapters.findIndex(
          (c) => c.number === entry.chapterNumber || c.title.toLowerCase() === entry.chapterTitle.toLowerCase()
        );
        if (chIdx >= 0) {
          chapters[chIdx] = {
            ...chapters[chIdx],
            topics: [...chapters[chIdx].topics, { title: entry.topicTitle, template: entry.template }],
          };
        } else {
          chapters.push({
            number: entry.chapterNumber,
            title: entry.chapterTitle,
            topics: [{ title: entry.topicTitle, template: entry.template }],
          });
        }
        book.chapters = chapters.sort((a, b) => a.number - b.number);
        copy[existingIdx] = book;
        return copy;
      }
      return [
        ...prev,
        {
          id: `custom_${Date.now()}`,
          session: entry.session,
          classLevel: entry.classLevel,
          subject: entry.subject,
          title: entry.bookTitle,
          editionNote: `Custom • ${entry.session}`,
          chapters: [
            {
              number: entry.chapterNumber,
              title: entry.chapterTitle,
              topics: [{ title: entry.topicTitle, template: entry.template }],
            },
          ],
        },
      ];
    });
  };

  const handleDeleteCustomSyllabus = (id) => {
    setCustomSyllabus((prev) => prev.filter((b) => b.id !== id));
  };

  return (
    <Layout
      lang={lang}
      onToggleLang={() => setLang((l) => (l === "hi" ? "en" : "hi"))}
      theme={theme}
      onToggleTheme={() => setTheme((t) => (t === "dark" ? "light" : "dark"))}
    >
      <Routes>
        <Route
          path="/"
          element={
            <HomePage
              lang={lang}
              recentLessons={recentLessons}
              onStartTopic={handleStartTopic}
              onPreviewAnimation={handlePreviewAnimation}
            />
          }
        />
        <Route
          path="/curriculum"
          element={
            <CurriculumPage
              lang={lang}
              session={session}
              onSessionChange={setSession}
              classLevel={classLevel}
              onClassChange={setClassLevel}
              customSyllabus={customSyllabus}
              onStartTopic={handleStartTopic}
            />
          }
        />
        <Route
          path="/pdf"
          element={<PdfUploadPage lang={lang} session={session} onStartTopic={handleStartTopic} />}
        />
        <Route
          path="/admin"
          element={
            <AdminSyllabusPage
              lang={lang}
              customSyllabus={customSyllabus}
              onAddEntry={handleAddCustomSyllabus}
              onDeleteEntry={handleDeleteCustomSyllabus}
            />
          }
        />
        <Route
          path="/learn"
          element={
            <LearningPage
              lang={lang}
              course={activeCourse}
              loading={loading}
              error={error}
              previewTopic={previewTopic}
              onStartQuiz={() => navigate("/quiz")}
              onRetry={lastRequest ? () => handleStartTopic(lastRequest) : null}
            />
          }
        />
        <Route path="/classroom" element={<BellJar3DClassroom />} />
        <Route
          path="/quiz"
          element={<QuizPage lang={lang} course={activeCourse} onRevise={() => navigate("/learn")} />}
        />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </Layout>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <AppShell />
    </BrowserRouter>
  );
}
