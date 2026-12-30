import React, { useEffect, useRef, useState } from "react";
import { Maximize2, Pause, Play, RotateCcw, Volume2, VolumeX, X, ZoomIn, ZoomOut } from "lucide-react";
import { ANIMATION_TEMPLATES } from "../data/curriculumData";
import { webSoundEngine } from "../services/soundService";

function drawArrow(ctx, x1, y1, x2, y2, color, width = 4, label = "", labelOffsetY = -14) {
  const angle = Math.atan2(y2 - y1, x2 - x1);
  const head = 12;
  ctx.save();
  ctx.strokeStyle = color;
  ctx.fillStyle = color;
  ctx.lineWidth = width;
  ctx.lineCap = "round";
  ctx.beginPath();
  ctx.moveTo(x1, y1);
  ctx.lineTo(x2, y2);
  ctx.stroke();

  ctx.beginPath();
  ctx.moveTo(x2, y2);
  ctx.lineTo(x2 - head * Math.cos(angle - Math.PI / 6), y2 - head * Math.sin(angle - Math.PI / 6));
  ctx.lineTo(x2 - head * Math.cos(angle + Math.PI / 6), y2 - head * Math.sin(angle + Math.PI / 6));
  ctx.closePath();
  ctx.fill();

  if (label) {
    ctx.font = "700 13px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.textAlign = "center";
    ctx.fillStyle = "#f8fafc";
    ctx.fillText(label, (x1 + x2) / 2, (y1 + y2) / 2 + labelOffsetY);
  }
  ctx.restore();
}

function drawRoundedBox(ctx, x, y, w, h, r, fill, stroke) {
  ctx.beginPath();
  ctx.moveTo(x + r, y);
  ctx.lineTo(x + w - r, y);
  ctx.quadraticCurveTo(x + w, y, x + w, y + r);
  ctx.lineTo(x + w, y + h - r);
  ctx.quadraticCurveTo(x + w, y + h, x + w - r, y + h);
  ctx.lineTo(x + r, y + h);
  ctx.quadraticCurveTo(x, y + h, x, y + h - r);
  ctx.lineTo(x, y + r);
  ctx.quadraticCurveTo(x, y, x + r, y);
  ctx.closePath();
  if (fill) {
    ctx.fillStyle = fill;
    ctx.fill();
  }
  if (stroke) {
    ctx.strokeStyle = stroke;
    ctx.lineWidth = 2;
    ctx.stroke();
  }
}

function drawBackdrop(ctx, w, h) {
  const grad = ctx.createLinearGradient(0, 0, w, h);
  grad.addColorStop(0, "#0b1026");
  grad.addColorStop(1, "#141f46");
  ctx.fillStyle = grad;
  ctx.fillRect(0, 0, w, h);

  ctx.strokeStyle = "rgba(148, 163, 184, 0.08)";
  ctx.lineWidth = 1;
  const step = 34;
  for (let x = 0; x < w; x += step) {
    ctx.beginPath();
    ctx.moveTo(x, 0);
    ctx.lineTo(x, h);
    ctx.stroke();
  }
  for (let y = 0; y < h; y += step) {
    ctx.beginPath();
    ctx.moveTo(0, y);
    ctx.lineTo(w, y);
    ctx.stroke();
  }
}

function renderNewton(ctx, w, h, t, lang, focus) {
  const floorY = h * 0.78;
  ctx.fillStyle = "#1e293b";
  ctx.fillRect(0, floorY, w, h - floorY);

  // Wall on right
  const wallX = w * 0.74;
  ctx.fillStyle = "#334155";
  ctx.fillRect(wallX, h * 0.18, 28, floorY - h * 0.18);
  for (let y = h * 0.22; y < floorY; y += 22) {
    ctx.strokeStyle = "#475569";
    ctx.beginPath();
    ctx.moveTo(wallX, y);
    ctx.lineTo(wallX + 28, y);
    ctx.stroke();
  }

  const push = (Math.sin(t * 2.2) + 1) / 2;
  const skateX = w * 0.34 - push * (w * 0.09);

  // Skateboard
  drawRoundedBox(ctx, skateX - 38, floorY - 12, 76, 10, 5, "#f59e0b");
  ctx.fillStyle = "#94a3b8";
  ctx.beginPath();
  ctx.arc(skateX - 24, floorY - 3, 6, 0, Math.PI * 2);
  ctx.arc(skateX + 24, floorY - 3, 6, 0, Math.PI * 2);
  ctx.fill();

  // Stick person pushing wall
  const lean = 10 + push * 6;
  ctx.strokeStyle = "#e2e8f0";
  ctx.lineWidth = 6;
  ctx.lineCap = "round";
  // Legs
  ctx.beginPath();
  ctx.moveTo(skateX - 10, floorY - 12);
  ctx.lineTo(skateX + lean, floorY - 58);
  ctx.lineTo(skateX + 14, floorY - 12);
  ctx.stroke();
  // Torso
  ctx.beginPath();
  ctx.moveTo(skateX + lean, floorY - 58);
  ctx.lineTo(skateX + lean + 14, floorY - 106);
  ctx.stroke();
  // Arms reaching wall
  const armEndX = skateX + lean + 64 + push * 8;
  ctx.beginPath();
  ctx.moveTo(skateX + lean + 12, floorY - 94);
  ctx.lineTo(Math.min(wallX - 2, armEndX), floorY - 92);
  ctx.stroke();
  // Head
  ctx.fillStyle = "#38bdf8";
  ctx.beginPath();
  ctx.arc(skateX + lean + 16, floorY - 124, 15, 0, Math.PI * 2);
  ctx.fill();

  // Action & Reaction Arrows
  const len = 46 + push * 48;
  const actionColor = focus === 0 ? "#fbbf24" : "#f59e0b";
  const reactColor = focus === 1 ? "#34d399" : "#10b981";
  drawArrow(
    ctx,
    wallX - len,
    floorY - 102,
    wallX - 4,
    floorY - 102,
    actionColor,
    5,
    lang === "hi" ? "क्रिया (Action)" : "Action (+F)",
    -14
  );
  drawArrow(
    ctx,
    wallX - 4,
    floorY - 68,
    wallX - len,
    floorY - 68,
    reactColor,
    5,
    lang === "hi" ? "प्रतिक्रिया (Reaction)" : "Reaction (-F)",
    24
  );

  // Caption
  ctx.fillStyle = "#cbd5e1";
  ctx.font = "600 13px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.textAlign = "center";
  ctx.fillText(
    lang === "hi" ? "F(क्रिया) = −F(प्रतिक्रिया) • समान और विपरीत बल" : "F(action) = −F(reaction) • Equal & Opposite Force",
    w / 2,
    h * 0.14
  );
}

function renderHeart(ctx, w, h, t, lang, focus) {
  const cx = w / 2;
  const cy = h * 0.52;
  const beat = 1 + 0.08 * Math.pow(Math.sin(t * 3.8), 2);

  // Background pulse glow
  const glow = ctx.createRadialGradient(cx, cy, 12, cx, cy, Math.min(w, h) * 0.42);
  glow.addColorStop(0, "rgba(239, 68, 68, 0.32)");
  glow.addColorStop(1, "rgba(239, 68, 68, 0)");
  ctx.fillStyle = glow;
  ctx.fillRect(0, 0, w, h);

  ctx.save();
  ctx.translate(cx, cy);
  ctx.scale(beat, beat);

  const chambers = [
    { x: -72, y: -56, w: 66, h: 48, fill: "#2563eb", label: lang === "hi" ? "दायाँ आलिंद (RA)" : "Right Atrium" },
    { x: 6, y: -56, w: 66, h: 48, fill: "#dc2626", label: lang === "hi" ? "बायाँ आलिंद (LA)" : "Left Atrium" },
    { x: -72, y: -2, w: 66, h: 72, fill: "#1d4ed8", label: lang === "hi" ? "दायाँ निलय (RV)" : "Right Ventricle" },
    { x: 6, y: -2, w: 66, h: 72, fill: "#b91c1c", label: lang === "hi" ? "बायाँ निलय (LV)" : "Left Ventricle" },
  ];

  chambers.forEach((c, idx) => {
    const isFocus = focus === idx;
    drawRoundedBox(ctx, c.x, c.y, c.w, c.h, 16, c.fill, isFocus ? "#fef08a" : "#fca5a5");
    ctx.fillStyle = "#ffffff";
    ctx.font = "700 10.5px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(c.label, c.x + c.w / 2, c.y + c.h / 2 + 4);
  });

  // Animated blood droplets along left/right circuits
  for (let i = 0; i < 6; i++) {
    const p = (t * 0.45 + i / 6) % 1;
    // Deoxygenated (blue) incoming right side
    const bx = -125 + p * 55;
    const by = -32 + Math.sin(p * Math.PI) * 14;
    ctx.fillStyle = "#60a5fa";
    ctx.beginPath();
    ctx.arc(bx, by, 5, 0, Math.PI * 2);
    ctx.fill();

    // Oxygenated (red) outgoing left side
    const rx = 74 + p * 58;
    const ry = 32 - Math.sin(p * Math.PI) * 16;
    ctx.fillStyle = "#fb7185";
    ctx.beginPath();
    ctx.arc(rx, ry, 5, 0, Math.PI * 2);
    ctx.fill();
  }
  ctx.restore();

  ctx.font = "600 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.textAlign = "center";
  ctx.fillStyle = "#93c5fd";
  ctx.fillText(lang === "hi" ? "नीला: अशुद्ध रक्त (CO₂)" : "Blue: Deoxygenated (CO₂)", w * 0.24, h * 0.9);
  ctx.fillStyle = "#fda4af";
  ctx.fillText(lang === "hi" ? "लाल: शुद्ध रक्त (O₂)" : "Red: Oxygenated (O₂)", w * 0.76, h * 0.9);
}

