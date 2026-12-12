const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_EMAIL = "shudufh12@gmail.com";
const ADMIN_UID = "admin_owner_1";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  });
}

function studentContext(uid, email = `${uid}@student.vendy.app`) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
}

function pastDate(msOffset = 1000) {
  return new Date(Date.now() - msOffset);
}

function futureDate(daysOffset = 7) {
  return new Date(Date.now() + daysOffset * 86400 * 1000);
}

function buildStudentDoc(uid, overrides = {}) {
  const now = pastDate(5000);
  return {
    uid,
    username: "Thabo Mokoena",
    email: `${uid}@student.vendy.app`,
    grade: "Grade 10",
    role: "student",
    is_vip: false,
    vip_expires_at: null,
    is_founder: false,
    vp_balance: 10,
    earnings_zar: 0,
    streak_days: 1,
    referral_code: "V7K9P2",
    referred_by: null,
    violation_count: 0,
    is_banned: false,
    last_check_in_date: "2026-12-12",
    weekly_watched_ids: [],
    week_reset_date: futureDate(4),
    iq_credit: 0,
    claimed_referral_count: 0,
    created_at: now,
    updated_at: now,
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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users: denied on private collections, allowed on public catalog reads", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("listings").doc("listing_1").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      title: "Casio Calculator",
      description: "Clean scientific calculator",
      category: "Calculators & Stationery",
      grade: "Grade 10",
      priceCents: 18000,
      vpPrice: 0,
      condition: "Like New",
      status: "available",
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
    await db.collection("papers").doc("paper_1").set({
      title: "Grade 10 Maths Paper 1",
      subject: "Mathematics",
      grade: "Grade 10",
      year: 2025,
      term: "Final NSC",
      paperUrl: "https://example.com/paper.pdf",
      is_vip_only: false,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("notifications").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("bookmarks").where("userId", "==", ALICE_UID).get());
  await assertFails(unauthDb.collection("vip_payments").get());
  await assertFails(unauthDb.collection("reports").get());

  // Public filtered queries succeed, unfiltered private/published-gated list fails
  await assertSucceeds(unauthDb.collection("listings").get());
  await assertSucceeds(unauthDb.collection("papers").where("published", "==", true).get());
  await assertFails(unauthDb.collection("papers").get());
});

test("Onboarding: student profile + referral code batch works, admin escalation rejected", async () => {
  const aliceDb = studentContext(ALICE_UID).firestore();
  const aliceDoc = buildStudentDoc(ALICE_UID, { referral_code: "ALICE9" });

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(aliceDoc));
  await assertSucceeds(
    aliceDb.collection("referral_codes").doc("ALICE9").set({
      code: "ALICE9",
      ownerUid: ALICE_UID,
      claimCount: 0,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Reject self-promotion to admin/VIP on user create
  const bobDb = studentContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      buildStudentDoc(BOB_UID, {
        referral_code: "BOB123",
        role: "admin",
        is_vip: true,
      })
    )
  );

  // Reject tampered future created_at timestamp
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      buildStudentDoc(BOB_UID, {
        referral_code: "BOB123",
        created_at: new Date(Date.now() + 60000),
        updated_at: new Date(Date.now() + 60000),
      })
    )
  );
});

test("Voucher Redemption: atomic single-use voucher + founder trophy + settings/founders", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(buildStudentDoc(ALICE_UID));
    await db.collection("vouchers").doc("VENDYVIP30").set({
      code: "VENDYVIP30",
      days: 30,
      used: false,
      used_by: null,
      redeemed_by: null,
      used_at: null,
      created_by: ADMIN_UID,
      created_at: pastDate(10000),
    });
  });

  const aliceDb = studentContext(ALICE_UID).firestore();
  const batch = aliceDb.batch();
  batch.update(aliceDb.collection("vouchers").doc("VENDYVIP30"), {
    used: true,
    used_by: ALICE_UID,
    redeemed_by: ALICE_UID,
    used_at: pastDate(1000),
  });
  batch.set(aliceDb.collection("settings").doc("founders"), {
    count: 1,
    max_spots: 50,
    updated_at: pastDate(1000),
  });
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    is_vip: true,
    vip_expires_at: futureDate(30),
    is_founder: true,
    last_vip_voucher: "VENDYVIP30",
    updated_at: pastDate(1000),
  });
  await assertSucceeds(batch.commit());

  // Second redemption attempt must fail
  await assertFails(
    studentContext(BOB_UID).firestore().collection("vouchers").doc("VENDYVIP30").update({
      used: true,
      used_by: BOB_UID,
      redeemed_by: BOB_UID,
      used_at: pastDate(500),
    })
  );
});

