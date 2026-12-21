# Task Board - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-19
**Phase:** 8 — APK & Handoff / Device E2E (GREEN / COMPLETE on Realme RMX3997, Android 16; 47 unit tests passing: 40 Phase 7A + 7 Phase 7B; 9/9 SQLite instrumented tests; code+test commit 617bd37 + tag milestone-phase8-device-e2e). **Retest locks:** retest fixes committed c1ca411 + docs + tag milestone-phase8-retest-fixes (prior 4 milestone tags untouched).

---

## Task Status Legend
- 🔴 **Blocked** - Cannot start (dependency/external)
- 🟡 **Ready** - Can start, waiting for assignment
- 🔵 **In Progress** - Currently being worked
- 🟢 **Done** - Completed and verified
- ⚪ **Not Started** - Future phase

---

## Phase 0: Environment & Profile Audit

| Task ID | Task | Assigned Profile | Dependencies | Status | Output | Evidence |
|---------|------|------------------|--------------|--------|--------|----------|
| P0-T01 | Audit Hermes profiles & roles | PM | - | 🟢 Done | Profile-to-role mapping | See below |
| P0-T02 | Scan installed skills for Android relevance | PM | - | 🟢 Done | Skill inventory | See below |
| P0-T03 | Verify Android SDK, JDK, Gradle, ADB | PM | - | 🟢 Done | Environment readiness report | Java 21, SDK, ADB 37.0.3 |
| P0-T04 | Check emulator/AVD availability | PM | - | 🟢 Done | No AVDs configured | Need setup |
| P0-T05 | Check physical device connectivity | PM | - | 🔴 Blocked | Device status | User confirmation needed |
| P0-T06 | Create project folder structure | PM | - | 🟢 Done | `/home/pummy/SmartFinancePlanner/` | Verified |
| P0-T07 | Copy project documents to docs/ | PM | P0-T06 | 🟢 Done | Both briefs in docs/ | Verified |
| P0-T08 | Create initial project mgmt docs | PM | P0-T06 | 🟢 Done | STATUS, REQS, DECISIONS, TASKS, RISKS | This board |

---

## Verified Green Debug Build (2026-12-19, fix/debug-build)

| Item | Status | Evidence |
|------|--------|----------|
| :app:kspDebugKotlin | ✅ success | BUILD SUCCESSFUL |
| :app:compileDebugKotlin | ✅ exit 0, 0 errors | BUILD SUCCESSFUL (2m 50s) |
| :app:assembleDebug | ✅ exit 0 | BUILD SUCCESSFUL (7m 26s) |
| APK artifact | ✅ built | app/build/outputs/apk/debug/app-debug.apk — 17,635,455 bytes, 2026-12-19 12:47:12 +0530 IST |
| Git lock | ✅ | commits 00e4830, 5a71aea; tag milestone-green-debug-apk; clean status |
| Toolchain | ✅ no downgrade | AGP 8.5.2, Kotlin 2.0.20, KSP 2.0.20-1.0.25, Hilt 2.52, Room 2.6.1, Gradle 8.14.3, OpenJDK 21 (target 17) |

**NOT YET VERIFIED:** None for Phase 8 — GREEN / COMPLETE on RMX3997. Prior markers: Room instrumented/real-device persistence & rollback · Phase 7B LOCKED & TAGGED (commit 769afa5, tag milestone-phase7b-export-import), 47 unit tests passing (40+7) · **Phase 8 code+test commit 617bd37 + tag milestone-phase8-device-e2e, 47/47 JVM + 9/9 Layer A SQLite instrumented, full Layer B device E2E verified (0 fatal exceptions), final APK SHA-256 2b576683…**

---

## Phase 1: Requirements Discovery (Pending Approval)

| Task ID | Task | Assigned Profile | Dependencies | Status | Output | Evidence |
|---------|------|------------------|--------------|--------|--------|----------|
| P1-T01 | Separate confirmed vs. assumed requirements | Product Analyst | Phase 0 approval | ⚪ Not Started | Updated REQUIREMENTS_LOG.md | |
| P1-T02 | Identify conflicts & gaps in requirements | Product Analyst | P1-T01 | ⚪ Not Started | Gap analysis | |
| P1-T03 | Prioritize open questions for user | Product Analyst | P1-T01 | ⚪ Not Started | Question batch #1 | |
| P1-T04 | Present Phase 1 findings to user | PM | P1-T01, P1-T02, P1-T03 | ⚪ Not Started | Approval request | |
| P1-T05 | Obtain user decisions on DEC-001 to DEC-015 | PM | P1-T04 | ⚪ Not Started | Updated DECISION_LOG.md | |

