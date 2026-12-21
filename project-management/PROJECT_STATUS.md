# Project Status - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner Android App
**Phase:** 8 — APK & Handoff / Device E2E (GREEN / COMPLETE on Realme RMX3997, Android 16; Phase 8 retest-hardening verified on CPH2579, Android 15)
**Status:** 🟢 **PHASE 8 GREEN / COMPLETE** — code + 9 SQLite instrumented tests committed, full Layer B device E2E verified on RMX3997, milestone `milestone-phase8-device-e2e` locked; Phase 8 retest-hardening (2-file save-flow) verified on CPH2579, milestone `milestone-phase8-retest-hardened`
**Last Updated:** 2026-12-20
**Project Manager:** Hermes PM Profile

---

## Phase Progress

| Phase | Name | Status | Completion |
|-------|------|--------|------------|
| 0 | Environment & Profile Audit | ✅ Done | 100% |
| 1 | Requirements Discovery | ✅ Done | 100% (doc complete) |
| 2 | Product Definition (PRD) | 🟡 Ready for Review | 100% (doc complete) |
| 3 | Calculation Design | 🟢 Implemented (core logic verified) | 100% (KnapsackEngine verified) |
| 4 | UI/UX Design | 🔵 In Progress (build exists) | ~50% (compiles/renders not device-verified) |
| 5 | Architecture | 🟢 Implemented (code compiles) | ~80% (not formally reviewed) |
| 6 | MVP Implementation | 🟢 Green build (compile+assemble) | Build ✅ / Runtime ⏳ |
| 7 | QA & Hardening | 🟢 Unit tests DONE (47 passing: 40 Phase 7A + 7 Phase 7B) · Room/device ⏳ | ~75% |
| 8 | APK & Handoff / Device E2E | ✅ GREEN / COMPLETE (verified on Realme RMX3997) | 100% (code + 9 SQLite tests + Layer B device E2E verified) |

> Phase 7A core logic fixes are COMMITTED and locked (commit `26a8379`, tag `milestone-phase7a-core-tests`) on `fix/phase7a-core-logic-tests` (40 passing). Phase 7B is COMMITTED and locked (commit `769afa5`, tag `milestone-phase7b-export-import`) on `fix/phase7b-export-import` (47 passing: 40 + 7). **Phase 8 is now COMMITTED, TAGGED (`milestone-phase8-device-e2e`) and FULLY VERIFIED** on branch `test/phase8-device-e2e` (commit `617bd37`): 9 SQLite instrumented tests (9/9) + full Layer B device E2E on RMX3997 (Onboarding ₹10000, History +₹10000, Settings clickable/CSV SAF/Delete All cancel, Dashboard live Planned ₹1500, force-stop persistence PID 15489, 0 fatal exceptions). Fresh verified APK SHA-256 `2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f`.

---

## Verified Build Evidence (2026-12-19, branch fix/debug-build)

- ✅ `:app:kspDebugKotlin` — success
- ✅ `:app:compileDebugKotlin` — **exit 0, 0 errors** (`BUILD SUCCESSFUL`)
- ✅ `:app:assembleDebug` — **exit 0** (`BUILD SUCCESSFUL`)
- ✅ Artifact: `app/build/outputs/apk/debug/app-debug.apk`
  - Size: **17,635,455 bytes (~17M)**
  - Timestamp: **2026-12-19 12:47:12 +0530 (IST)**
- Git: commits `00e4830` (fix: final UI + OnboardingViewModel compile errors) and `5a71aea` (chore: portable HTTPS wrapper); tag `milestone-green-debug-apk`; working tree clean.

### Toolchain (retained cleanly — no downgrade)
- AGP **8.5.2**, Kotlin **2.0.20**, KSP **2.0.20-1.0.25**, Hilt **2.52**, Room **2.6.1**, Gradle **8.14.3**, OpenJDK **21** (JVM target 17).

### Git Lock
- `fix/phase7b-export-import` — `769afa5` "feat: Phase 7B local JSON/CSV export, atomic JSON import (Replace/Merge), Delete All, SAF UI, and 7 unit tests" (15 files, +1187/−15) + lightweight tag `milestone-phase7b-export-import`; clean status.
- `fix/phase7a-core-logic-tests` — `26a8379` + tag `milestone-phase7a-core-tests`; clean.
- `fix/debug-build` — `00e4830` + `5a71aea`; tag `milestone-green-debug-apk`; clean.
- Toolchain (unchanged): AGP 8.5.2, Kotlin 2.0.20, KSP 2.0.20-1.0.25, Hilt 2.52, Room 2.6.1, Gradle 8.14.3, OpenJDK 21.

---

## Verified Phase 7B Local Export/Import & Delete All (2026-12-19, branch fix/phase7b-export-import)

- ✅ **47 JUnit4 unit tests passing (0 failed, 0 skipped): 40 Phase 7A + 7 Phase 7B**
  - BackupExportImportTest: 7 (lossless REPLACE round-trip, MERGE remapping links/selectedItemIds, MERGE balance insert-or-preserve, 4 zero-write invalid inputs, mid-import atomic rollback, RFC-4180 CSV w/ integer INR, Delete All empties all 4 atomically)
  - BalanceRepositoryImplTest: 4 · KnapsackEngineTest: 16 · ConfirmPurchaseUseCaseTest: 13 · GeneratePlanUseCaseTest: 7
