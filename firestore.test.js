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

test("Unauthenticated user cannot read or write settings, conversations, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_1")
      .set({
        userId: ALICE_UID,
        title: "Test",
        lastMessagePreview: "Namaste",
        messageCount: 1,
        mood: "FRIENDLY",
        mode: "TEXT",
        createdAt: now,
        updatedAt: now,
      })
  );
});

test("Owner can create, update, and read own settings; cross-user denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      preferredName: "Alice ji",
      voiceSpeed: 1.0,
      voicePitch: 1.05,
      autoSpeakEnabled: true,
      onboardingCompleted: true,
      languageMode: "HINGLISH",
      avatarMode: "STYLIZED_3D",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed with immutable createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      voiceSpeed: 1.15,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      voiceSpeed: 1.0,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Cross-user read/write denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      preferredName: "Hijack",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can manage conversations and messages; rejects orphan message and immutable message edit", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  // List empty collection succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );

  // Orphan message without conversation fails
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("missing_conv")
      .collection("messages")
      .doc("msg_0")
      .set({
        userId: ALICE_UID,
        conversationId: "missing_conv",
        sender: "USER",
        text: "Hello",
        emotion: "FRIENDLY",
        inputMode: "TEXT",
        createdAt: now,
      })
  );

  // Create conversation
  const convRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("conversations")
    .doc("conv_1");
  await assertSucceeds(
    convRef.set({
      userId: ALICE_UID,
      title: "Namaste PRACCHII",
      lastMessagePreview: "Namaste! Aaj kaise madad kar sakti hoon?",
      messageCount: 1,
      mood: "FRIENDLY",
      mode: "TEXT",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject document with forbidden @DocumentId key `id`
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("conversations")
      .doc("conv_2")
      .set({
        id: "conv_2",
        userId: ALICE_UID,
        title: "Invalid",
        lastMessagePreview: "",
        messageCount: 0,
        mood: "FRIENDLY",
        mode: "TEXT",
        createdAt: now,
        updatedAt: now,
      })
  );

  // Create message under existing conversation
  const msgRef = convRef.collection("messages").doc("msg_1");
  await assertSucceeds(
    msgRef.set({
      userId: ALICE_UID,
      conversationId: "conv_1",
      sender: "USER",
      text: "Namaste Pracchii!",
      emotion: "HAPPY",
      inputMode: "TEXT",
      createdAt: now,
    })
  );

  // Messages are immutable on update
  await assertFails(msgRef.update({ text: "Tampered" }));

  // Bob cannot list or delete Alice's conversation or messages
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("conversations").get()
  );
  await assertFails(msgRef.delete());

  // Owner can delete own message and conversation
  await assertSucceeds(msgRef.delete());
  await assertSucceeds(convRef.delete());
});
