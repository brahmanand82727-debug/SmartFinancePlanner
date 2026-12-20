# Change Log - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-19
**Phase:** 6 - MVP Implementation (green debug build verified)

---

## Change Log Template

| Change ID | Date | Requested By | Description | Scope Impact | Approval Status | Implementation Status | Related Docs |
|-----------|------|--------------|-------------|--------------|-----------------|----------------------|--------------|

---

## Changes

| Change ID | Date | Requested By | Description | Scope Impact | Approval Status | Implementation Status | Related Docs |
|-----------|------|--------------|-------------|--------------|-----------------|----------------------|--------------|
| CHG-001 | 2026-12-17 | User (via docs) | Initial project setup: folder structure, docs copy, project mgmt docs created | None (setup only) | ✅ Auto-approved (Phase 0) | 🟢 Done | PROJECT_STATUS.md, REQUIREMENTS_LOG.md, DECISION_LOG.md, TASK_BOARD.md, RISKS_AND_ISSUES.md |
| CHG-002 | 2026-12-17 | PM (derived) | Consolidated requirement IDs from R-001-R-012 (brief) + derived R-013-R-085 | Documentation only | ✅ Auto-approved | 🟢 Done | REQUIREMENTS_LOG.md |
| CHG-017 | 2026-12-19 | PM | Locked green debug build into git on fix/debug-build: commit 00e4830 (7 UI/VM files) + 5a71aea (wrapper HTTPS) + tag milestone-green-debug-apk; clean status | Source control | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md |
| CHG-018 | 2026-12-19 | PM | Updated project-management docs (PROJECT_STATUS, CHANGE_LOG, TASK_BOARD, RISKS_AND_ISSUES) with verified green-build evidence; marked unit tests / PRD audit / device QA as NOT YET VERIFIED | Documentation only | ✅ PM-approved (this task) | 🟢 Done | All project-management/*.md |
| CHG-019 | 2026-12-19 | PM | Locked Phase 7A in Git: commit 26a8379 "fix: Phase 7A core financial logic, atomic rollback, knapsack determinism, and 40 unit tests" (14 files: 9 prod/test-main+runner, 5 test) + lightweight tag milestone-phase7a-core-tests on fix/phase7a-core-logic-tests; clean status | Source control + Phase 7A core logic | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md, TASK_BOARD.md |
| CHG-020 | 2026-12-19 | PM | Updated project-management docs (PROJECT_STATUS, CHANGE_LOG, TASK_BOARD, RISKS_AND_ISSUES) with verified Phase 7A evidence: 40 JUnit4 passing (Knapsack 16, Confirm 13, GeneratePlan 7, BalanceImpl 4); resolved issues (mode-aware observe/getBalance, atomic throw-on-abort rollback, honest ₹50,000 ceiling, paise formatting); kept NOT YET VERIFIED (Room instrumented/device rollback, Phase 7B stubs, Phase 8 device QA) | Documentation only | ✅ PM-approved (this task) | 🟢 Done | All project-management/*.md |
| CHG-021 | 2026-12-19 | PM | Locked Phase 7B in Git: commit 769afa5 "feat: Phase 7B local JSON/CSV export, atomic JSON import (Replace/Merge), Delete All, SAF UI, and 7 unit tests" (15 files) + lightweight tag milestone-phase7b-export-import on fix/phase7b-export-import; clean status | Source control + Phase 7B | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md, TASK_BOARD.md, CHANGE_LOG.md |
| CHG-022 | 2026-12-19 | PM | Updated project-management docs with verified Phase 7B evidence: 47 JUnit4 passing (40 Phase 7A + 7 Phase 7B); implemented versioned JSON export/import (REPLACE/MERGE with ID/selectedItemIds remapping), RFC-4180 Requirements+Transactions CSV export, atomic Delete All Data, Android SAF with IO-thread writes + partial-file cleanup, allowBackup="false", zero <uses-permission>; FR-DATA-04 (AES-256) deferred to v1.1; fresh APK 17,726,230 bytes / 16:32:02 / SHA-256 6299ddd3…; Phase 8 Realme RMX3997 E2E QA explicitly IN PROGRESS / NOT YET VERIFIED | Documentation only | ✅ PM-approved (this task) | 🟢 Done | All project-management/*.md |
| CHG-023 | 2026-12-19 | PM | Phase 8 startup smoke on RMX3997: verified-hash APK installed (`adb install -r` Success), MainActivity launched (PID 5897), but logcat shows FATAL EXCEPTION — `IllegalStateException: MainActivity does not implement GeneratedComponent/GeneratedComponentManager` (Hilt codegen/build-config, MainActivity.kt:106). Marked Phase 8 install/smoke FAILED; end-to-end device QA + real Room rollback still NOT YET VERIFIED. Docs (PROJECT_STATUS/TASK_BOARD/CHANGE_LOG/RISKS_AND_ISSUES) updated with the crash evidence; no code edits (Hilt fix deferred pending PM). | Documentation only | ✅ PM-approved (this task) | 🟢 Done | All project-management/*.md |
| CHG-024 | 2026-12-19 | PM | Committed Hilt fix `ab85f37` "fix: add Hilt AndroidEntryPoint to MainActivity" (MainActivity.kt +2 lines: import + @AndroidEntryPoint above class). Verified: Hilt_MainActivity.java generated, javap ASM transform shows MainActivity extends com.smartfinance.planner.Hilt_MainActivity, 47/47 tests (exit 0), fresh APK 17,780,470 bytes / 17:37:00 / SHA-256 d6fa13343514dc7c1ae03d27381d0c26aefc9f25e92b7c3ec9378188e382fa59, RMX3997 startup smoke GREEN (PID 9491 alive, MainActivity resumed/focused, 0 fatal exceptions). Docs updated with verified evidence; Phase 8 E2E flows + real Room rollback still PENDING/NOT YET VERIFIED. | Source control (fix commit) + Phase 8 verified startup | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md, TASK_BOARD.md, CHANGE_LOG.md, RISKS_AND_ISSUES.md |
| CHG-025 | 2026-12-19 | PM | Committed Phase 8 code + instrumented E2E test suite on test/phase8-device-e2e: commit `617bd37` "fix: Phase 8 E2E fixes (routes, first_launch, LEDGER opening balance, Settings clickable/CSV, Dashboard collectors) and 9 SQLite instrumented tests" (10 files: 8 modified app/src/main + di/PreferencesModule.kt + androidTest/Phase8DeviceE2ETest.kt; +573/−22). 47/47 JVM unit tests pass (exit 0); 9/9 Layer A real SQLite instrumented tests pass (exit 0, tests=9 failures=0 errors=0 skipped=0, incl. real Room withTransaction rollback + DB reopen persistence). Layer B live RMX3997 verified: Onboarding ₹10000, Back-stack clean, History +₹10000, Settings clickable=true + Transactions CSV SAF picker + Delete All cancel, Dashboard live Planned ₹1500 (Groceries), force-stop→relaunch PID 15489 with ₹10000+₹1500 persisted, 0 fatal exceptions for com.smartfinance.planner. Final verified APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f. Resolved: navigation route mismatches (7 sites + popUpTo inclusive), Bug B2 (first_launch via AppPrefs/PreferencesModule), Bug B3 (atomic LEDGER opening-balance INCOME txn), Bug B4a/B4b (SettingsActionRow .clickable + Transactions CSV callback), DashboardViewModel independent live collectors + safe one-shot refresh(). Non-blocking UX backlog logged: AddEditRequirementScreen.kt may add verticalScroll()/imePadding() + wire enabled=canSave (button already functional; prior quirk was uiautomator keyboard occlusion). | Source control (code+test commit) + Phase 8 GREEN E2E verification | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md, TASK_BOARD.md, CHANGE_LOG.md, RISKS_AND_ISSUES.md |
| CHG-026 | 2026-12-19 | PM | Updated project-management docs (PROJECT_STATUS, CHANGE_LOG, TASK_BOARD, RISKS_AND_ISSUES) with verified Phase 8 GREEN / COMPLETE evidence: marked Phase 8 GREEN/COMPLETE on RMX3997 (Android 16); recorded resolved defects (routes, B2, B3, B4a/B4b, Dashboard collectors); verified counts 47/47 JVM + 9/9 Layer A SQLite; Layer B live results (Onboarding ₹10000, History +₹10000, Settings/CSV/Delete All cancel, Dashboard Planned ₹1500, force-stop PID 15489 persistence, 0 fatal exceptions); exact final APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f; logged minor non-blocking UX backlog (AddEditRequirementScreen verticalScroll/imePadding/enabled=canSave). Documentation only | Documentation only | ✅ PM-approved (this task) | 🟢 Done | All project-management/*.md |
| CHG-027 | 2026-12-19 | PM | Committed the 4 verified Phase 8 retest fixes on fix/phase8-retest-bugs: commit `c1ca411` "fix: Phase 8 retest fixes (Generate Plan route arg, Add Money dialog, Dark Theme persistence, Add Requirement dropdown and Save layout)" (7 files: MainActivity.kt, di/PreferencesModule.kt, DashboardScreen.kt, DashboardViewModel.kt, AddEditRequirementScreen.kt [Column Save/Cancel layout + dropdown + canSave + Result-aware Save + scroll/imePadding], SettingsScreen.kt, SettingsViewModel.kt; +146/−71). Resolved: nav route placeholders `{planType}` (Generate Plan→plan_results), Add Money AlertDialog + addMoney() (DashboardViewModel), Dark Theme persistence (SettingsViewModel/AppPrefs + SmartFinanceTheme wrapper), Add Requirement category dropdown + Save layout. Self-check after final edit: `:app:testDebugUnitTest` 47/47 pass (0 failed/0 skipped, exit 0); `:app:connectedDebugAndroidTest` 9/9 pass (0 failed/0 skipped, exit 0); `:app:assembleDebug` BUILD SUCCESSFUL. Live RMX3997 all 4 PASS: #1 Add Requirement (dropdown→Transport→Save→row in list/cold relaunch, verified in DB), #2 Generate Plan (→Plan Results: PRIORITY FIRST, no crash), #3 Add Money (+₹500→₹10500), #4 Dark Theme (checked=true + dark RGB(30,41,59)); cold-relaunch ₹10500 preserved; logcat AndroidRuntime:E empty (0 fatal). Fresh APK SHA-256 dcff1394e7368fe2625353446737fd4f9b22d772eeee50f230bc344773d46c91. | Source control (code commit) + Phase 8 retest verification | ✅ PM-approved (this task) | 🟢 Done | PROJECT_STATUS.md, TASK_BOARD.md, RISKS_AND_ISSUES.md, CHANGE_LOG.md |

---

## Pending Changes (Awaiting Phase 1 Decisions)

| Change ID | Description | Scope Impact | Requires Decision |
|-----------|-------------|--------------|-------------------|
| CHG-003 | Finance model: opening balance vs transaction ledger | Data model, UI, calculations | DEC-001 |
| CHG-004 | Scope: personal vs household vs business | Data model, permissions | DEC-002 |
| CHG-005 | Offline-only vs cloud sync | Architecture, auth, storage | DEC-003 |
| CHG-006 | Currency: INR only vs multi-currency | Formatting, storage, calc | DEC-004 |
| CHG-007 | Item quantity model: 0/1 vs bounded knapsack | Optimizer algorithm, UI | DEC-005 |
| CHG-008 | Default purchase strategy | Core UX, optimizer design | DEC-006 |
| CHG-009 | Reserve amount feature | Budget calc, UI | DEC-007 |
| CHG-010 | Need vs Want classification | Item model, filtering | DEC-008 |
| CHG-011 | Payment method tracking | Transaction model, reports | DEC-009 |
| CHG-012 | Refund transaction type | Balance calc, types | DEC-010 |
| CHG-013 | Login/account requirement | Architecture, onboarding | DEC-011 |
| CHG-014 | Meeting reminders scope | New module vs defer | DEC-012 |
| CHG-015 | Light/dark mode | Design system, testing | DEC-013 |
| CHG-016 | Export format | Reports implementation | DEC-014 |

---

## Change Control Process

1. **Request** - Any stakeholder identifies need
2. **Log** - PM adds to CHANGE_LOG.md with CHG-XXX ID
3. **Impact Analysis** - PM assesses scope, timeline, risk
4. **Decision** - User approves/rejects/modifies
5. **Implementation** - Assigned specialist executes
6. **Verification** - QA confirms; docs updated
7. **Close** - Status → Done, evidence linked

---

## Version History

| Version | Date | Phase | Description |
|---------|------|-------|-------------|
| 0.1.0 | 2026-12-17 | 0 | Initial project setup from provided documents |
| 0.2.0 | 2026-12-19 | 6 | Green debug build verified (compile 0 errors, assemble OK, APK 17,635,455 bytes); docs updated with verified evidence + NOT-YET-VERIFIED markers |
| 0.3.0 | 2026-12-19 | 7A | Phase 7A locked: commit 26a8379 + tag milestone-phase7a-core-tests; 40 unit tests passing (0 failed/0 skipped); docs updated with verified Phase 7A evidence; Phase 7B stubs + Room/device/Phase 8 verification explicitly NOT YET VERIFIED |
| 0.4.0 | 2026-12-19 | 7B | Phase 7B locked: commit 769afa5 + tag milestone-phase7b-export-import; 47 unit tests passing (40 + 7) incl. atomic REPLACE/MERGE import, RFC-4180 CSV, Delete All, SAF IO-thread writes + partial cleanup; allowBackup="false", zero permissions; FR-DATA-04 deferred to v1.1; fresh APK 17,726,230 bytes / 16:32:02 / SHA-256 6299ddd3…; Phase 8 Realme RMX3997 E2E QA explicitly IN PROGRESS / NOT YET VERIFIED |
| 0.5.0 | 2026-12-19 | 8 | Phase 8 GREEN / COMPLETE: code+test commit 617bd37 + tag milestone-phase8-device-e2e on test/phase8-device-e2e; 47/47 JVM unit tests passing; 9/9 Layer A real SQLite instrumented tests passing (withTransaction rollback + DB reopen persistence); Layer B live RMX3997 verified (Onboarding ₹10000, History +₹10000, Settings clickable/CSV SAF/Delete All cancel, Dashboard live Planned ₹1500, force-stop→relaunch PID 15489 persistence, 0 fatal exceptions); final verified APK SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f; docs updated with verified Phase 8 evidence; minor non-blocking UX backlog logged (AddEditRequirementScreen verticalScroll/imePadding/enabled=canSave) |
| 0.6.0 | 2026-12-19 | 8-retest | Phase 8 retest fixes committed on fix/phase8-retest-bugs: code commit c1ca411 (7 files, +146/−71) resolving Generate Plan route arg, Add Money dialog, Dark Theme persistence, Add Requirement dropdown + Save layout; 47/47 JVM + 9/9 instrumented green after final edit; fresh APK SHA-256 dcff1394e7368fe2625353446737fd4f9b22d772eeee50f230bc344773d46c91; live RMX3997 all 4 PASS (#1 Add Requirement, #2 Generate Plan→plan_results no crash, #3 Add Money ₹10500, #4 Dark Theme) + cold-relaunch ₹10500 preserved + 0 fatal exceptions; docs commit + tag milestone-phase8-retest-fixes; prior 4 milestone tags untouched |
| 0.7.0 | 2026-12-20 | 8-retest-hardened | Phase 8 retest HARDENING (2-file surgical) on fix/phase8-retest-bugs: AddEditRequirementScreen.kt (isSaving guard, enabled=!isSaving, Success-only nav, inline Failure error Text) + RequirementViewModel.kt (updateRequirement try/catch → Result.Failure). Root cause of earlier "0 rows" documented as WAL-checkpoint/tap-coordinate artifact (NOT an app bug). Verified on CPH2579 (Android 15): Onboarding ₹10000, Add Money ₹10500, Generate Plan results, Dark Theme + cold relaunch, SQLite-proven T9/T10 persistence (id1/id2, ₹1200/Transport/PLANNED) after force-stop+relaunch, AndroidRuntime:E empty (0 lines). Fresh APK SHA-256 3ff3ede2c1f21f6a48c8f3d3a33bbaf7dd445bf7e68ef9cb328c6c450c06e50e; 47/47 JVM + assembleDebug exit 0. Separate docs commit "docs: record Phase 8 retest hardening and CPH2579 Android 15 verification"; new lightweight tag milestone-phase8-retest-hardened; milestone-phase8-retest-fixes + prior 4 tags untouched |