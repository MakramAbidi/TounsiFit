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

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function ts() {
  return new Date(Date.now() - 2000);
}

function validProfile(uid) {
  return {
    userId: uid,
    displayName: "Amira Ben Ali",
    heightCm: 168,
    weightKg: 64.5,
    age: 26,
    calorieGoal: 2100,
    waterGoalMl: 2500,
    stepGoal: 10000,
    xp: 120,
    streakDays: 3,
    reminderIntervalHours: 2,
    notificationsEnabled: true,
    createdAt: ts(),
    updatedAt: ts(),
  };
}

function validMealLog(uid) {
  return {
    userId: uid,
    dateKey: "2026-11-12",
    mealType: "LUNCH",
    name: "Thon à l'huile",
    brand: "Sicam",
    barcode: "6194000100123",
    servingGrams: 100,
    calories: 180,
    proteinG: 22,
    carbsG: 0,
    fatsG: 10,
    source: "BARCODE",
    createdAt: ts(),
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

test("Unauthenticated user cannot read or write profiles, meals, or leaderboard", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("mealLogs").get());
  await assertFails(unauthDb.collection("leaderboard").where("isPublic", "==", true).get());
  await assertFails(unauthDb.collection("customProducts").where("isPublic", "==", true).get());
});

test("Owner can create and update their own profile, but cannot inject ghost fields or impersonate", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID)));

  // Shadow update with ghost field must fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      calorieGoal: 2300,
      isAdmin: true,
      updatedAt: ts(),
    })
  );

  // Valid update succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      calorieGoal: 2300,
      updatedAt: ts(),
    })
  );

  // Cross-user read/write fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).set(validProfile(BOB_UID)));
});

test("User can log meals and dailyStats in their own subcollections, cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mealLogs").doc("meal_1").set(validMealLog(ALICE_UID))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("mealLogs").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("dailyStats").doc("2026-11-12").set({
      userId: ALICE_UID,
      dateKey: "2026-11-12",
      waterMl: 1500,
      steps: 4200,
      caloriesIn: 180,
      proteinG: 22,
      carbsG: 0,
      fatsG: 10,
      updatedAt: ts(),
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("mealLogs").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("dailyStats").doc("2026-11-12").get()
  );
});

test("Leaderboard requires isPublic filter and prevents cross-user tampering", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("leaderboard").doc(ALICE_UID).set({
      userId: ALICE_UID,
      isPublic: true,
      displayName: "Amira",
      level: 3,
      xp: 340,
      streakDays: 4,
      updatedAt: ts(),
    })
  );

  // Unfiltered list must fail (rules are not filters)
  await assertFails(aliceDb.collection("leaderboard").get());

  // Filtered query with isPublic == true succeeds
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("leaderboard").where("isPublic", "==", true).get());
  await assertFails(
    bobDb.collection("leaderboard").doc(ALICE_UID).update({ xp: 999999, updatedAt: ts() })
  );
});

test("CustomProducts enforces creator ownership and public query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("customProducts").doc("prod_1").set({
      createdBy: ALICE_UID,
      isPublic: true,
      barcode: "6194000100123",
      name: "Harissa Arbi",
      brand: "Cap Bon",
      caloriesPer100g: 75,
      proteinPer100g: 3,
      carbsPer100g: 12,
      fatsPer100g: 1,
      createdAt: ts(),
      updatedAt: ts(),
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(bobDb.collection("customProducts").where("isPublic", "==", true).get());
  await assertFails(bobDb.collection("customProducts").doc("prod_1").delete());
});
