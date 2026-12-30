const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_1";
const OWNER_EMAIL = "01152574820h@gmail.com";
const STUDENT_UID = "student_1";
const OTHER_UID = "student_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ownerDb() {
  return testEnv.authenticatedContext(OWNER_UID, { email: OWNER_EMAIL, email_verified: true }).firestore();
}
function unverifiedOwnerDb() {
  return testEnv.authenticatedContext("spoof_1", { email: OWNER_EMAIL, email_verified: false }).firestore();
}
function studentDb(uid = STUDENT_UID) {
  return testEnv.authenticatedContext(uid, { email: `${uid}@example.com`, email_verified: true }).firestore();
}
function pastDate(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
  await assertFails(db.collection("lessons").where("visibility", "==", "PUBLISHED").get());
  await assertFails(db.collection("subscription_codes").doc("QM-1234").get());
  await assertFails(db.collection("announcements").where("visibility", "==", "PUBLIC").get());
});

test("Spoofed unverified owner email is denied admin actions", async () => {
  const db = unverifiedOwnerDb();
  const now = pastDate();
  await assertFails(
    db.collection("subscription_codes").doc("QM-SPOOF1").set({
      code: "QM-SPOOF1",
      planTier: "MONTHLY",
      durationDays: 30,
      subjectScope: "ALL",
      gradeScope: "ALL",
      status: "ACTIVE",
      batchName: "Spoof",
      createdByUid: "spoof_1",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(db.collection("subscription_codes").get());
});

test("Student creates own profile with FREE/STUDENT only, cannot self-elevate or read others", async () => {
  const sDb = studentDb(STUDENT_UID);
  const oDb = studentDb(OTHER_UID);
  const now = pastDate();

  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "أحمد محمد",
      grade: "THIRD",
      track: "SCIENCE",
      school: "الثانوية الجديدة",
      role: "STUDENT",
      planTier: "FREE",
      accountStatus: "ACTIVE",
      xp: 0,
      streakDays: 1,
      lessonsCompleted: 0,
      examsTaken: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user PII read blocked
  await assertFails(oDb.collection("users").doc(STUDENT_UID).get());
  await assertFails(oDb.collection("users").get());

  // Self role escalation blocked
  await assertFails(
    sDb.collection("users").doc(STUDENT_UID).update({
      role: "ADMIN",
      updatedAt: pastDate(1000),
    })
  );

  // Self plan escalation without code blocked
  await assertFails(
    sDb.collection("users").doc(STUDENT_UID).update({
      planTier: "YEARLY",
      updatedAt: pastDate(1000),
    })
  );

  // Safe progress update allowed
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).update({
      xp: 120,
      lessonsCompleted: 2,
      updatedAt: pastDate(1000),
    })
  );

  // Shadow/extra field rejected
  await assertFails(
    sDb.collection("users").doc(STUDENT_UID).update({
      isVerified: true,
      updatedAt: pastDate(500),
    })
  );
});

test("Owner generates code and student atomically redeems it in a batch", async () => {
  const admin = ownerDb();
  const sDb = studentDb(STUDENT_UID);
  const now = pastDate(10000);

  await assertSucceeds(
    admin.collection("subscription_codes").doc("QM-GOLD-99").set({
      code: "QM-GOLD-99",
      planTier: "TERM",
      durationDays: 120,
      subjectScope: "ALL",
      gradeScope: "THIRD",
      status: "ACTIVE",
      batchName: "دفعة يناير",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot list all codes
  await assertFails(sDb.collection("subscription_codes").get());
  // Owner can list all codes
  await assertSucceeds(admin.collection("subscription_codes").get());
  // Student can read the exact code
  await assertSucceeds(sDb.collection("subscription_codes").doc("QM-GOLD-99").get());

  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "مريم علي",
      grade: "THIRD",
      track: "SCIENCE",
      role: "STUDENT",
      planTier: "FREE",
      accountStatus: "ACTIVE",
      xp: 0,
      streakDays: 1,
      lessonsCompleted: 0,
      examsTaken: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Atomic batch redemption
  const batch = sDb.batch();
  const redeemTime = pastDate(1000);
  batch.update(sDb.collection("subscription_codes").doc("QM-GOLD-99"), {
    status: "USED",
    usedByUid: STUDENT_UID,
    usedByName: "مريم علي",
    usedAt: redeemTime,
    updatedAt: redeemTime,
  });
  batch.update(sDb.collection("users").doc(STUDENT_UID), {
    planTier: "TERM",
    lastRedeemedCode: "QM-GOLD-99",
    updatedAt: redeemTime,
  });
  await assertSucceeds(batch.commit());

  // Re-using an already USED code fails
  const otherDb = studentDb(OTHER_UID);
  const batch2 = otherDb.batch();
  batch2.update(otherDb.collection("subscription_codes").doc("QM-GOLD-99"), {
    status: "USED",
    usedByUid: OTHER_UID,
    usedByName: "سارق",
    usedAt: pastDate(500),
    updatedAt: pastDate(500),
  });
  await assertFails(batch2.commit());
});

test("Lessons, Exams, Communities & Broadcast Channels access control", async () => {
  const admin = ownerDb();
  const sDb = studentDb(STUDENT_UID);
  const now = pastDate(10000);

  await assertSucceeds(
    admin.collection("lessons").doc("les_1").set({
      title: "قانون أوم للدائرة المغلقة",
      subject: "الفيزياء",
      unitName: "الكهربية",
      teacherName: "أ. كريم حسن",
      grade: "THIRD",
      track: "SCIENCE",
      durationMinutes: 42,
      accessLevel: "FREE",
      visibility: "PUBLISHED",
      orderIndex: 1,
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student filtered query succeeds; unfiltered query fails
  await assertSucceeds(sDb.collection("lessons").where("visibility", "==", "PUBLISHED").get());
  await assertFails(sDb.collection("lessons").get());
  // Student cannot create or delete lessons
  await assertFails(sDb.collection("lessons").doc("les_hack").set({ title: "Hack" }));

  // Create GROUP and CHANNEL
  await assertSucceeds(
    admin.collection("communities").doc("grp_phys").set({
      name: "مجموعة الفيزياء تالتة ثانوي",
      description: "مناقشات وحل مسائل",
      communityType: "GROUP",
      grade: "THIRD",
      subject: "الفيزياء",
      accessLevel: "FREE",
      visibility: "PUBLIC",
      memberCount: 1,
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    admin.collection("communities").doc("ch_news").set({
      name: "قناة أخبار القمة",
      description: "إعلانات المالك فقط",
      communityType: "CHANNEL",
      grade: "ALL",
      subject: "عام",
      accessLevel: "FREE",
      visibility: "PUBLIC",
      memberCount: 1,
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student can post in GROUP
  await assertSucceeds(
    sDb.collection("communities").doc("grp_phys").collection("messages").doc("msg_1").set({
      communityId: "grp_phys",
      communityType: "GROUP",
      communityVisibility: "PUBLIC",
      authorUid: STUDENT_UID,
      authorName: "أحمد",
      authorRole: "STUDENT",
      body: "ممكن شرح سؤال المقاومات؟",
      createdAt: pastDate(1000),
    })
  );

  // Student CANNOT post in broadcast CHANNEL
  await assertFails(
    sDb.collection("communities").doc("ch_news").collection("messages").doc("msg_2").set({
      communityId: "ch_news",
      communityType: "CHANNEL",
      communityVisibility: "PUBLIC",
      authorUid: STUDENT_UID,
      authorName: "أحمد",
      authorRole: "STUDENT",
      body: "محاولة نشر في قناة",
      createdAt: pastDate(1000),
    })
  );

  // Owner CAN post in broadcast CHANNEL
  await assertSucceeds(
    admin.collection("communities").doc("ch_news").collection("messages").doc("msg_3").set({
      communityId: "ch_news",
      communityType: "CHANNEL",
      communityVisibility: "PUBLIC",
      authorUid: OWNER_UID,
      authorName: "مالك القمة",
      authorRole: "ADMIN",
      body: "بث مباشر مراجعة الفيزياء الساعة 8 مساءً",
      createdAt: pastDate(1000),
    })
  );

  // Filtered message query succeeds
  await assertSucceeds(
    sDb.collection("communities").doc("ch_news").collection("messages").where("communityVisibility", "==", "PUBLIC").get()
  );
});

test("Student attempts and study tasks are strictly owner-scoped", async () => {
  const sDb = studentDb(STUDENT_UID);
  const oDb = studentDb(OTHER_UID);
  const now = pastDate(2000);

  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).collection("attempts").doc("att_1").set({
      examId: "ex_1",
      examTitle: "اختبار الفصل الأول",
      subject: "الفيزياء",
      score: 9,
      totalQuestions: 10,
      percent: 90,
      passed: true,
      createdAt: now,
    })
  );
  await assertSucceeds(sDb.collection("users").doc(STUDENT_UID).collection("attempts").get());
  await assertFails(oDb.collection("users").doc(STUDENT_UID).collection("attempts").get());

  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).collection("study_tasks").doc("task_1").set({
      title: "مراجعة الفصل الثاني",
      subject: "الكيمياء",
      dueLabel: "اليوم 7:00 م",
      priority: "HIGH",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    sDb.collection("users").doc(STUDENT_UID).collection("study_tasks").doc("task_1").update({
      completed: true,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(oDb.collection("users").doc(STUDENT_UID).collection("study_tasks").get());
});

test("Library, Shorts, Competitions, Rankings, Ask Teacher & Support access control", async () => {
  const admin = ownerDb();
  const sDb = studentDb(STUDENT_UID);
  const oDb = studentDb(OTHER_UID);
  const now = pastDate(5000);

  await assertSucceeds(
    admin.collection("library_items").doc("lib_1").set({
      title: "ملخص قوانين الفيزياء",
      subject: "الفيزياء",
      grade: "THIRD",
      teacherName: "أ. كريم حسن",
      description: "ملخص شامل للفصل الأول",
      pagesCount: 24,
      accessLevel: "FREE",
      visibility: "PUBLISHED",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(sDb.collection("library_items").where("visibility", "==", "PUBLISHED").get());
  await assertFails(sDb.collection("library_items").get());

  await assertSucceeds(
    admin.collection("shorts").doc("sh_1").set({
      title: "حيلة سريعة في قانون أوم",
      subject: "الفيزياء",
      grade: "THIRD",
      teacherName: "أ. كريم حسن",
      durationSec: 45,
      keyTakeaway: "تذكر دائماً أن القدرة تزداد طردياً مع مربع التيار",
      likesCount: 10,
      visibility: "PUBLISHED",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(sDb.collection("shorts").doc("sh_1").update({ likesCount: 11, updatedAt: pastDate(500) }));

  await assertSucceeds(
    admin.collection("competitions").doc("comp_1").set({
      title: "تحدي الفيزياء الأسبوعي",
      subject: "الفيزياء",
      grade: "THIRD",
      track: "SCIENCE",
      durationMinutes: 5,
      prizeBadge: "وسام بطل الفيزياء",
      status: "ACTIVE",
      participantCount: 1,
      questionCount: 1,
      questions: [{ text: "سؤال", options: ["أ", "ب"], correctIndex: 0, explanation: "شرح" }],
      visibility: "PUBLISHED",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    sDb.collection("competitions").doc("comp_1").collection("rankings").doc(STUDENT_UID).set({
      competitionId: "comp_1",
      userId: STUDENT_UID,
      displayName: "سارة",
      grade: "THIRD",
      score: 1,
      totalQuestions: 1,
      percent: 100,
      timeTakenSec: 18,
      pointsEarned: 150,
      visibility: "PUBLIC",
      updatedAt: now,
    })
  );
  await assertFails(
    oDb.collection("competitions").doc("comp_1").collection("rankings").doc(STUDENT_UID).update({
      pointsEarned: 9999,
      updatedAt: pastDate(500),
    })
  );

  // Ask Teacher isolation
  await assertSucceeds(
    sDb.collection("teacher_questions").doc("tq_1").set({
      userId: STUDENT_UID,
      studentName: "سارة",
      subject: "الكيمياء",
      grade: "THIRD",
      questionText: "لماذا الحديد يمتلك حالات تأكسد متعددة؟",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(oDb.collection("teacher_questions").doc("tq_1").get());
  await assertSucceeds(
    admin.collection("teacher_questions").doc("tq_1").update({
      answerText: "لتقارب طاقتي 4s و 3d",
      answeredByName: "أ. منى",
      status: "ANSWERED",
      updatedAt: pastDate(500),
    })
  );

  // Support ticket isolation
  await assertSucceeds(
    sDb.collection("support_tickets").doc("tk_1").set({
      userId: STUDENT_UID,
      studentName: "سارة",
      category: "TECHNICAL",
      subject: "استفسار عن الكود",
      message: "أحتاج مساعدة في تفعيل كود الترم",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(oDb.collection("support_tickets").doc("tk_1").get());
  await assertSucceeds(
    admin.collection("support_tickets").doc("tk_1").update({
      adminReply: "تم التحقق وتفعيل الحساب",
      status: "RESOLVED",
      updatedAt: pastDate(500),
    })
  );
});

test("Separated examAnswerKeys, immutable auditLogs, and curriculumVersions access control", async () => {
  const admin = ownerDb();
  const sDb = studentDb(STUDENT_UID);
  const now = pastDate(3000);

  // Exam answer keys are strictly admin-only
  await assertSucceeds(
    admin.collection("examAnswerKeys").doc("ex_phys_1").set({
      examId: "ex_phys_1",
      answers: [{ index: 0, correctIndex: 2, explanation: "تطبيق قانون أوم" }],
      createdByUid: OWNER_UID,
      updatedAt: now,
    })
  );
  await assertFails(sDb.collection("examAnswerKeys").doc("ex_phys_1").get());
  await assertFails(sDb.collection("examAnswerKeys").get());
  await assertSucceeds(admin.collection("examAnswerKeys").doc("ex_phys_1").get());

  // Audit logs are append-only by admin and immutable forever
  await assertSucceeds(
    admin.collection("auditLogs").doc("log_1").set({
      actorUid: OWNER_UID,
      action: "PUBLISH_LESSON",
      entityType: "lesson",
      entityId: "les_1",
      summary: "نشر درس قانون أوم",
      createdAt: now,
    })
  );
  await assertFails(sDb.collection("auditLogs").doc("log_1").get());
  await assertFails(admin.collection("auditLogs").doc("log_1").update({ summary: "tampered" }));
  await assertFails(admin.collection("auditLogs").doc("log_1").delete());

  // Curriculum versions are readable by signed-in students, writable only by admin
  await assertSucceeds(
    admin.collection("curriculumVersions").doc("v_2026_1").set({
      versionCode: "eg-moe-2026.1",
      academicYear: "2026-2027",
      system: "BACCALAUREATE",
      status: "ACTIVE",
      notes: "تحديث مسارات البكالوريا المصرية",
      createdByUid: OWNER_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(sDb.collection("curriculumVersions").doc("v_2026_1").get());
  await assertSucceeds(sDb.collection("curriculumVersions").get());
  await assertFails(
    sDb.collection("curriculumVersions").doc("v_fake").set({
      versionCode: "fake",
      academicYear: "2026-2027",
      system: "BACCALAUREATE",
      status: "ACTIVE",
      createdByUid: STUDENT_UID,
      updatedAt: now,
    })
  );
});

test("Shorts HIDDEN visibility, short_reports moderation queue, and student auditLogs denial", async () => {
  const admin = ownerDb();
  const sDb = studentDb(STUDENT_UID);
  const oDb = studentDb(OTHER_UID);
  const now = pastDate(3000);

  // Admin creates a PUBLISHED short
  await assertSucceeds(
    admin.collection("shorts").doc("sh_pub_1").set({
      title: "ملخص قانون أوم في 60 ثانية",
      subject: "الفيزياء",
      grade: "THIRD",
      teacherName: "أ. محمد القمة",
      durationSec: 60,
      keyTakeaway: "V = I × R",
      youtubeUrl: "https://youtube.com/shorts/dQw4w9WgXcQ",
      likesCount: 0,
      visibility: "PUBLISHED",
      createdByUid: OWNER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student can read published short and filtered query
  await assertSucceeds(sDb.collection("shorts").doc("sh_pub_1").get());
  await assertSucceeds(sDb.collection("shorts").where("visibility", "==", "PUBLISHED").get());
  await assertFails(sDb.collection("shorts").get());

  // Student CANNOT hide a short
  await assertFails(
    sDb.collection("shorts").doc("sh_pub_1").update({
      visibility: "HIDDEN",
      updatedAt: pastDate(500),
    })
  );

  // Student submits a short report (valid payload matching Kotlin repository)
  await assertSucceeds(
    sDb.collection("short_reports").doc("rep_1").set({
      shortId: "sh_pub_1",
      shortTitle: "ملخص قانون أوم في 60 ثانية",
      reporterUid: STUDENT_UID,
      reporterName: "سارة",
      reason: "الرابط لا يعمل داخل المشغل",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Student cannot spoof reporterUid or pre-resolve report
  await assertFails(
    sDb.collection("short_reports").doc("rep_spoof").set({
      shortId: "sh_pub_1",
      shortTitle: "ملخص",
      reporterUid: OTHER_UID,
      reason: "تزوير",
      status: "OPEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    sDb.collection("short_reports").doc("rep_resolved").set({
      shortId: "sh_pub_1",
      shortTitle: "ملخص",
      reporterUid: STUDENT_UID,
      reason: "بلاغ غير مسموح",
      status: "RESOLVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user isolation & unfiltered list denied for students
  await assertFails(oDb.collection("short_reports").doc("rep_1").get());
  await assertFails(sDb.collection("short_reports").get());
  await assertSucceeds(sDb.collection("short_reports").where("reporterUid", "==", STUDENT_UID).get());

  // Admin can list all reports, resolve report, hide short, and append auditLog
  await assertSucceeds(admin.collection("short_reports").get());
  await assertSucceeds(
    admin.collection("short_reports").doc("rep_1").update({
      status: "RESOLVED",
      resolvedByUid: OWNER_UID,
      resolutionAction: "HIDE_SHORT",
      updatedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    admin.collection("shorts").doc("sh_pub_1").update({
      visibility: "HIDDEN",
      updatedAt: pastDate(500),
    })
  );

  // Once HIDDEN, student cannot get the short, while admin can still list all shorts
  await assertFails(sDb.collection("shorts").doc("sh_pub_1").get());
  await assertSucceeds(admin.collection("shorts").get());

  // Student CANNOT write to auditLogs
  await assertFails(
    sDb.collection("auditLogs").doc("log_student").set({
      actorUid: STUDENT_UID,
      action: "SHORT_HIDDEN",
      entityType: "shorts",
      createdAt: now,
    })
  );
});