- ✅ **Git lock:** commit `769afa5` "feat: Phase 7B local JSON/CSV export, atomic JSON import (Replace/Merge), Delete All, SAF UI, and 7 unit tests" (15 files) + lightweight tag `milestone-phase7b-export-import`; clean status.
- ✅ **Implemented (FR-DATA-02/03/05, FR-DATA-01):**
  - Versioned JSON backup (v1) + atomic REPLACE (clear plan_results→transactions→requirements→balance, reinsert with original IDs) and MERGE (requirements id=0 + old→new ID map, transactions remapped linkedRequirementId, plan_results remapped inside selectedItemIds JSON, balance insert-only-if-absent), all in ONE `TransactionRunner.inTransaction` with throw-on-abort rollback; validation before any write (0 writes on failure).
  - RFC-4180 Requirements + Transactions CSV export (comma/quote/CR-LF escaping, exact integer INR paise, ISO-8601 UTC `yyyy-MM-dd'T'HH:mm:ss'Z'`).
  - Atomic Delete All Data (one transaction, clears 4 tables, balance left absent, first_launch untouched).
  - Android SAF (`CreateDocument`/`OpenDocument`) with all I/O on `Dispatchers.IO`, UTF-8 explicit, best-effort partial-file cleanup on failure, false-success prevented.
  - `android:allowBackup="false"` (line 7) and **zero** `<uses-permission>`.
  - **FR-DATA-04 (AES-256 password encryption) DEFERRED to v1.1** — not implemented in Phase 7B.
- ✅ **Verified fresh debug APK (with Hilt startup fix):** `app/build/outputs/apk/debug/app-debug.apk`
  - Size: **17,780,470 bytes (~17M)**
  - Timestamp: **2026-12-19 17:37:00 +0530 (IST)**
  - SHA-256: **d6fa13343514dc7c1ae03d27381d0c26aefc9f25e92b7c3ec9378188e382fa59**
  - (Prior pre-fix APK: 17,726,230 bytes / 16:32:02 / SHA-256 6299ddd33b00f1526a13f300f2953dee24cadd08271dea5c16b2b485e952927d — crashed at startup, superseded.)

### Phase 8 Hilt Startup Fix — VERIFIED (2026-12-19, branch fix/phase8-hilt-entrypoint, commit ab85f37)

- ✅ **Root cause resolved:** `MainActivity.kt` was a plain `ComponentActivity` with no `@AndroidEntryPoint` while calling `hiltViewModel()`. The Hilt plugin generated `Hilt_MainApplication` but not `Hilt_MainActivity`, and the ASM transform left MainActivity as `extends androidx.activity.ComponentActivity` → runtime `IllegalStateException ... does not implement GeneratedComponent/GeneratedComponentManager`.
- ✅ **Fix:** 2-line change in `app/src/main/java/com/smartfinance/planner/MainActivity.kt` (commit `ab85f37`): added `import dagger.hilt.android.AndroidEntryPoint` and `@AndroidEntryPoint` above `class MainActivity : ComponentActivity()`.
- ✅ **Hilt codegen verified:** `app/build/generated/ksp/debug/java/com/smartfinance/planner/Hilt_MainActivity.java` generated.
- ✅ **ASM bytecode verified:** `javap -classpath app/build/intermediates/classes/debug/transformDebugClassesWithAsm/dirs com.smartfinance.planner.MainActivity` → `extends com.smartfinance.planner.Hilt_MainActivity`.
- ✅ **Unit tests:** `:app:testDebugUnitTest` exit 0 — **47/47 passed (0 failed, 0 skipped)**.
- ✅ **Build:** `:app:assembleDebug` exit 0 — fresh APK 17,780,470 bytes / 17:37:00 / SHA-256 d6fa13343514dc7c1ae03d27381d0c26aefc9f25e92b7c3ec9378188e382fa59.
- ✅ **RMX3997 (192.168.1.15:5555) startup smoke — GREEN:** `adb install -r` Success; process alive PID **9491**; `ResumedActivity`/`mFocusedApp` = `com.smartfinance.planner/.MainActivity`; `logcat -d -s AndroidRuntime:E` shows **0 fatal exceptions**.

### Verified Phase 8 GREEN E2E — Realme RMX3997 (2026-12-19, branch test/phase8-device-e2e, commit `617bd37`)

- ✅ **Code + instrumented test commit:** `617bd37` "fix: Phase 8 E2E fixes (routes, first_launch, LEDGER opening balance, Settings clickable/CSV, Dashboard collectors) and 9 SQLite instrumented tests" — 10 files (8 modified `app/src/main/` + `di/PreferencesModule.kt` + `androidTest/.../Phase8DeviceE2ETest.kt`), +573/−22.
- ✅ **47/47 JVM unit tests PASS** — `:app:testDebugUnitTest` exit 0 (0 failed, 0 skipped).
- ✅ **9/9 Layer A real SQLite instrumented tests PASS** — `:app:connectedDebugAndroidTest` exit 0, `<testsuite ... tests="9" failures="0" errors="0" skipped="0">` (real Room withTransaction rollback + DB reopen persistence).
- ✅ **Defects resolved:**
  - Navigation route mismatches (7 sites + `popUpTo` inclusive) — AppRoute.kt / nav fixes.
  - Bug B2 — first_launch persistence via `AppPrefs` + `PreferencesModule.kt` (`SharedPreferences` binding); onboarding writes `KEY_FIRST_Launch=false` atomically after success.
  - Bug B3 — atomic LEDGER opening-balance INCOME transaction in `OnboardingViewModel.completeOnboarding()` (`setBalance` + `addTransaction(INCOME "Opening Balance")` in one `inTransaction`).
  - Bug B4a/B4b — `SettingsActionRow` `.clickable` before `.padding(16.dp)`; `exportTransactionsCsv()` wired to the "Transactions CSV" dialog button.
  - DashboardViewModel — two INDEPENDENT live collectors in `init` (`observeBalance` + `observeActive`) and a safe one-shot `refresh()` (no duplicate collectors); live Planned total updates.
- ✅ **Layer B live RMX3997 (verified):**
  - Onboarding → Dashboard ₹10000 (direct, not Onboarding loop); Back-stack clean; History shows Opening Balance / +₹10000.
  - Settings: Export JSON / Export CSV / Import JSON / Delete All all clickable=true; Export CSV dialog shows both CSV options; Transactions CSV opens SAF save picker cleanly (cancel OK); Delete All cancel keeps data.
  - Dashboard live: Planned total **₹1500** (Groceries requirement loaded via the new collector — previously stuck ₹0).
  - Force-stop (`am force-stop`) → relaunch: PID **15489** alive, Dashboard opens direct, ₹10000 + ₹1500 persisted.
  - `logcat -d -s AndroidRuntime:E` → **0 fatal exceptions** for `com.smartfinance.planner`.