---

## Phase 2: Product Definition (Future)

| Task ID | Task | Assigned Profile | Dependencies | Status |
|---------|------|------------------|--------------|--------|
| P2-T01 | Produce PRD with acceptance criteria | Product Analyst | Phase 1 approval | ⚪ Not Started |
| P2-T02 | Define user journeys & navigation map | UX/UI Designer | P2-T01 | ⚪ Not Started |
| P2-T03 | Confirm balance model, item model, strategy | PM + User | P2-T01 | ⚪ Not Started |

---

## Phase 3: Calculation Design (Future)

| Task ID | Task | Assigned Profile | Dependencies | Status |
|---------|------|------------------|--------------|--------|
| P3-T01 | Compare optimization strategies | Budget Logic Specialist | Phase 2 approval | ⚪ Not Started |
| P3-T02 | Specify deterministic algorithm | Budget Logic Specialist | P3-T01 | ⚪ Not Started |
| P3-T03 | Demonstrate examples & edge cases | Budget Logic Specialist | P3-T02 | ⚪ Not Started |
| P3-T04 | Create unit test specifications | QA Engineer | P3-T02 | ⚪ Not Started |

---

## Phase 4: UI/UX Design (Future)

| Task ID | Task | Assigned Profile | Dependencies | Status |
|---------|------|------------------|--------------|--------|
| P4-T01 | Create navigation flow diagram | UX/UI Designer | Phase 3 approval | ⚪ Not Started |
| P4-T02 | Design system (colors, typography, spacing) | UX/UI Designer | P4-T01 | ⚪ Not Started |
| P4-T03 | Wireframe all 10+ screens | UX/UI Designer | P4-T01 | ⚪ Not Started |
| P4-T04 | Create visual previews | UX/UI Designer | P4-T03 | ⚪ Not Started |
| P4-T05 | Accessibility review | UX/UI Designer | P4-T04 | ⚪ Not Started |

---

## Phase 5: Architecture (Future)

| Task ID | Task | Assigned Profile | Dependencies | Status |
|---------|------|------------------|--------------|--------|
| P5-T01 | Select & justify tech stack | Android Architect | Phase 4 approval | ⚪ Not Started |
| P5-T02 | Define data model & Room schema | Data Specialist | P5-T01 | ⚪ Not Started |
| P5-T03 | Define modules, repositories, DI | Android Architect | P5-T01 | ⚪ Not Started |
| P5-T04 | Define backup, privacy, test approach | Security/Privacy + QA | P5-T02 | ⚪ Not Started |

---

## Phase 6: MVP Implementation (green build; runtime not device-verified)

| Task ID | Task | Assigned Profile | Dependencies | Status | Output | Evidence |
|---------|------|------------------|--------------|--------|--------|----------|
| P6-T01 | App shell & navigation | Android Developer | Phase 5 approval | 🟢 Done (code) | MainActivity/Onboarding/Dashboard | compiles (0 errors) |
| P6-T02 | Requirement list & add/edit | Android Developer | P6-T01 | 🟢 Done (code) | RequirementList/AddEdit screens | compiles |
| P6-T03 | Balance & transaction tracking | Android Developer | P6-T01 | 🟢 Done (code) | BalanceRepository/use cases | compiles |
| P6-T04 | Budget optimizer engine | Budget Logic + Android Dev | P3-T02, P6-T01 | 🟢 Done (code) | KnapsackEngine | compiles; logic audit pending |
| P6-T05 | Purchase plan results screen | Android Developer | P6-T04 | 🟢 Done (code) | PlanResultsScreen | compiles |
| P6-T06 | Purchase confirmation & expense record | Android Developer | P6-T05 | 🟢 Done (code) | PurchaseConfirmationScreen | compiles; ledger audit pending |
| P6-T07 | Dashboard & basic history | Android Developer | P6-T01 | 🟢 Done (code) | Dashboard/History screens | compiles |

---

## Phase 7: QA & Hardening (Unit tests DONE — 40 passing; Room/device ⏳)