function renderVolcano(ctx, w, h, t, lang, focus) {
  const groundY = h * 0.82;
  // Ash plume
  for (let i = 0; i < 12; i++) {
    const life = (t * 0.5 + i / 12) % 1;
    const px = w / 2 + Math.sin(life * 5 + i) * 34 * life;
    const py = h * 0.34 - life * h * 0.32;
    ctx.fillStyle = `rgba(148, 163, 184, ${0.65 * (1 - life)})`;
    ctx.beginPath();
    ctx.arc(px, py, 14 + life * 28, 0, Math.PI * 2);
    ctx.fill();
  }

  // Ground & magma chamber
  ctx.fillStyle = "#3f2e21";
  ctx.fillRect(0, groundY, w, h - groundY);

  // Mountain cone
  ctx.fillStyle = "#4b3832";
  ctx.beginPath();
  ctx.moveTo(w * 0.16, groundY);
  ctx.lineTo(w * 0.44, h * 0.34);
  ctx.lineTo(w * 0.56, h * 0.34);
  ctx.lineTo(w * 0.84, groundY);
  ctx.closePath();
  ctx.fill();

  // Magma chamber
  ctx.fillStyle = "#ea580c";
  ctx.beginPath();
  ctx.ellipse(w / 2, groundY + 14, w * 0.14, 24, 0, 0, Math.PI * 2);
  ctx.fill();

  // Conduit
  const glowH = (Math.sin(t * 3) + 1) / 2;
  ctx.fillStyle = glowH > 0.5 ? "#f97316" : "#fb923c";
  ctx.fillRect(w / 2 - 12, h * 0.34, 24, groundY - h * 0.34 + 6);

  // Lava arcs
  for (let i = 0; i < 8; i++) {
    const p = (t * 0.85 + i * 0.14) % 1;
    const dir = i % 2 === 0 ? -1 : 1;
    const lx = w / 2 + dir * p * (70 + (i % 3) * 28);
    const ly = h * 0.34 - Math.sin(p * Math.PI) * (58 + (i % 2) * 24) + p * 60;
    ctx.fillStyle = p < 0.4 ? "#fde047" : "#ef4444";
    ctx.beginPath();
    ctx.arc(lx, ly, 5.5, 0, Math.PI * 2);
    ctx.fill();
  }

  ctx.font = "700 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.fillStyle = focus === 0 ? "#fde047" : "#fed7aa";
  ctx.textAlign = "center";
  ctx.fillText(lang === "hi" ? "मैग्मा कक्ष" : "Magma Chamber", w / 2, groundY + 20);
  ctx.fillStyle = focus === 2 ? "#fde047" : "#e2e8f0";
  ctx.fillText(lang === "hi" ? "राख और गैस बादल" : "Ash & Gas Cloud", w * 0.72, h * 0.18);
  ctx.fillStyle = focus === 1 ? "#fde047" : "#fdba74";
  ctx.fillText(lang === "hi" ? "लावा प्रवाह" : "Lava Flow", w * 0.25, h * 0.52);
}

function renderTimeline(ctx, w, h, t, lang, nodes, focus) {
  const fallbackNodes = [
    { label: "1789", subtitle: lang === "hi" ? "क्रांति की शुरुआत" : "Bastille Stormed" },
    { label: "1791", subtitle: lang === "hi" ? "संविधान" : "Constitution" },
    { label: "1793", subtitle: lang === "hi" ? "गणतंत्र" : "Republic Phase" },
    { label: "1799", subtitle: lang === "hi" ? "नया शासन" : "New Era" },
  ];
  const items = (nodes?.length ? nodes : fallbackNodes).slice(0, 5);
  const y = h * 0.54;
  const startX = w * 0.12;
  const endX = w * 0.88;
  const span = endX - startX;

  ctx.strokeStyle = "#334155";
  ctx.lineWidth = 6;
  ctx.lineCap = "round";
  ctx.beginPath();
  ctx.moveTo(startX, y);
  ctx.lineTo(endX, y);
  ctx.stroke();

  const progress = (t * 0.22) % 1;
  ctx.strokeStyle = "#f59e0b";
  ctx.beginPath();
  ctx.moveTo(startX, y);
  ctx.lineTo(startX + span * progress, y);
  ctx.stroke();

  items.forEach((item, i) => {
    const x = items.length === 1 ? w / 2 : startX + (span * i) / (items.length - 1);
    const active = i === focus || Math.abs(progress - i / Math.max(1, items.length - 1)) < 0.14;
    ctx.fillStyle = active ? "#fbbf24" : "#38bdf8";
    ctx.beginPath();
    ctx.arc(x, y, active ? 13 : 9, 0, Math.PI * 2);
    ctx.fill();

    const up = i % 2 === 0;
    const boxY = up ? y - 76 : y + 28;
    drawRoundedBox(ctx, x - 58, boxY, 116, 48, 12, active ? "rgba(245,158,11,0.22)" : "rgba(30,41,59,0.9)", active ? "#fbbf24" : "#475569");
    ctx.fillStyle = "#f8fafc";
    ctx.font = "700 11.5px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(String(item.label || "").slice(0, 14), x, boxY + 20);
    ctx.fillStyle = "#cbd5e1";
    ctx.font = "500 10px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.fillText(String(item.subtitle || "").slice(0, 18), x, boxY + 36);
  });
}

function renderPythagoras(ctx, w, h, t, lang, focus) {
  const pulse = (Math.sin(t * 1.8) + 1) / 2;
  const scale = Math.min(w, h) * 0.25 + pulse * 10;
  const ox = w * 0.36;
  const oy = h * 0.68;
  const a = scale * 1.05; // base
  const b = scale * 0.8; // height

  // Squares on sides
  ctx.fillStyle = focus === 0 ? "rgba(56,189,248,0.34)" : "rgba(56,189,248,0.16)";
  ctx.strokeStyle = "#38bdf8";
  ctx.lineWidth = 2;
  ctx.fillRect(ox, oy, a, a * 0.42);
  ctx.strokeRect(ox, oy, a, a * 0.42);

  ctx.fillStyle = focus === 1 ? "rgba(52,211,153,0.34)" : "rgba(52,211,153,0.16)";
  ctx.strokeStyle = "#34d399";
  ctx.fillRect(ox - b * 0.55, oy - b, b * 0.55, b);
  ctx.strokeRect(ox - b * 0.55, oy - b, b * 0.55, b);

  // Right triangle
  ctx.fillStyle = "rgba(251, 191, 36, 0.22)";
  ctx.strokeStyle = "#fbbf24";
  ctx.lineWidth = 3.5;
  ctx.beginPath();
  ctx.moveTo(ox, oy);
  ctx.lineTo(ox + a, oy);
  ctx.lineTo(ox, oy - b);
  ctx.closePath();
  ctx.fill();
  ctx.stroke();

  // Right angle mark
  ctx.strokeStyle = "#f8fafc";
  ctx.lineWidth = 2;
  ctx.strokeRect(ox, oy - 16, 16, 16);

  // Labels
  ctx.font = "700 13px 'JetBrains Mono', monospace";
  ctx.fillStyle = "#38bdf8";
  ctx.textAlign = "center";
  ctx.fillText("a = 4 (a² = 16)", ox + a / 2, oy + 22);
  ctx.fillStyle = "#34d399";
  ctx.fillText("b = 3", ox - 44, oy - b / 2);
  ctx.fillStyle = "#fbbf24";
  ctx.fillText("c = 5 (c² = 25)", ox + a * 0.62, oy - b * 0.55);

  ctx.fillStyle = "#f8fafc";
  ctx.font = "800 15px 'JetBrains Mono', monospace";
  ctx.fillText("a² + b² = c²  →  16 + 9 = 25", w * 0.55, h * 0.14);
  ctx.font = "600 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.fillStyle = "#cbd5e1";
  ctx.fillText(lang === "hi" ? "समकोण त्रिभुज प्रमेय" : "Right-Angled Triangle Theorem", w * 0.55, h * 0.92);
}

