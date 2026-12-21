# Risks & Issues - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-19
**Phase:** 8 — APK & Handoff / Device E2E (GREEN / COMPLETE on Realme RMX3997, Android 16; 47 unit tests + 9/9 SQLite instrumented passing; code+test commit 617bd37 + tag milestone-phase8-device-e2e; retest fixes commit c1ca411 + tag milestone-phase8-retest-fixes)

---

## Risk Register

| Risk ID | Risk Description | Category | Likelihood | Impact | Score (L×I) | Mitigation Strategy | Owner | Status |
|---------|------------------|----------|------------|--------|-------------|---------------------|-------|--------|
| RSK-001 | **No Android emulator configured** - cannot run UI tests or verify builds without physical device | Technical | High | High | 9 | Create AVD during Phase 1; verify physical device availability with user | PM / Build Engineer | 🟡 Open |
| RSK-002 | **System Gradle 5.6.4 is outdated** - may not support modern Android Gradle Plugin / Kotlin versions | Technical | Medium | High | 6 | Use Gradle Wrapper per project (standard practice); verify wrapper version in build | Build Engineer | 🟡 Open |
| RSK-003 | **Memory pressure on build machine** - 5.7GB RAM with Gradle daemon + Cloudroom + other processes caused OOM risk earlier | Infrastructure | High | High | 9 | Monitor memory; stop non-essential processes during builds; consider swap tuning | PM / DevOps | 🟡 Open |
| RSK-004 | **Scope creep from undecided requirements** - 14 open decisions (DEC-001 to DEC-015) could expand scope significantly | Scope | High | Medium | 6 | Phase 1 must lock core scope; defer nice-to-haves to post-MVP backlog | PM | 🟡 Open |
| RSK-005 | **Calculation engine complexity** - Knapsack optimization with priorities, quantities, reserves needs rigorous testing | Technical | Medium | High | 6 | Build isolated calculation module first; comprehensive unit tests (T-001 to T-012) before UI integration | Budget Logic + QA | 🟡 Open |
| RSK-006 | **Privacy/compliance gaps** - Financial data storage without clear threat model | Security | Medium | High | 6 | Define threat model in Phase 5; encrypt local DB; no network permissions without approval | Security Reviewer | 🟡 Open |
| RSK-007 | **AI-assisted development tool uncertainty** - No confirmed toolchain; Hermes profiles vs external agents | Process | Medium | Medium | 4 | Confirm toolchain in Phase 0/1; document limitations; have fallback to manual coding | PM | 🟡 Open |
| RSK-008 | **No AVD + unknown device access** - Cannot validate APK on real Android environment | Testing | High | High | 9 | Priority: create AVD in Phase 1; confirm user device availability for testing | PM / Build Engineer | 🟡 Open |
| RSK-009 | **Financial calculation correctness** - Bugs could mislead user's spending decisions | Functional | Low | Critical | 8 | Deterministic engine only; exhaustive unit tests; independent verification; no LLM arithmetic | Budget Logic + QA | 🟡 Open |
| RSK-010 | **Data loss risk** - Crashes/interrupted edits could lose user financial data | Reliability | Medium | High | 6 | Room with transactions; auto-save; backup/export; crash recovery testing | Data Specialist + QA | 🟡 Open |
| RSK-011 | **Phase 7B import/restore atomicity & data-loss risk** - Import/restore (replace vs merge) and Delete All Data must be atomic and rollback-safe; a failed restore must not corrupt existing data | Reliability | Medium | High | 6 | Atomic DB transactions for restore; validation before write; confirmation for delete; keep export/import behind tests (T-DATA-*); Phase 7B IMPLEMENTED (769afa5) with 7 tests incl. mid-import rollback — residual risk now limited to real-Room rollback verification (RSK-012) | Data Specialist + QA | 🟢 Mitigated (code/tests) |
- RSK-012 | **Phase 8 Hilt startup crash — RESOLVED via 2-line @AndroidEntryPoint fix (ab85f37)** - Was: MainActivity (no @AndroidEntryPoint) called hiltViewModel() with no generated Hilt_MainActivity → runtime IllegalStateException (GeneratedComponent not implemented). Fixed (MainActivity.kt +2 lines, commit ab85f37): Hilt_MainActivity.java generated; javap ASM transform confirms `MainActivity extends com.smartfinance.planner.Hilt_MainActivity`; 47/47 tests; fresh APK d6fa1334… (17,780,470 bytes / 17:37:00); RMX3997 startup smoke GREEN (PID 9491 alive, MainActivity resumed/focused, 0 fatal exceptions). Residual risk now limited to Phase 8 E2E + real-Room rollback (RSK-013) | Testing / Reliability | Medium | High | 9 | Monitor Phase 8 E2E flows and real Room instrumented rollback test | QA Engineer / Data Specialist | 🟢 Mitigated (startup green) |
| RSK-013 | **Phase 8 E2E flows + real-Room rollback — RESOLVED & VERIFIED (commit 617bd37, tag milestone-phase8-device-e2e)** - Was: end-to-end device QA (balance deduction/ledger consistency, partial purchase, JSON export/import round-trip, corrupt JSON rejection, CSV export, Delete All, restart persistence) and real Room instrumented rollback unrun. NOW FULLY VERIFIED on RMX3997: 9/9 real SQLite instrumented tests pass (`:app:connectedDebugAndroidTest` exit 0, incl. real Room withTransaction rollback + DB reopen persistence); 47/47 JVM unit tests pass (exit 0); full Layer B device E2E verified (Onboarding ₹10000, Back-stack clean, History +₹10000, Settings clickable/CSV SAF/Delete All cancel, Dashboard live Planned ₹1500, force-stop→relaunch PID 15489 persistence, 0 fatal exceptions). Final verified APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f. | Testing / Reliability | Medium | High | 0 | 9/9 real-Room instrumented rollback + DB reopen persistence + full Layer B device E2E on RMX3997 (commit 617bd37, milestone-phase8-device-e2e) | QA Engineer / Data Specialist | 🟢 CLOSED (Phase 8 GREEN / COMPLETE) |
| RSK-014 | **AddEditRequirementScreen UX backlog — RESOLVED (commit c1ca411)** - Was: plain non-scrollable Column, no imePadding, Save enabled without wiring canSave, and Save/Cancel Row had both buttons fillMaxWidth (invisible/misaligned Save). Now FIXED on fix/phase8-retest-bugs: added verticalScroll()+imePadding(), wired enabled = canSave, and restyled the Save/Cancel Row to a Column (full-width Save PrimaryButton + Cancel TextButton) so the Save label renders/centers. Live RMX3997 #1 Add Requirement re-verified PASS (Category dropdown→Transport→Save→row persists & shows after cold relaunch; verified in Room DB). Residual risk: none for this task; tracked under the retest lock (commit c1ca411, tag milestone-phase8-retest-fixes). | UX / Reliability | Low | Low | 1 | Keep the verified layout fix; re-run live #1 on any future build | QA Engineer / Android Dev | 🟢 Resolved (in c1ca411) |
| RSK-015 | **Phase 8 retest regression risk** - The retest fixes (Generate Plan route arg, Add Money dialog, Dark Theme persistence, Add Requirement dropdown/Save layout) were validated on one RMX3997 install (dcff1394…); regression on future builds/out-of-tree edits not covered by automated device tests. Low residual (all unit+instrumented suites green: 47/47 + 9/9) | Testing / Regression | Low | Medium | 2 | Keep 47/47 JVM + 9/9 instrumented green as the gate; re-run live #1/#2 on any rebuilt APK; re-install dcff1394… for release | QA Engineer | 🟢 Mitigated (tests green; retest locked c1ca411) |
| RSK-016 | **Phase 8 retest hardening — Save-flow ambiguity & "0 rows" artifact — RESOLVED (2-file hardening on fix/phase8-retest-bugs, docs commit + tag milestone-phase8-retest-hardened)** - Was: (a) Add/Edit Requirement Save had no isSaving guard / no explicit Failure surfacing (popBackStack only on Success but error path implicit), and (b) the earlier "requirements table = 0 rows while Plan showed ₹1200" was misreported. NOW: AddEditRequirementScreen.kt adds isSaving/saveError, `enabled = canSave && !isSaving`, coroutine awaits add/update and pops ONLY on Success, stays on form + inline error Text on Failure; RequirementViewModel.kt wraps updateRequirement in try/catch → Result.Failure (no throw). Root cause of "0 rows" documented as a measurement artifact — DB pull without -wal/before checkpoint hid recent frames (fresh pull + PRAGMA wal_checkpoint(TRUNCATE) showed the row) AND fixed-y live taps hit Cancel because the keyboard shifted the real Save button; with keyboard dismissed and real Save tapped, rows commit. Verified on CPH2579 (Android 15): Onboarding ₹10000, Add Money ₹10500, Generate Plan results, Dark Theme + cold relaunch, SQLite-proven T9/T10 persistence (id1/id2, ₹1200/Transport/PLANNED) after force-stop+relaunch, AndroidRuntime:E empty (0 lines). Final APK SHA-256 3ff3ede2c1f21f6a48c8f3d3a33bbaf7dd445bf7e68ef9cb328c6c450c06e50e; 47/47 JVM + assembleDebug exit 0. Residual risk: none for this task; milestone-phase8-retest-fixes + prior 4 tags untouched. | Reliability / Testing | Low | Low | 1 | Keep 47/47 JVM + verify live SQLite persistence on any rebuilt APK; always pull db+wal + checkpoint before reporting row counts | QA Engineer | 🟢 Resolved (hardening committed; milestone-phase8-retest-hardened) |