| Task ID | Task | Assigned Profile | Dependencies | Status | Output | Evidence |
|---------|------|------------------|--------------|--------|--------|----------|
| P7-T01 | Unit test optimizer (all T-001 to T-012) | QA Engineer | P6-T04 | 🟢 Done | KnapsackEngineTest (16) | 16 passing / 0 failing |
| P7-T01b | Purchase confirmation & balance logic tests | QA Engineer | P6-T03, P6-T06 | 🟢 Done | ConfirmPurchaseUseCaseTest (13) | 13 passing / 0 failing |
| P7-T01c | Generate-plan & ceiling/format tests | QA Engineer | P6-T03, P6-T04 | 🟢 Done | GeneratePlanUseCaseTest (7) | 7 passing / 0 failing |
| P7-T01d | Balance observe/getBalance mode tests | QA Engineer | P6-T03 | 🟢 Done | BalanceRepositoryImplTest (4) | 4 passing / 0 failing |
| P7-T01e | Phase 7A commit + tag + docs | PM | P7-T01..01d | 🟢 Done | commit 26a8379, tag milestone-phase7a-core-tests | locked, clean status |
| P7-T05 | Phase 7B: Local JSON Export/Import & Delete All Data | Data Specialist + Android Dev | PM audit approval | 🟢 Done (committed + tagged) | BackupRepositoryImpl/CsvExporter/JsonBackupSerializer + DAOs + SettingsVM/Screen + 7 tests | commit 769afa5, tag milestone-phase7b-export-import, 47/47 tests, clean status |
| P7-T06 | Phase 8 Realme RMX3997 install + startup smoke + end-to-end QA | QA Engineer | P7-T05, device 192.168.1.15:5555 | 🟢 GREEN / COMPLETE — full Layer B device E2E verified; 0 fatal exceptions; 9/9 SQLite instrumented | adb install/launch/logcat; device QA report; 9/9 instrumented | final APK SHA-256 2b576683…; commit 617bd37 + tag milestone-phase8-device-e2e |

---

## Phase 8: APK & Handoff / Device E2E (GREEN / COMPLETE on Realme RMX3997, Android 16)

