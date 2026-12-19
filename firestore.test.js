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
const ADMIN_UID = "admin_789";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function adminContext() {
  return testEnv.authenticatedContext(ADMIN_UID, {
    email: "ashukr579@gmail.com",
    email_verified: true,
  });
}

test("Unauthenticated user cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("matches").get());
  await assertFails(db.collection("news").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("app_settings").doc("global").get());
});

test("User profile creation enforces default role/points and prevents escalation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Kumar",
      email: "alice@example.com",
      virtualPoints: 1250,
      favouriteTeams: ["IND", "MCI"],
      favouriteSports: ["Cricket", "Football"],
      blocked: false,
      role: "user",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject self-assigned admin role
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Fake Admin",
      virtualPoints: 1250,
      blocked: false,
      role: "admin",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject arbitrary starting points
  const carolDb = testEnv.authenticatedContext("carol_111").firestore();
  await assertFails(
    carolDb.collection("users").doc("carol_111").set({
      userId: "carol_111",
      displayName: "Carol",
      virtualPoints: 99999,
      blocked: false,
      role: "user",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User profile isolates PII and allows owner partial updates without touching role", async () => {
  const now = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      virtualPoints: 1250,
      favouriteTeams: ["IND"],
      favouriteSports: ["Cricket"],
      blocked: false,
      role: "user",
      createdAt: now,
      updatedAt: now,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Cross-user read/list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Owner allowed profile update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Alice Pro",
      favouriteTeams: ["IND", "RMA"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner allowed virtualPoints spend (decrement)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      virtualPoints: 1150,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Owner cannot inflate virtualPoints or change role
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      virtualPoints: 5000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "admin",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Predictions subcollection is isolated per owner and bounded", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("predictions").doc("pred_1").set({
      userId: ALICE_UID,
      matchId: "ind_aus_1",
      matchLabel: "IND vs AUS",
      pickedTeam: "IND",
      pointsWagered: 100,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("predictions").get()
  );

  // Cross-user prediction read denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("predictions").get()
  );

  // Over-limit wager rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("predictions").doc("pred_2").set({
      userId: ALICE_UID,
      matchId: "ind_aus_1",
      matchLabel: "IND vs AUS",
      pickedTeam: "AUS",
      pointsWagered: 5000,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Admin email spoofing rejected; verified admin manages matches and logs", async () => {
  const spoofDb = testEnv.authenticatedContext("spoof_1", {
    email: "ashukr579@gmail.com",
    email_verified: false,
  }).firestore();
  const adminDb = adminContext().firestore();
  const userDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  const matchPayload = {
    tournament: "T20 World Cup",
    sport: "Cricket",
    teamAName: "India",
    teamAShort: "IND",
    teamAColor: 4279990710,
    teamAScore: "185/4",
    teamAInfo: "18.2 ov",
    teamBName: "Australia",
    teamBShort: "AUS",
    teamBColor: 4294951175,
    teamBScore: "Yet to bat",
    teamBInfo: "",
    status: "LIVE",
    statusNote: "India batting",
    dateLabel: "Today",
    timeLabel: "7:30 PM",
    countdown: "LIVE",
    venue: "Melbourne Cricket Ground",
    timer: "18.2 ov",
    recentBalls: ["1", "6", "4", "0", "1"],
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  };

  // Unverified spoof denied
  await assertFails(spoofDb.collection("matches").doc("m_1").set(matchPayload));
  // Regular user write denied
  await assertFails(userDb.collection("matches").doc("m_1").set({ ...matchPayload, createdBy: ALICE_UID }));

  // Verified admin succeeds
  await assertSucceeds(adminDb.collection("matches").doc("m_1").set(matchPayload));
  // Signed-in user can read matches
  await assertSucceeds(userDb.collection("matches").get());

  // Admin can update match score
  await assertSucceeds(
    adminDb.collection("matches").doc("m_1").update({
      teamAScore: "191/4",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin log write succeeds for admin, denied for regular user
  await assertSucceeds(
    adminDb.collection("admin_logs").doc("log_1").set({
      adminUid: ADMIN_UID,
      action: "CREATE_MATCH",
      target: "IND vs AUS",
      createdAt: now,
    })
  );
  await assertFails(
    userDb.collection("admin_logs").doc("log_2").set({
      adminUid: ALICE_UID,
      action: "HACK",
      target: "NONE",
      createdAt: now,
    })
  );
});