function renderSolarSystem(ctx, w, h, t, lang, focus) {
  const cx = w / 2;
  const cy = h / 2 + 6;
  const sunR = 24;

  const glow = ctx.createRadialGradient(cx, cy, 8, cx, cy, 56);
  glow.addColorStop(0, "rgba(251, 191, 36, 0.85)");
  glow.addColorStop(1, "rgba(251, 191, 36, 0)");
  ctx.fillStyle = glow;
  ctx.beginPath();
  ctx.arc(cx, cy, 56, 0, Math.PI * 2);
  ctx.fill();

  ctx.fillStyle = "#f59e0b";
  ctx.beginPath();
  ctx.arc(cx, cy, sunR, 0, Math.PI * 2);
  ctx.fill();

  const planets = [
    { name: lang === "hi" ? "बुध" : "Mercury", rx: 58, ry: 34, speed: 1.5, r: 5, color: "#94a3b8" },
    { name: lang === "hi" ? "शुक्र" : "Venus", rx: 92, ry: 52, speed: 1.1, r: 8, color: "#fbbf24" },
    { name: lang === "hi" ? "पृथ्वी" : "Earth", rx: 132, ry: 74, speed: 0.82, r: 9.5, color: "#38bdf8" },
    { name: lang === "hi" ? "मंगल" : "Mars", rx: 170, ry: 95, speed: 0.62, r: 7.5, color: "#f87171" },
    { name: lang === "hi" ? "बृहस्पति" : "Jupiter", rx: 218, ry: 118, speed: 0.36, r: 14, color: "#fdba74" },
  ];
  const fit = Math.min(1, (w * 0.45) / 218);

  planets.forEach((p, idx) => {
    const rx = p.rx * fit;
    const ry = p.ry * fit;
    ctx.strokeStyle = focus === idx ? "rgba(251,191,36,0.55)" : "rgba(148,163,184,0.22)";
    ctx.lineWidth = focus === idx ? 2 : 1;
    ctx.beginPath();
    ctx.ellipse(cx, cy, rx, ry, 0, 0, Math.PI * 2);
    ctx.stroke();

    const ang = t * p.speed + idx * 1.4;
    const px = cx + Math.cos(ang) * rx;
    const py = cy + Math.sin(ang) * ry;
    ctx.fillStyle = p.color;
    ctx.beginPath();
    ctx.arc(px, py, p.r, 0, Math.PI * 2);
    ctx.fill();

    ctx.fillStyle = "#e2e8f0";
    ctx.font = "600 10.5px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(p.name, px, py - p.r - 5);
  });
}

function renderPhotosynthesis(ctx, w, h, t, lang) {
  // Sun
  ctx.fillStyle = "#fbbf24";
  ctx.beginPath();
  ctx.arc(w * 0.16, h * 0.22, 26, 0, Math.PI * 2);
  ctx.fill();

  // Animated light photons
  for (let i = 0; i < 6; i++) {
    const p = (t * 0.6 + i / 6) % 1;
    const px = w * 0.19 + p * (w * 0.25);
    const py = h * 0.24 + p * (h * 0.28);
    ctx.fillStyle = `rgba(253, 224, 71, ${1 - p * 0.5})`;
    ctx.beginPath();
    ctx.arc(px, py, 5, 0, Math.PI * 2);
    ctx.fill();
  }

  // Leaf shape
  const cx = w * 0.52;
  const cy = h * 0.54;
  ctx.fillStyle = "#16a34a";
  ctx.strokeStyle = "#86efac";
  ctx.lineWidth = 3;
  ctx.beginPath();
  ctx.moveTo(cx - 95, cy + 16);
  ctx.quadraticCurveTo(cx, cy - 92, cx + 105, cy - 10);
  ctx.quadraticCurveTo(cx + 12, cy + 88, cx - 95, cy + 16);
  ctx.closePath();
  ctx.fill();
  ctx.stroke();

  // Vein
  ctx.strokeStyle = "#bbf7d0";
  ctx.lineWidth = 2.5;
  ctx.beginPath();
  ctx.moveTo(cx - 88, cy + 14);
  ctx.lineTo(cx + 88, cy - 6);
  ctx.stroke();

  // Inputs & outputs
  drawArrow(ctx, w * 0.28, h * 0.84, cx - 44, cy + 32, "#38bdf8", 4, lang === "hi" ? "जल (H₂O)" : "Water (H₂O)", -10);
  drawArrow(ctx, w * 0.72, h * 0.82, cx + 26, cy + 36, "#a78bfa", 4, "CO₂", 18);
  drawArrow(ctx, cx + 56, cy - 18, w * 0.86, h * 0.22, "#5eead4", 4, lang === "hi" ? "ऑक्सीजन (O₂)" : "Oxygen (O₂)", -12);

  ctx.fillStyle = "#f8fafc";
  ctx.font = "700 12.5px 'JetBrains Mono', monospace";
  ctx.textAlign = "center";
  ctx.fillText("6CO₂ + 6H₂O + Light → C₆H₁₂O₆ + 6O₂", w / 2, h * 0.12);
}

function renderAtom(ctx, w, h, t, lang, focus) {
  const cx = w / 2;
  const cy = h * 0.52;
  const baseR = Math.min(w, h) * 0.18;

  // Nucleus
  const nGlow = ctx.createRadialGradient(cx, cy, 4, cx, cy, 34);
  nGlow.addColorStop(0, "rgba(249,115,22,0.7)");
  nGlow.addColorStop(1, "rgba(249,115,22,0)");
  ctx.fillStyle = nGlow;
  ctx.beginPath();
  ctx.arc(cx, cy, 34, 0, Math.PI * 2);
  ctx.fill();

  const protons = [
    [-8, -6, "#ef4444"],
    [8, -5, "#94a3b8"],
    [-6, 8, "#94a3b8"],
    [7, 7, "#ef4444"],
    [0, 0, "#ef4444"],
  ];
  protons.forEach(([dx, dy, col]) => {
    ctx.fillStyle = col;
    ctx.beginPath();
    ctx.arc(cx + dx, cy + dy, 8, 0, Math.PI * 2);
    ctx.fill();
  });

  // Shells & Electrons
  const shells = [
    { rx: baseR * 1.4, ry: baseR * 0.72, angle: 0, count: 2, speed: 1.9 },
    { rx: baseR * 2.1, ry: baseR * 0.96, angle: 0.48, count: 3, speed: -1.25 },
    { rx: baseR * 2.1, ry: baseR * 0.96, angle: -0.48, count: 3, speed: 1.05 },
  ];
  shells.forEach((s, si) => {
    ctx.save();
    ctx.translate(cx, cy);
    ctx.rotate(s.angle);
    ctx.strokeStyle = focus === si ? "#fbbf24" : "rgba(56, 189, 248, 0.45)";
    ctx.lineWidth = focus === si ? 2.4 : 1.5;
    ctx.beginPath();
    ctx.ellipse(0, 0, s.rx, s.ry, 0, 0, Math.PI * 2);
    ctx.stroke();

    for (let i = 0; i < s.count; i++) {
      const a = t * s.speed + (i * Math.PI * 2) / s.count;
      ctx.fillStyle = "#38bdf8";
      ctx.beginPath();
      ctx.arc(Math.cos(a) * s.rx, Math.sin(a) * s.ry, 6, 0, Math.PI * 2);
      ctx.fill();
    }
    ctx.restore();
  });

  ctx.font = "600 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.textAlign = "center";
  ctx.fillStyle = "#fca5a5";
  ctx.fillText(lang === "hi" ? "प्रोटॉन (+)" : "Proton (+)", w * 0.22, h * 0.9);
  ctx.fillStyle = "#cbd5e1";
  ctx.fillText(lang === "hi" ? "न्यूट्रॉन (0)" : "Neutron (0)", w * 0.5, h * 0.9);
  ctx.fillStyle = "#7dd3fc";
  ctx.fillText(lang === "hi" ? "इलेक्ट्रॉन (−)" : "Electron (−)", w * 0.78, h * 0.9);
}