| Task ID | Task | Assigned Profile | Dependencies | Status | Output | Evidence |
|---------|------|------------------|--------------|--------|--------|----------|
| P8-T01 | Create verified test APK | Build/Release Engineer | Phase 7 approval | 🟢 Done — fresh debug APK, commit 617bd37 + tag milestone-phase8-device-e2e | app-debug.apk | SHA-256 2b576683afeea8d869a6fe7f3318965e29208d9a07dd964f9d9391c6278c828f; 47/47 JVM + 9/9 Layer A SQLite instrumented passing |
| P8-T05 | Install APK + launch + startup logcat smoke on Realme RMX3997 (192.168.1.15:5555) | QA Engineer | P8-T01, device online | 🟢 GREEN — install Success, Dashboard direct ₹10000, PID 15489, 0 AndroidRuntime:E fatal exceptions | adb install/launch/pidof/dumpsys/logcat | Hilt fix 617bd37; APK 2b576683… verified |
| P8-T06 | Full Layer B device E2E on RMX3997 (Onboarding ₹10000, Back-stack, History +₹10000, Settings clickable/CSV SAF/Delete All cancel, Dashboard live Planned ₹1500, force-stop persistence) | QA Engineer | P8-T05, device online | 🟢 GREEN / COMPLETE — all sub-steps verified | device QA report | Onboarding ₹10000, History +₹10000, Settings/CSV/Delete-All cancel OK, Dashboard Planned ₹1500, force-stop→relaunch PID 15489 ₹10000+₹1500, 0 fatal exceptions |
| P8-T07 | Phase 8 milestone tag + docs lock | PM | P8-T01..T06 | 🟢 Done — commit 617bd37 + tag milestone-phase8-device-e2e; docs committed separately | tag milestone-phase8-device-e2e | git log/tag/status verified clean |
| P8-T08 | Phase 8 retest fixes (4 remaining live retest issues) on fix/phase8-retest-bugs | PM + Android Dev | P8-T07, device online | 🟢 Done — code commit c1ca411 (7 files, +146/−71) + docs commit + tag milestone-phase8-retest-fixes; prior 4 milestone tags untouched | fix commit c1ca411, tag milestone-phase8-retest-fixes, APK SHA-256 dcff1394… | self-check: 47/47 JVM + 9/9 instrumented green after final edit; live RMX3997 all 4 PASS (#1 Add Requirement, #2 Generate Plan→plan_results no crash, #3 Add Money ₹10500, #4 Dark Theme) + cold-relaunch ₹10500 preserved + 0 fatal exceptions (logcat AndroidRuntime:E empty) |
| P8-T02 | Deliver source project, build instructions | Build/Release Engineer | P8-T01 | ⚪ Not Started | | |
| P8-T03 | Test report & known limitations | QA Engineer | P7-T04 | ⚪ Not Started | | |
| P8-T04 | Privacy/backup explanation & user guide | PM | P8-T01 | ⚪ Not Started | | |

---

## Profile-to-Role Mapping (Using Existing Profiles)

| Specialist Role | Hermes Profile | Skills Available |
|-----------------|----------------|------------------|
| **Project Manager** | `pm` / `product-manager` | Planning, coordination, decision tracking |
| **Product Analyst** | `product-manager` | Requirements, PRD, user journeys |
| **Android Architect** | `software-architect` + `specialist-mobile-app` | Architecture, modular design, Android stack |
| **UI/UX Designer** | `ux-ui-designer-` | Wireframes, design system, accessibility |
| **Budget Logic Specialist** | `data-analytics-engineer` | Algorithm design, calculation tests |
| **Android Developer** | `specialist-mobile-app` + `frontend-engineer` | Kotlin, Compose, Room, implementation |
| **Data Specialist** | `data-analytics-engineer` | Data model, Room, persistence, backup |
| **QA Engineer** | `qa-engineer` | Unit/UI/regression testing, test plans |
| **Security/Privacy Reviewer** | `devops-security-engineer` | Permissions, data handling, secrets |
| **Build/Release Engineer** | `devops-security-engineer` + `environment-tooling` | Gradle, SDK, APK verification |

---

## Key Available Skills (from /media/pummy/hdd/skills/)

| Skill | Category | Relevance | Status |
|-------|----------|-----------|--------|
| `android-cli-setup` | Android | SDK, JDK, Gradle setup | ✅ Installed |
| `android-app-development` | Android | Full app dev workflow | ✅ Installed |
| `android-apk-builder` | Android | APK build & verification | ✅ Installed |
| `android-apk-buildozer` | Android | Buildozer for Kivy | ✅ Installed |
| `android-app-security-hardening` | Security | Pre-release audit | ✅ Installed |
| `software-development/test-driven-development` | Testing | TDD enforcement | ✅ Installed |
| `software-development/e2e-testing` | Testing | Playwright E2E patterns | ✅ Installed |
| `architecture-decision-records` | Architecture | ADR documentation | ✅ Installed |
| `design-md` | Design | Google DESIGN.md tokens | ✅ Installed |
| `software-development/error-handling` | Code Quality | Robust error patterns | ✅ Installed |
| `software-development/python-project-setup` | Setup | Venv, pip, patching | ✅ Installed |
| `software-development/oss-source-build` | Build | Source builds on Kali | ✅ Installed |

*91 total skills available - full list in skills directory*

---

## Phase 8 Retest Hardening — Status (2026-12-20)

**Scope:** 2-file surgical hardening of the Add/Edit Requirement save flow on branch `fix/phase8-retest-bugs`.
- `AddEditRequirementScreen.kt` — `isSaving`/`saveError` state; Save `enabled = canSave && !isSaving` + guard; coroutine awaits add/update, pops only on Success, stays on form + inline error on Failure.
- `RequirementViewModel.kt` — `updateRequirement` try/catch → returns `Result.Failure` (no throw).

**Root-cause note:** earlier "requirements 0 rows while Plan showed ₹1200" was a WAL-checkpoint / tap-coordinate artifact, NOT an app persistence bug.

**Verified on CPH2579 (Android 15):** Onboarding ₹10000 · Add Money ₹10500 · Generate Plan results · Dark Theme + cold relaunch · SQLite-proven T9/T10 persistence (id1/id2, ₹1200/Transport/PLANNED) after force-stop+relaunch · `AndroidRuntime:E` empty (0 lines).
**Final APK SHA-256:** `3ff3ede2c1f21f6a48c8f3d3a33bbaf7dd445bf7e68ef9cb328c6c450c06e50e` (47/47 JVM + assembleDebug exit 0).
**Git:** code commit "fix: harden Add/Edit Requirement save flow…" + separate docs commit "docs: record Phase 8 retest hardening and CPH2579 Android 15 verification"; new lightweight tag `milestone-phase8-retest-hardened`; `milestone-phase8-retest-fixes` + prior 4 tags untouched.

---

## Phase 9 Manual UX Polish — Status (2026-12-20)

**Scope:** 4 UX fixes committed on `fix/phase9-manual-ux-polish` from `7dbe13a` (`milestone-phase8-retest-hardened`). Code commit `6b144fb` "fix: Phase 9 UX polish (Requirements search/back, History dropdown, Planner budget priority, Settings rows)" — 12 files (+382/−73). Docs commit (separate) records this; new lightweight tag `milestone-phase9-manual-ux-polish`. Prior 6 milestone tags untouched.

### The 4 fixes + verification
| Fix | What changed | Verified |
|-----|--------------|----------|
| Requirements (search/back) | Search bar + filter + back nav; filter extracted to pure `filterRequirements()`; `seedRequirements()` test helper; ui-test dep in build.gradle.kts | ✅ on-device: search "Test" shows, "Testzzz" hides card + no-match + Clear; add persisted |
| History (category dropdown) | Dropdown anchoring/selection fix | ✅ code + 9 Phase-8 regression instrumented pass |
| Planner Results (Priority First) | Budget-fitting prioritized subset on generate (toggle for remaining) | ✅ unit: ₹300 budget picks HIGH ₹250 only (fixed paise/rupees test bug) |
| Settings (rows/Currency) | Removed back-arrow icons from action rows; fixed Currency row (INR-only) | ✅ 11/11 instrumentation (9 reg + 2 UI shell) exit 0 |

### Tests added
- `RequirementViewModelSearchTest.kt` — 5 new unit tests (empty, case-insensitive, category/status, no-match, compose filter+search).
- `RequirementSearchUiTest.kt` — 2 UI shell tests (search field + Back present; no crash). NOTE: bare Compose `setContent` host doesn't compose LazyColumn items here → filtering logic covered by unit test, not item-based UI assertions.
- `GeneratePlanUseCaseTest.kt` — fixed my paise/rupees bug (`overrideBalance` is paise; ₹300 budget correctly picks HIGH ₹250 only).

### Verification
- Unit: BUILD SUCCESSFUL (all pass).
- Instrumentation `:app:connectedDebugAndroidTest`: **11/11 PASS** (9 Phase-8 regressions + 2 UI shell), exit 0.
- CPH2579 (Android 15) smoke: fresh APK → onboarding → Dashboard → Requirements: add "Test" persisted; search filters correctly.
- **Input-contamination root note:** earlier manual "add didn't persist" was `adb input text` space/stray-keyevent corruption (name→"Test", price→"100003"), NOT an app bug — clean input persisted. No code change.

### Final APK
- Fresh debug APK SHA-256: **`7da09b5d527cddaeab615052e7e45ffb71ad10471d11a23f470677d10d278b3f`** (differs from pre-fix `3ff3ede2…`).

### Git lock
- Code commit `6b144fb` + docs commit "docs: record Phase 9 manual UX verification and milestone lock" + lightweight tag `milestone-phase9-manual-ux-polish` on HEAD. Clean status, no temp/stray files. No Gradle/ADB run during commit step (per instructions).

---

## Phase 9.1 Functional Fixes — Status (2026-12-20)

**Branch:** `fix/phase9.1-functional-fixes` (base `7c8b8ef`). Code commit `08a0ece` "fix: Phase 9.1 functional fixes (Planner deterministic ordering, Requirements reactive refresh, History dropdown anchors)" — 7 files, +352/−89. Docs commit (separate) "docs: record Phase 9.1 verification and milestone lock". New lightweight tag `milestone-phase9.1-functional-fixes` on final HEAD; prior 7 milestone tags untouched.

### The 3 fixes + verification
| # | Fix | What changed | Verified |
|---|-----|--------------|----------|
| P0 | Planner deterministic ordering | `KnapsackEngine.kt` — reorder-only sort (selection logic intact); fixed paise/rupees display-order bug in GeneratePlanUseCaseTest | ✅ P0 planner ₹5000 math/ordering correct |
| P1 | Requirements reactive refresh | `RequirementViewModel.kt` — `combine(observeAll, filterFlow, sortFlow)`; seeded via `useLedger=false` + `advanceUntilIdle` + Dispatchers rule in tests | ✅ P1 requirements reactive refresh ✅ |
| P1 | History dropdown anchors | `HistoryScreen.kt` — `Box{weight(1f)}` + `OutlinedButton` trigger + `DropdownMenu` (replaces `TextField(readOnly)+clickable`+sibling menu) | ✅ Live PASS on CPH2579: Category opens (10 items), filters (Transport → "No transactions yet"); Type opens (All/Income/Expense/Adjustment), filters (Income → empty). 0 dropdown AndroidRuntime exceptions |

### Tests added / updated
- `HistoryViewModelFilterTest.kt` — new unit tests (category, type, combination filtering).
- `RequirementViewModelReactiveTest.kt` — new unit tests (reactive refresh via combine).
- `GeneratePlanUseCaseTest.kt` — fixed my paise/rupees bug (overrideBalance is paise; ₹300 budget → HIGH ₹250 only).

### Verification
- Unit: BUILD SUCCESSFUL — **61/61** passing (`:app:testDebugUnitTest`).
- Instrumentation: **11/11 PASS** (`:app:connectedDebugAndroidTest`, exit 0) — 9 Phase-8 regressions + 2 UI shell, from the run before the UI-only History anchor change (UI logic covered by HistoryViewModelFilterTest + live device).
- **CPH2579 (192.168.1.4:5555) live:** Category dropdown opens (All/Food/Transport/Shopping/Bills/Entertainment/Health/Education/Other/Purchase) → Transport filters → "No transactions yet" ✅. Type dropdown opens (All/Income/Expense/Adjustment) → Income filters → empty ✅. No AndroidRuntime exceptions from dropdown interaction.
- **APK SHA-256:** `e005dd98005bfe09985db063c6c06a1bcbd204ba08297c66b91d65bb142c7a1f` (17,815,335 bytes; rebuilt after HistoryScreen anchor fix, installed on CPH2579).

### Logcat note (separate backlog)
86 FATAL entries in `logcat -d -s AndroidRuntime:E` are a pre-existing onboarding navigation crash (`Restoring the Navigation back stack failed ... destination -152075005 cannot be found ... startDestination=AppRoute$Onboarding` at `MainActivity.kt:58`) at app launch BEFORE History. Not caused by this fix. → Separate backlog item (onboarding nav restore), out of scope for Phase 9.1.

### Git lock
Code commit `08a0ece` + docs commit "docs: record Phase 9.1 verification and milestone lock" + lightweight tag `milestone-phase9.1-functional-fixes` on final HEAD. Clean status, no Gradle/ADB run during commit step (per instructions). `/tmp/ctxmode_inspect` removed; `/home/pummy/tools/context-mode` retained (external context-mode MCP setup).

---

## Phase 9.3 Purchase Planner Budget-Propagation Fix — Done (2026-12-21)

**Branch:** `fix/phase9.3-planner-results` (base `9e9fc59`). Code commit `c5d2cd2` "fix: Phase 9.3 pass planner budget nav arg to PlanResultsScreen". Docs commit (separate). Lightweight tag `milestone-phase9.3-planner-results` on final HEAD; prior 8 milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| Fix budget not reaching PlanResults (root cause: fresh hiltViewModel() reset to full balance) | ✅ Done | c5d2cd2 (3 prod files) |
| Add ViewModel regression test (budget "500" -> overrideBalance 50000 -> MAX_ITEMS) | ✅ Done | PlannerViewModelTest.kt (new) |
| 69/69 JVM unit tests pass | ✅ Done | :app:testDebugUnitTest exit 0 |
| Live CPH2579: MAX_ITEMS + PRIORITY_FIRST, Budget ₹500, 10 requirements | ✅ Done | Available ₹500 / Total ₹130 / Remaining ₹370 / 5 items, no over-budget item, both strategies |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- Engine already correct; defect was UI wiring (results VM regenerated on full balance). No engine logic changed.
- Final APK SHA-256 `0e53c700324e7e33465bc89d1cb9d10e928f28f91d549206b9457dc688c1782d`.
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.

---

## Phase 9.4 Onboarding Back-Stack Crash Fix — Done (2026-12-21)

**Branch:** `fix/phase9.4-onboarding-backstack`. Code commit `503b9da` "fix: Phase 9.4 register ComposeNavigator and DialogNavigator on process-death fresh NavHostController". Docs commit (separate) "docs: record Phase 9.4 onboarding back-stack fix and milestone lock". Lightweight tag `milestone-phase9.4-onboarding-backstack` on final HEAD; all 9 prior milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| Fix process-death back-stack restore crash (`Restoring the Navigation back stack failed`) | ✅ Done | 503b9da — fresh controller on process death, `rememberNavController()` otherwise |
| Register ComposeNavigator + DialogNavigator on fresh controller | ✅ Done | 503b9da — fixes "Could not find Navigator with name dialog" on purchase_confirmation |
| 69/69 JVM unit tests pass | ✅ Done | :app:testDebugUnitTest exit 0 (no new tests) |
| Live CPH2579 am force-stop / depth 2+3, rotation verification (0 fatals) | ✅ Done | 0 "Restoring the Navigation" crashes, 0 FATAL EXCEPTIONs; correct landing |
| Caveat: Confirm Purchase -> purchase_confirmation dialog click-through not directly completed (empty plan generated) | ⚠️ Note | Noted for quick manual check with >=1 item |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- Root cause: restored back stack invalid on process death; plus missing `dialog` navigator. Fix distinguishes process death (fresh controller) from rotation (normal restore) via `@Volatile wasConfigChange` in `onDestroy()`.
- Main file: `MainActivity.kt` (+37/−1).
- Caveat: dialog click-through not directly completed live — empty plan produced during test run. Quick manual check: generate plan with >=1 item, tap "✓ Confirm Purchase".
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.

---

## Phase 9.5 Plan Results UI-Only Polish — Done (2026-12-21)

**Branch:** `fix/phase9.5-plan-results-ui`. Code commit `0fd718f` "fix: Phase 9.5 single LazyColumn scroll and compact Re-plan panel on PlanResultsScreen". Docs commit (separate) "docs: record Phase 9.5 Plan Results UI polish and milestone lock". Lightweight tag `milestone-phase9.5-plan-results-ui` on final HEAD; all 10 prior milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| Remove nested Buy Now `LazyColumn` — single scroll container (items scroll with main screen) | ✅ Done | 0fd718f — single `LazyColumn` for whole body |
| Replace bulky Re-plan Card with compact 2-row panel | ✅ Done | 0fd718f — budget+Re-plan row / Include remaining row |
| 69/69 JVM unit tests pass | ✅ Done | :app:testDebugUnitTest exit 0 (no new tests) |
| Live CPH2579: scroll confirms single container + compact Re-plan present, 0 fatals | ✅ Done | scroll summary/Re-plan -> "Why this plan" -> "Compare All"; logcat AndroidRuntime:E 0 |
| APK SHA-256 03dcf92b… (17,733,818 bytes) | ✅ Done | installed on CPH2579 (uninstall first — signing-key mismatch) |
| Caveat: 0 selected items live for ₹5003 requirement — populated Buy Now multi-row scroll spot-check note | ⚠️ Note | Noted for final walkthrough |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- UI-only on `PlanResultsScreen.kt` (+156/−146); no changes to KnapsackEngine, budget nav args, MainActivity, or ViewModel math.
- Removed nested Buy Now `LazyColumn`; whole body is a single `LazyColumn`. Compact Re-plan = 2 rows.
- Caveat: live plan returned 0 selected items for ₹5003 requirement (plan-engine/edge case, not UI) — populated Buy Now multi-row scroll can be spot-checked in final walkthrough.
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.

---

## Phase 9.6 Dashboard Footer Polish — Done (2026-12-21)

**Branch:** `fix/phase9.6-dashboard-footer`. Code commit `1994a96` "fix: Phase 9.6 Dashboard footer labels, insets, and spacing". Docs commit (separate) "docs: record Phase 9.6 Dashboard footer polish and milestone lock". Lightweight tag `milestone-phase9.6-dashboard-footer` on final HEAD; all 11 prior milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| Footer labels/spacing/touch targets (11sp `footerLabel()`, 24dp icons, semi-bold selected, maxLines 1 + ellipsis) | ✅ Done | 1994a96 — DashboardScreen.kt footer only |
| `navigationBarsPadding()` on NavigationBar + content Box (nav-bar/gesture inset handling) | ✅ Done | 1994a96 |
| Content Box padding -> horizontal=16.dp, vertical=8.dp (spacing/alignment) | ✅ Done | 1994a96 |
| 69/69 JVM unit tests pass | ✅ Done | :app:testDebugUnitTest exit 0 (no new tests) |
| Live CPH2579: footer renders cleanly + tab switching Dashboard->History->Settings->Requirements->Dashboard all correct, 0 fatals | ✅ Done | logcat AndroidRuntime:E 0 (0 AndroidRuntime lines) |
| APK SHA-256 adf1edb004… (17,800,259 bytes) | ✅ Done | installed on CPH2579 (retained data OK — same signing key) |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- UI-only on `DashboardScreen.kt` (+41/−5); no changes to KnapsackEngine, MainActivity, PlanResultsScreen.kt, or ViewModel math.
- Footer changes: spacing (16/8 padding), labels/touch targets (11sp footerLabel + 24dp icons), insets (navigationBarsPadding on bar + content).
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.

---

## Phase 9.7 PlanResultsScreen Re-plan Button — Done (2026-12-21)

**Branch:** `fix/phase9.7-replan-button`. Code commit `6262d2a` "fix: Phase 9.7 replace inline Re-plan card with AlertDialog button on PlanResultsScreen". Docs commit (separate) "docs: record Phase 9.7 PlanResultsScreen Re-plan button and milestone lock". Lightweight tag `milestone-phase9.7-replan-button` on final HEAD; all 12 prior milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| Remove inline 2-row Re-plan card from LazyColumn body | ✅ Done | 6262d2a |
| Add single compact OutlinedButton Re-plan + AlertDialog (Budget field + Include remaining toggle + Apply/Cancel) reusing setBudgetPaise/generatePlans | ✅ Done | 6262d2a |
| Remove unused replanBudget/onReplanBudgetChange params | ✅ Done | 6262d2a |
| 69/69 JVM unit tests pass | ✅ Done | :app:testDebugUnitTest exit 0 (no new tests) |
| Live CPH2579: no inline panel, single button present, tap opens dialog, Apply re-plans, 0 fatals | ✅ Done | logcat AndroidRuntime:E 0; uiautomator dump flakiness noted |
| APK SHA-256 1aadda66… (17,901,444 bytes) | ✅ Done | installed on CPH2579 |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- UI-only on `PlanResultsScreen.kt` (+80/−69); no changes to KnapsackEngine, MainActivity, DashboardScreen.kt, or ViewModel math.
- Re-plan flow: button -> AlertDialog (Budget + Include remaining + Apply/Cancel) -> Apply calls setBudgetPaise/generatePlans (null for full balance when toggle on).
- Flakiness: intermittent uiautomator dump partial captures / transient mCurrentFocus=null during live run; flow verified with full dumps.
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.

---

## Release/signing-r8 — Done (2026-12-21)

**Branch:** `release/signing-r8` (from `master` @ `071bbc3`). Code commit `f5e7ef5` "build: enable R8 minify, resource shrinking, and env-based release signing". Docs commit (separate) "docs: record release/signing-r8 build and v1.0 release-ready lock". Lightweight tag `milestone-v1.0-release-ready` on final HEAD; all 13 prior milestone tags untouched.

### Task / status
| Task | Status | Evidence |
|------|--------|----------|
| New `app/proguard-rules.pro` (conservative Kotlin/Compose/Hilt/Room keep rules) | ✅ Done | f5e7ef5 (68 lines) |
| `signingConfigs.create("release")` from env/local.properties, unsigned-no-crash fallback | ✅ Done | f5e7ef5 |
| Enable `isMinifyEnabled = true` (+ `isShrinkResources = true`) on release | ✅ Done | f5e7ef5 |
| `testDebugUnitTest` + `assembleRelease` BUILD SUCCESSFUL | ✅ Done | exit 0 |
| 69/69 unit tests pass | ✅ Done | 0 failures/0 skipped |
| No R8/minify warnings | ✅ Done | log clean |
| Release APK 9,589,908 bytes, SHA `ceb1400a…`, signed v2/1 signer | ✅ Done | apksigner verify |
| Update docs (PROJECT_STATUS/CHANGE_LOG/TASK_BOARD/RISKS_AND_ISSUES) + tag | ✅ This commit | see git lock |

### Notes
- Build config only; no Kotlin source / KnapsackEngine / ViewModel math / UI changes; no secrets committed (keystores + local.properties gitignored).
- **Keystore note:** current build signs with the repo `debug.keystore` fallback (no dedicated release key configured) — shareable/buildable but not production-identical; supply `KS_PATH`/`STORE_PASSWORD`/`KEY_ALIAS`/`KEY_PASSWORD` (env or gitignored local.properties) to switch to a real release key.
- No Gradle build / ADB run during this commit step (per instructions). Clean status after commit.