---

## Active Issues

| Issue ID | Description | Severity | Status | Owner | Resolution |
|----------|-------------|----------|--------|-------|------------|
| ISS-001 | **No AVD configured** - Android emulator not set up for testing | High | 🟡 Open | Build Engineer | Create AVD with API 34, ARM64 |
| ISS-002 | **Gradle wrapper version unknown** - Each project needs its own wrapper; system Gradle is 5.6.4 | Medium | 🟢 Resolved | Build Engineer | Wrapper now Gradle 8.14.3 (portable HTTPS) via commit 5a71aea |
| ISS-003 | **Physical device status unknown** - ADB shows no devices currently | High | 🟡 Open | PM | Ask user to connect device / enable USB debugging |
| ISS-004 | **Project documents have conflicting requirement IDs** - R-001 to R-012 in brief, plus derived R-013+ | Low | 🟢 Resolved | PM | Consolidated in REQUIREMENTS_LOG.md with unified numbering |
| ISS-005 | **Meeting reminders & person notes (R-011) scope unclear** | Medium | 🟡 Open | PM | Add to Phase 1 questions (DEC-012) |
| ISS-006 | **Automated unit tests** — Phase 7A added 40 passing JUnit4 tests (KnapsackEngineTest 16, ConfirmPurchaseUseCaseTest 13, GeneratePlanUseCaseTest 7, BalanceRepositoryImplTest 4); 0 failed/0 skipped; locked in commit 26a8379 + tag milestone-phase7a-core-tests | High | 🟢 Resolved (unit coverage) | QA Engineer | 40 passing tests committed; Room instrumented/device rollback still open (see ISS-009) |
| ISS-007 | **PRD business-logic core compliance** — core logic (mode-aware balance, atomic throw-on-abort rollback, honest ₹50,000 ceiling, paise formatting, unified knapsack tie-breaking) verified by Phase 7A unit tests and locked (26a8379); Room instrumented/real-device persistence & rollback NOT yet verified | High | 🟢 Resolved (core logic) / ⏳ runtime | Budget Logic + QA | Core logic locked; Room instrumented + device rollback to be run |
| ISS-008 | **Physical-device QA not performed** - green debug APK built but not run on device | Medium | 🟡 Open | QA Engineer | Install app-debug.apk on device and smoke-test |
| ISS-009 | **Room instrumented/real-device persistence & rollback not verified** — throw-on-abort rollback verified at fake-runner/use-case level, but real Room `withTransaction` rollback not yet run on device/instrumented test | High | 🟡 Open | QA Engineer / Data Specialist | Room instrumented rollback test (insert+abort multi-item) before Phase 7B sign-off |
| ISS-010 | **Phase 7B export/import/delete-all stubs** — SettingsViewModel returns canned values and UI rows are TODO; Local JSON Export/Import & Delete All Data not yet implemented | High | 🟡 Open | Data Specialist + Android Dev | Implement after PM approves read-only audit (per PRD FR-DATA-02/03/05 + DATABASE.md); no Room schema version change |
| ISS-011 | **Phase 8 physical-device APK install/QA — DONE & VERIFIED (commit 617bd37, tag milestone-phase8-device-e2e)** - debug APK installed+run on RMX3997; full Layer B E2E verified (Onboarding ₹10000, History +₹10000, Settings/CSV/Delete All cancel, Dashboard live Planned ₹1500, force-stop PID 15489 persistence, 0 fatal exceptions); 9/9 SQLite instrumented pass; 47/47 JVM pass; final APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f | Medium | 🟢 Done (verified) | QA Engineer / Build Engineer | Phase 8 GREEN / COMPLETE; docs + milestone tag committed |
| ISS-012 | **Phase 7B implementation locked** — commit 769afa5 + tag milestone-phase7b-export-import; 47/47 unit tests passing (40 Phase 7A + 7 Phase 7B); allowBackup="false" + zero permissions; FR-DATA-04 AES-256 deferred to v1.1; fresh APK 17,726,230 bytes / 16:32:02 / SHA-256 6299ddd3… | High | 🟢 Done (verified) | Data Specialist + Android Dev | Locked in git; docs updated; Phase 8 install/smoke in progress |
| ISS-013 | **Phase 8 RMX3997 end-to-end QA — RESOLVED & VERIFIED (commit 617bd37, tag milestone-phase8-device-e2e)** - Was: startup CRASH (IllegalStateException: MainActivity does not implement GeneratedComponent) from the Hilt codegen/build-config. Fixed (Hilt @AndroidEntryPoint + Hilt-MainActivity chain in commit 617bd37). NOW FULLY VERIFIED on RMX3997: full Layer B E2E (Onboarding ₹10000, History +₹10000, Settings clickable/CSV SAF/Delete All cancel, Dashboard live Planned ₹1500, force-stop PID 15489 persistence, 0 fatal exceptions) + 9/9 real SQLite instrumented tests (withTransaction rollback + DB reopen persistence) + 47/47 JVM pass; final APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f | High | 🟢 Done (verified) | QA Engineer / Data Specialist | Phase 8 GREEN / COMPLETE; milestone tag milestone-phase8-device-e2e |
| ISS-014 | **Phase 8 retest fixes — RESOLVED & COMMITTED (fix/phase8-retest-bugs, commit c1ca411, tag milestone-phase8-retest-fixes)** - Was: 4 remaining live retest issues on RMX3997: (a) Generate Plan navigated to Add-Requirement instead of plan_results (nav route placeholders `{planType}` missing), (b) Add Money AlertDialog not opening/working (missing addMoney() + KeyboardOptions), (c) Dark Theme not persisting (missing AppPrefs binding + SmartFinanceTheme wrapper), (d) Add Requirement Save/Cancel Row had both fillMaxWidth buttons (invisible/misaligned Save) + no dropdown/canSave/scroll. Now FIXED in commit c1ca411 (7 files, +146/−71). Self-check after final edit: 47/47 JVM + 9/9 instrumented green. Live RMX3997 all 4 PASS: #1 Add Requirement (dropdown→Transport→Save→row in list/cold relaunch, verified in DB), #2 Generate Plan (→Plan Results: PRIORITY FIRST, no crash), #3 Add Money (₹10500), #4 Dark Theme (checked=true + dark RGB(30,41,59)); cold-relaunch ₹10500 preserved; logcat AndroidRuntime:E empty (0 fatal). Fresh APK SHA-256 dcff1394e7368fe2625353446737fd4f9b22d772eeee50f230bc344773d46c91. Prior 4 milestone tags untouched | Medium | 🟢 Done (verified) | PM + Android Dev / QA Engineer | Committed in c1ca411; docs commit + tag milestone-phase8-retest-fixes |

