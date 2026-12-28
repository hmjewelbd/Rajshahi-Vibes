const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "super_admin_uid";
const ADMIN_EMAIL = "hmjewelbd@gmail.com";
const USER_UID = "regular_user_uid";
const OTHER_UID = "other_user_uid";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("content_overrides").get());
  await assertFails(db.collection("users").doc(USER_UID).get());
  await assertFails(db.collection("submissions").get());
  await assertFails(db.collection("app_settings").doc("global").get());
});

test("Spoofed unverified admin email is denied", async () => {
  const spoofDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    spoofDb.collection("content_overrides").doc("padma_garden").set({
      itemType: "PLACE",
      visible: false,
      isCustom: false,
      updatedByUid: "spoof_uid",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    spoofDb.collection("app_settings").doc("global").set({
      showSampleBanner: false,
      showSponsored: false,
      updatedByUid: "spoof_uid",
      updatedAt: now,
    })
  );
});

test("Verified Super Admin can create, modify, hide, show, and delete content_overrides", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    adminDb.collection("content_overrides").doc("padma_garden").set({
      itemType: "PLACE",
      visible: false,
      isCustom: false,
      titleBn: "পদ্মা গার্ডেন আপডেট",
      titleEn: "Padma Garden Updated",
      updatedByUid: ADMIN_UID,
      createdAt: created,
      updatedAt: updated,
    })
  );

  // Admin can list all overrides including hidden
  await assertSucceeds(adminDb.collection("content_overrides").get());

  // Admin can toggle visible back to true with partial update
  await assertSucceeds(
    adminDb.collection("content_overrides").doc("padma_garden").update({
      visible: true,
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Admin rejects future tampered timestamp
  await assertFails(
    adminDb.collection("content_overrides").doc("padma_garden").update({
      visible: false,
      updatedByUid: ADMIN_UID,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Admin can delete override to restore default
  await assertSucceeds(
    adminDb.collection("content_overrides").doc("padma_garden").delete()
  );
});

test("Regular user can only list visible content_overrides and cannot write them", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    const now = new Date(Date.now() - 5000);
    await db.collection("content_overrides").doc("visible_item").set({
      itemType: "PLACE",
      visible: true,
      isCustom: false,
      titleEn: "Shown Item",
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("content_overrides").doc("hidden_item").set({
      itemType: "PLACE",
      visible: false,
      isCustom: false,
      titleEn: "Hidden Item",
      updatedByUid: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    });
  });

  const userDb = testEnv
    .authenticatedContext(USER_UID, {
      email: "visitor@example.com",
      email_verified: true,
    })
    .firestore();

  // Matches client query: .whereEqualTo("visible", true)
  await assertSucceeds(
    userDb.collection("content_overrides").where("visible", "==", true).get()
  );
  // Unfiltered list must fail
  await assertFails(userDb.collection("content_overrides").get());
  // Hidden doc get must fail
  await assertFails(userDb.collection("content_overrides").doc("hidden_item").get());
  // Write must fail
  await assertFails(
    userDb.collection("content_overrides").doc("visible_item").update({
      visible: false,
      updatedByUid: USER_UID,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("User profile and reviews enforce strict owner isolation; Super Admin can moderate", async () => {
  const userDb = testEnv
    .authenticatedContext(USER_UID, { email: "u1@example.com", email_verified: true })
    .firestore();
  const otherDb = testEnv
    .authenticatedContext(OTHER_UID, { email: "u2@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(
    userDb.collection("users").doc(USER_UID).set({
      userId: USER_UID,
      displayName: "Tariq",
      language: "BN",
      themeMode: "DARK",
      notificationsEnabled: true,
      favoritePlaceIds: ["padma_garden"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Other user cannot read or overwrite profile
  await assertFails(otherDb.collection("users").doc(USER_UID).get());
  await assertFails(
    otherDb.collection("users").doc(USER_UID).update({
      themeMode: "LIGHT",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Review create and shadow-field rejection
  await assertSucceeds(
    userDb.collection("users").doc(USER_UID).collection("reviews").doc("rev1").set({
      userId: USER_UID,
      placeId: "padma_garden",
      authorName: "Tariq",
      rating: 5,
      comment: "Great sunset!",
      hidden: false,
      createdAt: now,
      updatedAt: now,
    })
  );
  // Owner cannot self-hide review or inject ghost fields
  await assertFails(
    userDb.collection("users").doc(USER_UID).collection("reviews").doc("rev1").update({
      hidden: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Super Admin can hide/moderate review
  await assertSucceeds(
    adminDb.collection("users").doc(USER_UID).collection("reviews").doc("rev1").update({
      hidden: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Submissions allow owner create/read with PENDING status and Super Admin moderation", async () => {
  const userDb = testEnv
    .authenticatedContext(USER_UID, { email: "owner@example.com", email_verified: true })
    .firestore();
  const otherDb = testEnv
    .authenticatedContext(OTHER_UID, { email: "other@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 2000);

  // Cannot self-approve
  await assertFails(
    userDb.collection("submissions").doc("sub_bad").set({
      ownerUid: USER_UID,
      submissionType: "BUSINESS",
      name: "Fake Approval",
      categoryId: "cafe",
      area: "Kazla",
      status: "APPROVED",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userDb.collection("submissions").doc("sub_1").set({
      ownerUid: USER_UID,
      submissionType: "BUSINESS",
      name: "Padma Tea Bar",
      categoryId: "cafe",
      area: "Padma Riverfront",
      phone: "01700000000",
      description: "Evening tea and snacks",
      status: "PENDING",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userDb.collection("submissions").where("ownerUid", "==", USER_UID).get()
  );
  await assertFails(userDb.collection("submissions").get());
  await assertFails(otherDb.collection("submissions").doc("sub_1").get());

  await assertSucceeds(adminDb.collection("submissions").get());
  await assertSucceeds(
    adminDb.collection("submissions").doc("sub_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Global app_settings writable only by verified Super Admin", async () => {
  const userDb = testEnv
    .authenticatedContext(USER_UID, { email: "u@example.com", email_verified: true })
    .firestore();
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    userDb.collection("app_settings").doc("global").set({
      showSampleBanner: false,
      showSponsored: false,
      updatedByUid: USER_UID,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    adminDb.collection("app_settings").doc("global").set({
      showSampleBanner: true,
      showSponsored: true,
      announcementBn: "রাজশাহী ভাইবসে স্বাগতম",
      announcementEn: "Welcome to Rajshahi Vibes",
      updatedByUid: ADMIN_UID,
      updatedAt: now,
    })
  );
  await assertSucceeds(userDb.collection("app_settings").doc("global").get());
  await assertFails(userDb.collection("app_settings").get());
});