function renderSupplyDemand(ctx, w, h, t, lang) {
  const padL = w * 0.14;
  const padR = w * 0.88;
  const padT = h * 0.16;
  const padB = h * 0.82;

  ctx.strokeStyle = "#94a3b8";
  ctx.lineWidth = 2.5;
  ctx.beginPath();
  ctx.moveTo(padL, padT);
  ctx.lineTo(padL, padB);
  ctx.lineTo(padR, padB);
  ctx.stroke();

  const shift = Math.sin(t * 1.4) * 26;
  // Demand curve
  ctx.strokeStyle = "#f43f5e";
  ctx.lineWidth = 3.5;
  ctx.beginPath();
  ctx.moveTo(padL + 16, padT + 18 + shift * 0.5);
  ctx.lineTo(padR - 18, padB - 18 + shift * 0.5);
  ctx.stroke();

  // Supply curve
  ctx.strokeStyle = "#10b981";
  ctx.beginPath();
  ctx.moveTo(padL + 16, padB - 18);
  ctx.lineTo(padR - 18, padT + 18);
  ctx.stroke();

  // Equilibrium point
  const eqX = (padL + padR) / 2 + shift * 0.3;
  const eqY = (padT + padB) / 2 + shift * 0.25;
  ctx.fillStyle = "#fbbf24";
  ctx.beginPath();
  ctx.arc(eqX, eqY, 8, 0, Math.PI * 2);
  ctx.fill();

  ctx.setLineDash([5, 5]);
  ctx.strokeStyle = "rgba(251,191,36,0.5)";
  ctx.lineWidth = 1.5;
  ctx.beginPath();
  ctx.moveTo(padL, eqY);
  ctx.lineTo(eqX, eqY);
  ctx.lineTo(eqX, padB);
  ctx.stroke();
  ctx.setLineDash([]);

  ctx.font = "700 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.fillStyle = "#fb7185";
  ctx.fillText(lang === "hi" ? "माँग (Demand)" : "Demand (D)", padR - 86, padB - 30 + shift * 0.4);
  ctx.fillStyle = "#34d399";
  ctx.fillText(lang === "hi" ? "आपूर्ति (Supply)" : "Supply (S)", padR - 92, padT + 26);
  ctx.fillStyle = "#fbbf24";
  ctx.fillText(lang === "hi" ? "संतुलन" : "Equilibrium", eqX + 12, eqY - 10);
}