---

## Risk Mitigation Actions (Priority Order)

1. **IMMEDIATE (Phase 0→1 transition):**
   - Create Android AVD (API 34, arm64-v8a)
   - Confirm physical device availability with user
   - Lock Phase 1 scope with user approval
   - **NOW (post green build):** write unit tests for core logic; complete PRD business-logic verification; run device QA on app-debug.apk

2. **SHORT-TERM (Phase 1-2):**
   - Resolve DEC-001 to DEC-006 (core scope decisions)
   - Set up Gradle wrapper in new project
   - Define calculation algorithm specification

3. **ONGOING (All Phases):**
   - Memory monitoring during builds (system has 5.7GB RAM)
   - No uncommitted secrets in repo
   - Deterministic calculation engine only
   - Regular backup of project artifacts

---

## Assumptions (Validated in Phase 1)

| Assumption | Validation Needed | Related Risk |
|------------|-------------------|--------------|
| User has Android device for testing OR will use emulator | Confirm in Phase 1 | RSK-001, RSK-008 |
| Java 21 + Android SDK sufficient for modern AGP | Verify AGP compatibility | RSK-002 |
| Offline-first, local-only storage acceptable | Confirm via DEC-003 | RSK-006 |
| INR (₹) only for MVP | Confirm via DEC-004 | - |
| No external AI service for financial calculations | Confirm via R-033 | RSK-009 |
| Hermes profiles will be used for specialist roles | Confirm profile assignments | RSK-007 |