test("Daily IQ Quiz Engine: owner creates/activates test, student with credit plays ranked & updates Grade Wars", async () => {
  const adminDb = adminContext().firestore();
  const testId = "iq_test_today";
  const dateKey = "2026-12-12";
  const weekKey = "2026-12-07";

  // Student cannot create IQ test
  await assertFails(
    studentContext(ALICE_UID).firestore().collection("iq_tests").doc(testId).set({
      title: "Fake Quiz",
      timeLimitSeconds: 90,
      questions: [
        { question: "What is 2 + 2?", options: ["3", "4", "5", "6"], correctIndex: 1 },
      ],
      grade: "Grade 10",
      vpReward: 25,
      active: true,
      activatedDate: dateKey,
      createdBy: ALICE_UID,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Owner Admin creates and activates quiz
  await assertSucceeds(
    adminDb.collection("iq_tests").doc(testId).set({
      title: "Grade 10 Cosmic Maths Sprint",
      timeLimitSeconds: 120,
      questions: [
        { question: "Solve 3x = 12", options: ["2", "3", "4", "6"], correctIndex: 2 },
        { question: "Derivative of x^2?", options: ["x", "2x", "x^2", "2"], correctIndex: 1 },
      ],
      grade: "Grade 10",
      vpReward: 25,
      active: true,
      activatedDate: dateKey,
      createdBy: ADMIN_UID,
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Seed Alice (0 credits) and Bob (1 iq_credit)
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(buildStudentDoc(ALICE_UID, { iq_credit: 0 }));
    await db.collection("users").doc(BOB_UID).set(
      buildStudentDoc(BOB_UID, { referral_code: "BOB777", iq_credit: 1 })
    );
  });

  // Alice without VIP or credit must fail ranked score submission
  const aliceDb = studentContext(ALICE_UID).firestore();
  const aliceScoreId = `${testId}_${dateKey}_${ALICE_UID}`;
  const aliceBatch = aliceDb.batch();
  aliceBatch.set(aliceDb.collection("iq_scores").doc(aliceScoreId), {
    testId,
    testTitle: "Grade 10 Cosmic Maths Sprint",
    userId: ALICE_UID,
    username: "Alice",
    grade: "Grade 10",
    isVip: false,
    isFounder: false,
    score: 2,
    totalQuestions: 2,
    completionTimeSeconds: 14.5,
    vpEarned: 25,
    dateKey,
    weekKey,
    battleChallenger: null,
    battleTargetScore: null,
    battleTargetTime: null,
    createdAt: pastDate(1000),
  });
  aliceBatch.update(aliceDb.collection("users").doc(ALICE_UID), {
    vp_balance: 35,
    iq_credit: 0,
    last_iq_score_id: aliceScoreId,
    updated_at: pastDate(1000),
  });
  await assertFails(aliceBatch.commit());

  // Bob with 1 iq_credit succeeds atomically (consumes 1 credit, earns +25 VP, updates Grade Wars)
  const bobDb = studentContext(BOB_UID).firestore();
  const bobScoreId = `${testId}_${dateKey}_${BOB_UID}`;
  const bobBatch = bobDb.batch();
  bobBatch.set(bobDb.collection("iq_scores").doc(bobScoreId), {
    testId,
    testTitle: "Grade 10 Cosmic Maths Sprint",
    userId: BOB_UID,
    username: "Bob Scholar",
    grade: "Grade 10",
    isVip: false,
    isFounder: false,
    score: 2,
    totalQuestions: 2,
    completionTimeSeconds: 18.2,
    vpEarned: 25,
    dateKey,
    weekKey,
    battleChallenger: "Thabo",
    battleTargetScore: 1,
    battleTargetTime: 25.0,
    createdAt: pastDate(1000),
  });
  bobBatch.update(bobDb.collection("users").doc(BOB_UID), {
    vp_balance: 35,
    iq_credit: 0,
    last_iq_score_id: bobScoreId,
    updated_at: pastDate(1000),
  });
  bobBatch.set(bobDb.collection("grade_wars").doc(weekKey), {
    weekKey,
    grade8Vp: 0,
    grade9Vp: 0,
    grade10Vp: 25,
    grade11Vp: 0,
    grade12Vp: 0,
    updatedAt: pastDate(1000),
  });
  await assertSucceeds(bobBatch.commit());

  // Public leaderboard query & Grade Wars get succeed; unfiltered grade_wars list rejected
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("iq_scores").where("weekKey", "==", weekKey).get());
  await assertSucceeds(unauthDb.collection("grade_wars").doc(weekKey).get());
  await assertFails(unauthDb.collection("grade_wars").get());
  await assertSucceeds(unauthDb.collection("iq_tests").where("active", "==", true).get());
  await assertFails(unauthDb.collection("iq_tests").get());
});

test("Marketplace: create listing, reserve by other student, bookmark, message, report & client query filters", async () => {
  const aliceDb = studentContext(ALICE_UID).firestore();
  const bobDb = studentContext(BOB_UID).firestore();
  const now = pastDate(2000);

  await assertSucceeds(
    aliceDb.collection("listings").doc("list_1").set({
      sellerId: ALICE_UID,
      sellerName: "Alice",
      sellerIsVip: false,
      title: "Grade 11 Physics Guide",
      description: "Clean CAPS exam prep notes",
      category: "Study Guides & Notes",
      grade: "Grade 11",
      priceCents: 9500,
      vpPrice: 0,
      condition: "Good",
      isUrgentFlashDeal: false,
      status: "available",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob reserves Alice's listing; Bob cannot overwrite listing title or delete Alice's listing
  await assertSucceeds(
    bobDb.collection("listings").doc("list_1").update({
      status: "reserved",
      reservedBy: BOB_UID,
      updatedAt: pastDate(500),
    })
  );
  await assertFails(
    bobDb.collection("listings").doc("list_1").update({
      title: "Hijacked Title",
      updatedAt: pastDate(400),
    })
  );
  await assertFails(bobDb.collection("listings").doc("list_1").delete());

  // Bookmarks: filtered query succeeds; unfiltered query rejected
  await assertSucceeds(
    bobDb.collection("bookmarks").doc("bm_1").set({
      userId: BOB_UID,
      listingId: "list_1",
      createdAt: pastDate(500),
    })
  );
  await assertSucceeds(bobDb.collection("bookmarks").where("userId", "==", BOB_UID).get());
  await assertFails(bobDb.collection("bookmarks").get());
  await assertFails(aliceDb.collection("bookmarks").where("userId", "==", BOB_UID).get());

  // Marketplace messages & seller contact + rating
  await assertSucceeds(
    bobDb.collection("marketplace_messages").doc("msg_1").set({
      contextType: "listing",
      contextId: "list_1",
      contextTitle: "Grade 11 Physics Guide",
      senderId: BOB_UID,
      senderName: "Bob",
      senderIsVip: false,
      recipientId: ALICE_UID,
      recipientName: "Alice",
      participants: [BOB_UID, ALICE_UID],
      text: "Can we meet by the library at break?",
      createdAt: pastDate(500),
    })
  );
  await assertSucceeds(
    bobDb.collection("marketplace_messages").where("participants", "array-contains", BOB_UID).get()
  );
  await assertFails(bobDb.collection("marketplace_messages").get());

  // Seller rating requires seller_contacts record
  await assertSucceeds(
    bobDb.collection("seller_contacts").doc(`${BOB_UID}_${ALICE_UID}`).set({
      buyerId: BOB_UID,
      sellerId: ALICE_UID,
      contextId: "list_1",
      updatedAt: pastDate(400),
    })
  );
  await assertSucceeds(
    bobDb.collection("seller_ratings").doc(`${BOB_UID}_${ALICE_UID}`).set({
      buyerId: BOB_UID,
      buyerName: "Bob",
      sellerId: ALICE_UID,
      rating: 5,
      comment: "Fast handover!",
      listingId: "list_1",
      createdAt: pastDate(300),
      updatedAt: pastDate(300),
    })
  );
});

test("Daily Spin & Video Completion: bounded VP rewards & cross-user subcollection isolation", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(buildStudentDoc(ALICE_UID));
    await db.collection("videos").doc("vid_1").set({
      title: "Quadratic Equations Masterclass",
      description: "Step by step",
      subject: "Mathematics",
      grade: "Grade 11",
      durationLabel: "14:20",
      videoUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
      is_vip_only: false,
      published: true,
      createdBy: ADMIN_UID,
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    });
  });

  const aliceDb = studentContext(ALICE_UID).firestore();
  // Daily Cosmic Spin
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      iq_credit: 1,
      vp_balance: 35,
      last_spin_date: "2026-12-12",
      updated_at: pastDate(1000),
    })
  );
  // Second spin on same calendar date rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      iq_credit: 2,
      vp_balance: 60,
      last_spin_date: "2026-12-12",
      updated_at: pastDate(500),
    })
  );

  // Atomic Video Completion (+10 VP student)
  const batch = aliceDb.batch();
  batch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("completed_videos").doc("vid_1"),
    {
      videoId: "vid_1",
      vpAwarded: 10,
      completedAt: pastDate(400),
    }
  );
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    vp_balance: 45,
    last_completed_video: "vid_1",
    updated_at: pastDate(400),
  });
  await assertSucceeds(batch.commit());

  // Bob cannot list Alice's completed_videos
  await assertFails(
    studentContext(BOB_UID)
      .firestore()
      .collection("users")
      .doc(ALICE_UID)
      .collection("completed_videos")
      .get()
  );
});