function renderDigestive(ctx, w, h, t, lang, focus) {
  const stages = [
    lang === "hi" ? "मुँह" : "Mouth",
    lang === "hi" ? "ग्रासनली" : "Esophagus",
    lang === "hi" ? "आमाशय" : "Stomach",
    lang === "hi" ? "छोटी आँत" : "Small Int.",
    lang === "hi" ? "बड़ी आँत" : "Large Int.",
  ];
  const pts = [
    [w * 0.12, h * 0.34],
    [w * 0.31, h * 0.34],
    [w * 0.5, h * 0.58],
    [w * 0.69, h * 0.42],
    [w * 0.88, h * 0.62],
  ];

  ctx.strokeStyle = "#f97316";
  ctx.lineWidth = 12;
  ctx.lineCap = "round";
  ctx.lineJoin = "round";
  ctx.beginPath();
  pts.forEach(([x, y], i) => (i === 0 ? ctx.moveTo(x, y) : ctx.lineTo(x, y)));
  ctx.stroke();

  // Animated food bolus
  const p = (t * 0.35) % 1;
  const segFloat = p * (pts.length - 1);
  const sIdx = Math.min(pts.length - 2, Math.floor(segFloat));
  const local = segFloat - sIdx;
  const fx = pts[sIdx][0] + (pts[sIdx + 1][0] - pts[sIdx][0]) * local;
  const fy = pts[sIdx][1] + (pts[sIdx + 1][1] - pts[sIdx][1]) * local;
  ctx.fillStyle = "#fde047";
  ctx.beginPath();
  ctx.arc(fx, fy, 9, 0, Math.PI * 2);
  ctx.fill();

  pts.forEach(([x, y], i) => {
    ctx.fillStyle = focus === i ? "#fef08a" : "#0ea5e9";
    ctx.beginPath();
    ctx.arc(x, y, 16, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = "#0b1026";
    ctx.font = "800 11px 'Plus Jakarta Sans', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(String(i + 1), x, y + 4);

    ctx.fillStyle = "#f8fafc";
    ctx.font = "600 11.5px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.fillText(stages[i], x, y - 24);
  });
}

function renderFlowDiagram(ctx, w, h, t, lang, nodes, focus) {
  const defaults = [
    { label: lang === "hi" ? "अवधारणा" : "Concept", subtitle: lang === "hi" ? "मूल नियम" : "Core idea", colorHex: "#38bdf8" },
    { label: lang === "hi" ? "प्रक्रिया" : "Process", subtitle: lang === "hi" ? "कैसे काम करे" : "How it works", colorHex: "#a78bfa" },
    { label: lang === "hi" ? "परिणाम" : "Outcome", subtitle: lang === "hi" ? "उदाहरण" : "Real result", colorHex: "#34d399" },
  ];
  const items = (nodes?.length ? nodes : defaults).slice(0, 4);
  const gap = 18;
  const boxW = Math.min(180, (w - 48 - gap * (items.length - 1)) / items.length);
  const totalW = boxW * items.length + gap * (items.length - 1);
  const startX = (w - totalW) / 2;
  const boxH = 104;
  const y = (h - boxH) / 2;
  const pulseIdx = Math.floor(t * 0.9) % items.length;

  items.forEach((node, i) => {
    const x = startX + i * (boxW + gap);
    const active = i === focus || i === pulseIdx;
    const stroke = active ? "#fbbf24" : node.colorHex || "#38bdf8";
    drawRoundedBox(
      ctx,
      x,
      y,
      boxW,
      boxH,
      16,
      active ? "rgba(59, 130, 246, 0.25)" : "rgba(30, 41, 59, 0.9)",
      stroke
    );
    ctx.fillStyle = "#f8fafc";
    ctx.font = "700 13px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(String(node.label || "").slice(0, 18), x + boxW / 2, y + 44);
    ctx.fillStyle = "#cbd5e1";
    ctx.font = "500 11px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
    ctx.fillText(String(node.subtitle || "").slice(0, 22), x + boxW / 2, y + 70);

    if (i < items.length - 1) {
      drawArrow(ctx, x + boxW + 2, y + boxH / 2, x + boxW + gap - 2, y + boxH / 2, "#94a3b8", 3);
    }
  });
}

function renderSoundWave(ctx, w, h, t, lang, showFormula, compareAlt) {
  const tubeTop = h * 0.24;
  const tubeH = h * 0.34;
  const x0 = w * 0.14;
  const x1 = w * 0.90;
  const span = x1 - x0;
  const k = (Math.PI * 4) / span;
  const phase = t * 3.1;
  const amp = compareAlt ? 7 : 15;

  // Soft volumetric glow behind the 3D-styled sound tube
  const tubeGlow = ctx.createRadialGradient(w * 0.52, tubeTop + tubeH / 2, 18, w * 0.52, tubeTop + tubeH / 2, span * 0.62);
  tubeGlow.addColorStop(0, "rgba(56, 189, 248, 0.22)");
  tubeGlow.addColorStop(1, "rgba(56, 189, 248, 0)");
  ctx.fillStyle = tubeGlow;
  ctx.fillRect(0, tubeTop - 28, w, tubeH + 56);

  // Source tuning speaker
  const vib = Math.sin(phase) * (compareAlt ? 2 : 5);
  drawRoundedBox(ctx, w * 0.05 + vib, tubeTop + 16, 26, tubeH - 32, 8, "#0284c7", "#38bdf8");
  drawRoundedBox(ctx, x0, tubeTop, span, tubeH, 14, "rgba(15,23,42,0.78)", "#38bdf8");

  // Particles with exact longitudinal displacement: Δx = +A sin(kx - ωt)
  // Compression (C) is where -d(Δx)/dx = -cos(kx - ωt) is MAXIMUM (where sin crosses 0 going down, i.e., cos = -1)
  const cols = 22;
  const rows = 5;
  for (let c = 0; c <= cols; c++) {
    const eqX = x0 + 18 + (c / cols) * (span - 36);
    const theta = k * (eqX - x0) - phase;
    const dx = amp * Math.sin(theta);
    const densityNorm = -Math.cos(theta); // +1 = C, -1 = R
    const col = densityNorm > 0.35 ? "#38bdf8" : densityNorm < -0.35 ? "#f59e0b" : "#94a3b8";
    for (let r = 0; r < rows; r++) {
      const py = tubeTop + 20 + (r / (rows - 1)) * (tubeH - 40);
      ctx.fillStyle = col;
      ctx.beginPath();
      ctx.arc(Math.max(x0 + 6, Math.min(x1 - 6, eqX + dx)), py, densityNorm > 0.35 ? 4.2 : 3.2, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  // Aligned density graph: y = baseY - amp * (-cos(theta))
  const gBase = h * 0.74;
  const gAmp = h * (compareAlt ? 0.045 : 0.09);
  ctx.strokeStyle = "#475569";
  ctx.lineWidth = 1.5;
  ctx.beginPath();
  ctx.moveTo(x0, gBase);
  ctx.lineTo(x1, gBase);
  ctx.stroke();

  ctx.strokeStyle = "#38bdf8";
  ctx.lineWidth = 3;
  ctx.beginPath();
  for (let px = x0; px <= x1; px += 4) {
    const theta = k * (px - x0) - phase;
    const py = gBase - (-Math.cos(theta)) * gAmp;
    if (px === x0) ctx.moveTo(px, py);
    else ctx.lineTo(px, py);
  }
  ctx.stroke();

  // Exact C and R labels synced with -cos maxima/minima
  ctx.font = "700 12px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.textAlign = "center";
  for (let m = -2; m <= 6; m++) {
    const cX = x0 + (phase + Math.PI + m * Math.PI * 2) / k;
    if (cX > x0 + 20 && cX < x1 - 20) {
      ctx.fillStyle = "#38bdf8";
      ctx.fillText("C", cX, tubeTop - 8);
    }
    const rX = x0 + (phase + m * Math.PI * 2) / k;
    if (rX > x0 + 20 && rX < x1 - 20) {
      ctx.fillStyle = "#f59e0b";
      ctx.fillText("R", rX, tubeTop - 8);
    }
  }

  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
    ctx.fillText(
      lang === "hi"
        ? "v = f × λ  •  C = उच्च घनत्व (संपीड़न), R = निम्न घनत्व (विरलन)"
        : "v = f × λ  •  C = Compression (High Density), R = Rarefaction (Low Density)",
      w / 2,
      h * 0.90
    );
  }
}

function renderSoundAnimeStory(ctx, w, h, t, lang, showFormula, compareAlt) {
  const pulse = (t * 0.45) % 1;
  // Original explorer character ("Aarav") on the left
  const ax = w * 0.16;
  const ay = h * 0.56;
  ctx.fillStyle = "#0ea5e9";
  ctx.beginPath();
  ctx.arc(ax, ay - 36, 22, 0, Math.PI * 2);
  ctx.fill();
  ctx.fillStyle = "#fde68a";
  ctx.beginPath();
  ctx.arc(ax + 4, ay - 34, 15, 0, Math.PI * 2);
  ctx.fill();
  drawRoundedBox(ctx, ax - 18, ay - 14, 36, 56, 12, "#2563eb", "#93c5fd");
  // Sound rings emitted forward
  for (let i = 0; i < 4; i++) {
    const r = ((pulse + i * 0.25) % 1) * (w * 0.65);
    const alpha = 1 - r / (w * 0.65);
    ctx.strokeStyle = `rgba(56,189,248,${alpha * 0.8})`;
    ctx.lineWidth = compareAlt ? 2 : 4;
    ctx.beginPath();
    ctx.arc(ax + 34, ay, r, -0.75, 0.75);
    ctx.stroke();
  }
  ctx.fillStyle = "#f8fafc";
  ctx.font = "700 13px 'Plus Jakarta Sans', 'Noto Sans Devanagari', sans-serif";
  ctx.textAlign = "center";
  ctx.fillText(
    lang === "hi" ? "आरव का ध्वनि स्पंद • मूल शैक्षिक एनीमे प्रदर्शन" : "Aarav's Sound Pulse • Original Educational Anime Demo",
    w * 0.54,
    h * 0.16
  );
  // Highlighted single oscillating particle
  const px = w * 0.55 + Math.sin(t * 4) * (compareAlt ? 10 : 20);
  ctx.strokeStyle = "#fde047";
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.arc(w * 0.55, h * 0.56, 24, 0, Math.PI * 2);
  ctx.stroke();
  ctx.fillStyle = "#fde047";
  ctx.beginPath();
  ctx.arc(px, h * 0.56, 8, 0, Math.PI * 2);
  ctx.fill();
  ctx.fillStyle = "#cbd5e1";
  ctx.font = "600 12px 'Plus Jakarta Sans', sans-serif";
  ctx.fillText(lang === "hi" ? "कण अपनी जगह दोलन करता है" : "Particle oscillates in place", w * 0.55, h * 0.70);
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.fillText("v = f × λ   •   T = 1 / f   •   Echo ≥ 17.2 m", w * 0.54, h * 0.88);
  }
}

function renderDistanceMotion(ctx, w, h, t, lang, showFormula) {
  const p = (t * 0.25) % 1;
  const roadY = h * 0.62;
  const startX = w * 0.14;
  const endX = w * 0.86;
  ctx.fillStyle = "#334155";
  ctx.fillRect(0, roadY, w, 46);
  ctx.strokeStyle = "#facc15";
  ctx.setLineDash([14, 12]);
  ctx.lineWidth = 3;
  ctx.beginPath();
  ctx.moveTo(0, roadY + 23);
  ctx.lineTo(w, roadY + 23);
  ctx.stroke();
  ctx.setLineDash([]);
  const carX = startX + p * (endX - startX);
  drawRoundedBox(ctx, carX - 30, roadY - 18, 60, 26, 8, "#38bdf8", "#e0f2fe");
  ctx.fillStyle = "#0f172a";
  ctx.beginPath();
  ctx.arc(carX - 16, roadY + 10, 7, 0, Math.PI * 2);
  ctx.arc(carX + 16, roadY + 10, 7, 0, Math.PI * 2);
  ctx.fill();
  ctx.fillStyle = "#f8fafc";
  ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
  ctx.textAlign = "center";
  ctx.fillText("A (0 m)", startX, roadY + 66);
  ctx.fillText("B (100 m)", endX, roadY + 66);
  drawArrow(ctx, startX, roadY - 46, carX, roadY - 46, "#34d399", 3, `${Math.round(p * 100)} m`, -10);
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.fillText("Distance = Speed × Time   (d = v × t)", w / 2, h * 0.18);
  }
}

function renderGravity(ctx, w, h, t, lang, showFormula) {
  const p = (t * 0.45) % 1;
  const gY = h * 0.80;
  ctx.fillStyle = "#166534";
  ctx.fillRect(0, gY, w, h - gY);
  const y = h * 0.18 + p * p * (gY - h * 0.24);
  ctx.fillStyle = "#ef4444";
  ctx.beginPath();
  ctx.arc(w / 2, y, 16, 0, Math.PI * 2);
  ctx.fill();
  drawArrow(ctx, w / 2, y + 18, w / 2, Math.min(gY - 4, y + 62), "#facc15", 4, "g = 9.8 m/s²", 0);
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(lang === "hi" ? "मुक्त पतन: s = ½ g t²  •  v = g t" : "Free Fall: s = ½ g t²  •  v = g t", w / 2, h * 0.14);
  }
}