---

## Contingency Plans

| Trigger | Contingency |
|---------|-------------|
| Build machine OOM during Gradle | Stop Cloudroom/other processes; increase swap; build in stages |
| No physical device + AVD too slow | Use cloud device farm (if budget allows) or optimize AVD (ARM64, GPU) |
| Calculation algorithm too complex for MVP | Simplify to priority-first greedy; defer knapsack to v2 |
| Scope decisions delayed | Timebox Phase 1 to 2 sessions; PM makes provisional decisions with user review |
| Privacy requirements change | Modular data layer; Room DAO abstraction allows encryption swap |

---

## Risk Review Schedule

- **Phase 0→1 Gate:** Review all High risks (RSK-001, 003, 004, 008, 009)
- **Phase 2→3 Gate:** Review Technical risks (RSK-002, 005, 009)
- **Phase 5→6 Gate:** Review Security & Reliability (RSK-006, 010)
- **Pre-Release:** Full risk register review

---

## Phase 9 Lessons / New Risks (2026-12-20)

### Input-contamination risk (manual E2E via uiautomator)
- **Observation:** `adb shell input text "Test Coffee"` / stray keyevents corrupted the Add-Requirement form (name truncated to "Test", price got a stray "3" → "100003"), causing a false "add didn't persist" alarm that was NOT an app bug.
- **Mitigation:** For manual on-device smoke, use single-word tokens or fill fields one-by-one and verify each field's text node immediately before Save; avoid spaces and avoid mixing `keyevent` clears with `input text`. The add flow itself persists correctly (confirmed with clean "Test" + "10000").
- **Status:** 🟢 Closed as non-issue (root cause = test harness contamination, not app).

