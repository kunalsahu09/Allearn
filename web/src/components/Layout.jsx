import React from "react";
import { NavLink, Link } from "react-router-dom";
import { BookOpen, Box, FileUp, Home, Languages, Moon, Settings2, Sparkles, Sun } from "lucide-react";

export default function Layout({ children, lang, onToggleLang, theme, onToggleTheme }) {
  const navItems = [
    { to: "/", label: lang === "hi" ? "होम" : "Home", icon: Home, end: true },
    { to: "/classroom", label: lang === "hi" ? "3D साउंड लैब" : "3D Sound Lab", icon: Box },
    { to: "/curriculum", label: lang === "hi" ? "CBSE 2026–27" : "CBSE Syllabus", icon: BookOpen },
    { to: "/pdf", label: lang === "hi" ? "PDF अपलोड" : "Upload PDF", icon: FileUp },
    { to: "/admin", label: lang === "hi" ? "सिलेबस प्रबंधन" : "Admin Syllabus", icon: Settings2 },
  ];

  return (
    <div className="container">
      <header className="topbar">
        <Link to="/" className="brand">
          <div className="brand-mark" aria-hidden="true">
            <Sparkles size={22} />
          </div>
          <div>
            <h1 className="brand-title">LearnVisually AI</h1>
            <p className="brand-sub">
              {lang === "hi" ? "CBSE 2026–27 • एनिमेटेड हिंदी शिक्षक" : "CBSE 2026–27 • Animated AI Teacher"}
            </p>
          </div>
        </Link>

        <div className="topbar-actions">
          <button
            type="button"
            className="lang-chip"
            onClick={onToggleLang}
            aria-label="Toggle language"
            data-testid="language-toggle"
          >
            <Languages size={16} />
            {lang === "hi" ? "EN / हिन्दी" : "हिन्दी / EN"}
          </button>
          <button
            type="button"
            className="icon-btn"
            onClick={onToggleTheme}
            aria-label={theme === "dark" ? "Switch to light mode" : "Switch to dark mode"}
            data-testid="theme-toggle"
          >
            {theme === "dark" ? <Sun size={18} /> : <Moon size={18} />}
          </button>
        </div>
      </header>

      <nav className="nav-links" aria-label="Main navigation">
        {navItems.map((item) => {
          const Icon = item.icon;
          return (
            <NavLink
              key={item.to}
              to={item.to}
              end={item.end}
              className={({ isActive }) => `chip ${isActive ? "active" : ""}`}
              style={{ textDecoration: "none" }}
            >
              <Icon size={15} />
              {item.label}
            </NavLink>
          );
        })}
      </nav>

      <main>{children}</main>
    </div>
  );
}
