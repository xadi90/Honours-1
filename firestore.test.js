const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";
const ADMIN_EMAIL = "xadiahmed7@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("departments").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("pdf_library").where("status", "==", "published").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Hacker",
      selectedDepartmentId: "political_science",
      selectedYear: 1,
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Student profile: owner can create & update; cross-user read/write fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha Rahman",
      selectedDepartmentId: "political_science",
      selectedDepartmentName: "রাষ্ট্রবিজ্ঞান",
      selectedYear: 2,
      languagePreference: "bn_en",
      savedAnswersCount: 0,
      bookmarksCount: 0,
      testsCompletedCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      selectedYear: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user access denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      selectedYear: 4,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User-scoped AI answers & bookmarks: owner succeeds, cross-user fails", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_answers").doc("ans_1").set({
      userId: ALICE_UID,
      question: "রাষ্ট্রবিজ্ঞানের সংজ্ঞা দাও।",
      answerLength: "সংক্ষিপ্ত উত্তর",
      yearLabel: "অনার্স ১ম বর্ষ",
      subjectName: "রাজনৈতিক তত্ত্ব পরিচিতি",
      language: "bn",
      prashno: "রাষ্ট্রবিজ্ঞানের সংজ্ঞা দাও।",
      bhumika: "রাষ্ট্রবিজ্ঞান সামাজিক বিজ্ঞানের একটি গুরুত্বপূর্ণ শাখা।",
      mulAlochona: "অ্যারিস্টটল রাষ্ট্রবিজ্ঞানকে মাস্টার সায়েন্স বলেছেন।",
      importantPoints: ["রাষ্ট্রের উৎপত্তি ও প্রকৃতি", "সরকার ও শাসনব্যবস্থা"],
      examples: "বাংলাদেশের সংবিধান ও সংসদীয় ব্যবস্থা।",
      uposhonghar: "আধুনিক রাষ্ট্রব্যবস্থা বুঝতে রাষ্ট্রবিজ্ঞান অপরিহার্য।",
      hasImageInput: false,
      bookmarked: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("ai_answers").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("ai_answers").get()
  );
});