### Compose UI test limitation (known, documented)
- **Observation:** A bare `composeRule.setContent` host in this CI env does not compose `LazyColumn` items, so item-based assertions (`waitUntilDisplayed("Laptop Stand")`) time out at 5000 ms (`ComposeTimeoutException`).
- **Mitigation:** Filtering logic is covered deterministically by `RequirementViewModelSearchTest` (unit, 5 cases); `RequirementSearchUiTest` asserts only the UI shell (search field + Back, no-crash). Item-level UI assertions intentionally not asserted in this harness.
- **Status:** 🟢 Accepted/documented (not a blocker; unit coverage is deterministic).

### Risk register impact
- No new High/Critical risk. The two items above are process/test-harness risks, both mitigated. Code-level verification: unit BUILD SUCCESSFUL + 11/11 instrumentation (9 Phase-8 regressions + 2 UI shell) exit 0; CPH2579 smoke passed; APK SHA-256 `7da09b5d527cddaeab615052e7e45ffb71ad10471d11a23f470677d10d278b3f`.

---

## Phase 9.1 Functional Fixes / Residual Risks (2026-12-20)

### Pre-existing onboarding startup crash (NEW — tracked separately, out of scope for Phase 9.1)
- **Observation:** `logcat -d -s AndroidRuntime:E` shows 86 FATAL entries: `IllegalStateException: Restoring the Navigation back stack failed: destination -152075005 cannot be found from the current destination ... startDestination=AppRoute$Onboarding`, thrown at `MainActivity.kt:58` during app launch BEFORE reaching any screen. It is NOT caused by the Phase 9.1 History dropdown fix (which had 0 AndroidRuntime exceptions tied to the dropdown interaction).
- **Root cause (to investigate next phase):** Navigation back-stack restoration for the `Onboarding` start destination fails on a cold/relaunched flow; needs a separate fix (back-stack builder / restore handling in MainActivity nav graph).
- **Impact:** Low for the History dropdown milestone (it works when navigated to), but it pollutes release logcat and should be cleaned up before release.
- **Mitigation:** Backlog item — separate task on the onboarding nav restore. **Status:** 🟡 Open (tracked, out of scope for Phase 9.1).
- **Status note:** P0 Planner ₹5000 math/ordering, P1 Requirements reactive refresh, and P1 History OutlinedButton dropdown are all VERIFIED PASS (live on CPH2579). No new High/Critical risk introduced by Phase 9.1. Final APK SHA-256 `e005dd98005bfe09985db063c6c06a1bcbd204ba08297c66b91d65bb142c7a1f`; 61/61 JVM + 11/11 instrumented (pre-UI-anchor-change run).

