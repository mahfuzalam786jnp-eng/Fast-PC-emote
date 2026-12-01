const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_UID = "admin_user_001";
const ADMIN_EMAIL = "mahfuzalam786jnp@gmail.com";
const PLAYER_UID = "player_alice_123";
const OTHER_UID = "player_bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validEmotePayload(createdBy, now = new Date(Date.now() - 2000)) {
  return {
    name: "Booyah Crown",
    description: "Championship tactical victory salute.",
    category: "Victory",
    rarity: "LEGENDARY",
    previewUrl: "",
    thumbnailUrl: "",
    previewMediaType: "stage",
    stagePreset: "victory_pro",
    durationSec: 6,
    popularFlag: true,
    trendingFlag: true,
    newFlag: false,
    featuredFlag: true,
    archived: false,
    visibility: "public",
    createdBy,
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

test("Unauthenticated user: denied read/write across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("emotes").where("visibility", "==", "public").get());
  await assertFails(unauthDb.collection("categories").where("active", "==", true).get());
  await assertFails(unauthDb.collection("app_config").doc("links").get());
  await assertFails(
    unauthDb.collection("emotes").doc("emote_1").set(validEmotePayload(ADMIN_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(PLAYER_UID).collection("favorites").get()
  );
});

test("Email spoofing: unverified admin email cannot write emotes or config", async () => {
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", {
      email: ADMIN_EMAIL,
      email_verified: false,
    })
    .firestore();

  await assertFails(
    spoofedAdminDb.collection("emotes").doc("emote_spoof").set(validEmotePayload("spoof_uid"))
  );
  await assertFails(
    spoofedAdminDb.collection("app_config").doc("links").set({
      telegramUrl: "https://t.me/spoof",
      youtubeUrl: "https://youtube.com/@spoof",
      updatedBy: "spoof_uid",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Authorized admin: can create, update, and delete emotes, categories, and app_config", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    adminDb.collection("emotes").doc("booyah_crown").set(validEmotePayload(ADMIN_UID, now))
  );

  await assertSucceeds(
    adminDb.collection("emotes").doc("booyah_crown").update({
      trendingFlag: false,
      rarity: "EPIC",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    adminDb.collection("emotes").doc("booyah_crown").update({
      ghostField: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    adminDb.collection("emotes").doc("booyah_future").set(
      validEmotePayload(ADMIN_UID, new Date(Date.now() + 60000))
    )
  );

  // Categories CRUD
  await assertSucceeds(
    adminDb.collection("categories").doc("esports_pro").set({
      name: "Esports Pro",
      slug: "esports_pro",
      active: true,
      sortOrder: 11,
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  // App config links update
  await assertSucceeds(
    adminDb.collection("app_config").doc("links").set({
      telegramUrl: "https://t.me/fastemote_support",
      youtubeUrl: "https://youtube.com/@fastemote",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(adminDb.collection("emotes").doc("booyah_crown").delete());
});

test("Standard player: can read filtered public emotes/categories/links but cannot write admin collections", async () => {
  const adminDb = testEnv
    .authenticatedContext(ADMIN_UID, {
      email: ADMIN_EMAIL,
      email_verified: true,
    })
    .firestore();
  const now = new Date(Date.now() - 5000);
  await adminDb.collection("emotes").doc("emote_pub").set(validEmotePayload(ADMIN_UID, now));
  await adminDb.collection("categories").doc("cat_dance").set({
    name: "Dance",
    slug: "dance",
    active: true,
    sortOrder: 1,
    createdBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  });
  await adminDb.collection("app_config").doc("links").set({
    telegramUrl: "[ADD YOUR TELEGRAM SUPPORT LINK HERE]",
    youtubeUrl: "[ADD YOUR YOUTUBE CHANNEL LINK HERE]",
    updatedBy: ADMIN_UID,
    createdAt: now,
    updatedAt: now,
  });

  const aliceDb = testEnv
    .authenticatedContext(PLAYER_UID, { email: "alice@example.com", email_verified: true })
    .firestore();

  // Filtered queries matching Kotlin repository succeed
  await assertSucceeds(aliceDb.collection("emotes").where("visibility", "==", "public").get());
  await assertSucceeds(aliceDb.collection("categories").where("active", "==", true).get());
  await assertSucceeds(aliceDb.collection("app_config").doc("links").get());

  // Unfiltered list queries fail
  await assertFails(aliceDb.collection("emotes").get());
  await assertFails(aliceDb.collection("categories").get());
  await assertFails(aliceDb.collection("app_config").get());

  // Admin writes denied to regular user
  await assertFails(
    aliceDb.collection("emotes").doc("hacked").set(validEmotePayload(PLAYER_UID, now))
  );
  await assertFails(
    aliceDb.collection("app_config").doc("links").update({
      telegramUrl: "https://evil.example",
      updatedBy: PLAYER_UID,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    aliceDb.collection("admins").doc(PLAYER_UID).set({
      active: true,
      email: "alice@example.com",
      grantedBy: PLAYER_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("User favorites & recently_viewed: owner CRUD succeeds, cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(PLAYER_UID).firestore();
  const bobDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_UID).set({
      userId: PLAYER_UID,
      displayName: "Alice",
      email: "alice@example.com",
      photoUrl: "",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_UID).collection("favorites").doc("booyah_crown").set({
      emoteId: "booyah_crown",
      emoteName: "Booyah Crown",
      rarity: "LEGENDARY",
      category: "Victory",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_UID).collection("recently_viewed").doc("booyah_crown").set({
      emoteId: "booyah_crown",
      emoteName: "Booyah Crown",
      rarity: "LEGENDARY",
      category: "Victory",
      viewCount: 1,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_UID).collection("recently_viewed").doc("booyah_crown").update({
      viewCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(PLAYER_UID).collection("favorites").get()
  );

  // Cross-user isolation
  await assertFails(bobDb.collection("users").doc(PLAYER_UID).get());
  await assertFails(bobDb.collection("users").doc(PLAYER_UID).collection("favorites").get());
  await assertFails(
    bobDb.collection("users").doc(PLAYER_UID).collection("favorites").doc("booyah_crown").delete()
  );

  // Reject @DocumentId 'id' field leakage
  await assertFails(
    aliceDb.collection("users").doc(PLAYER_UID).collection("favorites").doc("bad_id").set({
      id: "bad_id",
      emoteId: "bad_id",
      emoteName: "Bad",
      rarity: "RARE",
      category: "Dance",
      createdAt: now,
      updatedAt: now,
    })
  );
});