- ✅ **Final verified APK SHA-256:** `2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f` (fresh debug APK, supersedes d6fa1334…).
- ✅ **Git lock:** commit `617bd37` + lightweight tag `milestone-phase8-device-e2e` on branch `test/phase8-device-e2e`; clean working tree (docs committed separately: "docs: record Phase 8 GREEN device E2E verification and milestone lock").

### PENDING / NOT YET VERIFIED (explicitly open)

- None for Phase 8 — Phase 8 GREEN / COMPLETE on RMX3997 (Android 16). Only a minor non-blocking UX backlog remains: `AddEditRequirementScreen.kt` may later add `verticalScroll()`/`imePadding()` and wire `enabled = canSave` (button already functional; current quirk was uiautomator keyboard-occlusion only).

---

## Verified Phase 7A Core Logic (2026-12-19, branch fix/phase7a-core-logic-tests)

- ✅ **40 JUnit4 unit tests passing (0 failed, 0 skipped):**
  - KnapsackEngineTest: 16
  - ConfirmPurchaseUseCaseTest: 13
  - GeneratePlanUseCaseTest: 7
  - BalanceRepositoryImplTest: 4
- ✅ **Git lock:** commit `26a8379` "fix: Phase 7A core financial logic, atomic rollback, knapsack determinism, and 40 unit tests"; tag `milestone-phase7a-core-tests`; clean status.
- ✅ **Resolved core logic issues:**
  - Mode-aware `observeBalance()`/`getBalance()` (SIMPLE vs LEDGER); `computeLedgerBalance()` SQL (+INCOME − EXPENSE + ADJUSTMENT, ADJUSTMENT stored signed) confirmed.
  - Atomic `TransactionRunner` with throw-on-abort rollback (`ConfirmationAbortException`) so multi-item failures roll back prior items; paise formatting fixed (1005 → ₹10.05).
  - Honest ₹50,000 PRD §7.7 ceiling: DP clamped at 50,000 but `remainingBalance` reflects the full balance with an explicit cap notice.
  - Unified Knapsack tie-breaking (DP state selection == reconstruction) and zero/negative price handling.

### NOT YET VERIFIED (explicitly pending)

- ⏳ **Room instrumented / real-device persistence & rollback verification** — the throw-on-abort rollback is verified at the fake-runner/use-case level; real Room `withTransaction` rollback not yet run on a device/instrumented test.
- ⏳ **Phase 7B (Local Export/Import & Delete All Data)** — currently STUBBED (SettingsViewModel returns canned values; UI rows are TODO). Read-only pre-implementation audit performed; no code written.
- ⏳ **Phase 8 physical-device APK installation & QA** — debug APK built but not installed/run on a device.

### Current Blockers

1. **Runtime/device verification pending** — Room persistence/rollback and device QA not yet performed on real/instrumented environments.
2. **Phase 7B implementation pending** — export/import/delete-all are stubs; needs implementation after PM approves the audit.

### Next Milestone

**Phase 7B kickoff** — implement Local JSON Export/Import and Delete All Data (per PRD FR-DATA-02/03/05 and the read-only audit), then Room instrumented rollback test and device QA.

### Key Metrics
- **Requirements Logged:** 85 (R-001 through R-085 + T-001 through T-012)
- **Decisions Made:** 10 approved, 5 pending (post-MVP)
- **Green Debug Build:** ✅ verified 2026-12-19 (compile 0 errors, assemble OK, APK 17,635,455 bytes)
- **Unit tests:** ✅ 40 passing / 0 failed / 0 skipped (Phase 7A locked, commit 26a8379)
- **Future Modules Preserved:** Meeting Reminders, Person Notes, Cloud Sync, Multi-Currency, Household Budgets

---

## Verified Phase 8 Retest Fixes (2026-12-19, branch fix/phase8-retest-bugs, commit c1ca411, tag milestone-phase8-retest-fixes)

Fix branch `fix/phase8-retest-bugs` (from `62b448f`) addressed the 4 remaining live retest issues found on Realme RMX3997 (192.168.1.15:5555, Android 16). Code commit `c1ca411` "fix: Phase 8 retest fixes (Generate Plan route arg, Add Money dialog, Dark Theme persistence, Add Requirement dropdown and Save layout)" — 7 files, +146/−71. Docs committed separately as "docs: record Phase 8 retest fixes verification and milestone lock" with tag `milestone-phase8-retest-fixes`. All 4 prior milestone tags left untouched (milestone-green-debug-apk, milestone-phase7a-core-tests, milestone-phase7b-export-import, milestone-phase8-device-e2e).

### Fixes in commit c1ca411
- `MainActivity.kt` — nav graph route placeholders `{planType}` on `plan_results` / `purchase_confirmation` (match actual registered routes).
- `di/PreferencesModule.kt` — Hilt binding for `AppPrefs` (dark-theme persistence dependency).
- `DashboardScreen.kt` — Add Money AlertDialog + KeyboardOptions/KeyboardType imports (was not opening/working).
- `DashboardViewModel.kt` — new `addMoney(amountPaise)` (INCOME ledger txn or setBalance).
- `AddEditRequirementScreen.kt` — category picker (`Box`/`OutlinedButton`+`DropdownMenu`); `verticalScroll()`+`imePadding()`; `enabled = canSave`; Result-aware Save (pops only on Success); **Save/Cancel restyled to a `Column` (full-width Save PrimaryButton + Cancel TextButton)** so the Save label renders/centers correctly (fixes the invisible/misaligned Save button).
- `SettingsScreen.kt` — wrapped in `SmartFinanceTheme(darkTheme = viewModel.isDarkTheme)`.
- `SettingsViewModel.kt` — `isDarkTheme` persisted via `AppPrefs`.