function renderPendulum(ctx, w, h, t, lang, showFormula) {
  const px = w / 2;
  const py = h * 0.14;
  const len = h * 0.56;
  const theta = Math.sin(t * 2.2) * 0.58;
  const bx = px + Math.sin(theta) * len;
  const by = py + Math.cos(theta) * len;
  ctx.strokeStyle = "#cbd5e1";
  ctx.lineWidth = 3;
  ctx.beginPath();
  ctx.moveTo(px, py);
  ctx.lineTo(bx, by);
  ctx.stroke();
  ctx.fillStyle = "#f59e0b";
  ctx.beginPath();
  ctx.arc(bx, by, 18, 0, Math.PI * 2);
  ctx.fill();
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText("T = 2π √(L / g)  •  KE ↔ PE", w / 2, h * 0.88);
  }
}

function renderTissues(ctx, w, h, t, lang) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2);
  drawRoundedBox(ctx, w * 0.08, h * 0.22, w * 0.38, h * 0.58, 16, "rgba(22,101,52,0.55)", "#4ade80");
  drawRoundedBox(ctx, w * 0.54, h * 0.22, w * 0.38, h * 0.58, 16, "rgba(131,24,67,0.5)", "#f472b6");
  ctx.fillStyle = "#ecfdf5";
  ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
  ctx.textAlign = "center";
  ctx.fillText(lang === "hi" ? "पादप ऊतक (Plant)" : "Plant Tissues", w * 0.27, h * 0.30);
  ctx.fillText(lang === "hi" ? "जंतु ऊतक (Animal)" : "Animal Tissues", w * 0.73, h * 0.30);
  const pLabels = ["Meristematic", "Parenchyma", "Xylem & Phloem"];
  const aLabels = ["Epithelial", "Muscular", "Nervous"];
  pLabels.forEach((lbl, i) => {
    drawRoundedBox(ctx, w * 0.13, h * (0.37 + i * 0.13), w * 0.28, h * 0.10, 8, `rgba(34,197,94,${0.3 + pulse * 0.18})`, "#86efac");
    ctx.fillStyle = "#f8fafc";
    ctx.fillText(lbl, w * 0.27, h * (0.43 + i * 0.13));
  });
  aLabels.forEach((lbl, i) => {
    drawRoundedBox(ctx, w * 0.59, h * (0.37 + i * 0.13), w * 0.28, h * 0.10, 8, `rgba(244,114,182,${0.3 + pulse * 0.18})`, "#fbcfe8");
    ctx.fillStyle = "#f8fafc";
    ctx.fillText(lbl, w * 0.73, h * (0.43 + i * 0.13));
  });
}

function renderElectricCircuit(ctx, w, h, t, lang, showFormula, compareAlt) {
  const highR = compareAlt;
  const l = w * 0.16, r = w * 0.84, top = h * 0.28, bot = h * 0.72;
  ctx.strokeStyle = "#94a3b8";
  ctx.lineWidth = 5;
  ctx.strokeRect(l, top, r - l, bot - top);
  ctx.fillStyle = highR ? "rgba(250,204,21,0.35)" : "rgba(250,204,21,0.85)";
  ctx.beginPath();
  ctx.arc(w / 2, top, 24, 0, Math.PI * 2);
  ctx.fill();
  drawRoundedBox(ctx, r - 18, h * 0.42, 36, h * 0.16, 8, highR ? "#ef4444" : "#34d399");
  const spd = highR ? 0.35 : 0.95;
  for (let i = 0; i < 10; i++) {
    const u = (t * spd * 0.4 + i / 10) % 1;
    let x = l, y = top;
    if (u < 0.25) { x = l + (u / 0.25) * (r - l); y = top; }
    else if (u < 0.5) { x = r; y = top + ((u - 0.25) / 0.25) * (bot - top); }
    else if (u < 0.75) { x = r - ((u - 0.5) / 0.25) * (r - l); y = bot; }
    else { x = l; y = bot - ((u - 0.75) / 0.25) * (bot - top); }
    ctx.fillStyle = "#38bdf8";
    ctx.beginPath();
    ctx.arc(x, y, 5.5, 0, Math.PI * 2);
    ctx.fill();
  }
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
    ctx.textAlign = "center";
    ctx.fillText(highR ? "I = V/R  •  12V / 12Ω = 1.0 A" : "I = V/R  •  12V / 4Ω = 3.0 A", w / 2, h * 0.88);
  }
}

