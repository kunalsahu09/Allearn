import { initializeApp, getApps } from "firebase/app";
import { initializeAppCheck, ReCaptchaV3Provider } from "firebase/app-check";
import { getAI, getGenerativeModel, GoogleAIBackend } from "firebase/ai";

const firebaseConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY || "",
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || "",
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID || "",
  storageBucket: import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || "",
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || "",
  appId: import.meta.env.VITE_FIREBASE_APP_ID || "",
};

const recaptchaSiteKey = import.meta.env.VITE_RECAPTCHA_SITE_KEY || "";

export function isWebAiConfigured() {
  return Boolean(firebaseConfig.apiKey && firebaseConfig.projectId && firebaseConfig.appId);
}

let cachedAi = null;

function getAiClient() {
  if (!isWebAiConfigured()) {
    throw new Error(
      "Firebase Web App credentials are not configured yet. Register a Web App in Firebase Console (gen-lang-client-0954156601), copy .env.example to .env, and add your public VITE_FIREBASE_* values."
    );
  }
  if (!cachedAi) {
    const app = getApps().length ? getApps()[0] : initializeApp(firebaseConfig);
    if (recaptchaSiteKey) {
      initializeAppCheck(app, {
        provider: new ReCaptchaV3Provider(recaptchaSiteKey),
        isTokenAutoRefreshEnabled: true,
      });
    }
    cachedAi = getAI(app, { backend: new GoogleAIBackend() });
  }
  return cachedAi;
}

function cleanJsonText(raw) {
  const trimmed = String(raw || "").trim();
  const fenced = trimmed.match(/```(?:json)?\s*([\s\S]*?)```/i);
  return fenced ? fenced[1].trim() : trimmed;
}

export async function fileToBase64(file) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => {
      const result = String(reader.result || "");
      const comma = result.indexOf(",");
      resolve(comma >= 0 ? result.slice(comma + 1) : result);
    };
    reader.onerror = () => reject(new Error("Could not read selected PDF file."));
    reader.readAsDataURL(file);
  });
}