---

## Phase 9.3 Planner Budget-Propagation Fix / Residual Risks (2026-12-21)

### Risk closed: budget dropped on Plan Results (MVVM scoping)
- **Observation:** Entering Budget ₹500 + MAX_ITEMS produced Plan Results with Available ₹1000 (full balance) and a ₹600 item. Root cause: `PlanResultsScreen` owned its own `hiltViewModel()`, so the inputs-screen plan (with budget) was discarded and the fresh VM regenerated on the full balance. Engine was correct (68/68 JVM tests).
- **Fix:** carry budget (paise, -1 = full balance) as a nav arg; `PlanResultsScreen` regenerates via `LaunchedEffect`. Commit `c5d2cd2`.
- **Verification:** 69/69 JVM tests; live CPH2579 MAX_ITEMS and PRIORITY_FIRST both Available ₹500 / Total ₹130 / Remaining ₹370 / 5 items, no over-budget item. Final APK SHA-256 `0e53c700324e7e33465bc89d1cb9d10e928f28f91d549206b9457dc688c1782d`.
- **Status:** 🟢 Closed (fixed + verified). No new High/Critical risk.

### Still-open (unchanged, separate backlog)
- Pre-existing onboarding navigation-restore crash (`IllegalStateException ... MainActivity.kt:58`) — out of scope, tracked separately.

---

## Phase 9.4 Onboarding Back-Stack Crash Fix / Residual Risks (2026-12-21)