function renderChemicalReaction(ctx, w, h, t, lang, showFormula) {
  const p = (t * 0.35) % 1;
  const cx = w / 2, cy = h * 0.50;
  ctx.fillStyle = "#f8fafc";
  ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif";
  ctx.textAlign = "center";
  if (p < 0.45) {
    const s = p / 0.45;
    const xL = w * 0.24 + s * w * 0.16;
    const xR = w * 0.76 - s * w * 0.16;
    ctx.fillStyle = "#38bdf8"; ctx.beginPath(); ctx.arc(xL - 10, cy - 22, 10, 0, Math.PI * 2); ctx.arc(xL + 10, cy - 22, 10, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#ef4444"; ctx.beginPath(); ctx.arc(xR - 14, cy, 16, 0, Math.PI * 2); ctx.arc(xR + 14, cy, 16, 0, Math.PI * 2); ctx.fill();
    ctx.fillStyle = "#e2e8f0"; ctx.fillText("2H₂ + O₂ (Reactants)", cx, h * 0.22);
  } else {
    [cx - 72, cx + 72].forEach((ox) => {
      ctx.fillStyle = "#ef4444"; ctx.beginPath(); ctx.arc(ox, cy, 17, 0, Math.PI * 2); ctx.fill();
      ctx.fillStyle = "#38bdf8"; ctx.beginPath(); ctx.arc(ox - 16, cy + 16, 10, 0, Math.PI * 2); ctx.arc(ox + 16, cy + 16, 10, 0, Math.PI * 2); ctx.fill();
    });
    ctx.fillStyle = "#86efac"; ctx.fillText("2H₂O (Water Molecules)", cx, h * 0.22);
  }
  if (showFormula) {
    ctx.fillStyle = "#fde68a";
    ctx.fillText("2H₂ + O₂  →  2H₂O", cx, h * 0.86);
  }
}

function renderLightOptics(ctx, w, h, t, lang, showFormula, compareAlt) {
  const cx = w / 2, cy = h * 0.56;
  ctx.strokeStyle = "#475569";
  ctx.setLineDash([8, 6]);
  ctx.beginPath(); ctx.moveTo(cx, h * 0.18); ctx.lineTo(cx, h * 0.82); ctx.stroke();
  ctx.setLineDash([]);
  ctx.strokeStyle = "#94a3b8";
  ctx.lineWidth = 4;
  ctx.beginPath(); ctx.moveTo(w * 0.12, cy); ctx.lineTo(w * 0.88, cy); ctx.stroke();
  drawArrow(ctx, w * 0.22, h * 0.24, cx, cy, "#fde047", 3.5, "Incident", -12);
  if (compareAlt) {
    drawArrow(ctx, cx, cy, w * 0.67, h * 0.84, "#38bdf8", 3.5, "Refracted", 14);
    if (showFormula) { ctx.fillStyle = "#fde68a"; ctx.textAlign = "center"; ctx.fillText("Refraction: Light bends toward normal", cx, h * 0.90); }
  } else {
    drawArrow(ctx, cx, cy, w * 0.78, h * 0.24, "#34d399", 3.5, "Reflected", -12);
    if (showFormula) { ctx.fillStyle = "#fde68a"; ctx.textAlign = "center"; ctx.fillText("Law of Reflection: ∠i = ∠r", cx, h * 0.90); }
  }
}

function renderCell(ctx, w, h, t) {
  const pulse = 0.5 + 0.5 * Math.sin(t * 2.5);
  drawRoundedBox(ctx, w * 0.10, h * 0.22, w * 0.36, h * 0.56, 22, "#14532d", "#4ade80");
  ctx.fillStyle = "#a855f7"; ctx.beginPath(); ctx.arc(w * 0.22, h * 0.44, 18 + pulse * 2, 0, Math.PI * 2); ctx.fill();
  ctx.fillStyle = "#38bdf8"; ctx.beginPath(); ctx.arc(w * 0.34, h * 0.56, 24, 0, Math.PI * 2); ctx.fill();
  ctx.fillStyle = "#ecfdf5"; ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif"; ctx.textAlign = "center";
  ctx.fillText("Plant Cell (Cell Wall)", w * 0.28, h * 0.86);

  ctx.fillStyle = "#1e3a8a"; ctx.beginPath(); ctx.ellipse(w * 0.72, h * 0.50, w * 0.17, h * 0.26, 0, 0, Math.PI * 2); ctx.fill();
  ctx.strokeStyle = "#60a5fa"; ctx.lineWidth = 3; ctx.stroke();
  ctx.fillStyle = "#a855f7"; ctx.beginPath(); ctx.arc(w * 0.72, h * 0.50, 20 + pulse * 2, 0, Math.PI * 2); ctx.fill();
  ctx.fillStyle = "#eff6ff"; ctx.fillText("Animal Cell (Membrane)", w * 0.72, h * 0.86);
}

function renderWaterCycle(ctx, w, h, t) {
  const p = (t * 0.25) % 1;
  ctx.fillStyle = "#0369a1"; ctx.fillRect(0, h * 0.74, w * 0.54, h * 0.26);
  ctx.fillStyle = "#166534"; ctx.fillRect(w * 0.54, h * 0.68, w * 0.46, h * 0.32);
  ctx.fillStyle = "#facc15"; ctx.beginPath(); ctx.arc(w * 0.16, h * 0.20, 24, 0, Math.PI * 2); ctx.fill();
  ctx.fillStyle = "#e2e8f0"; ctx.beginPath(); ctx.ellipse(w * 0.66, h * 0.24, 62, 24, 0, 0, Math.PI * 2); ctx.fill();
  for (let i = 0; i < 4; i++) {
    const u = (p + i * 0.25) % 1;
    ctx.fillStyle = "#38bdf8";
    ctx.beginPath(); ctx.arc(w * (0.18 + i * 0.08), h * (0.72 - u * 0.44), 4.5, 0, Math.PI * 2); ctx.fill();
    ctx.beginPath(); ctx.arc(w * (0.58 + i * 0.06), h * (0.30 + u * 0.38), 4.5, 0, Math.PI * 2); ctx.fill();
  }
  ctx.fillStyle = "#f8fafc"; ctx.font = "700 12px 'Plus Jakarta Sans', sans-serif"; ctx.textAlign = "center";
  ctx.fillText("Evaporation ↑", w * 0.28, h * 0.60);
  ctx.fillText("Condensation", w * 0.66, h * 0.13);
  ctx.fillText("Precipitation ↓", w * 0.68, h * 0.48);
}

function renderCivics(ctx, w, h, t) {
  const active = Math.floor(t * 0.8) % 3;
  const pillars = [
    { lbl: "Legislature", sub: "Makes Laws", c: "#3b82f6" },
    { lbl: "Executive", sub: "Implements Laws", c: "#f59e0b" },
    { lbl: "Judiciary", sub: "Protects Rights", c: "#10b981" },
  ];
  pillars.forEach((p, i) => {
    const x = w * (0.08 + i * 0.30);
    drawRoundedBox(ctx, x, h * 0.36, w * 0.24, h * 0.36, 14, i === active ? p.c : "#1e293b", p.c);
    ctx.fillStyle = "#f8fafc"; ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif"; ctx.textAlign = "center";
    ctx.fillText(p.lbl, x + w * 0.12, h * 0.52);
    ctx.font = "500 11px 'Plus Jakarta Sans', sans-serif";
    ctx.fillText(p.sub, x + w * 0.12, h * 0.60);
  });
  drawRoundedBox(ctx, w * 0.24, h * 0.12, w * 0.52, h * 0.14, 10, "#4338ca", "#818cf8");
  ctx.fillStyle = "#f8fafc"; ctx.font = "700 13px 'Plus Jakarta Sans', sans-serif"; ctx.textAlign = "center";
  ctx.fillText("Constitution • Checks & Balances", w / 2, h * 0.205);
}

function renderGrammar(ctx, w, h, t) {
  const active = Math.floor(t * 0.9) % 3;
  const parts = [
    { lbl: "Subject", ex: "Aarav", c: "#38bdf8" },
    { lbl: "Verb", ex: "reads", c: "#f59e0b" },
    { lbl: "Object", ex: "science", c: "#34d399" },
  ];
  parts.forEach((p, i) => {
    const x = w * (0.08 + i * 0.30);
    drawRoundedBox(ctx, x, h * 0.34, w * 0.24, h * 0.32, 14, i === active ? p.c : "#1e293b", p.c);
    ctx.fillStyle = i === active ? "#0f172a" : "#f8fafc";
    ctx.font = "700 14px 'Plus Jakarta Sans', sans-serif"; ctx.textAlign = "center";
    ctx.fillText(p.lbl, x + w * 0.12, h * 0.47);
    ctx.font = "600 12px 'Plus Jakarta Sans', sans-serif";
    ctx.fillText(p.ex, x + w * 0.12, h * 0.57);
  });
}

function AnimationCanvas({ template, nodes, lang, focusIndex, playing, speed, fullscreen, showFormula, compareAlt }) {
  const canvasRef = useRef(null);
  const timeRef = useRef(0);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;
    let rafId;
    let lastTs = performance.now();

    const drawFrame = (ts) => {
      const dt = Math.min(0.05, (ts - lastTs) / 1000);
      lastTs = ts;
      if (playing) timeRef.current += dt * speed;

      const rect = canvas.getBoundingClientRect();
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      const cw = Math.max(280, Math.round(rect.width * dpr));
      const ch = Math.max(200, Math.round(rect.height * dpr));
      if (canvas.width !== cw || canvas.height !== ch) {
        canvas.width = cw;
        canvas.height = ch;
      }

      const ctx = canvas.getContext("2d");
      ctx.save();
      ctx.scale(dpr, dpr);
      const w = rect.width;
      const h = rect.height;
      drawBackdrop(ctx, w, h);

      const t = timeRef.current;
      switch (template) {
        case "SOUND_WAVE":
          renderSoundWave(ctx, w, h, t, lang, showFormula, compareAlt);
          break;
        case "SOUND_ANIME_STORY":
          renderSoundAnimeStory(ctx, w, h, t, lang, showFormula, compareAlt);
          break;
        case "DISTANCE_MOTION":
          renderDistanceMotion(ctx, w, h, t, lang, showFormula);
          break;
        case "GRAVITY_FREE_FALL":
          renderGravity(ctx, w, h, t, lang, showFormula);
          break;
        case "PENDULUM_OSCILLATION":
          renderPendulum(ctx, w, h, t, lang, showFormula);
          break;
        case "PLANT_ANIMAL_TISSUES":
          renderTissues(ctx, w, h, t, lang);
          break;
        case "ELECTRIC_CIRCUIT":
          renderElectricCircuit(ctx, w, h, t, lang, showFormula, compareAlt);
          break;
        case "CHEMICAL_REACTION":
          renderChemicalReaction(ctx, w, h, t, lang, showFormula);
          break;
        case "LIGHT_OPTICS":
          renderLightOptics(ctx, w, h, t, lang, showFormula, compareAlt);
          break;
        case "PLANT_ANIMAL_CELL":
          renderCell(ctx, w, h, t);
          break;
        case "WATER_CYCLE_MAP":
          renderWaterCycle(ctx, w, h, t);
          break;
        case "CIVICS_DEMOCRACY":
          renderCivics(ctx, w, h, t);
          break;
        case "GRAMMAR_BUILDER":
          renderGrammar(ctx, w, h, t);
          break;
        case "NEWTON_ACTION_REACTION":
          renderNewton(ctx, w, h, t, lang, focusIndex);
          break;
        case "HUMAN_HEART":
          renderHeart(ctx, w, h, t, lang, focusIndex);
          break;
        case "VOLCANO_ERUPTION":
          renderVolcano(ctx, w, h, t, lang, focusIndex);
          break;
        case "HISTORICAL_TIMELINE":
          renderTimeline(ctx, w, h, t, lang, nodes, focusIndex);
          break;
        case "PYTHAGORAS_TRIANGLE":
          renderPythagoras(ctx, w, h, t, lang, focusIndex);
          break;
        case "SOLAR_SYSTEM":
          renderSolarSystem(ctx, w, h, t, lang, focusIndex);
          break;
        case "PHOTOSYNTHESIS":
          renderPhotosynthesis(ctx, w, h, t, lang);
          break;
        case "ATOMIC_STRUCTURE":
          renderAtom(ctx, w, h, t, lang, focusIndex);
          break;
        case "SUPPLY_DEMAND_GRAPH":
          renderSupplyDemand(ctx, w, h, t, lang);
          break;
        case "DIGESTIVE_SYSTEM":
          renderDigestive(ctx, w, h, t, lang, focusIndex);
          break;
        default:
          renderFlowDiagram(ctx, w, h, t, lang, nodes, focusIndex);
          break;
      }
      ctx.restore();
      rafId = requestAnimationFrame(drawFrame);
    };

    rafId = requestAnimationFrame(drawFrame);
    return () => cancelAnimationFrame(rafId);
  }, [template, nodes, lang, focusIndex, playing, speed, showFormula, compareAlt]);

  return (
    <canvas
      ref={canvasRef}
      className={`stage-canvas ${fullscreen ? "fullscreen" : ""}`}
      aria-label={ANIMATION_TEMPLATES[template]?.[lang] || "Interactive educational animation"}
    />
  );
}