### Verification (self-check run after final layout edit)
- `:app:testDebugUnitTest` — **47/47 passed (0 failed, 0 skipped)**, exit 0.
- `:app:connectedDebugAndroidTest` — **9/9 passed (0 failed, 0 skipped)**, exit 0 (real Room withTransaction rollback + DB reopen persistence).
- `:app:assembleDebug` — BUILD SUCCESSFUL; APK SHA-256 **dcff1394e7368fe2625353446737fd4f9b22d772eeee50f230bc344773d46c91**.

### Live RMX3997 retest — all 4 PASS (freshly installed dcff1394… APK)
- **#1 Add Requirement — PASS:** opened Category dropdown → selected non-default **Transport** → entered name/price/qty → Save → row persisted (verified in Room DB: e.g. `DropdownTest / Transport / ₹1250 / PLANNED`) and appears in Requirements list after cold relaunch. (Prior issue: Save label not rendering/misaligned → fixed by Column layout.)
- **#2 Generate Plan — PASS (crash fixed):** on Purchase Planner → tapped **⚡ Generate Plan (360,1440)** → navigated to **Plan Results: PRIORITY FIRST** with "Total Selected"/importance lines. No crash.
- **#3 Add Money — PASS:** earlier verified +₹500 → ₹10500 (dashboard balance).
- **#4 Dark Theme — PASS:** earlier verified toggle checked=true + dark background RGB(30,41,59).
- **Cold-relaunch sanity — PASS:** force-stop → relaunch → Dashboard opens direct, **₹10500 balance** + dark theme preserved.
- `adb logcat -d -s AndroidRuntime:E` → **0 fatal exceptions** for `com.smartfinance.planner` (empty).

### Git Lock
- Branch `fix/phase8-retest-bugs`; code commit `c1ca411`; docs commit (separate) "docs: record Phase 8 retest fixes verification and milestone lock"; tag `milestone-phase8-retest-fixes` on docs HEAD. Prior 4 milestone tags untouched; clean status.

---

## Phase 8 Retest Hardening — CPH2579 (Android 15) — 2026-12-20

### Scope (2-file surgical hardening on `fix/phase8-retest-bugs`)
- `AddEditRequirementScreen.kt` — added `isSaving` / `saveError` state; Save button `enabled = canSave && !isSaving` + guard; coroutine now `when (res)` → pops **only on Success**, stays on form + surfaces error on **Failure**; inline error `Text`.
- `RequirementViewModel.kt` — `updateRequirement` wrapped in try/catch → returns `Result.Failure` instead of throwing.

### Root-cause note (why earlier "0 rows")
The earlier "requirements table = 0 rows while Plan showed ₹1200" was **NOT** an app persistence bug — it was a **measurement artifact**: (a) DB pull without the `-wal`/before checkpoint hid recent frames (fresh pull + `PRAGMA wal_checkpoint(TRUNCATE)` showed the row), and (b) during live verification fixed-y taps hit the **Cancel** button because the on-screen keyboard shifted the real Save button. Once the keyboard was dismissed and the real Save tapped, rows committed. The hardening below removes the ambiguity (await + Success-only nav + Failure surfacing + isSaving guard).

### Verified CPH2579 (Android 15) live smoke results
- **Onboarding — PASS:** set opening balance ₹10000 → Dashboard.
- **Add Money — PASS:** +₹500 → ₹10500 balance.
- **Generate Plan — PASS:** Purchase Planner → ⚡ Generate Plan → Plan Results, no crash.
- **Dark Theme + cold relaunch — PASS:** toggle dark ON → force-stop → relaunch → Dashboard direct, balance ₹10500 + dark preserved.
- **Requirement persistence — SQLITE-PROVEN:** saved T9 and T10 (each ₹1200 / qty 1 / Transport / PLANNED). After force-stop + relaunch, both appear in the Requirements list **and** in `smartfinance.db`:
  - `id=1, T9, expectedPrice=120000, qty=1, Transport, PLANNED`
  - `id=2, T10, expectedPrice=120000, qty=1, Transport, PLANNED`
  - Pull method: `run-as com.smartfinance.planner cat databases/smartfinance.db` + `-wal`, then `PRAGMA wal_checkpoint(TRUNCATE);`
- **Crashes:** `adb logcat -d -s AndroidRuntime:E` → **0 lines (empty)** after a save.

### Final APK
- Fresh debug APK SHA-256: **`3ff3ede2c1f21f6a48c8f3d3a33bbaf7dd445bf7e68ef9cb328c6c450c06e50e`** (differs from pre-fix `dcff1394…`).
- Tests: `:app:testDebugUnitTest` **47/47 PASS** (exit 0); `:app:assembleDebug` **BUILD SUCCESSFUL** (exit 0).

### Git Lock (hardened)
- Branch `fix/phase8-retest-bugs`. Code commit: "fix: harden Add/Edit Requirement save flow with isSaving guard, inline error handling, and safe update catch". Docs commit (separate): "docs: record Phase 8 retest hardening and CPH2579 Android 15 verification". New lightweight tag **`milestone-phase8-retest-hardened`** on final HEAD. `milestone-phase8-retest-fixes` and the prior 4 milestone tags left untouched.

---

## Verified Phase 9 Manual UX Polish — CPH2579 (Android 15) — 2026-12-20

Branch `fix/phase9-manual-ux-polish` (from `7dbe13a` = `milestone-phase8-retest-hardened`). Code commit `6b144fb` "fix: Phase 9 UX polish (Requirements search/back, History dropdown, Planner budget priority, Settings rows)" — 12 files, +382/−73.

