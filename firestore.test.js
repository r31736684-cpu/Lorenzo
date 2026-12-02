const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_manager_1";
const BOB_UID = "bob_manager_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function buildValidCareerPayload(userId, nowDate) {
  return {
    userId,
    clubName: "Atlético Horizonte",
    clubShortName: "AHZ",
    city: "Valencia",
    stadiumName: "Estadio Horizonte",
    primaryColorHex: 0xff10e878,
    secondaryColorHex: 0xffffd166,
    crestShape: "SHIELD",
    crestIcon: "STAR",
    countryId: "es",
    countryName: "España",
    leagueId: "es_2",
    leagueName: "Segunda División",
    divisionTier: 2,
    seasonNumber: 1,
    currentMatchday: 1,
    totalMatchdays: 18,
    budget: 4500000,
    weeklyWages: 120000,
    sponsorName: "Banco Atlántico",
    sponsorWeeklyIncome: 140000,
    boardConfidence: 75,
    squadMorale: 78,
    fanSupport: 70,
    stadiumLevel: 2,
    trainingLevel: 1,
    academyLevel: 1,
    formation: "4-3-3",
    mentality: "BALANCED",
    passingStyle: "MIXED",
    trainingFocus: "FITNESS",
    lastMatchSummary: "Club fundado y listo para debutar en la jornada 1.",
    squad: [
      {
        playerId: "p1",
        name: "Carlos Vega",
        position: "GK",
        age: 25,
        number: 1,
        ovr: 72,
        potential: 78,
        energy: 100,
        morale: 80,
        form: 7,
        wage: 12000,
        marketValue: 850000,
        goals: 0,
        assists: 0,
        matchesPlayed: 0,
        yellowCards: 0,
        injuredDays: 0,
        contractYears: 3,
        starter: true,
        forSale: false,
      },
    ],
    standings: [
      {
        teamId: "user_club",
        teamName: "Atlético Horizonte",
        shortName: "AHZ",
        primaryColorHex: 0xff10e878,
        secondaryColorHex: 0xffffd166,
        userClub: true,
        strength: 72,
        played: 0,
        won: 0,
        drawn: 0,
        lost: 0,
        goalsFor: 0,
        goalsAgainst: 0,
        points: 0,
      },
      {
        teamId: "rival_1",
        teamName: "Real Zaragoza",
        shortName: "ZAR",
        primaryColorHex: 0xff2563eb,
        secondaryColorHex: 0xffffffff,
        userClub: false,
        strength: 73,
        played: 0,
        won: 0,
        drawn: 0,
        lost: 0,
        goalsFor: 0,
        goalsAgainst: 0,
        points: 0,
      },
    ],
    fixtures: [
      {
        matchday: 1,
        homeTeamId: "user_club",
        homeTeamName: "Atlético Horizonte",
        awayTeamId: "rival_1",
        awayTeamName: "Real Zaragoza",
        homeGoals: 0,
        awayGoals: 0,
        played: false,
      },
      {
        matchday: 2,
        homeTeamId: "rival_1",
        homeTeamName: "Real Zaragoza",
        awayTeamId: "user_club",
        awayTeamName: "Atlético Horizonte",
        homeGoals: 0,
        awayGoals: 0,
        played: false,
      },
    ],
    marketPlayers: [],
    alerts: [],
    transactions: [],
    createdAt: nowDate,
    updatedAt: nowDate,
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

test("Unauthenticated user cannot list, read, or create careers", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_1")
      .set(buildValidCareerPayload(ALICE_UID, now))
  );
});

test("Authenticated owner can create, list, partial-update, and delete career", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const careerRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("careers")
    .doc("career_1");

  // List empty subcollection works cleanly
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );

  // Create succeeds with valid Kotlin-aligned payload (no @DocumentId `id` field)
  await assertSucceeds(careerRef.set(buildValidCareerPayload(ALICE_UID, created)));

  // List populated subcollection works
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("careers").get()
  );

  // Partial update preserving createdAt and userId succeeds
  await assertSucceeds(
    careerRef.update({
      budget: 4900000,
      currentMatchday: 2,
      formation: "4-4-2",
      mentality: "ATTACKING",
      lastMatchSummary: "Victoria 2-1 frente a Real Zaragoza",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Delete succeeds
  await assertSucceeds(careerRef.delete());
});

test("Rejects cross-user reads/writes, @DocumentId id injection, immutable field tampering, and invalid fields", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("careers")
      .doc("bob_career")
      .set(buildValidCareerPayload(BOB_UID, created));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDocRef = aliceDb
    .collection("users")
    .doc(BOB_UID)
    .collection("careers")
    .doc("bob_career");

  // Cross-user access denied
  await assertFails(bobDocRef.get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("careers").get()
  );
  await assertFails(
    bobDocRef.update({ budget: 9999999, updatedAt: new Date(Date.now() - 500) })
  );

  // Injecting @DocumentId `id` field on create is rejected
  const badWithId = {
    ...buildValidCareerPayload(ALICE_UID, created),
    id: "career_bad",
  };
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_bad")
      .set(badWithId)
  );

  // Ghost field is rejected
  const badWithGhost = {
    ...buildValidCareerPayload(ALICE_UID, created),
    isAdmin: true,
  };
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_ghost")
      .set(badWithGhost)
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("careers")
      .doc("career_future")
      .set(buildValidCareerPayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Valid create followed by immutable createdAt tamper rejected
  const aliceDoc = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("careers")
    .doc("career_immutable");
  await assertSucceeds(aliceDoc.set(buildValidCareerPayload(ALICE_UID, created)));
  await assertFails(
    aliceDoc.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );
  // Invalid formation rejected
  await assertFails(
    aliceDoc.update({
      formation: "1-1-8",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