export default function AnimationStage({
  template = "DYNAMIC_FLOW_DIAGRAM",
  visualTitle = "",
  visualRelationLabel = "",
  nodes = [],
  lang = "hi",
  initialFocusIndex = 0,
}) {
  const [playing, setPlaying] = useState(true);
  const [speed, setSpeed] = useState(1);
  const [focusIndex, setFocusIndex] = useState(initialFocusIndex);
  const [fullscreen, setFullscreen] = useState(false);
  const [showFormula, setShowFormula] = useState(true);
  const [compareAlt, setCompareAlt] = useState(false);
  const [zoomed, setZoomed] = useState(false);
  const [sfxEnabled, setSfxEnabled] = useState(true);
  const [sfxStatus, setSfxStatus] = useState("");

  const supportsCompare = [
    "SOUND_WAVE",
    "SOUND_ANIME_STORY",
    "ELECTRIC_CIRCUIT",
    "LIGHT_OPTICS",
  ].includes(template);

  useEffect(() => {
    webSoundEngine.setEnabled(sfxEnabled);
  }, [sfxEnabled]);

  useEffect(() => {
    setFocusIndex(initialFocusIndex || 0);
  }, [initialFocusIndex, template]);

  const cycleSpeed = () => {
    setSpeed((prev) => (prev === 0.7 ? 1 : prev === 1 ? 1.5 : 0.7));
  };

  const titleLabel =
    visualTitle || ANIMATION_TEMPLATES[template]?.[lang] || (lang === "hi" ? "इंटरैक्टिव एनीमेशन" : "Interactive Animation");

  const stageControls = (isModal = false) => (
    <div className="stage-controls">
      <div style={{ display: "flex", alignItems: "center", gap: 8, flexWrap: "wrap" }}>
        <button
          type="button"
          className="stage-btn"
          onClick={() => setPlaying((p) => !p)}
          data-testid="animation-play-toggle"
        >
          {playing ? <Pause size={15} /> : <Play size={15} />}
          {playing ? (lang === "hi" ? "रोकें" : "Pause") : lang === "hi" ? "चलाएँ" : "Play"}
        </button>
        <button type="button" className="stage-btn" onClick={cycleSpeed} data-testid="animation-speed-btn">
          {speed}x
        </button>
        <button
          type="button"
          className="stage-btn"
          onClick={() => setShowFormula((s) => !s)}
          data-testid="animation-formula-btn"
        >
          {showFormula ? (lang === "hi" ? "सूत्र: चालू" : "Formulas: On") : lang === "hi" ? "सूत्र: बंद" : "Formulas: Off"}
        </button>
        {supportsCompare && (
          <button
            type="button"
            className="stage-btn"
            onClick={() => setCompareAlt((c) => !c)}
            data-testid="animation-compare-btn"
          >
            {compareAlt ? (lang === "hi" ? "तुलना B" : "Compare B") : lang === "hi" ? "तुलना A" : "Compare A"}
          </button>
        )}
        <button
          type="button"
          className="stage-btn"
          onClick={() => setZoomed((z) => !z)}
          data-testid="animation-zoom-btn"
        >
          {zoomed ? <ZoomOut size={15} /> : <ZoomIn size={15} />}
          {zoomed ? "1.25×" : "1.0×"}
        </button>
        <button
          type="button"
          className="stage-btn"
          onClick={() => {
            const next = !sfxEnabled;
            setSfxEnabled(next);
            webSoundEngine.setEnabled(next);
            setSfxStatus(next ? "SFX On" : "SFX Muted");
          }}
          data-testid="animation-sfx-toggle"
        >
          {sfxEnabled ? <Volume2 size={15} /> : <VolumeX size={15} />}
          {sfxEnabled ? "SFX" : "Muted"}
        </button>
        <button
          type="button"
          className="stage-btn"
          onClick={() => {
            const res = webSoundEngine.testSound();
            setSfxStatus(res.message);
          }}
          data-testid="animation-test-sfx-btn"
        >
          Test SFX
        </button>
        <button
          type="button"
          className="stage-btn"
          onClick={() => {
            setFocusIndex(0);
            setPlaying(true);
          }}
        >
          <RotateCcw size={15} />
          {lang === "hi" ? "रीसेट" : "Reset"}
        </button>
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 8 }}>
        <span style={{ fontSize: "0.78rem", color: "#cbd5e1", fontWeight: 600 }}>
          {titleLabel}
        </span>
        {isModal ? (
          <button type="button" className="stage-btn" onClick={() => setFullscreen(false)}>
            <X size={15} />
            {lang === "hi" ? "बंद करें" : "Close"}
          </button>
        ) : (
          <button type="button" className="stage-btn" onClick={() => setFullscreen(true)} data-testid="animation-fullscreen-btn">
            <Maximize2 size={15} />
            {lang === "hi" ? "बड़ा देखें" : "Fullscreen"}
          </button>
        )}
      </div>
    </div>
  );

  return (
    <>
      {template === "DYNAMIC_FLOW_DIAGRAM" && (
        <div style={{ fontSize: "0.78rem", color: "#f59e0b", marginBottom: 6 }}>
          {lang === "hi"
            ? "नोट: इस विषय के लिए अभी इंटरैक्टिव अवधारणा आरेख दिखाया जा रहा है।"
            : "Note: Showing an interactive concept diagram while a bespoke simulation is planned."}
        </div>
      )}
      <div className="stage-wrapper" style={{ overflow: "hidden" }}>
        <div
          style={{
            transform: zoomed ? "scale(1.25)" : "scale(1)",
            transformOrigin: "center center",
            transition: "transform 220ms ease",
          }}
        >
          <AnimationCanvas
            template={template}
            nodes={nodes}
            lang={lang}
            focusIndex={focusIndex}
            playing={playing}
            speed={speed}
            fullscreen={false}
            showFormula={showFormula}
            compareAlt={compareAlt}
          />
        </div>
        {stageControls(false)}
      </div>
      {sfxStatus && (
        <div style={{ fontSize: "0.78rem", color: "var(--text-muted)", marginTop: 6 }}>
          {sfxStatus}
        </div>
      )}

      {visualRelationLabel && (
        <div style={{ fontSize: "0.82rem", color: "var(--text-muted)", marginTop: 8 }}>
          {visualRelationLabel}
        </div>
      )}

      {nodes && nodes.length > 0 && (
        <div className="chip-row" style={{ marginTop: 8 }}>
          {nodes.map((node, idx) => (
            <button
              key={node.id || idx}
              type="button"
              className={`chip ${focusIndex === idx ? "active" : ""}`}
              onClick={() => setFocusIndex(idx)}
            >
              {node.badge ? `${node.badge}. ` : ""}
              {node.label}
            </button>
          ))}
        </div>
      )}

      {fullscreen && (
        <div className="modal-backdrop" role="dialog" aria-modal="true" onClick={() => setFullscreen(false)}>
          <div className="modal-card" onClick={(e) => e.stopPropagation()}>
            <AnimationCanvas
              template={template}
              nodes={nodes}
              lang={lang}
              focusIndex={focusIndex}
              playing={playing}
              speed={speed}
              fullscreen={true}
              showFormula={showFormula}
              compareAlt={compareAlt}
            />
            {stageControls(true)}
          </div>
        </div>
      )}
    </>
  );
}
