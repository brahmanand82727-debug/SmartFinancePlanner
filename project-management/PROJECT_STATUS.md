# Project Status - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner Android App
**Phase:** 6 - MVP Implementation (compile-green; QA/PRD verification pending)
**Status:** 🟢 **GREEN DEBUG BUILD VERIFIED (compile + assemble)** — unit tests / PRD audit / device QA NOT YET VERIFIED
**Last Updated:** 2026-12-19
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
| 8 | APK & Handoff | 🟢 Debug APK built + tagged (fresh 17,726,230 bytes) — install/QA ⏳ | Build ✅ / Handoff ⏳ |

> Phase 7A core logic fixes are COMMITTED and locked (commit `26a8379`, tag `milestone-phase7a-core-tests`) on `fix/phase7a-core-logic-tests` (40 passing). **Phase 7B is now COMMITTED and locked** (commit `769afa5`, tag `milestone-phase7b-export-import`) on `fix/phase7b-export-import` (47 passing: 40 + 7). Phase 8 physical-device QA remains NOT YET VERIFIED (install smoke check in progress).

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

### PENDING / NOT YET VERIFIED (explicitly open)

- ⏳ **Phase 8 E2E flows NOT YET VERIFIED:** balance deduction & ledger consistency, partial purchase, JSON export/import round-trip, corrupt JSON rejection, CSV export, Delete All, app-restart persistence, and real Room transaction rollback.
- ⏳ **Room instrumented / real-device persistence & rollback verification** (throw-on-abort verified at fake-runner level; real Room `withTransaction` rollback not yet device/instrumented).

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