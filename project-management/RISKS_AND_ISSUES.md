# Risks & Issues - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-19
**Phase:** 6 - MVP Implementation (green debug build verified; QA/open issues as listed)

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
| RSK-013 | **Phase 8 E2E flows + real-Room rollback NOT yet verified** - Startup is green after the Hilt fix, but end-to-end device QA (balance deduction/ledger consistency, partial purchase, JSON export/import round-trip, corrupt JSON rejection, CSV export, Delete All, restart persistence) and real Room instrumented rollback remain unrun on RMX3997 | Testing / Reliability | Medium | High | 9 | Run Phase 8 E2E flows and real Room instrumented rollback test on RMX3997 before sign-off | QA Engineer / Data Specialist | 🔵 Open (Phase 8 E2E pending) |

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
| ISS-011 | **Phase 8 physical-device APK install/QA not done** — debug APK built (17,635,455 bytes) but not installed/run on device | Medium | 🟡 Open | QA Engineer / Build Engineer | Install and smoke-test on a physical device |
| ISS-012 | **Phase 7B implementation locked** — commit 769afa5 + tag milestone-phase7b-export-import; 47/47 unit tests passing (40 Phase 7A + 7 Phase 7B); allowBackup="false" + zero permissions; FR-DATA-04 AES-256 deferred to v1.1; fresh APK 17,726,230 bytes / 16:32:02 / SHA-256 6299ddd3… | High | 🟢 Done (verified) | Data Specialist + Android Dev | Locked in git; docs updated; Phase 8 install/smoke in progress |
| ISS-013 | **Phase 8 RMX3997 end-to-end QA NOT verified — startup CRASH found** - Install (verified-hash APK) + launch succeeded but app crashed at launch: `java.lang.IllegalStateException: Given component holder class com.smartfinance.planner.MainActivity does not implement interface dagger.hilt.internal.GeneratedComponent or interface dagger.hilt.internal.GeneratedComponentManager` (Hilt codegen/build-config, MainActivity.kt:106). Balance deduction, partial purchase, SAF export/import round-trip, corrupt JSON rejection, Delete All, SQLite persistence across restart, and real Room instrumented rollback all unverified due to this crash | High | 🔵 Open | QA Engineer / Data Specialist | Fix Hilt codegen/build-config → rebuild new APK (re-hash) → reinstall+launch+logcat smoke → full E2E device QA; Room instrumented rollback test |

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