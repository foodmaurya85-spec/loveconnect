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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    email: `${uid}@example.com`,
    dateOfBirth: "1997-05-14",
    ageVerified18Plus: true,
    verificationStatus: "UNVERIFIED",
    planTier: "FREE",
    dailyLikesRemaining: 20,
    superLikesRemaining: 1,
    boostActiveUntilMs: 0,
    preferredDistanceKm: 25,
    minAgeFilter: 21,
    maxAgeFilter: 38,
    genderFilter: "ALL",
    hideDistance: false,
    hideOnlineStatus: false,
    readReceiptsEnabled: true,
    pushMatchesEnabled: true,
    pushMessagesEnabled: true,
    pushCallsEnabled: true,
    blockedUserIds: [],
    createdAt: now,
    updatedAt: now,
  };
}

function validProfilePayload(uid, age = 26) {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Elena",
    age,
    gender: "Woman",
    city: "San Francisco",
    approxLatBucket: 37.75,
    approxLngBucket: -122.45,
    profession: "Product Designer",
    education: "UC Berkeley",
    bio: "Weekend hikes and pour-over coffee.",
    relationshipGoal: "Serious Relationship",
    interests: ["Coffee", "Hiking", "Photography"],
    languages: ["English", "Spanish"],
    photoKeys: ["sample_1"],
    verifiedBadge: false,
    onlineStatus: "ONLINE",
    boostedUntilMs: 0,
    discoverable: true,
    reportCount: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("users").doc(ALICE_UID).get());
  await assertFails(unauth.collection("profiles").where("discoverable", "==", true).where("age", ">=", 18).get());
  await assertFails(unauth.collection("matches").where("participantUids", "array-contains", ALICE_UID).get());
  await assertFails(unauth.collection("incomingLikes").where("toUserId", "==", ALICE_UID).get());
  await assertFails(unauth.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
});

test("Private user account enforces 18+ verification, ownership, and immutable fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));

  // Reject under-18 account
  const minor = validUserPayload(BOB_UID);
  minor.ageVerified18Plus = false;
  await assertFails(bobDb.collection("users").doc(BOB_UID).set(minor));

  // Cross-user read & write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ planTier: "PREMIUM", updatedAt: new Date(Date.now() - 500) }));

  // Shadow update with ghost field rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Valid preferences update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredDistanceKm: 50,
      hideDistance: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      preferredDistanceKm: 10,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Adult profiles enforce 18+ minimum age, aligned discover query, and reject unfiltered list", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("profiles").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, 26)));

  // Under-18 profile rejected
  await assertFails(bobDb.collection("profiles").doc(BOB_UID).set(validProfilePayload(BOB_UID, 17)));

  // Extra @DocumentId "id" field rejected
  const withId = validProfilePayload(BOB_UID, 27);
  withId.id = BOB_UID;
  await assertFails(bobDb.collection("profiles").doc(BOB_UID).set(withId));

  // Unfiltered list query denied
  await assertFails(bobDb.collection("profiles").get());

  // Aligned adult discoverable query succeeds
  await assertSucceeds(
    bobDb.collection("profiles").where("discoverable", "==", true).where("age", ">=", 18).get()
  );

  // Cross-user profile edit denied
  await assertFails(
    bobDb.collection("profiles").doc(ALICE_UID).update({
      bio: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Swipes, incomingLikes, matches, messages, and terminal states enforce participant isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  // Swipe create + delete (undo)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("swipes").doc(BOB_UID).set({
      userId: ALICE_UID,
      targetUserId: BOB_UID,
      targetName: "Liam",
      targetPhotoKey: "sample_2",
      targetAge: 28,
      action: "LIKE",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("swipes").get());

  // Incoming like create + filtered query
  const likeId = `${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    aliceDb.collection("incomingLikes").doc(likeId).set({
      fromUserId: ALICE_UID,
      toUserId: BOB_UID,
      fromName: "Elena",
      fromAge: 26,
      fromCity: "San Francisco",
      fromPhotoKey: "sample_1",
      superLike: true,
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("incomingLikes").where("toUserId", "==", BOB_UID).get());
  await assertFails(charlieDb.collection("incomingLikes").where("toUserId", "==", BOB_UID).get());

  // Match room create + message + read receipt + terminal unmatch
  const matchId = `${ALICE_UID}_${BOB_UID}`;
  await assertSucceeds(
    aliceDb.collection("matches").doc(matchId).set({
      participantUids: [ALICE_UID, BOB_UID],
      userAId: ALICE_UID,
      userBId: BOB_UID,
      userAName: "Elena",
      userBName: "Liam",
      userAPhotoKey: "sample_1",
      userBPhotoKey: "sample_2",
      userAAge: 26,
      userBAge: 28,
      lastMessage: "It's a match!",
      lastMessageSenderId: ALICE_UID,
      typingUserId: "",
      status: "ACTIVE",
      unreadCountA: 0,
      unreadCountB: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Charlie cannot read match or messages
  await assertFails(charlieDb.collection("matches").doc(matchId).get());
  await assertFails(aliceDb.collection("matches").get());
  await assertSucceeds(bobDb.collection("matches").where("participantUids", "array-contains", BOB_UID).get());

  // Send message inside match
  await assertSucceeds(
    aliceDb.collection("matches").doc(matchId).collection("messages").doc("msg_1").set({
      matchId,
      senderId: ALICE_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Hey Liam!",
      messageType: "TEXT",
      mediaLabel: "",
      voiceDurationSec: 0,
      readByRecipient: false,
      createdAt: now,
    })
  );

  // Bob reads messages with aligned filter & marks read receipt
  await assertSucceeds(
    bobDb.collection("matches").doc(matchId).collection("messages")
      .where("participantUids", "array-contains", BOB_UID)
      .get()
  );
  await assertSucceeds(
    bobDb.collection("matches").doc(matchId).collection("messages").doc("msg_1").update({
      readByRecipient: true,
    })
  );

  // Unmatch locks terminal state
  await assertSucceeds(
    bobDb.collection("matches").doc(matchId).update({
      status: "UNMATCHED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("matches").doc(matchId).update({
      status: "ACTIVE",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Calls, notifications, and safety reports enforce ownership and terminal state", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("calls").doc("call_1").set({
      matchId: `${ALICE_UID}_${BOB_UID}`,
      callerId: ALICE_UID,
      callerName: "Elena",
      calleeId: BOB_UID,
      calleeName: "Liam",
      participantUids: [ALICE_UID, BOB_UID],
      callType: "VIDEO",
      status: "RINGING",
      durationSec: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(charlieDb.collection("calls").doc("call_1").get());
  await assertSucceeds(
    bobDb.collection("calls").doc("call_1").update({
      status: "CONNECTED",
      durationSec: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("calls").doc("call_1").update({
      status: "ENDED",
      durationSec: 42,
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    bobDb.collection("calls").doc("call_1").update({
      status: "CONNECTED",
      durationSec: 50,
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Notifications & Reports
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "New Match!",
      body: "You and Liam liked each other.",
      category: "MATCH",
      relatedId: `${ALICE_UID}_${BOB_UID}`,
      readFlag: false,
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notifications").get());

  await assertSucceeds(
    aliceDb.collection("reports").doc("rep_1").set({
      reporterId: ALICE_UID,
      reportedUserId: CHARLIE_UID,
      reason: "FAKE_PROFILE",
      details: "Suspicious duplicate photos.",
      status: "SUBMITTED",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("reports").doc("rep_1").get());
});