test("Shared academic collections: students read published only, cannot write; admin can write", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const unverifiedSpoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  const now = new Date(Date.now() - 1000);

  // Student and unverified email spoof cannot create department or PDF
  await assertFails(
    studentDb.collection("departments").doc("pol_sci").set({
      nameBn: "রাষ্ট্রবিজ্ঞান",
      nameEn: "Political Science",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unverifiedSpoofAdminDb.collection("departments").doc("pol_sci").set({
      nameBn: "রাষ্ট্রবিজ্ঞান",
      nameEn: "Political Science",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Verified admin creates published & draft PDFs
  await assertSucceeds(
    adminDb.collection("pdf_library").doc("pdf_pub").set({
      departmentId: "political_science",
      departmentName: "রাষ্ট্রবিজ্ঞান",
      yearNumber: 1,
      subjectName: "রাজনৈতিক তত্ত্ব পরিচিতি",
      courseCode: "211901",
      title: "অনার্স ১ম বর্ষ সাজেশন ২০২৫",
      category: "Suggestions",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("pdf_library").doc("pdf_draft").set({
      departmentId: "political_science",
      departmentName: "রাষ্ট্রবিজ্ঞান",
      yearNumber: 1,
      subjectName: "রাজনৈতিক তত্ত্ব পরিচিতি",
      courseCode: "211901",
      title: "খসড়া নোট",
      category: "Class Notes",
      status: "draft",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered published query succeeds for students; unfiltered query fails
  await assertSucceeds(
    studentDb.collection("pdf_library").where("status", "==", "published").get()
  );
  await assertFails(studentDb.collection("pdf_library").get());
  await assertFails(studentDb.collection("pdf_library").doc("pdf_draft").get());
});

test("Admin security settings & user reports isolation", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("app_settings").doc("admin_security").set({
      pinHash: "dummy_sha256_hash",
      updatedAt: now,
    })
  );
  await assertFails(studentDb.collection("app_settings").doc("admin_security").get());

  await assertSucceeds(
    studentDb.collection("user_reports").doc("rep_1").set({
      userId: ALICE_UID,
      reporterName: "Ayesha",
      targetType: "ai_answer",
      targetId: "ans_1",
      reason: "Inaccurate date",
      status: "open",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    studentDb.collection("user_reports").doc("rep_1").update({
      status: "resolved",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("user_reports").doc("rep_1").update({
      status: "resolved",
      adminNote: "Verified and updated",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("AI quota: +1 consumption within 30 free limit, tamper prevention, and purchase approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Student cannot spoof initial credits on profile creation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha",
      selectedDepartmentId: "political_science",
      selectedYear: 1,
      freeAiLimit: 999,
      aiUsageCount: 0,
      purchasedAiCredits: 500,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid creation with 30 free limit
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha",
      selectedDepartmentId: "political_science",
      selectedYear: 1,
      freeAiLimit: 30,
      aiUsageCount: 0,
      purchasedAiCredits: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid +1 increment succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aiUsageCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Jumping by +2 fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aiUsageCount: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student cannot modify own purchasedAiCredits or freeAiLimit
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      purchasedAiCredits: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Simulate user hitting full 30 free limit via security rules bypass
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).update({
      aiUsageCount: 30,
    });
  });

  // 31st request blocked when remaining credits == 0
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aiUsageCount: 31,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student submits purchase request (pending only)
  await assertFails(
    aliceDb.collection("ai_purchase_requests").doc("req_bad").set({
      userId: ALICE_UID,
      packageTitle: "Starter Pack",
      creditsAmount: 50,
      priceBdt: 50,
      paymentMethod: "bKash",
      senderNumber: "01711000000",
      transactionId: "TRX12345",
      status: "approved",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("ai_purchase_requests").doc("req_1").set({
      userId: ALICE_UID,
      userName: "Ayesha",
      userEmail: "alice@example.com",
      packageTitle: "Starter Pack (+50)",
      creditsAmount: 50,
      priceBdt: 50,
      paymentMethod: "bKash",
      senderNumber: "01711000000",
      transactionId: "TRX987654",
      status: "pending",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Filtered own query succeeds; unfiltered list fails for students
  await assertSucceeds(
    aliceDb.collection("ai_purchase_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("ai_purchase_requests").get());
  await assertFails(bobDb.collection("ai_purchase_requests").doc("req_1").get());

  // Student cannot self-approve
  await assertFails(
    aliceDb.collection("ai_purchase_requests").doc("req_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin approves request & grants +50 purchased credits
  await assertSucceeds(
    adminDb.collection("ai_purchase_requests").doc("req_1").update({
      status: "approved",
      adminNote: "Verified bKash Trx",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      purchasedAiCredits: 50,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Double-approval fails
  await assertFails(
    adminDb.collection("ai_purchase_requests").doc("req_1").update({
      status: "approved",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Now student can use the 31st AI credit!
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      aiUsageCount: 31,
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Sujat Ali Honours College: admin can arrange sections & settings; students read published only", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "student@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Student cannot edit college profile settings or create college sections
  await assertFails(
    studentDb.collection("app_settings").doc("sujat_ali_college").set({
      collegeNameBn: "Hacked College",
      updatedAt: now,
    })
  );
  await assertFails(
    studentDb.collection("college_sections").doc("sec_1").set({
      blockType: "notice",
      title: "Fake Notice",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin updates college profile & creates published + draft sections
  await assertSucceeds(
    adminDb.collection("app_settings").doc("sujat_ali_college").set({
      collegeNameBn: "সুজাত আলী অনার্স কলেজ, পিংনা",
      collegeNameEn: "Sujat Ali Honours College, Pingna",
      heroThemePreset: "emerald_teal",
      layoutMode: "grid",
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("college_sections").doc("sec_pub").set({
      blockType: "notice",
      title: "অনার্স পরীক্ষার ফর্ম ফিলাপ বিজ্ঞপ্তি",
      subtitle: "২০২৫ শিক্ষাবর্ষ",
      body: "নির্ধারিত তারিখের মধ্যে ফর্ম ফিলাপ সম্পন্ন করুন।",
      badgeText: "জরুরি",
      iconKey: "campaign",
      accentStyle: "gold",
      layoutSpan: "full",
      actionLabel: "বিস্তারিত",
      actionUrl: "https://example.com",
      pinned: true,
      sortOrder: 1,
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("college_sections").doc("sec_draft").set({
      blockType: "custom",
      title: "খসড়া রুটিন",
      subtitle: "",
      body: "এখনো চূড়ান্ত হয়নি",
      badgeText: "",
      iconKey: "schedule",
      accentStyle: "primary",
      layoutSpan: "half",
      actionLabel: "",
      actionUrl: "",
      pinned: false,
      sortOrder: 2,
      status: "draft",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can reorder section (sortOrder update preserving createdAt)
  await assertSucceeds(
    adminDb.collection("college_sections").doc("sec_pub").update({
      sortOrder: 3,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Student reads college profile & published query succeeds; draft & unfiltered list fail
  await assertSucceeds(studentDb.collection("app_settings").doc("sujat_ali_college").get());
  await assertSucceeds(
    studentDb.collection("college_sections").where("status", "==", "published").get()
  );
  await assertFails(studentDb.collection("college_sections").get());
  await assertFails(studentDb.collection("college_sections").doc("sec_draft").get());
  await assertSucceeds(adminDb.collection("college_sections").get());
});

test("User data anti-theft isolation & admin-only usage count listing", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      selectedDepartmentId: "political_science",
      selectedYear: 1,
      createdAt: now,
      updatedAt: now,
      lastActiveAt: now,
    })
  );

  // Owner can update lastActiveAt heartbeat
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      lastActiveAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Bob cannot list users, read Alice's profile, or write catalog_meta
  await assertFails(bobDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("bookmarks").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("ai_conversations").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("model_test_results").get());
  await assertFails(
    bobDb.collection("app_settings").doc("catalog_meta").set({
      seeded: true,
      pdfSeedVersion: 2,
    })
  );

  // Verified bootstrapped admin can list users to count total & active users
  const usersSnap = await assertSucceeds(adminDb.collection("users").get());
  if (usersSnap.size !== 1) {
    throw new Error(`Expected 1 user in admin listing, got ${usersSnap.size}`);
  }
});

test("College moderators: scoped solely to Sujat Ali College, denied on /users & academic data; /email_verifications locked", async () => {
  const MOD_EMAIL = "college.mod@example.com";
  const modDb = testEnv.authenticatedContext("mod_uid_1", {
    email: MOD_EMAIL,
    email_verified: true,
  }).firestore();
  const studentDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Student cannot add or list college moderators
  await assertFails(
    studentDb.collection("college_moderators").doc(MOD_EMAIL).set({
      email: MOD_EMAIL,
      displayName: "Unauthorized",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(studentDb.collection("college_moderators").get());

  // Bootstrapped admin adds an active college moderator
  await assertSucceeds(
    adminDb.collection("college_moderators").doc(MOD_EMAIL).set({
      email: MOD_EMAIL,
      displayName: "Pingna Representative",
      note: "College Coordinator",
      active: true,
      addedByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Moderator can read own moderator doc, but cannot list all moderators or read other users
  await assertSucceeds(modDb.collection("college_moderators").doc(MOD_EMAIL).get());
  await assertFails(modDb.collection("college_moderators").get());
  await assertFails(studentDb.collection("college_moderators").doc(MOD_EMAIL).get());
  await assertFails(modDb.collection("users").get());
  await assertFails(modDb.collection("users").doc(ALICE_UID).get());

  // Moderator CANNOT write departments, pdf_library, or auth_policy
  await assertFails(
    modDb.collection("departments").doc("pol_sci").set({
      nameBn: "রাষ্ট্রবিজ্ঞান",
      nameEn: "Political Science",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    modDb.collection("app_settings").doc("auth_policy").set({
      requireEmailOtp: false,
      updatedAt: now,
    })
  );

  // Active moderator CAN customize Sujat Ali College banner + upload valid image (data URI or https://)
  await assertSucceeds(
    modDb.collection("app_settings").doc("sujat_ali_college").set({
      collegeNameBn: "সুজাত আলী অনার্স কলেজ, পিংনা",
      heroImageUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQ==",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    modDb.collection("college_sections").doc("sec_photo_1").set({
      blockType: "notice",
      title: "ক্যাম্পাস ছবি",
      imageUrl: "https://example.com/campus.jpg",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid image URL (plain http:// or non-image data URI) is rejected even for manager
  await assertFails(
    modDb.collection("college_sections").doc("sec_bad_img").set({
      blockType: "notice",
      title: "Bad Image",
      imageUrl: "http://insecure.example.com/photo.jpg",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Pausing moderator revokes Sujat Ali College write permissions immediately
  await assertSucceeds(
    adminDb.collection("college_moderators").doc(MOD_EMAIL).update({
      active: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    modDb.collection("college_sections").doc("sec_photo_2").set({
      blockType: "notice",
      title: "Paused Mod Attempt",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bootstrapped admin controls auth_policy (including optional EmailJS config)
  await assertSucceeds(
    adminDb.collection("app_settings").doc("auth_policy").set({
      requireEmailOtp: true,
      emailJsServiceId: "service_demo",
      emailJsTemplateId: "template_demo",
      emailJsPublicKey: "public_key_demo",
      updatedAt: now,
    })
  );

  // /email_verifications is completely blocked from all client reads/writes (even admin)
  await assertFails(studentDb.collection("email_verifications").doc(ALICE_UID).get());
  await assertFails(
    studentDb.collection("email_verifications").doc(ALICE_UID).set({ codeHash: "fake" })
  );
  await assertFails(adminDb.collection("email_verifications").doc(ALICE_UID).get());
  await assertFails(
    adminDb.collection("email_verifications").doc(ALICE_UID).set({ codeHash: "fake" })
  );
});

test("Student chat: PII-free /chat_profiles discovery, participant-only /chats & /messages, read receipts, delete, and blocking", async () => {
  const EVE_UID = "eve_outsider_3";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const eveDb = testEnv.authenticatedContext(EVE_UID, {
    email: "eve@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);
  const chatId = `dm_${ALICE_UID}_${BOB_UID}`;

  // /chat_profiles forbids leaking email or phone
  await assertFails(
    aliceDb.collection("chat_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha",
      email: "alice@example.com",
      yearNumber: 2,
      isOnline: true,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("chat_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha",
      phone: "01711000000",
      yearNumber: 2,
      isOnline: true,
      updatedAt: now,
    })
  );

  // Valid PII-free chat profiles succeed and are visible to signed-in students
  await assertSucceeds(
    aliceDb.collection("chat_profiles").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ayesha",
      departmentName: "রাষ্ট্রবিজ্ঞান",
      yearNumber: 2,
      photoUrl: "",
      isOnline: true,
      lastSeenAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("chat_profiles").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Rahim",
      departmentName: "ইতিহাস",
      yearNumber: 3,
      photoUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQ==",
      isOnline: true,
      lastSeenAt: now,
      updatedAt: now,
    })
  );

  // Cross-user write on chat_profiles denied; read/list allowed (while /users stays blocked)
  await assertFails(
    bobDb.collection("chat_profiles").doc(ALICE_UID).update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(bobDb.collection("chat_profiles").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());

  // Alice checks whether chatId exists BEFORE creating it (resource == null must not throw PERMISSION_DENIED)
  await assertSucceeds(aliceDb.collection("chats").doc(chatId).get());

  // Alice creates direct chat thread with Bob; outsider Eve cannot create or read it
  await assertFails(
    eveDb.collection("chats").doc(chatId).set({
      participantIds: [ALICE_UID, BOB_UID],
      lastMessageText: "",
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Ayesha", [BOB_UID]: "Rahim" },
      lastMessageText: "",
      lastMessageSenderId: "",
      unreadCounts: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      typingUsers: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  // Once chat exists, outsider Eve cannot read it; Bob can read & query it
  await assertFails(eveDb.collection("chats").doc(chatId).get());
  await assertSucceeds(bobDb.collection("chats").doc(chatId).get());
  await assertSucceeds(bobDb.collection("chats").where("participantIds", "array-contains", BOB_UID).get());

  // Typing status & lastMessage update succeed for participant
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      [`typingUsers.${ALICE_UID}`]: Date.now(),
      updatedAt: new Date(Date.now() - 450),
    })
  );

  // Alice sends a text + image message; sender impersonation & Eve denied
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("spoof_msg").set({
      senderId: ALICE_UID,
      text: "Impersonated",
      createdAt: now,
    })
  );
  await assertFails(
    eveDb.collection("chats").doc(chatId).collection("messages").doc("eve_msg").set({
      senderId: EVE_UID,
      text: "Intruder",
      createdAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").set({
      senderId: ALICE_UID,
      senderName: "Ayesha",
      text: "কেমন আছো? নোটস লাগবে?",
      imageUrl: "data:image/jpeg;base64,/9j/4AAQSkZJRgABAQ==",
      readBy: [ALICE_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );

  // Outsider Eve cannot read messages
  await assertFails(eveDb.collection("chats").doc(chatId).collection("messages").get());

  // Bob marks msg_1 as read
  await assertSucceeds(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").update({
      readBy: [ALICE_UID, BOB_UID],
    })
  );

  // Bob cannot delete Alice's message for everyone, but Alice can delete her own
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").update({
      deletedForAll: true,
      text: "",
      imageUrl: "",
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).collection("messages").doc("msg_1").update({
      deletedForAll: true,
      text: "",
      imageUrl: "",
    })
  );

  // Alice blocks Bob; Bob cannot send new message or remove Alice's block
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      blockedBy: [ALICE_UID],
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    bobDb.collection("chats").doc(chatId).collection("messages").doc("msg_blocked").set({
      senderId: BOB_UID,
      senderName: "Rahim",
      text: "Hello after block",
      readBy: [BOB_UID],
      deletedForAll: false,
      createdAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bobDb.collection("chats").doc(chatId).update({
      blockedBy: [],
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Alice can unblock Bob
  await assertSucceeds(
    aliceDb.collection("chats").doc(chatId).update({
      blockedBy: [],
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Group chat, voice audio messages, and admin timed user blocks", async () => {
  const CAROL_UID = "carol_member_4";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID, {
    email: "carol@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid_2", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);
  const groupId = "grp_political_1st_year";

  // Outsider cannot spoof createdBy when creating group
  await assertFails(
    bobDb.collection("chats").doc(groupId).set({
      isGroup: true,
      groupName: "হ্যাকড গ্রুপ",
      createdBy: ALICE_UID,
      participantIds: [ALICE_UID, BOB_UID],
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a 3-person study group
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupId).set({
      isGroup: true,
      groupName: "রাষ্ট্রবিজ্ঞান ১ম বর্ষ স্টাডি",
      groupPhoto: "",
      createdBy: ALICE_UID,
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Ayesha", [BOB_UID]: "Rahim" },
      participantDepts: { [ALICE_UID]: "রাষ্ট্রবিজ্ঞান", [BOB_UID]: "রাষ্ট্রবিজ্ঞান" },
      participantPhotos: {},
      lastMessageText: "",
      lastMessageSenderId: "",
      lastMessageSenderName: "",
      unreadCounts: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      typingUsers: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid audio format rejected; valid AAC/MP4 base64 voice message succeeds
  await assertFails(
    bobDb.collection("chats").doc(groupId).collection("messages").doc("bad_voice").set({
      senderId: BOB_UID,
      senderName: "Rahim",
      text: "",
      audioUrl: "http://evil.example.com/audio.mp3",
      audioDurationSec: 5,
      readBy: [BOB_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("chats").doc(groupId).collection("messages").doc("voice_1").set({
      senderId: BOB_UID,
      senderName: "Rahim",
      text: "",
      imageUrl: "",
      audioUrl: "data:audio/mp4;base64,AAAAIGZ0eXBpc29tAAACAGlzb21pc28y",
      audioDurationSec: 8,
      readBy: [BOB_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );

  // Bob marks own delete on voice message clearing audio fields
  await assertSucceeds(
    bobDb.collection("chats").doc(groupId).collection("messages").doc("voice_1").update({
      deletedForAll: true,
      text: "",
      imageUrl: "",
      audioUrl: "",
      audioDurationSec: 0,
    })
  );

  // Non-creator Bob cannot add Carol, but creator Alice CAN add Carol
  await assertFails(
    bobDb.collection("chats").doc(groupId).update({
      participantIds: [ALICE_UID, BOB_UID, CAROL_UID],
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    aliceDb.collection("chats").doc(groupId).update({
      participantIds: [ALICE_UID, BOB_UID, CAROL_UID],
      [`participantNames.${CAROL_UID}`]: "Carol",
      updatedAt: new Date(Date.now() - 350),
    })
  );

  // Carol can send a message in group, then leave group cleanly
  await assertSucceeds(
    carolDb.collection("chats").doc(groupId).collection("messages").doc("carol_msg").set({
      senderId: CAROL_UID,
      senderName: "Carol",
      text: "সবাইকে ধন্যবাদ!",
      readBy: [CAROL_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    carolDb.collection("chats").doc(groupId).update({
      participantIds: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Timed Admin Block on /chat_blocks/{BOB_UID}
  const futureDate = new Date(Date.now() + 10 * 60 * 1000);
  // Students cannot write chat_blocks or list all blocks or read another student's block
  await assertFails(
    bobDb.collection("chat_blocks").doc(BOB_UID).set({
      userId: BOB_UID,
      blockedUntil: futureDate,
      durationMinutes: 10,
      reason: "Self",
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("chat_blocks").get());
  await assertFails(aliceDb.collection("chat_blocks").doc(BOB_UID).get());

  // Admin blocks Bob for 10 minutes
  await assertSucceeds(
    adminDb.collection("chat_blocks").doc(BOB_UID).set({
      userId: BOB_UID,
      blockedUntil: futureDate,
      durationMinutes: 10,
      reason: "Abusive language",
      blockedByUid: "admin_uid_2",
      reportId: "rep_1",
      updatedAt: now,
    })
  );
  // Bob can read own block status
  await assertSucceeds(bobDb.collection("chat_blocks").doc(BOB_UID).get());
  // Bob CANNOT send messages or create a new chat while blockedUntil > request.time
  await assertFails(
    bobDb.collection("chats").doc(groupId).collection("messages").doc("bob_blocked_msg").set({
      senderId: BOB_UID,
      senderName: "Rahim",
      text: "Should fail",
      readBy: [BOB_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );
  await assertFails(
    bobDb.collection("chats").doc("grp_blocked_new").set({
      isGroup: true,
      groupName: "Blocked Group",
      createdBy: BOB_UID,
      participantIds: [BOB_UID],
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin unblocks Bob; Bob can send messages again
  await assertSucceeds(adminDb.collection("chat_blocks").doc(BOB_UID).delete());
  await assertSucceeds(
    bobDb.collection("chats").doc(groupId).collection("messages").doc("bob_unblocked_msg").set({
      senderId: BOB_UID,
      senderName: "Rahim",
      text: "আবার ফিরে এলাম!",
      readBy: [BOB_UID],
      deletedForAll: false,
      createdAt: now,
    })
  );
});

test("College moderator can read drafts, update, reorder, and delete college sections", async () => {
  const MOD_EMAIL = "college.editor@example.com";
  const adminDb = testEnv.authenticatedContext("admin_uid_3", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const modDb = testEnv.authenticatedContext("mod_uid_3", {
    email: MOD_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("college_moderators").doc(MOD_EMAIL).set({
      email: MOD_EMAIL,
      displayName: "Campus Mod",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("college_sections").doc("sec_draft_mod").set({
      blockType: "notice",
      title: "Draft Notice",
      sortOrder: 1,
      status: "draft",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Moderator reads both published and draft sections, updates sortOrder, and deletes section
  await assertSucceeds(modDb.collection("college_sections").get());
  await assertSucceeds(
    modDb.collection("college_sections").doc("sec_draft_mod").update({
      title: "Published By Mod",
      sortOrder: 2,
      status: "published",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(modDb.collection("college_sections").doc("sec_draft_mod").delete());
});

test("Messenger-style public groups: 0-extra-member create, discovery, 1-tap self-join, private isolation, and reactions", async () => {
  const CAROL_UID = "carol_student_3";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice creates a Public group with 0 extra members (solo creator initially) + Private group
  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_public_study").set({
      participantIds: [ALICE_UID],
      participantNames: { [ALICE_UID]: "Alice" },
      participantDepts: { [ALICE_UID]: "রাষ্ট্রবিজ্ঞান" },
      participantPhotos: { [ALICE_UID]: "" },
      isGroup: true,
      isPublic: true,
      groupName: "অনার্স ১ম বর্ষ পড়াশোনা",
      groupDescription: "সকল বিভাগের নোটস ও আলোচনা",
      groupPhoto: "",
      createdBy: ALICE_UID,
      lastMessageText: "Alice গ্রুপটি তৈরি করেছেন",
      lastMessageSenderId: ALICE_UID,
      lastMessageSenderName: "Alice",
      lastMessageAt: now,
      unreadCounts: { [ALICE_UID]: 0 },
      typingUsers: { [ALICE_UID]: 0 },
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_private_only").set({
      participantIds: [ALICE_UID, BOB_UID],
      participantNames: { [ALICE_UID]: "Alice", [BOB_UID]: "Bob" },
      participantDepts: { [ALICE_UID]: "বাংলা", [BOB_UID]: "বাংলা" },
      participantPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
      isGroup: true,
      isPublic: false,
      groupName: "প্রাইভেট ব্যাচ গ্রুপ",
      groupDescription: "",
      groupPhoto: "",
      createdBy: ALICE_UID,
      lastMessageText: "Private",
      lastMessageSenderId: ALICE_UID,
      lastMessageSenderName: "Alice",
      lastMessageAt: now,
      unreadCounts: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      typingUsers: { [ALICE_UID]: 0, [BOB_UID]: 0 },
      blockedBy: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Carol discovers public groups via exact Kotlin query; cannot read private group
  const publicQuerySnap = await assertSucceeds(
    carolDb.collection("chats").where("isGroup", "==", true).where("isPublic", "==", true).get()
  );
  if (publicQuerySnap.size !== 1 || publicQuerySnap.docs[0].id !== "grp_public_study") {
    throw new Error("Expected only public group in discovery query");
  }
  await assertFails(carolDb.collection("chats").doc("grp_private_only").get());

  // Carol CANNOT read messages in public group before joining
  await assertFails(
    carolDb.collection("chats").doc("grp_public_study").collection("messages").get()
  );

  // Carol CANNOT self-join private group
  await assertFails(
    carolDb.collection("chats").doc("grp_private_only").update({
      participantIds: [ALICE_UID, BOB_UID, CAROL_UID],
      [`participantNames.${CAROL_UID}`]: "Carol",
      [`participantDepts.${CAROL_UID}`]: "ইংরেজি",
      [`participantPhotos.${CAROL_UID}`]: "",
      [`unreadCounts.${CAROL_UID}`]: 0,
      [`typingUsers.${CAROL_UID}`]: 0,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Carol 1-tap self-joins public group (writing only her own UID map entries)
  await assertSucceeds(
    carolDb.collection("chats").doc("grp_public_study").update({
      participantIds: [ALICE_UID, CAROL_UID],
      [`participantNames.${CAROL_UID}`]: "Carol",
      [`participantDepts.${CAROL_UID}`]: "ইংরেজি",
      [`participantPhotos.${CAROL_UID}`]: "",
      [`unreadCounts.${CAROL_UID}`]: 0,
      [`typingUsers.${CAROL_UID}`]: 0,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Carol sends a message in the joined group, Alice reacts ❤️, Bob (non-member) cannot react
  await assertSucceeds(
    carolDb.collection("chats").doc("grp_public_study").collection("messages").doc("msg_1").set({
      senderId: CAROL_UID,
      senderName: "Carol",
      text: "হ্যালো সবাই!",
      imageUrl: "",
      audioUrl: "",
      audioDurationSec: 0,
      replyToMessageId: "",
      replyToSenderName: "",
      replyToPreview: "",
      readBy: [CAROL_UID],
      reactions: {},
      deletedForAll: false,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("chats").doc("grp_public_study").collection("messages").doc("msg_1").update({
      [`reactions.${ALICE_UID}`]: "❤️",
    })
  );
  // Carol cannot overwrite Alice's reaction
  await assertFails(
    carolDb.collection("chats").doc("grp_public_study").collection("messages").doc("msg_1").update({
      [`reactions.${ALICE_UID}`]: "😂",
    })
  );
  // Non-member Bob cannot react
  await assertFails(
    bobDb.collection("chats").doc("grp_public_study").collection("messages").doc("msg_1").update({
      [`reactions.${BOB_UID}`]: "👍",
    })
  );
});

test("Sujat Ali College Facebook-style posts & comments: students post/like/comment; moderator pins/deletes", async () => {
  const MOD_EMAIL = "college.editor@example.com";
  const adminDb = testEnv.authenticatedContext("admin_uid_post", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const modDb = testEnv.authenticatedContext("mod_uid_post", {
    email: MOD_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("college_moderators").doc(MOD_EMAIL).set({
      email: MOD_EMAIL,
      displayName: "College Mod",
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Alice creates a campus post (with no PII)
  await assertSucceeds(
    aliceDb.collection("college_posts").doc("post_1").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorYear: 2,
      authorPhotoUrl: "",
      category: "notes",
      text: "আজকের অনার্স ২য় বর্ষের ক্লাস নোট শেয়ার করলাম!",
      imageUrl: "",
      likedBy: [],
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Spoofing authorId or PII or pinning as normal student fails
  await assertFails(
    bobDb.collection("college_posts").doc("post_spoof").set({
      authorId: ALICE_UID,
      authorName: "Spoof",
      text: "Fake",
      likedBy: [],
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    bobDb.collection("college_posts").doc("post_pin_fail").set({
      authorId: BOB_UID,
      authorName: "Bob",
      text: "Trying to pin",
      likedBy: [],
      commentCount: 0,
      pinned: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob reads feed, likes post_1, and adds a comment
  await assertSucceeds(bobDb.collection("college_posts").get());
  await assertSucceeds(
    bobDb.collection("college_posts").doc("post_1").update({
      likedBy: [BOB_UID],
      updatedAt: new Date(Date.now() - 700),
    })
  );
  // Bob cannot add Alice's UID to likedBy
  await assertFails(
    bobDb.collection("college_posts").doc("post_1").update({
      likedBy: [BOB_UID, ALICE_UID],
      updatedAt: new Date(Date.now() - 650),
    })
  );

  await assertSucceeds(
    bobDb.collection("college_posts").doc("post_1").collection("comments").doc("c_1").set({
      postId: "post_1",
      authorId: BOB_UID,
      authorName: "Rahim",
      authorDept: "বাংলা",
      authorPhotoUrl: "",
      text: "অসংখ্য ধন্যবাদ!",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("college_posts").doc("post_1").update({
      commentCount: 1,
      updatedAt: new Date(Date.now() - 600),
    })
  );

  // Bob cannot delete Alice's post or pin it
  await assertFails(bobDb.collection("college_posts").doc("post_1").delete());
  await assertFails(
    bobDb.collection("college_posts").doc("post_1").update({
      pinned: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Moderator CAN pin post_1 and delete comment/post
  await assertSucceeds(
    modDb.collection("college_posts").doc("post_1").update({
      pinned: true,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertSucceeds(
    modDb.collection("college_posts").doc("post_1").collection("comments").doc("c_1").delete()
  );
  await assertSucceeds(modDb.collection("college_posts").doc("post_1").delete());
});

test("App Auto-Update version_info & CampusBook social features: reactions, colored posts, stories, friendships, notifications", async () => {
  const CAROL_UID = "carol_campus_3";
  const adminDb = testEnv.authenticatedContext("admin_uid_cb", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // 1. Auto-update app_settings/version_info: student cannot write, admin can write, student can read
  await assertFails(
    aliceDb.collection("app_settings").doc("version_info").set({
      versionCode: 99,
      versionName: "9.9.9",
      downloadUrl: "https://example.com/fake.apk",
      forceUpdate: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("app_settings").doc("version_info").set({
      versionCode: 15,
      versionName: "1.0.5",
      downloadUrl: "https://github.com/xadi90/Honours-1/releases/latest/download/HonoursSolution.apk",
      releaseNotes: "ক্যাম্পাসবুক ও অটো-আপডেট",
      forceUpdate: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("app_settings").doc("version_info").get());

  // 2. CampusBook CollegePost: bgStyle, feeling, multi-emoji reactions, shareCount +1
  await assertSucceeds(
    aliceDb.collection("college_posts").doc("cb_post_1").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorYear: 2,
      authorPhotoUrl: "",
      category: "campus",
      text: "শুভ সকাল সুজাত আলী অনার্স কলেজ!",
      imageUrl: "",
      bgStyle: "sunset",
      feeling: "খুশি 😊",
      likedBy: [],
      reactions: {},
      shareCount: 0,
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob reacts with ❤️ and updates likedBy; Bob cannot overwrite Alice's reaction
  await assertSucceeds(
    bobDb.collection("college_posts").doc("cb_post_1").update({
      likedBy: [BOB_UID],
      [`reactions.${BOB_UID}`]: "❤️",
      updatedAt: new Date(Date.now() - 800),
    })
  );
  await assertFails(
    bobDb.collection("college_posts").doc("cb_post_1").update({
      likedBy: [BOB_UID],
      [`reactions.${ALICE_UID}`]: "😡",
      updatedAt: new Date(Date.now() - 750),
    })
  );

  // Share counter increments by +1 only; +5 jump fails
  await assertSucceeds(
    bobDb.collection("college_posts").doc("cb_post_1").update({
      shareCount: 1,
      updatedAt: new Date(Date.now() - 700),
    })
  );
  await assertFails(
    bobDb.collection("college_posts").doc("cb_post_1").update({
      shareCount: 6,
      updatedAt: new Date(Date.now() - 650),
    })
  );

  // 3. CampusBook Stories: student creates, Bob marks self viewedBy (spoofing Carol denied), owner deletes
  await assertSucceeds(
    aliceDb.collection("campus_stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorPhotoUrl: "",
      text: "আজ ক্যাম্পাসে দারুণ দিন!",
      imageUrl: "",
      bgStyle: "fb_blue",
      viewedBy: [],
      createdAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("campus_stories").get());
  await assertSucceeds(
    bobDb.collection("campus_stories").doc("story_1").update({
      viewedBy: [BOB_UID],
    })
  );
  await assertFails(
    bobDb.collection("campus_stories").doc("story_1").update({
      viewedBy: [BOB_UID, CAROL_UID],
    })
  );
  await assertFails(bobDb.collection("campus_stories").doc("story_1").delete());
  await assertSucceeds(aliceDb.collection("campus_stories").doc("story_1").delete());

  // 4. CampusBook Friendships: non-existent check, pending request, receiver-only accept, outsider denied
  const pairId = ALICE_UID <= BOB_UID ? `${ALICE_UID}_${BOB_UID}` : `${BOB_UID}_${ALICE_UID}`;
  await assertSucceeds(aliceDb.collection("campus_friendships").doc(pairId).get());
  await assertSucceeds(
    aliceDb.collection("campus_friendships").doc(pairId).set({
      userIds: [ALICE_UID, BOB_UID],
      requesterId: ALICE_UID,
      receiverId: BOB_UID,
      status: "pending",
      userNames: { [ALICE_UID]: "Ayesha", [BOB_UID]: "Rahim" },
      userDepts: { [ALICE_UID]: "রাষ্ট্রবিজ্ঞান", [BOB_UID]: "ইতিহাস" },
      userPhotos: { [ALICE_UID]: "", [BOB_UID]: "" },
      createdAt: now,
      updatedAt: now,
    })
  );
  // Outsider Carol cannot read or write; requester Alice cannot self-accept
  await assertFails(carolDb.collection("campus_friendships").doc(pairId).get());
  await assertFails(
    aliceDb.collection("campus_friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Receiver Bob accepts; then participant Alice can unfriend (delete)
  await assertSucceeds(
    bobDb.collection("campus_friendships").doc(pairId).update({
      status: "accepted",
      updatedAt: new Date(Date.now() - 450),
    })
  );
  await assertSucceeds(aliceDb.collection("campus_friendships").doc(pairId).delete());

  // 5. CampusBook Notifications: actor creates unread for recipient; self-notify or spoofed read denied
  await assertFails(
    aliceDb.collection("campus_notifications").doc("notif_self").set({
      userId: ALICE_UID,
      actorId: ALICE_UID,
      actorName: "Ayesha",
      actorPhotoUrl: "",
      type: "reaction",
      targetId: "cb_post_1",
      message: "Self",
      isRead: false,
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("campus_notifications").doc("notif_1").set({
      userId: ALICE_UID,
      actorId: BOB_UID,
      actorName: "Rahim",
      actorPhotoUrl: "",
      type: "reaction",
      targetId: "cb_post_1",
      message: "Rahim আপনার পোস্টে ❤️ দিয়েছেন",
      isRead: false,
      createdAt: now,
    })
  );
  await assertFails(carolDb.collection("campus_notifications").doc("notif_1").get());
  await assertSucceeds(
    aliceDb.collection("campus_notifications").where("userId", "==", ALICE_UID).get()
  );
  await assertSucceeds(
    aliceDb.collection("campus_notifications").doc("notif_1").update({
      isRead: true,
    })
  );

  // 6. Interactive CampusBook Polls, Hashtags & Author Post Editing
  await assertSucceeds(
    aliceDb.collection("college_posts").doc("cb_poll_1").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorYear: 2,
      authorPhotoUrl: "",
      category: "campus",
      text: "কালকের স্টাডি সেশন কখন হলে ভালো হয়?",
      imageUrl: "",
      bgStyle: "",
      feeling: "",
      pollOptions: ["সকাল ১০টা", "বিকাল ৪টা", "রাত ৮টা"],
      pollVotes: {},
      hashtags: ["#স্টাডি_সেশন", "#রাষ্ট্রবিজ্ঞান"],
      likedBy: [],
      reactions: {},
      shareCount: 0,
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob casts valid poll vote (option 1); out-of-bounds option 9 or spoofing Carol's vote denied
  await assertSucceeds(
    bobDb.collection("college_posts").doc("cb_poll_1").update({
      [`pollVotes.${BOB_UID}`]: 1,
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    carolDb.collection("college_posts").doc("cb_poll_1").update({
      [`pollVotes.${CAROL_UID}`]: 9,
      updatedAt: new Date(Date.now() - 350),
    })
  );
  await assertFails(
    carolDb.collection("college_posts").doc("cb_poll_1").update({
      [`pollVotes.${BOB_UID}`]: 0,
      updatedAt: new Date(Date.now() - 320),
    })
  );

  // Author Alice edits own post text & hashtags; Bob cannot edit Alice's post
  await assertSucceeds(
    aliceDb.collection("college_posts").doc("cb_poll_1").update({
      text: "আপডেট: কালকের স্টাডি সেশন কখন হবে?",
      hashtags: ["#স্টাডি_সেশন", "#জরুরি"],
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bobDb.collection("college_posts").doc("cb_poll_1").update({
      text: "Hacked by Bob",
      updatedAt: new Date(Date.now() - 250),
    })
  );
});

test("High Security + Disguised Twitter features: Study Threads, 1-tap Echo/Repost, Quote-Post & Safe URL Rules", async () => {
  const CAROL_UID = "carol_sec_3";
  const adminDb = testEnv.authenticatedContext("admin_uid_sec", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const carolDb = testEnv.authenticatedContext(CAROL_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // 1. Unsafe actionUrl (javascript:, http://) blocked on college_sections; https:// and mailto: succeed
  await assertFails(
    adminDb.collection("college_sections").doc("sec_xss").set({
      blockType: "notice",
      title: "Bad Action Link",
      actionUrl: "javascript:alert(1)",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    adminDb.collection("college_sections").doc("sec_http").set({
      blockType: "notice",
      title: "Cleartext Link",
      actionUrl: "http://untrusted.example.com/apk",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("college_sections").doc("sec_mailto").set({
      blockType: "link",
      title: "কলেজ অফিস ইমেইল",
      actionUrl: "mailto:office@sujatalicollege.edu.bd",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. app_settings/version_info requires strict https:// downloadUrl
  await assertFails(
    adminDb.collection("app_settings").doc("version_info").set({
      versionCode: 20,
      versionName: "2.0.0",
      downloadUrl: "http://insecure.example.com/app.apk",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("app_settings").doc("version_info").set({
      versionCode: 20,
      versionName: "2.0.0",
      downloadUrl: "https://github.com/xadi90/Honours-1/releases/download/v2.0.0/HonoursSolution.apk",
      updatedAt: now,
    })
  );

  // 3. Study Note Thread ("নোট সিরিজ"): max 4 follow-up parts allowed, 5 parts denied
  await assertFails(
    aliceDb.collection("college_posts").doc("thread_too_long").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorYear: 2,
      category: "notes",
      text: "পর্ব ১",
      threadItems: ["পর্ব ২", "পর্ব ৩", "পর্ব ৪", "পর্ব ৫", "পর্ব ৬"],
      likedBy: [],
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("college_posts").doc("thread_ok").set({
      authorId: ALICE_UID,
      authorName: "Ayesha",
      authorDept: "রাষ্ট্রবিজ্ঞান",
      authorYear: 2,
      category: "notes",
      text: "পর্ব ১: অ্যারিস্টটলের রাষ্ট্রচিন্তা পরিচিতি",
      threadItems: [
        "পর্ব ২: সরকারের শ্রেণিবিভাগ",
        "পর্ব ৩: পরীক্ষার সম্ভাব্য প্রশ্ন"
      ],
      hashtags: ["#নোটস"],
      likedBy: [],
      repostedBy: [],
      repostCount: 0,
      shareCount: 0,
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 4. 1-tap Echo (Repost): Bob echoes (+1 with own UID); Carol tampering repostCount (+2) or adding Bob fails
  await assertSucceeds(
    bobDb.collection("college_posts").doc("thread_ok").update({
      repostedBy: [BOB_UID],
      repostCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    carolDb.collection("college_posts").doc("thread_ok").update({
      repostedBy: [BOB_UID, CAROL_UID],
      repostCount: 5,
      updatedAt: new Date(Date.now() - 450),
    })
  );
  await assertFails(
    carolDb.collection("college_posts").doc("thread_ok").update({
      repostedBy: [CAROL_UID],
      repostCount: 2,
      updatedAt: new Date(Date.now() - 440),
    })
  );
  // Bob can remove own echo (-1)
  await assertSucceeds(
    bobDb.collection("college_posts").doc("thread_ok").update({
      repostedBy: [],
      repostCount: 0,
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // 5. Quote-post + "repost" alert notification
  await assertSucceeds(
    carolDb.collection("college_posts").doc("quote_ok").set({
      authorId: CAROL_UID,
      authorName: "Carol",
      authorDept: "ইতিহাস",
      authorYear: 1,
      category: "notes",
      text: "খুবই কাজের নোট সিরিজ!",
      quotedPostId: "thread_ok",
      quotedAuthorName: "Ayesha",
      quotedAuthorDept: "রাষ্ট্রবিজ্ঞান",
      quotedText: "পর্ব ১: অ্যারিস্টটলের রাষ্ট্রচিন্তা পরিচিতি",
      likedBy: [],
      repostedBy: [],
      repostCount: 0,
      shareCount: 0,
      commentCount: 0,
      pinned: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    carolDb.collection("campus_notifications").doc("notif_repost_1").set({
      userId: ALICE_UID,
      actorId: CAROL_UID,
      actorName: "Carol",
      actorPhotoUrl: "",
      type: "repost",
      targetId: "thread_ok",
      message: "Carol আপনার পোস্টটি কোট-শেয়ার করেছেন।",
      isRead: false,
      createdAt: now,
    })
  );
});

test("Mother Admin governance: appoint/toggle/delete admins, immutable Mother Admin, and full-access parity for appointed admins", async () => {
  const CO_ADMIN_EMAIL = "co.admin@example.com";
  const CO_ADMIN_UID = "co_admin_uid_1";
  const motherDb = testEnv.authenticatedContext("mother_uid_1", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const coAdminDb = testEnv.authenticatedContext(CO_ADMIN_UID, {
    email: CO_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Seed student Alice profile and a pending AI purchase request + draft PDF + open user report
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminBypass = context.firestore();
    await adminBypass.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Student",
      email: "alice@example.com",
      selectedDepartmentId: "political_science",
      selectedYear: 2,
      freeAiLimit: 30,
      aiUsageCount: 5,
      purchasedAiCredits: 0,
      createdAt: now,
      updatedAt: now,
    });
    await adminBypass.collection("ai_purchase_requests").doc("req_admin_test").set({
      userId: ALICE_UID,
      userName: "Alice Student",
      userEmail: "alice@example.com",
      packageTitle: "100 Credits Pack",
      creditsAmount: 100,
      priceBdt: 99,
      paymentMethod: "bKash",
      senderNumber: "01700000000",
      transactionId: "TXN889900",
      status: "pending",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    });
    await adminBypass.collection("user_reports").doc("rep_admin_test").set({
      userId: ALICE_UID,
      reporterName: "Alice Student",
      targetType: "question",
      targetId: "q_1",
      reason: "Typo",
      details: "Needs fix",
      status: "open",
      adminNote: "",
      createdAt: now,
      updatedAt: now,
    });
  });

  // 1. Before being appointed, coAdmin cannot access admin collections or write admin_members
  await assertFails(coAdminDb.collection("users").get());
  await assertFails(coAdminDb.collection("app_settings").doc("admin_security").get());
  await assertFails(
    coAdminDb.collection("admin_members").doc(CO_ADMIN_EMAIL).set({
      email: CO_ADMIN_EMAIL,
      displayName: "Self Escalation",
      note: "",
      active: true,
      role: "admin",
      addedByEmail: CO_ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Mother Admin CANNOT overwrite or add Mother Admin emails inside admin_members
  await assertFails(
    motherDb.collection("admin_members").doc(ADMIN_EMAIL).set({
      email: ADMIN_EMAIL,
      displayName: "Mother",
      note: "",
      active: false,
      role: "admin",
      addedByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    motherDb.collection("admin_members").doc("xadiahmed23@gmail.com").set({
      email: "xadiahmed23@gmail.com",
      displayName: "Backup Mother",
      note: "",
      active: false,
      role: "admin",
      addedByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 3. Mother Admin appoints coAdmin cleanly
  await assertSucceeds(
    motherDb.collection("admin_members").doc(CO_ADMIN_EMAIL).set({
      email: CO_ADMIN_EMAIL,
      displayName: "Co Admin",
      note: "Full Access Partner",
      active: true,
      role: "admin",
      addedByEmail: ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Co-admin can read own admin_members doc, CANNOT list/create/update/delete other admin_members or admins
  await assertSucceeds(coAdminDb.collection("admin_members").doc(CO_ADMIN_EMAIL).get());
  await assertFails(coAdminDb.collection("admin_members").get());
  await assertFails(aliceDb.collection("admin_members").doc(CO_ADMIN_EMAIL).get());
  await assertFails(
    coAdminDb.collection("admin_members").doc("another.admin@example.com").set({
      email: "another.admin@example.com",
      displayName: "Sub Admin",
      note: "",
      active: true,
      role: "admin",
      addedByEmail: CO_ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(coAdminDb.collection("admin_members").doc(CO_ADMIN_EMAIL).delete());
  await assertFails(coAdminDb.collection("admins").get());
  await assertFails(coAdminDb.collection("admins").doc("hack_uid").set({ active: true }));

  // 4. Appointed admin gets FULL ACCESS to all admin collections & settings
  await assertSucceeds(coAdminDb.collection("users").get());
  await assertSucceeds(coAdminDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    coAdminDb.collection("users").doc(ALICE_UID).update({
      purchasedAiCredits: 100,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    coAdminDb.collection("ai_purchase_requests").doc("req_admin_test").update({
      status: "approved",
      adminNote: "Verified by co-admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    coAdminDb.collection("user_reports").doc("rep_admin_test").update({
      status: "resolved",
      adminNote: "Fixed",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    coAdminDb.collection("departments").doc("dept_co_admin").set({
      nameBn: "সমাজকর্ম",
      nameEn: "Social Work",
      code: "SW",
      description: "Full access test",
      hasStructuredSolution: false,
      sortOrder: 25,
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    coAdminDb.collection("subjects").doc("sub_co_admin").set({
      departmentId: "dept_co_admin",
      yearNumber: 1,
      courseCode: "212101",
      titleBn: "সামাজিক সমস্যা বিশ্লেষণ",
      titleEn: "Analysis of Social Problems",
      credits: 4,
      syllabusNote: "",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    coAdminDb.collection("pdf_library").doc("pdf_co_draft").set({
      departmentId: "dept_co_admin",
      departmentName: "সমাজকর্ম",
      yearNumber: 1,
      subjectName: "সামাজিক সমস্যা বিশ্লেষণ",
      courseCode: "212101",
      title: "Draft Lecture PDF",
      category: "book",
      description: "Draft",
      pdfUrl: "https://example.com/draft.pdf",
      localFileName: "",
      coverImageUrl: "",
      pageCount: 12,
      fileSizeBytes: 1024,
      uploadedBy: CO_ADMIN_EMAIL,
      status: "draft",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(coAdminDb.collection("pdf_library").doc("pdf_co_draft").get());
  await assertSucceeds(
    coAdminDb.collection("questions").doc("q_co_admin").set({
      departmentId: "dept_co_admin",
      yearNumber: 1,
      subjectId: "sub_co_admin",
      subjectName: "সামাজিক সমস্যা বিশ্লেষণ",
      courseCode: "212101",
      questionType: "suggestion",
      examYear: "2025",
      partLabel: "খ-বিভাগ",
      prompt: "সামাজিক সমস্যার বৈশিষ্ট্য আলোচনা করো।",
      answerText: "উত্তর",
      options: [],
      correctOptionIndex: 0,
      explanation: "",
      priority: "99%",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(coAdminDb.collection("app_settings").doc("admin_security").get());
  await assertSucceeds(
    coAdminDb.collection("app_settings").doc("auth_policy").set({
      requireEmailOtp: true,
      emailJsServiceId: "svc_test",
      emailJsTemplateId: "tpl_test",
      emailJsPublicKey: "pk_test",
    })
  );
  await assertSucceeds(
    coAdminDb.collection("app_settings").doc("version_info").set({
      versionCode: 25,
      versionName: "2.5.0",
      downloadUrl: "https://github.com/xadi90/Honours-1/releases/latest/download/HonoursSolution.apk",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    coAdminDb.collection("app_settings").doc("sujat_ali_college").set({
      collegeName: "Sujat Ali Honours College",
      heroImageUrl: "https://example.com/hero.jpg",
    })
  );
  await assertSucceeds(
    coAdminDb.collection("college_moderators").doc("mod.sub@example.com").set({
      email: "mod.sub@example.com",
      displayName: "College Mod",
      note: "",
      active: true,
      addedByEmail: CO_ADMIN_EMAIL,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    coAdminDb.collection("chat_blocks").doc(ALICE_UID).set({
      userId: ALICE_UID,
      blockedUntil: new Date(Date.now() + 600000),
      durationMinutes: 10,
      reason: "Spam check",
      blockedByUid: CO_ADMIN_UID,
      reportId: "rep_admin_test",
      updatedAt: now,
    })
  );
  await assertSucceeds(coAdminDb.collection("chat_blocks").get());
  await assertSucceeds(
    coAdminDb.collection("admin_logs").doc("log_co_admin_1").set({
      adminUid: CO_ADMIN_UID,
      adminEmail: CO_ADMIN_EMAIL,
      action: "update_policy",
      summary: "Co-admin updated auth policy",
      createdAt: now,
    })
  );
  await assertSucceeds(coAdminDb.collection("admin_logs").get());

  // 5. Mother Admin pauses coAdmin -> full admin access is immediately revoked
  await assertSucceeds(
    motherDb.collection("admin_members").doc(CO_ADMIN_EMAIL).update({
      active: false,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(coAdminDb.collection("users").get());
  await assertFails(coAdminDb.collection("app_settings").doc("admin_security").get());
  await assertFails(coAdminDb.collection("admin_logs").get());
  await assertFails(
    coAdminDb.collection("departments").doc("dept_co_denied").set({
      nameBn: "ব্লকড",
      nameEn: "Blocked",
      status: "published",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 6. Mother Admin can delete coAdmin cleanly
  await assertSucceeds(motherDb.collection("admin_members").doc(CO_ADMIN_EMAIL).delete());
});

test("Cloud learning progress sync & extended app version info rules enforce owner isolation and HTTPS safety", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_ver_test", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice can write & read her own learning_progress summary
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("summary").set({
      userId: ALICE_UID,
      bestWpm: 54,
      avgAccuracy: 96,
      totalTypingSessions: 8,
      completedComputerSkillsCount: 15,
      completedSkillIds: ["cs_basics", "cs_windows_os"],
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("summary").get()
  );

  // Bob cannot read or overwrite Alice's learning progress, nor spoof userId
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("summary").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("summary").set({
      userId: ALICE_UID,
      bestWpm: 999,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("summary").set({
      userId: BOB_UID,
      bestWpm: 10,
      updatedAt: now,
    })
  );

  // Admin can write extended version_info fields with HTTPS URLs; http:// is rejected
  await assertSucceeds(
    adminDb.collection("app_settings").doc("version_info").set({
      versionCode: 45,
      versionName: "1.0.45",
      downloadUrl: "https://github.com/xadi90/Honours-1/releases/latest/download/Solucion.apk",
      minSupportedVersionCode: 10,
      websiteApkUrl: "https://honourssolution.com/downloads/Solucion.apk",
      playStoreUrl: "https://play.google.com/store/apps/details?id=com.aistudio.honourssolution.kqxmzn",
      sha256Checksum: "e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855",
      forceUpdate: false,
      updateEnabled: true,
      updatedAt: now,
    })
  );
  await assertFails(
    adminDb.collection("app_settings").doc("version_info").set({
      versionCode: 46,
      versionName: "1.0.46",
      downloadUrl: "https://honourssolution.com/Solucion.apk",
      websiteApkUrl: "http://insecure.example.com/Solucion.apk",
      updatedAt: now,
    })
  );
});

test("SMS Subscription Platform: packages admin-only write, wallets/subscriptions/campaigns server-locked, consents/payments isolated", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const adminDb = testEnv.authenticatedContext("admin_sms", {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // 1. Admin creates Limited and Unlimited packages; regular users cannot write or spoof packages
  await assertSucceeds(
    adminDb.collection("packages").doc("pkg_starter_7d").set({
      name: "7 Days Starter",
      description: "Consent-verified starter SMS plan",
      planType: "limited",
      priceBdt: 10,
      durationDays: 7,
      totalSmsQuota: 200,
      dailyLimit: 50,
      monthlyLimit: 200,
      campaignLimit: 10,
      active: true,
      badgeText: "STARTER",
      featured: false,
      sortOrder: 1,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("packages").doc("pkg_unlimited_30d").set({
      name: "30 Days Standard",
      description: "Unlimited monthly package quota with provider safety controls",
      planType: "unlimited",
      priceBdt: 20,
      durationDays: 30,
      totalSmsQuota: 0,
      dailyLimit: 200,
      monthlyLimit: 0,
      campaignLimit: 100,
      active: false,
      badgeText: "STANDARD",
      featured: true,
      sortOrder: 2,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unauthenticated read fails; Alice reads active packages only
  await assertFails(unauthDb.collection("packages").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("packages").where("active", "==", true).get());
  await assertFails(aliceDb.collection("packages").get()); // inactive package hidden from non-admin
  await assertSucceeds(adminDb.collection("packages").get());
  await assertFails(
    aliceDb.collection("packages").doc("pkg_hacked").set({
      name: "Free Hacked",
      planType: "unlimited",
      priceBdt: 0,
      durationDays: 999,
      active: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // 2. Wallets, subscriptions, transactions, campaigns, messages cannot be forged by client
  await assertFails(
    aliceDb.collection("wallets").doc(ALICE_UID).set({
      userId: ALICE_UID,
      balanceBdt: 99999,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      packageId: "pkg_unlimited_30d",
      planType: "unlimited",
      status: "active",
      startedAt: now,
      expiresAt: new Date(Date.now() + 86400000),
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("transactions").doc("trx_fake").set({
      userId: ALICE_UID,
      type: "deposit",
      amountBdt: 5000,
      status: "verified",
      createdAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_campaigns").doc("camp_fake").set({
      userId: ALICE_UID,
      recipientCount: 1,
      status: "completed",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_messages").doc("msg_fake").set({
      campaignId: "camp_fake",
      userId: ALICE_UID,
      recipientPhone: "+8801711000000",
      status: "delivered",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Cross-user wallet/transaction read fails
  await assertFails(bobDb.collection("wallets").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("sms_campaigns").where("userId", "==", ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("wallets").doc(ALICE_UID).get());
  await assertSucceeds(aliceDb.collection("sms_campaigns").where("userId", "==", ALICE_UID).get());

  // 3. Payment orders: Alice can create pending order only (cannot mark verified or spoof Bob)
  await assertSucceeds(
    aliceDb.collection("sms_payment_orders").doc("ord_1").set({
      userId: ALICE_UID,
      packageId: "pkg_starter_7d",
      packageName: "7 Days Starter",
      orderType: "package",
      amountBdt: 10,
      paymentMethod: "bKash",
      senderNumber: "01711223344",
      transactionId: "TRX890123",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_payment_orders").doc("ord_spoof").set({
      userId: ALICE_UID,
      packageId: "pkg_starter_7d",
      orderType: "package",
      amountBdt: 10,
      paymentMethod: "bKash",
      senderNumber: "01711223344",
      transactionId: "TRX999999",
      status: "verified",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_payment_orders").doc("ord_1").update({
      status: "verified",
      updatedAt: now,
    })
  );

  // 4. Consents & suppressions: owner scoped, E.164 validated
  await assertSucceeds(
    aliceDb.collection("sms_consents").doc("cons_1").set({
      userId: ALICE_UID,
      recipientName: "Karim Opt-In",
      phoneNumber: "01711000001",
      phoneNormalized: "+8801711000001",
      consented: true,
      consentSource: "In-app explicit opt-in",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_consents").doc("cons_bad_phone").set({
      userId: ALICE_UID,
      phoneNumber: "123",
      phoneNormalized: "not-e164",
      consented: true,
      consentSource: "Form",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("sms_consents").doc("cons_1").get());
  await assertSucceeds(
    aliceDb.collection("sms_suppressions").doc("sup_1").set({
      userId: ALICE_UID,
      phoneNormalized: "+8801711000002",
      reason: "User replied STOP",
      createdAt: now,
    })
  );

  // 5. admin_settings strictly admin-only
  await assertFails(aliceDb.collection("admin_settings").doc("sms_gateway_config").get());
  await assertSucceeds(
    adminDb.collection("admin_settings").doc("sms_gateway_config").set({
      orderIntervalSeconds: 60,
      maxRecipientPer24h: 3,
      providerCostPerSmsBdt: 0.35,
      providerName: "SSLWireless",
      senderId: "SOLUCION",
      updatedAt: now,
    })
  );
});

test("Admin Custom Claims RBAC, Double package prices, wallet_deposit orders, /orders, /sms_test_logs, and /gateway_config secret protection", async () => {
  const claimAdminUid = "claim_admin_1";
  const docAdminUid = "doc_admin_2";
  const pausedAdminUid = "paused_admin_3";
  const anonClaimUid = "anon_spoof_4";

  const claimAdminDb = testEnv.authenticatedContext(claimAdminUid, {
    email: "ops@solucion.app",
    email_verified: true,
    admin: true,
    role: "admin",
    firebase: { sign_in_provider: "google.com" },
  }).firestore();

  const anonClaimDb = testEnv.authenticatedContext(anonClaimUid, {
    admin: true,
    role: "admin",
    firebase: { sign_in_provider: "anonymous" },
  }).firestore();

  const docAdminDb = testEnv.authenticatedContext(docAdminUid, {
    email: "docadmin@solucion.app",
    email_verified: true,
  }).firestore();

  const pausedAdminDb = testEnv.authenticatedContext(pausedAdminUid, {
    email: "paused@solucion.app",
    email_verified: true,
  }).firestore();

  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);

  // Seed /admins/{uid} docs as system
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("admins").doc(docAdminUid).set({
      uid: docAdminUid,
      email: "docadmin@solucion.app",
      role: "admin",
      active: true,
      updatedAt: now,
    });
    await ctx.firestore().collection("admins").doc(pausedAdminUid).set({
      uid: pausedAdminUid,
      email: "paused@solucion.app",
      role: "admin",
      active: false,
      updatedAt: now,
    });
  });

  // 1. Custom claim admin & active /admins/{uid} succeed; anonymous claim & paused admin fail
  await assertSucceeds(
    claimAdminDb.collection("packages").doc("pkg_double_price").set({
      name: "14 Days Decimal Plan",
      description: "Supports Double priceBdt and dailyLimit 0",
      planType: "limited",
      priceBdt: 19.5,
      durationDays: 14,
      totalSmsQuota: 300,
      dailyLimit: 0,
      monthlyLimit: 300,
      campaignLimit: 10,
      active: true,
      badgeText: "FLEX",
      featured: false,
      sortOrder: 3,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Update preserving createdAt succeeds for active /admins/{uid}
  await assertSucceeds(
    docAdminDb.collection("packages").doc("pkg_double_price").update({
      priceBdt: 24.75,
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Anonymous token with spoofed admin claim and paused admin fail
  await assertFails(anonClaimDb.collection("packages").get());
  await assertFails(pausedAdminDb.collection("packages").get());
  await assertFails(
    aliceDb.collection("packages").doc("pkg_double_price").update({
      priceBdt: 1.0,
      updatedAt: now,
    })
  );

  // 2. wallet_deposit payment order succeeds in both sms_payment_orders and orders when pending; verified fails
  await assertSucceeds(
    aliceDb.collection("sms_payment_orders").doc("ord_dep_1").set({
      userId: ALICE_UID,
      packageId: "",
      packageName: "Wallet Deposit",
      orderType: "wallet_deposit",
      amountBdt: 150.5,
      paymentMethod: "Nagad",
      senderNumber: "01811223344",
      transactionId: "NGD554433",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("orders").doc("ord_mirror_1").set({
      userId: ALICE_UID,
      packageId: "pkg_double_price",
      packageName: "14 Days Decimal Plan",
      orderType: "package",
      amountBdt: 19.5,
      paymentMethod: "bKash",
      senderNumber: "01711223344",
      transactionId: "BKS112233",
      status: "pending",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("sms_payment_orders").doc("ord_dep_verified").set({
      userId: ALICE_UID,
      orderType: "wallet_deposit",
      amountBdt: 150,
      paymentMethod: "bKash",
      senderNumber: "01711223344",
      transactionId: "BKS998877",
      status: "verified",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can reject or verify a pending order without mutating amountBdt; double-processing or non-admin fails
  await assertFails(
    aliceDb.collection("sms_payment_orders").doc("ord_dep_1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    claimAdminDb.collection("sms_payment_orders").doc("ord_dep_1").update({
      status: "verified",
      amountBdt: 9999,
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertSucceeds(
    claimAdminDb.collection("sms_payment_orders").doc("ord_dep_1").update({
      status: "rejected",
      gatewayReason: "TrxID mismatch",
      updatedAt: new Date(Date.now() - 200),
    })
  );
  await assertFails(
    claimAdminDb.collection("sms_payment_orders").doc("ord_dep_1").update({
      status: "verified",
      updatedAt: new Date(Date.now() - 100),
    })
  );
  await assertSucceeds(
    docAdminDb.collection("orders").doc("ord_mirror_1").update({
      status: "verified",
      gatewayReason: "Verified by Admin",
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // 3. gateway_config & admin_settings forbid secret fields; normal users blocked
  await assertFails(aliceDb.collection("gateway_config").doc("sms_gateway_config").get());
  await assertFails(
    claimAdminDb.collection("gateway_config").doc("sms_gateway_config").set({
      providerName: "SSLWireless",
      apiKey: "secret-should-never-be-in-firestore",
      updatedAt: now,
    })
  );
  await assertFails(
    claimAdminDb.collection("admin_settings").doc("sms_gateway_config").set({
      providerName: "SSLWireless",
      webhookSecret: "secret-should-fail",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    claimAdminDb.collection("gateway_config").doc("sms_gateway_config").set({
      providerName: "SSLWireless",
      senderId: "SOLUCION",
      gatewayMode: "sandbox",
      testCooldownSeconds: 30,
      dailyTestCap: 20,
      updatedAt: now,
    })
  );

  // 4. sms_test_logs: admin create-only & immutable; normal users blocked
  await assertFails(aliceDb.collection("sms_test_logs").get());
  await assertFails(
    aliceDb.collection("sms_test_logs").doc("log_alice").set({
      adminUid: ALICE_UID,
      mode: "sandbox",
      provider: "SSLWireless",
      status: "sandbox_passed",
      createdAt: now,
    })
  );
  await assertSucceeds(
    claimAdminDb.collection("sms_test_logs").doc("log_admin_1").set({
      adminUid: claimAdminUid,
      adminEmail: "ops@solucion.app",
      mode: "sandbox",
      provider: "SSLWireless",
      recipientPhone: "+8801711223344",
      messagePreview: "Gateway connectivity ping",
      status: "sandbox_passed",
      latencyMs: 42,
      errorMessage: "",
      createdAt: now,
    })
  );
  await assertFails(
    claimAdminDb.collection("sms_test_logs").doc("log_admin_1").update({
      status: "delivered",
    })
  );
  await assertFails(claimAdminDb.collection("sms_test_logs").doc("log_admin_1").delete());
});