export async function generateTopicCourse({
  topicQuery,
  subject,
  language = "hi",
  curriculumContext = null,
  pdfBase64 = null,
}) {
  const ai = getAiClient();
  const model = getGenerativeModel(ai, {
    model: "gemini-2.5-flash",
    generationConfig: {
      responseMimeType: "application/json",
    },
  });

  const langRule =
    language === "hi"
      ? "Write ALL student-facing titles, explanations, examples, keywords, summary, quiz questions, options, and explanations in simple, natural, friendly Hindi (Devanagari). Keep formula symbols standard."
      : "Write ALL student-facing titles, explanations, examples, keywords, summary, quiz questions, options, and explanations in simple, clear, friendly English.";

  const ctxNote = curriculumContext
    ? `CBSE Curriculum Context: Session ${curriculumContext.academicSession}, Class ${curriculumContext.classLevel || ""}, Textbook: ${curriculumContext.textbookTitle || ""}, Chapter: ${curriculumContext.chapterTitle || ""}. Stay faithful to official NCERT concepts. Clearly separate textbookDefinition from additionalKnowledge.`
    : "Ensure scientific and historical accuracy. Separate textbookDefinition from additionalKnowledge.";

  const prompt = `You are LearnVisually AI, a friendly CBSE school teacher.
Topic: "${topicQuery}"
Subject: "${subject}"
${ctxNote}
${langRule}

Pick the BEST matching animationTemplate from:
DISTANCE_MOTION, GRAVITY_FREE_FALL, PENDULUM_OSCILLATION, SOUND_WAVE, SOUND_ANIME_STORY, NEWTON_ACTION_REACTION, ELECTRIC_CIRCUIT, CHEMICAL_REACTION, LIGHT_OPTICS, HUMAN_HEART, PLANT_ANIMAL_TISSUES, PLANT_ANIMAL_CELL, VOLCANO_ERUPTION, WATER_CYCLE_MAP, HISTORICAL_TIMELINE, CIVICS_DEMOCRACY, PYTHAGORAS_TRIANGLE, SOLAR_SYSTEM, PHOTOSYNTHESIS, ATOMIC_STRUCTURE, SUPPLY_DEMAND_GRAPH, DIGESTIVE_SYSTEM, GRAMMAR_BUILDER, DYNAMIC_FLOW_DIAGRAM
Never reuse an unrelated template (e.g., do not use PHOTOSYNTHESIS for tissues or NEWTON_ACTION_REACTION for sound waves).

Return ONLY valid JSON with this exact shape:
{
  "topicTitle": "string",
  "topicTitleEnglish": "string",
  "subject": "${subject === "all" ? "science" : subject}",
  "difficultyLevel": "Easy | Medium | Advanced",
  "estimatedMinutes": 6,
  "shortSummary": "string",
  "visualSpec": {
    "animationTemplate": "ENUM_NAME",
    "visualTitle": "string",
    "visualRelationLabel": "string",
    "soundTopicKey": "optional string for SOUND_WAVE topics",
    "visualNodes": [
      { "id": "n1", "label": "short", "subtitle": "brief", "badge": "1", "colorHex": "#3B82F6" }
    ]
  },
  "lessons": [
    {
      "stepNumber": 1,
      "title": "string",
      "explanation": "4-6 clear sentences suitable for voice narration",
      "learningObjective": "string",
      "textbookDefinition": "string or empty",
      "additionalKnowledge": "string or empty",
      "importantPoints": ["string"],
      "realLifeExample": "string",
      "formulaOrEquation": "string or empty",
      "keywords": [{ "term": "string", "meaning": "string" }],
      "visualFocusIndex": 0
    }
  ],
  "quiz": [
    {
      "question": "string",
      "options": ["A", "B", "C", "D"],
      "correctIndex": 0,
      "explanation": "string"
    }
  ]
}
Include 3-4 concise lessons and EXACTLY 5 MCQ quiz questions.`;

  const parts = [];
  if (pdfBase64) {
    parts.push({ inlineData: { mimeType: "application/pdf", data: pdfBase64 } });
  }
  parts.push({ text: prompt });

  const response = await model.generateContent(parts);
  const parsed = JSON.parse(cleanJsonText(response.response.text()));
  const id = `${parsed.subject || subject}_${language}_${String(parsed.topicTitleEnglish || topicQuery)
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "_")
    .replace(/^_|_$/g, "")
    .slice(0, 60)}`;

  return {
    ...parsed,
    id,
    queryText: topicQuery,
    language,
    curriculumContext,
    updatedAt: Date.now(),
  };
}

export async function analyzeUploadedPdf({ file, pdfBase64, language = "hi" }) {
  const ai = getAiClient();
  const model = getGenerativeModel(ai, {
    model: "gemini-2.5-flash",
    generationConfig: {
      responseMimeType: "application/json",
    },
  });

  const prompt = `Read this uploaded NCERT/school textbook PDF (${file.name}).
Do NOT invent chapters that are not present in the PDF.
Output language for summary notes: ${language === "hi" ? "Hindi" : "English"}.
Return ONLY valid JSON:
{
  "detectedBookTitle": "string",
  "detectedClassLevel": 9,
  "detectedSubject": "science|physics|chemistry|biology|mathematics|social_science|history|geography|civics|economics|english|hindi",
  "chapters": [
    {
      "number": 1,
      "title": "Exact chapter title from PDF",
      "topics": ["Topic 1", "Topic 2"]
    }
  ]
}`;

  const response = await model.generateContent([
    { inlineData: { mimeType: "application/pdf", data: pdfBase64 } },
    { text: prompt },
  ]);

  const parsed = JSON.parse(cleanJsonText(response.response.text()));
  return {
    ...parsed,
    fileName: file.name,
    sizeKb: Math.round(file.size / 1024),
    pdfBase64,
  };
}
