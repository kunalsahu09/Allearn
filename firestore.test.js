const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validLessonPayload(userId, overrides = {}) {
  const ts = new Date(Date.now() - 10_000);
  return {
    userId,
    queryText: "Newton's Third Law",
    topicTitleHindi: "Newton's Third Law of Motion",
    topicTitleEnglish: "Newton's Third Law",
    subjectId: "physics",
    difficultyLevel: "Easy",
    estimatedMinutes: 6,
    shortSummaryHindi: "For every action there is an equal and opposite reaction.",
    languageCode: "en",
    animationTemplate: "NEWTON_ACTION_REACTION",
    visualSpec: {
      animationTemplate: "NEWTON_ACTION_REACTION",
      visualTitleHindi: "Action and Reaction",
      visualRelationLabel: "Force pairs",
      cycleMode: false,
      visualNodes: [
        {
          id: "n1",
          label: "Action",
          subtitle: "Push force",
          badge: "1",
          colorHex: "#3B82F6",
        },
      ],
    },
    lessons: [
      {
        stepNumber: 1,
        titleHindi: "Understanding Action & Reaction",
        explanationHindi: "Forces always occur in equal and opposite pairs.",
        importantPoints: ["Equal magnitude", "Opposite direction"],
        realLifeExampleHindi: "Pushing a wall pushes you back.",
        formulaOrEquation: "F_AB = -F_BA",
        visualFocusIndex: 0,
        keywords: [{ term: "Force", simpleMeaningHindi: "A push or pull" }],
      },
    ],
    quiz: [
      {
        questionHindi: "What happens when you push a wall?",
        options: ["It pushes back equally", "Nothing", "It melts", "It vanishes"],
        correctIndex: 0,
        explanationHindi: "By Newton's third law, the wall applies an equal opposite force.",
      },
    ],
    curriculumContext: {
      academicSession: "2026–27",
      classLevel: 9,
      textbookTitle: "Exploration / Anveshan",
      chapterTitle: "Force and Laws of Motion",
      topicTitle: "Third Law",
      isFromUploadedPdf: false,
    },
    totalQuestions: 1,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function validSyllabusPayload(userId, overrides = {}) {
  const ts = new Date(Date.now() - 10_000);
  return {
    userId,
    academicSession: "2026–27",
    classLevel: 9,
    subjectId: "science",
    textbookTitle: "Exploration / Anveshan",
    chapterNumber: 1,
    chapterTitle: "Exploring the World",
    topicTitle: "Scientific Method",
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

// --- SAVED LESSONS ---

test("Lessons: unauthenticated users cannot read or write", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/lessons`).get());
  await assertFails(
    unauthDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("physics_en_newton")
      .set(validLessonPayload(ALICE_UID))
  );
});

test("Lessons: owner can create, list, get, update score, and delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb.collection(`users/${ALICE_UID}/lessons`).doc("physics_en_newton");

  await assertSucceeds(ref.set(validLessonPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/lessons`).get());
  await assertSucceeds(ref.get());

  // Partial update: quiz score only (mirrors saveQuizScore)
  await assertSucceeds(
    ref.update({
      lastScore: 1,
      totalQuestions: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Full course refresh keeping createdAt immutable
  await assertSucceeds(
    ref.update({
      topicTitleHindi: "Newton's Third Law Updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Lessons: blocks cross-user access, ghost fields, immutable mutation, future timestamps, and bad IDs", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection(`users/${BOB_UID}/lessons`)
      .doc("bob_lesson")
      .set(validLessonPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();

  // Cross-user read / list / write / delete denied
  await assertFails(aliceDb.collection(`users/${BOB_UID}/lessons`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/lessons`).doc("bob_lesson").get());
  await assertFails(
    aliceDb.collection(`users/${BOB_UID}/lessons`).doc("bob_lesson").update({
      lastScore: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection(`users/${BOB_UID}/lessons`).doc("bob_lesson").delete());

  // Spoofed userId inside own subcollection denied
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("spoof_lesson")
      .set(validLessonPayload(BOB_UID))
  );

  // Ghost / @DocumentId field rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("ghost_lesson")
      .set(validLessonPayload(ALICE_UID, { id: "ghost_lesson", isAdmin: true }))
  );

  // Tampered future timestamp rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("future_lesson")
      .set(validLessonPayload(ALICE_UID, { createdAt: new Date(Date.now() + 60_000) }))
  );

  // Invalid language code rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("bad_lang")
      .set(validLessonPayload(ALICE_UID, { languageCode: "fr" }))
  );

  // Empty lessons array rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("empty_lessons")
      .set(validLessonPayload(ALICE_UID, { lessons: [] }))
  );

  // Immutable createdAt mutation rejected
  const ownRef = aliceDb.collection(`users/${ALICE_UID}/lessons`).doc("own_lesson");
  await assertSucceeds(ownRef.set(validLessonPayload(ALICE_UID)));
  await assertFails(
    ownRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Oversized ID rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/lessons`)
      .doc("a".repeat(140))
      .set(validLessonPayload(ALICE_UID))
  );
});

// --- CUSTOM SYLLABUS ---

test("CustomSyllabus: owner CRUD works; unauthenticated and cross-user denied", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertFails(unauthDb.collection(`users/${ALICE_UID}/custom_syllabus`).get());

  const ref = aliceDb.collection(`users/${ALICE_UID}/custom_syllabus`).doc("entry_1");
  await assertSucceeds(ref.set(validSyllabusPayload(ALICE_UID)));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/custom_syllabus`).get());

  // Cross-user access denied
  await assertFails(bobDb.collection(`users/${ALICE_UID}/custom_syllabus`).doc("entry_1").get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/custom_syllabus`).get());
  await assertFails(bobDb.collection(`users/${ALICE_UID}/custom_syllabus`).doc("entry_1").delete());

  // Invalid classLevel bounds rejected
  await assertFails(
    aliceDb
      .collection(`users/${ALICE_UID}/custom_syllabus`)
      .doc("bad_class")
      .set(validSyllabusPayload(ALICE_UID, { classLevel: 15 }))
  );

  // Update allowed fields
  await assertSucceeds(
    ref.update({
      topicTitle: "Updated Scientific Method",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    ref.update({
      extraField: "hack",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(ref.delete());
});

test("Default deny catch-all rejects arbitrary collections", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("admins").doc(ALICE_UID).set({ role: "admin" }));
  await assertFails(aliceDb.collection("lessons").get());
});