test("Referral Bonus Claim (Action 10), Daily Check-In (Action 2), & VIP Daily IQ (+50 VP)", async () => {
  const adminDb = adminContext().firestore();
  const testId = "iq_vip_test";
  const dateKey = "2026-12-12";
  const weekKey = "2026-12-07";

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(
      buildStudentDoc(ALICE_UID, {
        referral_code: "ALICE8",
        is_vip: true,
        vip_expires_at: futureDate(20),
        last_check_in_date: "2026-12-11",
      })
    );
    await db.collection("referral_codes").doc("ALICE8").set({
      code: "ALICE8",
      ownerUid: ALICE_UID,
      claimCount: 1,
      createdAt: pastDate(10000),
      updatedAt: pastDate(5000),
    });
    await db.collection("iq_tests").doc(testId).set({
      title: "VIP Speed Challenge",
      timeLimitSeconds: 60,
      questions: [
        { question: "Speed of light approx?", options: ["3e8 m/s", "3e6 m/s"], correctIndex: 0 },
      ],
      grade: "All Grades",
      vpReward: 25,
      active: true,
      activatedDate: dateKey,
      createdBy: ADMIN_UID,
      createdAt: pastDate(5000),
      updatedAt: pastDate(5000),
    });
  });

  const aliceDb = studentContext(ALICE_UID).firestore();

  // Action 2: Daily Check-In (+50 VP for VIP)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      streak_days: 2,
      vp_balance: 60,
      last_check_in_date: dateKey,
      updated_at: pastDate(2000),
    })
  );

  // Action 10: Claim Referral Bonus (+1 iq_credit, +30 VP)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      iq_credit: 1,
      vp_balance: 90,
      claimed_referral_count: 1,
      updated_at: pastDate(1500),
    })
  );

  // Action 9: VIP Daily IQ Ranked Submission (+50 VP, iq_credit preserved)
  const scoreId = `${testId}_${dateKey}_${ALICE_UID}`;
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("iq_scores").doc(scoreId), {
    testId,
    testTitle: "VIP Speed Challenge",
    userId: ALICE_UID,
    username: "Alice",
    grade: "Grade 10",
    isVip: true,
    isFounder: false,
    score: 1,
    totalQuestions: 1,
    completionTimeSeconds: 6.4,
    vpEarned: 50,
    dateKey,
    weekKey,
    battleChallenger: null,
    battleTargetScore: null,
    battleTargetTime: null,
    createdAt: pastDate(1000),
  });
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    vp_balance: 140,
    iq_credit: 1,
    last_iq_score_id: scoreId,
    updated_at: pastDate(1000),
  });
  await assertSucceeds(batch.commit());

  // Admin can manage ads, polls, and vouchers; students cannot
  await assertSucceeds(
    adminDb.collection("ads").doc("ad_1").set({
      title: "Winter Boot Camp",
      body: "Free Matric revision workshops",
      ctaLabel: "Join Now",
      targetUrl: "https://vendy.app/bootcamp",
      placement: "marketplace",
      active: true,
      createdBy: ADMIN_UID,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
  await assertFails(
    aliceDb.collection("ads").doc("ad_2").set({
      title: "Student Ad",
      body: "Unauthorized ad",
      ctaLabel: "Click",
      targetUrl: "https://vendy.app/nope",
      placement: "banner",
      active: true,
      createdBy: ALICE_UID,
      createdAt: pastDate(1000),
      updatedAt: pastDate(1000),
    })
  );
});