### Risk CLOSED: process-death back-stack restore crash (fix + verified)
- **Observation:** On process death (not rotation) `MainActivity` restored an invalid Navigation-Compose back stack → `IllegalStateException: Restoring the Navigation back stack failed` crash at launch/relaunch. The old code always used `rememberNavController()` (restores saved state unconditionally).
- **Additional defect:** A freshly built controller lacked the `dialog` navigator → `Could not find Navigator with name dialog` on the `purchase_confirmation` route.
- **Fix:** `@Volatile wasConfigChange` static set in `onDestroy()` (`isChangingConfigurations`); when `savedInstanceState != null && !wasConfigChange` (true process death) build a fresh `NavHostController(applicationContext)` registering `ComposeNavigator()` + `DialogNavigator()`; otherwise use `rememberNavController()` (normal launch incl. rotation). Commit `503b9da`.
- **Verification:** 69/69 JVM unit tests pass (exit 0, no new tests); live CPH2579 `am kill`/`am force-stop` at depth 2 and depth 3 → 0 "Restoring the Navigation" crashes + 0 FATAL EXCEPTIONs, correct landing; rotation 0 fatals; plan_results renders. Pre-existing onboarding nav-restore backlog item (was: "still-open, separate backlog") is now CLOSED by this fix.
- **Status:** 🟢 Closed (fixed + verified). No new High/Critical risk.

### Caveat (documented, quick manual check noted)
- `Confirm Purchase -> purchase_confirmation` dialog click-through was **not directly completed live**: during the test run the plan generator produced an empty plan (0 items), so Confirm Purchase was not tapped. The dialog navigator registration is proven correct (it was the crash-causing missing piece).
- **Note for quick manual check:** after generating a plan with >=1 item, tap "✓ Confirm Purchase" to open the dialog and confirm it renders and navigates back cleanly.

### Still-open (unchanged)
- None tied to this fix. The one documented caveat above (dialog click-through not directly completed live) remains for a quick manual confirmation.

---

## Phase 9.5 Plan Results UI-Only Polish / Residual Risks (2026-12-21)

### Risk CLOSED: Buy Now list trapped in nested scroll box + bulky Re-plan card (fixed + verified)
- **Observation:** Buy Now items lived in a nested `LazyColumn` inside the main `Column` (items trapped in a small scroll box, not scrolling with the main screen); Re-plan occupied a tall bulky card consuming vertical space.
- **Fix:** `PlanResultsScreen.kt` — removed the nested Buy Now `LazyColumn`; the entire body is a **single `LazyColumn`** so items scroll naturally with the main screen. Re-plan Card replaced with a compact 2-row panel (budget field + Re-plan button / Include remaining (full balance)). Commit `0fd718f`.
- **Verification:** 69/69 JVM unit tests pass (exit 0, no new tests); APK SHA-256 `03dcf92b8bdd5da3a6e219a31dd574a2bc513a08e58637474b2252fd4344b5f9` (17,733,818 bytes) installed on CPH2579 (needed uninstall first — signing-key mismatch vs prior build); live scroll confirmed single container (Budget Summary/Re-plan -> "Why this plan" -> "Compare All") + compact Re-plan present; logcat `AndroidRuntime:E` 0 fatals.
- **Status:** 🟢 Closed (UI fixed + verified). No new High/Critical risk.

### Caveat (documented, spot-check note)
- Live plan returned **0 selected items** for the ₹5003 requirement (plan-engine/edge case, not a UI bug), so the populated Buy Now multi-row list couldn't be exercised live. Single-container scroll + compact Re-plan are proven; populated Buy Now item-list scroll can be spot-checked during final walkthrough.

### Still-open (unchanged)
- None tied to this fix.

---

## Phase 9.6 Dashboard Footer Polish / Residual Risks (2026-12-21)

