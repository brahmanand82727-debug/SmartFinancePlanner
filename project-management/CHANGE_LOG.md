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