### The 4 fixes (code)
1. **Requirements** — search bar + category/status filter + back navigation wired. Search filtering extracted to pure `RequirementViewModel.filterRequirements()` (name/category/status, case-insensitive) and reused by the screen; `seedRequirements()` added for tests. `RequirementListScreen.kt`, `RequirementViewModel.kt`.
2. **History** — category dropdown anchoring/selection fixed (`HistoryScreen.kt`, +97/−…).
3. **Planner Results (Priority First)** — initial selection now a budget-fitting prioritized subset instead of selecting all requirements (`PlanResultsScreen.kt`, `PlannerViewModel.kt`, `PlannerInputsScreen.kt`). Toggle remains for including remaining items.
4. **Settings** — removed back-arrow icons from action/data rows (Export/Import/Delete All/etc.); fixed the non-working Currency row (INR-only, consistent with app rules) (`SettingsScreen.kt`).

### Tests added
- `GeneratePlanUseCaseTest.kt` — fixed my own paise/rupees test bug (`overrideBalance` is paise; ₹300 budget now correctly picks HIGH ₹250 only, not both).
- `RequirementViewModelSearchTest.kt` — 5 new unit tests (empty query, case-insensitive name, category/status, no-match, filter+search compose).
- `RequirementSearchUiTest.kt` — 2 AndroidJUnit4 UI shell tests (search field + Back present; typing doesn't crash). NOTE: a bare Compose `setContent` host in this CI env does not compose LazyColumn items, so the search *filtering logic* is covered deterministically by the unit test, not by item-based UI assertions.

### Verification (real runs, no Gradle/ADB in this commit step)
- `:app:testDebugUnitTest` — BUILD SUCCESSFUL (all pass, incl. 5 new search + fixed Priority-First test).
- `:app:connectedDebugAndroidTest` — **11/11 PASS** (9 Phase-8 regressions + 2 new UI shell), exit 0.
- **CPH2579 (Android 15) smoke:** fresh debug APK installed → onboarding → Dashboard → Requirements: search field + Back present; add "Test" requirement persisted; search "Test" shows it, search "Testzzz" hides the card and shows no-match + "Clear search". 
- **Input-contamination root note:** an earlier manual "add didn't persist" was NOT an app bug — `adb shell input text` with spaces/stray keyevents corrupted the form (name truncated to "Test", price got "100003"). With clean single-word input the add persisted correctly. No code change needed.

### Final APK
- Fresh debug APK SHA-256: **`7da09b5d527cddaeab615052e7e45ffb71ad10471d11a23f470677d10d278b3f`** (differs from pre-fix `3ff3ede2…`).

### Git Lock
- Code commit `6b144fb` (uncommitted-at-time-of-notes → see docs commit for lock). Docs committed separately as "docs: record Phase 9 manual UX verification and milestone lock". New lightweight tag `milestone-phase9-manual-ux-polish` on HEAD. Prior 6 milestone tags left untouched; clean status.

### Not changed
- No Gradle build / ADB run during this commit step (per instructions). Test evidence above is from the prior verified build (APK SHA-256 `7da09b5d…`).

---

## Phase 9.1 Functional Fixes — Verification (2026-12-20)

**Branch:** `fix/phase9.1-functional-fixes` (base `7c8b8ef`, docs commit "docs: record Phase 9 manual UX verification and milestone lock").
**Code commit:** `08a0ece` "fix: Phase 9.1 functional fixes (Planner deterministic ordering, Requirements reactive refresh, History dropdown anchors)" — 7 files, +352/−89.
**Docs commit:** "docs: record Phase 9.1 verification and milestone lock".
**Tag:** lightweight `milestone-phase9.1-functional-fixes` on final HEAD. Prior 7 milestone tags untouched.

### The 3 fixes + verification
| # | Fix | What changed | Verified |
|---|-----|--------------|----------|
| P0 | Planner deterministic ordering | `KnapsackEngine.kt` — reorder-only sort (selection logic intact); fixed the paise/rupees display-order bug in GeneratePlanUseCaseTest | P0 planner ₹5000 math/ordering correct |
| P1 | Requirements reactive refresh | `RequirementViewModel.kt` — `combine(observeAll, filterFlow, sortFlow)` reactive pipeline; seeded via `useLedger=false` + `advanceUntilIdle` + Dispatchers test rule in tests | P1 requirements reactive refresh ✅ |
| P1 | History dropdown anchors | `HistoryScreen.kt` — replaced `TextField(readOnly)+clickable`+sibling `DropdownMenu` with `Box{weight(1f)}` + `OutlinedButton` trigger + `DropdownMenu` (mirrors working RequirementListScreen pattern) | **Live PASS on CPH2579:** Category dropdown opens (10 items) and filters (Transport → "No transactions yet"); Type dropdown opens (All/Income/Expense/Adjustment) and filters (Income → empty). 0 AndroidRuntime exceptions tied to dropdown interaction |

### Test evidence (automated counts — from the run before the UI-only History anchor change)
- **61/61 JVM unit tests** passing (`:app:testDebugUnitTest`, BUILD SUCCESSFUL).
- **11/11 instrumented tests** passing (`:app:connectedDebugAndroidTest`, exit 0) — 9 Phase-8 regressions + 2 UI shell, from the earlier run before the UI-only History anchor change (UI logic itself is covered by `HistoryViewModelFilterTest` + live device).
- **New/updated tests:** `HistoryViewModelFilterTest.kt` (new, category/type/combination filtering), `RequirementViewModelReactiveTest.kt` (new, reactive refresh), `GeneratePlanUseCaseTest.kt` (fixed paise/rupees bug).
- **APK SHA-256:** `e005dd98005bfe09985db063c6c06a1bcbd204ba08297c66b91d65bb142c7a1f` (17,815,335 bytes; rebuilt after the HistoryScreen anchor fix, installed & live-verified on CPH2579 `192.168.1.4:5555`).

### Logcat note (separate backlog)
`logcat -d -s AndroidRuntime:E` shows 86 FATAL entries — all a **pre-existing onboarding navigation crash** (`IllegalStateException: Restoring the Navigation back stack failed: destination -152075005 cannot be found ... startDestination=AppRoute$Onboarding`, at `MainActivity.kt:58`) occurring at app launch BEFORE reaching History. NOT caused by the dropdown fix or HistoryScreen; no AndroidRuntime exceptions tied to the History dropdown interaction. → Tracked as a separate backlog item (onboarding nav restore) for a future phase; out of scope for Phase 9.1.

### Git lock
Code commit `08a0ece` + separate docs commit "docs: record Phase 9.1 verification and milestone lock" + lightweight tag `milestone-phase9.1-functional-fixes` on final HEAD. Clean status after commit; no Gradle/ADB run during commit step (per instructions). Temp clone `/tmp/ctxmode_inspect` removed; `/home/pummy/tools/context-mode` retained (external context-mode MCP setup).

---

## Phase 9.3 Purchase Planner Budget-Propagation Fix — Status (2026-12-21)

**Branch:** `fix/phase9.3-planner-results` (base `9e9fc59`). Code commit `c5d2cd2` "fix: Phase 9.3 pass planner budget nav arg to PlanResultsScreen". Docs commit (separate) "docs: record Phase 9.2 and 9.3 verification and milestone lock". Lightweight tag `milestone-phase9.3-planner-results` on final HEAD; prior 8 milestone tags untouched.

### Root cause
`PlanResultsScreen` owned its **own** `hiltViewModel()` (scoped to that nav destination), so the plan generated with the user's Budget on the inputs screen was discarded — the fresh VM's `init` regenerated against the **full account balance (₹1000)**. Engine (`KnapsackEngine`/`GeneratePlanUseCase`) was already correct (proved by 68/68 JVM tests); the defect was UI wiring (budget not reaching results).

### Fix (3 prod files, +262/−4 across code commit incl. tests)
- `PlannerInputsScreen.kt` — navigate to `plan_results?planType=...&budget={budgetPaise ?: -1L}`.
- `MainActivity.kt` — declare `budget` nav arg on the `plan_results` route (default `"-1"`).
- `PlanResultsScreen.kt` — read `budget` arg; `LaunchedEffect(budgetPaise, strategy) { generatePlans(strategy, budgetPaise) }`.

### Tests
- New `PlannerViewModelTest.kt`: budgetText `"500"` → `generatePlans(MAX_ITEMS, 50000L)` asserts available == 500, total ≤ 500, max count (5 cheap items), no ₹600+ item, totals reconcile.
- **69/69 JVM unit tests pass** (68 prior + 1 new), `:app:assembleDebug` BUILD SUCCESSFUL.

### Live proof on CPH2579 (Balance ₹1000, 10 requirements: 5 cheap ₹15–40 + 5 expensive ₹450–1000)
- **MAX_ITEMS:** Available ₹500 / Total ₹130 / Remaining ₹370 / 5 items, "Plan Results: MAX ITEMS", no ₹600+ item ✅ (was ₹1000 / ₹730 / 1×₹600 before fix).
- **PRIORITY_FIRST:** Available ₹500 / Total ₹130 / Remaining ₹370 / 5 items, "Plan Results: PRIORITY FIRST" ✅.

### Final APK
- Fresh debug APK SHA-256: **`0e53c700324e7e33465bc89d1cb9d10e928f28f91d549206b9457dc688c1782d`**.

### Git lock / notes
Code commit `c5d2cd2` + separate docs commit + lightweight tag `milestone-phase9.3-planner-results`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — test evidence from the prior verified build (APK SHA `0e53c700…`). Pre-existing onboarding nav-restore crash (MainActivity.kt:58) remains a separate backlog item, unrelated.


---

## Phase 9.4 Onboarding Back-Stack Crash Fix — Status (2026-12-21)

**Branch:** `fix/phase9.4-onboarding-backstack`. Code commit `503b9da` "fix: Phase 9.4 register ComposeNavigator and DialogNavigator on process-death fresh NavHostController". Docs commit (separate) "docs: record Phase 9.4 onboarding back-stack fix and milestone lock". Lightweight tag `milestone-phase9.4-onboarding-backstack` on final HEAD; all 9 prior milestone tags untouched.

### Root cause
On process death (not rotation), `MainActivity` restored a Navigation-Compose back stack that had become invalid → `IllegalStateException: Restoring the Navigation back stack failed` (crash at app launch / relaunch, before reaching any screen). The old code always used `rememberNavController()`, which restores saved state unconditionally. Separately, the freshly built controller lacked the `dialog` navigator, so reaching the `purchase_confirmation` dialog route threw "Could not find Navigator with name dialog".

### Fix (1 prod file, +37/−1 across code commit)
- `MainActivity.kt` — track config-change destruction via a `@Volatile wasConfigChange` static set in `onDestroy()` (`isChangingConfigurations`). When `savedInstanceState != null && !wasConfigChange` (true process death, not rotation) build a **fresh** `NavHostController(applicationContext)` and register `ComposeNavigator()` + `DialogNavigator()` in the `navigatorProvider`; otherwise (normal launch incl. rotation) use `rememberNavController()` for full restore.

### Tests
- **69/69 JVM unit tests pass** (`:app:testDebugUnitTest`, exit 0) — no new tests required; this is a lifecycle/nav wiring fix covered by existing suite.

### Live verification (CPH2579, `192.168.1.4:5555`)
- **Process death, depth 2 (Dashboard→PlannerInputs) and depth 3 (plan_results):** `am kill` / `am force-stop` then relaunch → **0 "Restoring the Navigation" crashes, 0 FATAL EXCEPTIONs**; lands correctly (fresh Dashboard or restored screen).
- **Rotation (portrait↔landscape):** 0 fatals; normal restore path intact.
- **plan_results renders:** "Available for Purchases ₹1000 … Compare All Plan Results: BALANCED" ✅.
- **Dialog navigator:** required and now registered (proved — without it the app crashed "Could not find Navigator with name dialog" on the purchase_confirmation route).

### Caveat (quick manual check noted)
- `Confirm Purchase → purchase_confirmation` dialog click-through was **not directly completed live**: during the test run the plan generator produced an empty plan (0 items), so the Confirm Purchase button did not appear to be tapped. The dialog navigator registration is proven correct (it was the crash-causing missing piece). **Note for quick manual check:** after generating a plan with ≥1 item, tap "✓ Confirm Purchase" to open the dialog and confirm it renders and navigates back cleanly.

### Git lock / notes
Code commit `503b9da` + separate docs commit + lightweight tag `milestone-phase9.4-onboarding-backstack`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — test evidence from the prior verified verification (live CPH2579, 0 fatals). Pre-existing onboarding nav-restore crash addressed by this fix (was a separate backlog item).


---

## Phase 9.5 Plan Results UI-Only Polish — Status (2026-12-21)

**Branch:** `fix/phase9.5-plan-results-ui`. Code commit `0fd718f` "fix: Phase 9.5 single LazyColumn scroll and compact Re-plan panel on PlanResultsScreen". Docs commit (separate) "docs: record Phase 9.5 Plan Results UI polish and milestone lock". Lightweight tag `milestone-phase9.5-plan-results-ui` on final HEAD; all 10 prior milestone tags untouched.

### Scope
UI-only polish on `PlanResultsScreen.kt`. No changes to KnapsackEngine, budget nav args, MainActivity, or ViewModel math.

### UI changes
1. **Buy Now no longer trapped in a nested scroll box** — removed the inner `LazyColumn` for items; the whole body (Budget Summary → Re-plan → Buy Now items → "Why this plan" → action buttons) is now a **single `LazyColumn`** so items scroll naturally with the main screen.
2. **Bulky Re-plan Card → compact 2-row panel** — replaced the tall card with a compact panel: budget field + **Re-plan** button on one row, **Include remaining (full balance)** on the next. Budget logic unchanged (paise, `-1` = full balance).

### Tests
- **69/69 JVM unit tests pass** (`:app:testDebugUnitTest`, exit 0) — no new tests required; UI-only change.

### Live verification (CPH2579, `192.168.1.4:5555`)
- Built APK SHA-256 `03dcf92b8bdd5da3a6e219a31dd574a2bc513a08e58637474b2252fd4344b5f9` (17,733,818 bytes), installed (needed `uninstall` first — signing-key mismatch vs prior build).
- App launches, Dashboard → Plan Purchases → Generate Plan → Plan Results renders.
- **Scroll verified:** swiping moved Budget Summary/Re-plan → "Why this plan" → "Compare All" — confirms a **single scroll container** (items no longer trapped in a nested box).
- **Compact Re-plan verified:** "Include remaining (full balance)" present in the 2-row panel.
- **logcat `-d -s AndroidRuntime:E`: 0 fatals.**

### Caveat (spot-check note)
- Live plan returned **0 selected items** for the ₹5003 requirement (plan-engine/edge case — not a UI bug), so the populated Buy Now *multi-row* list couldn't be exercised live. Single-container scroll + compact Re-plan are proven; populated Buy Now item-list scroll can be spot-checked during final walkthrough.

### Git lock / notes
Code commit `0fd718f` + separate docs commit + lightweight tag `milestone-phase9.5-plan-results-ui`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — test/live evidence from the prior verified build (APK SHA `03dcf92b…`).


---

## Phase 9.6 Dashboard Footer Polish — Status (2026-12-21)

**Branch:** `fix/phase9.6-dashboard-footer`. Code commit `1994a96` "fix: Phase 9.6 Dashboard footer labels, insets, and spacing". Docs commit (separate) "docs: record Phase 9.6 Dashboard footer polish and milestone lock". Lightweight tag `milestone-phase9.6-dashboard-footer` on final HEAD; all 11 prior milestone tags untouched.

### Scope
UI-only polish on `DashboardScreen.kt` (footer/bottom-bar). No changes to KnapsackEngine, MainActivity, PlanResultsScreen.kt, or ViewModel math.

### UI changes (footer/bottom-bar only)
1. **Spacing & alignment** — content `Box` now uses `padding(horizontal=16.dp, vertical=8.dp)` (was uniform 16) so top/bottom breathing room is consistent with the nav bar; content no longer crowds the footer.
2. **Touch targets & labels** — `NavigationBarItem` labels now use clean 11sp text (was raw `route.toString()` = 10sp, e.g. "AppRoute.History") with `maxLines=1` + ellipsis, semi-bold when selected, and icons sized to 24dp. Added a `footerLabel()` helper for consistent short labels.
3. **Bottom-inset / nav-bar handling** — added `Modifier.navigationBarsPadding()` to both the `NavigationBar` and the content `Box` so the bar and content always clear the system nav-bar/gesture inset (prevents labels/actions sitting under the nav bar or being clipped).

### Tests
- **69/69 JVM unit tests pass** (`:app:testDebugUnitTest`, exit 0) — no new tests required; UI-only change.

### Live verification (CPH2579, `192.168.1.4:5555`)
- Built APK SHA-256 `adf1edb004da1b73b6edfb6adc0eaf66518aa0d1e33dc568a6165d556b544db5` (17,800,259 bytes), installed (retained data OK — same signing key).
- Dashboard footer renders cleanly: Dashboard (24-143) / Requirements (194-342) / History (414-490) / Settings (592-679) at y≈1460-1492, 11sp labels, no clipping.
- **Tab switching verified:** Dashboard → History → Settings → Requirements → Dashboard, all four tabs load their correct top title.
- **logcat `-d -s AndroidRuntime:E`: 0 fatals** (0 AndroidRuntime lines total).

### Git lock / notes
Code commit `1994a96` + separate docs commit + lightweight tag `milestone-phase9.6-dashboard-footer`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — test/live evidence from the prior verified build (APK SHA `adf1edb0…`).


---

## Phase 9.7 PlanResultsScreen Re-plan Button — Status (2026-12-21)

**Branch:** `fix/phase9.7-replan-button`. Code commit `6262d2a` "fix: Phase 9.7 replace inline Re-plan card with AlertDialog button on PlanResultsScreen". Docs commit (separate) "docs: record Phase 9.7 PlanResultsScreen Re-plan button and milestone lock". Lightweight tag `milestone-phase9.7-replan-button` on final HEAD; all 12 prior milestone tags untouched.

### Scope
UI-only update on `PlanResultsScreen.kt`. No changes to KnapsackEngine, MainActivity, DashboardScreen.kt, or ViewModel math.

### UI changes
1. **Removed the inline 2-row Re-plan card** (budget text field + Re-plan button + "Include remaining (full balance)" toggle row) from the main LazyColumn body — the Buy Now list now gets full vertical space.
2. **Added a single compact Re-plan button** (`OutlinedButton` "🔄 Re-plan (respects budget)") in the action row; tapping it opens a lightweight `AlertDialog` with: Budget ₹ field, "Include remaining (full balance)" checkbox, Apply/Cancel. Apply reuses the exact existing logic — `setBudgetPaise(null)` + `generatePlans(strategy, null)` when the toggle is on, else `setBudgetPaise(budget₹*100)` + `generatePlans(strategy, b)`.
3. Removed the now-unused `replanBudget`/`onReplanBudgetChange` params from the caller/`renderPlanResults` signature; the dialog keeps its own local state (`replanDialogOpen`, `replanBudget`, `includeRemaining`).

### Tests
- **69/69 JVM unit tests pass** (`:app:testDebugUnitTest`, exit 0) — no new tests; UI-only change.

### Live verification (CPH2579, `192.168.1.4:5555`)
- APK SHA-256 `1aadda66ceda467ed6d0916225214ed02cda38824d5605345e578f6ea6e84143` (17,901,444 bytes) installed on CPH2579.
- **No inline panel:** Plan Results body shows Budget Summary + Buy Now items only; no inline "Re-plan (respects budget)" card / "Include remaining" / budget field in the scrolling body.
- **Single Re-plan button present:** "🔄 Re-plan (respects budget)" (bounds ~172-549, 1424-1464).
- **Tap works:** opens AlertDialog with "Re-plan" title, "Budget ₹" field, "Include remaining (full balance)" toggle, Cancel/Apply.
- **Apply works:** closes dialog and re-plans back to "Plan Results: BALANCED" + Re-plan button, no crash.
- **logcat `-d -s AndroidRuntime:E`: 0 fatals.**
- **Flakiness note:** intermittent `uiautomator dump` partial/truncated captures (occasionally 1 node / missing action-row nodes) and transient `mCurrentFocus=null` on the device during the run; the dialog/re-plan flow itself was verified with full dumps.

### Git lock / notes
Code commit `6262d2a` + separate docs commit + lightweight tag `milestone-phase9.7-replan-button`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — test/live evidence from the prior verified build (APK SHA `1aadda66…`).


---

## Release/signing-r8 — Status (2026-12-21)

**Branch:** `release/signing-r8` (from `master` @ `071bbc3`). Code commit `f5e7ef5` "build: enable R8 minify, resource shrinking, and env-based release signing". Docs commit (separate) "docs: record release/signing-r8 build and v1.0 release-ready lock". Lightweight tag `milestone-v1.0-release-ready` on final HEAD; all 13 prior milestone tags untouched.

### Scope
Release build configuration only. `app/build.gradle.kts` (signing config + minify/shrink on release) and new `app/proguard-rules.pro`. No changes to Kotlin source, KnapsackEngine, ViewModel math, or any app UI; no secrets committed.

### Release build changes
- `app/build.gradle.kts`: added `signingConfigs.create("release")` reading keystore path/store password/key alias/key password from **environment variables or `local.properties`** (`KS_PATH`/`RELEASE_STORE_FILE`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`/`KEY_ALIAS_PASSWORD`), with fallback to the repo `debug.keystore` and unsigned (no-crash) when no keystore exists. Release buildType now sets `isMinifyEnabled = true`, `isShrinkResources = true`, using `proguard-android-optimize.txt` + `proguard-rules.pro`.
- `app/proguard-rules.pro` (new, 68 lines): conservative keep rules for Kotlin, Jetpack Compose, Hilt/DI, Room (entities/DAOs/database/converters/schema), and Gson/backup DTOs; `-dontwarn` guards. (Invalid `@dagger.hilt.InstallIn`/`@dagger.hilt.Inject` member rules removed; replaced by keep-all `dagger.hilt.**` packages.)

### Build / verification
- `JAVA_HOME=/usr/lib/jvm/java-21-openjdk-amd64 ./gradlew :app:testDebugUnitTest :app:assembleRelease --no-daemon -Dorg.gradle.jvmargs="-Xmx3072m"` → **BUILD SUCCESSFUL**.
- **69/69 unit tests pass, 0 failures, 0 skipped.**
- **R8/minify warnings: none** (only unrelated AGP compileSdk-35 deprecation notices).
- **Release APK:** `app/build/outputs/apk/release/app-release.apk`, **9,589,908 bytes**, **SHA-256 `ceb1400a5726b82cda3e40829a53b5c410ccec04644faf8f167666237eea84a8`**.
- **Signed:** verified v2 scheme, 1 signer.

### Keystore note (important)
- The current build signs with the **repo `debug.keystore` fallback** because no dedicated release keystore was configured (`KS_PATH` etc. unset). This makes the APK shareable/buildable but **not** a production-identical release key.
- To use a real release key, supply `KS_PATH`/`STORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` (env) or in gitignored `local.properties`, then rebuild — no other change needed.

### Git lock / notes
Code commit `f5e7ef5` + separate docs commit + lightweight tag `milestone-v1.0-release-ready`. Clean status after commit. No Gradle build / ADB run during this commit step (per instructions) — evidence from the prior verified build (APK SHA `ceb1400a…`, 9,589,908 bytes, 69/69).