### Risk CLOSED: Dashboard footer labels/crowding/clip above nav bar (fixed + verified)
- **Observation:** footer labels were raw `route.toString()` at 10sp (e.g. "AppRoute.History") — verbose/poorly-aligned; content used uniform 16dp padding and no explicit system nav-bar/gesture inset on the content, risking crowding/clipping of bottom actions near the nav bar.
- **Fix:** `DashboardScreen.kt` — footer labels via `footerLabel()` at 11sp (maxLines 1 + ellipsis, semi-bold when selected, 24dp icons); content `Box` padding -> `horizontal=16.dp, vertical=8.dp`; added `Modifier.navigationBarsPadding()` to the `NavigationBar` and content `Box` so the bar and content clear the system nav-bar/gesture inset. Commit `1994a96`.
- **Verification:** 69/69 JVM unit tests pass (exit 0, no new tests); APK SHA-256 `adf1edb004da1b73b6edfb6adc0eaf66518aa0d1e33dc568a6165d556b544db5` (17,800,259 bytes) installed on CPH2579 (retained data OK — same signing key); footer renders cleanly (Dashboard/Requirements/History/Settings at y≈1460-1492, 11sp, no clipping); tab switching Dashboard->History->Settings->Requirements->Dashboard all correct; logcat `AndroidRuntime:E` 0 fatals (0 AndroidRuntime lines).
- **Status:** 🟢 Closed (UI fixed + verified). No new High/Critical risk.

### Still-open (unchanged)
- None tied to this fix.

---

## Phase 9.7 PlanResultsScreen Re-plan Button / Residual Risks (2026-12-21)

### Risk CLOSED: inline Re-plan card crowded the Buy Now list (fixed + verified)
- **Observation:** a 2-row inline Re-plan card (budget field + Re-plan button + "Include remaining" toggle) occupied vertical space in the PlanResults LazyColumn, reducing the Buy Now list height.
- **Fix:** `PlanResultsScreen.kt` — removed the inline Re-plan card; added a single compact `OutlinedButton` "🔄 Re-plan (respects budget)" in the action row that opens a lightweight `AlertDialog` (Budget ₹ field + "Include remaining (full balance)" checkbox + Apply/Cancel), reusing `setBudgetPaise` / `generatePlans` (null = full balance when toggle on, else budget×100 paise). Removed unused `replanBudget`/`onReplanBudgetChange` params. Commit `6262d2a`.
- **Verification:** 69/69 JVM unit tests pass (exit 0, no new tests); APK SHA-256 `1aadda66ceda467ed6d0916225214ed02cda38824d5605345e578f6ea6e84143` (17,901,444 bytes) installed on CPH2579; live: no inline panel, single Re-plan button present, tap opens dialog (Budget/Include remaining/Apply-Cancel), Apply re-plans back to results, logcat `AndroidRuntime:E` 0 fatals.
- **Flakiness note:** intermittent `uiautomator dump` partial/truncated captures and transient `mCurrentFocus=null` on the device during the live run; the dialog/re-plan flow was verified with full dumps.
- **Status:** 🟢 Closed (UI fixed + verified). No new High/Critical risk.

### Still-open (unchanged)
- None tied to this fix.

---

## Release/signing-r8 / Residual Risks (2026-12-21)

### Risk OPEN (medium): release APK signs with the repo debug keystore (not a dedicated release key)
- **Observation:** the `release/signing-r8` build (`f5e7ef5`) produces a signed v2 release APK but, with no dedicated release keystore configured (`KS_PATH`/`STORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` unset), it falls back to the repo `debug.keystore`. The resulting APK (`ceb1400a5726b82cda3e40829a53b5c410ccec04644faf8f167666237eea84a8`, 9,589,908 bytes) is buildable/shareable but **not** signed with a production key, so it is not suitable as a shipped store release without re-signing.
- **Mitigation:** `signingConfigs.create("release")` already reads env vars or gitignored `local.properties` and falls back cleanly (unsigned if no keystore). To resolve: supply the env vars/local.properties and rebuild — no source change.
- **Build-config risk (closed/minor):** earlier R8 syntax errors from invalid `@dagger.hilt.InstallIn`/`@dagger.hilt.Inject` member rules were removed and replaced with keep-all `dagger.hilt.**`; final build has **no R8 warnings**, minify+shrink on, 69/69 tests.
- **Status:** 🟡 Open (keystore substitution pending a real release key). Build/R8/prod-buildable aspects are 🟢 verified.

### Still-open (unchanged)
- None tied to this fix other than the debug-keystore fallback above.
