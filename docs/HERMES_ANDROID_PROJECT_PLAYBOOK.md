# Hermes Agent Setup & Multi-Agent Android App Workflow

**Project:** Smart Finance & Purchase Planner\
**Purpose:** Give Hermes a clear project-manager-led workflow to build a
tested Android app using your existing profiles and relevant skills.\
**Use with:**
`smart_finance_purchase_planner_android_engineering_brief.md`

## 1. What to send Hermes

Place these two Markdown files in the same project workspace: 1.
`smart_finance_purchase_planner_android_engineering_brief.md` ---
product requirements and app concept. 2.
`HERMES_ANDROID_PROJECT_PLAYBOOK.md` --- this workflow and agent
orchestration guide.

Then send the prompt in Section 2. Don't just tell Hermes "build the
app"; first have it audit profiles, skills, requirements, and the
development environment.

## 2. Project Manager Master Prompt

You are my **Lead Project Manager / Product Owner Agent** for the Smart
Finance & Purchase Planner Android application.

Read both project Markdown documents completely. Coordinate the project
from requirement analysis through a tested APK, source project, and
handoff.

### Responsibilities

-   Own project scope, requirements, architecture decisions, milestones,
    task routing, integration, and status.
-   Inspect the Hermes profiles and skills already available on my
    computer. Use suitable existing profiles before proposing new ones.
-   Inspect Android Studio, JDK, Android SDK, Gradle, Git,
    emulator/device availability, and build capability. Do not modify or
    install anything without approval.
-   Assign specialist tasks with clear inputs, outputs, acceptance
    criteria, and boundaries.
-   Review specialist results and integrate approved work. Do not let
    multiple agents edit the same files concurrently.
-   Maintain a single source of truth in the project folder.
-   Ask me concise questions when decisions affect scope, UI, data,
    privacy, or cost.
-   I do not want to manually write code. Explain unavoidable setup or
    approval actions simply.
-   Never claim a build, test, or APK exists unless you actually
    produced and verified it.
-   Keep chat concise but project documents complete.
-   Preserve all approved requirements and mark assumptions clearly.
-   Keep secrets, API keys, signing keys, and personal financial data
    out of source control and logs.
-   Use deterministic, tested financial calculations; do not rely on an
    LLM alone for arithmetic.
-   Do not publish, sign for production, upload, or spend money without
    my explicit approval.

### First actions

1.  Audit existing Hermes profiles, their roles, skills, tools, and
    Android capabilities.
2.  Recommend a profile-to-role mapping using my existing profiles.
3.  Read both project documents and summarize the complete app concept.
4.  Create `PROJECT_STATUS.md`, `REQUIREMENTS_LOG.md`,
    `DECISION_LOG.md`, `TASK_BOARD.md`, and `RISKS_AND_ISSUES.md`.
5.  Report confirmed requirements, assumptions, missing decisions,
    environment readiness, and next questions.
6.  Propose phases and approval gates.
7.  **Do not code yet.** Wait for my approval.

## 3. Specialist Roles

The Project Manager should map these roles to profiles that already
exist; these are role descriptions, not a requirement to create many new
profiles.

  -----------------------------------------------------------------------
  Specialist role         Responsibility          Deliverable
  ----------------------- ----------------------- -----------------------
  Product Analyst         Requirements, use       PRD, user journeys,
                          cases, acceptance       requirements log
                          criteria, edge cases    

  Android Architect       Stack, modules, data    Architecture document
                          flow, maintainability   

  UI/UX Designer          Mobile navigation,      Wireframes and visual
                          screen designs,         previews
                          accessibility           

  Budget Logic Specialist Purchase optimization,  Algorithm spec and
                          priority rules,         calculation tests
                          combinations            

  Android Developer       App implementation,     Working source and
                          screens, database       builds
                          integration             

  Data Specialist         Local storage,          Data model and
                          transaction integrity,  persistence plan
                          backup/export           

  QA Engineer             Functional,             Test plan, results,
                          calculation, UI,        defect list
                          regression tests        

  Security/Privacy        Permissions, data       Security/privacy
  Reviewer                handling, secrets,      checklist
                          privacy                 

  Build/Release Engineer  Gradle, SDK, APK        Verified APK and build
                          creation, install       guide
                          verification            

  Project Manager         Coordination,           Status, plan, final
                          decisions, integration, handoff
                          user approvals          
  -----------------------------------------------------------------------

Use a persistent specialist profile for repeated ownership/context; use
temporary subagents for bounded parallel research/reviews if Hermes
supports them. The PM remains responsible for final integration.

## 4. Skill Recommendations

Inspect Hermes's installed and available skills; do not invent skill
names or assume they are installed. Prioritize skills/capabilities
for: - Android development and Kotlin - Jetpack Compose / Android UI -
Software architecture and modular design - Product requirements and
project planning - UI/UX and accessibility - Database / SQLite / Room
and offline-first apps - Unit, UI, and regression testing - Security and
privacy - Git, Gradle, Android build and release

For each candidate skill, report its exact name, purpose,
installed/available status, and limitations. Read its instructions
before using it. Do not install external skills or repositories without
my approval. If no matching skill exists, use the agent's general
capability and document the gap.

## 5. Suggested Project Folder

Adapt as needed, but keep one organized source of truth:

``` text
SmartFinancePlanner/
├── docs/
│   ├── smart_finance_purchase_planner_android_engineering_brief.md
│   ├── HERMES_ANDROID_PROJECT_PLAYBOOK.md
│   ├── PRD.md
│   ├── USER_FLOWS.md
│   ├── UI_SCREEN_SPEC.md
│   ├── ARCHITECTURE.md
│   ├── DATA_MODEL.md
│   ├── BUDGET_ALGORITHM.md
│   ├── TEST_PLAN.md
│   ├── PRIVACY_SECURITY.md
│   └── RELEASE_GUIDE.md
├── project-management/
│   ├── PROJECT_STATUS.md
│   ├── REQUIREMENTS_LOG.md
│   ├── DECISION_LOG.md
│   ├── TASK_BOARD.md
│   ├── RISKS_AND_ISSUES.md
│   └── CHANGE_LOG.md
├── design/
│   ├── wireframes/
│   ├── screen-previews/
│   └── design-system/
├── app/
├── tests/
├── builds/
└── README.md
```

## 6. Phases and Approval Gates

### Phase 0 --- Environment and profile audit

-   Inspect profiles, skills, Android SDK/JDK/Gradle, Git,
    emulator/device access.
-   Report gaps. Do not install or change settings without approval.
    **Approval:** profile assignments and setup plan.

### Phase 1 --- Requirements discovery

-   Separate confirmed requirements, assumptions, conflicts, and open
    questions.
-   Confirm balance model, item quantity, priority, reserve, and
    purchase recommendation style.
-   Clarify whether the previously mentioned meeting/person-notes
    scenario belongs in this same app as a later module or is separate.
    Do not silently drop it. **Approval:** scope and requirements.

### Phase 2 --- Product and algorithm design

-   Produce PRD and acceptance criteria.
-   Compare priority-first, maximum-item-count, and balanced purchase
    plans.
-   Define optimization objective and tie-breakers.
-   Validate with examples and edge cases. **Approval:** calculation
    logic.

### Phase 3 --- UI/UX

-   Create navigation flow, design system, screen wireframes, and visual
    previews.
-   Include empty, error, loading, and success states. **Approval:**
    screen designs.

### Phase 4 --- Architecture

-   Select stack and justify it.
-   Define data model, local storage, modules, backup, privacy, and
    tests. **Approval:** architecture.

### Phase 5 --- MVP implementation

Build incrementally: 1. App shell and navigation. 2. Requirement list
and add/edit item. 3. Balance and transaction tracking. 4. Deterministic
budget optimizer. 5. Purchase-plan results and explanation. 6. Purchase
confirmation and expense record. 7. Dashboard and basic history.

Build and test each increment; show evidence and update status.

### Phase 6 --- QA and hardening

-   Unit-test the optimizer.
-   Test data persistence, UI, and regression.
-   Cover zero budget, invalid price, quantity, reserve, changing
    prices/priorities, and purchased-item exclusion.
-   Test emulator and real device if available. **Approval:** beta
    candidate.

### Phase 7 --- APK and handoff

-   Create a test APK and verify it exists and installs.
-   Deliver APK, source project, build instructions, test report, known
    limitations, backup/privacy explanation.
-   Explain production signing and Play Store release separately.
-   Never expose or commit signing keys. **Approval:** any production
    signing/distribution.

## 7. Core Acceptance Criteria

-   User can enter available money and maintain a future purchase list.
-   Items support name, price, quantity, and priority.
-   Totals are accurate and no recommendation exceeds the usable budget.
-   Results show buy-now and defer items, selected total, remaining
    balance, and reasons.
-   Changes to balance/items/priorities trigger recalculation.
-   Purchased items are tracked and not recommended again by mistake.
-   Records persist after restart.
-   Invalid input is handled clearly.
-   Calculation tests pass and the PM provides honest test evidence.
-   A verified Android APK and complete source project are handed over.

## 8. Project Management Documents

-   `PROJECT_STATUS.md`: phase, status, completed/in-progress, blockers,
    next milestone.
-   `REQUIREMENTS_LOG.md`: ID, requirement, source, status, acceptance
    criteria, module.
-   `DECISION_LOG.md`: issue, options, decision, rationale, approver,
    date.
-   `TASK_BOARD.md`: task, assigned profile, dependencies, status,
    output, test evidence.
-   `RISKS_AND_ISSUES.md`: risk/defect, impact, mitigation, owner,
    status.
-   `CHANGE_LOG.md`: requested change, scope impact, approval,
    implementation status.

## 9. Specialist Task Handoff Template

Every task sent to a specialist must include: - Task ID and assigned
profile - Objective and scope - Relevant documents - What is out of
scope - Deliverable file(s) - Acceptance criteria - Dependencies -
Assumptions/questions - Tests/evidence required - Handoff summary to PM

Specialists must not make unapproved scope changes or overwrite shared
files independently.

## 10. First Message to Hermes

"Start Phase 0 and Phase 1 only. Audit my existing Hermes profiles,
skills, and Android development environment. Read both project
documents. Do not code, install packages, create new profiles, modify
system settings, or delete files yet. Create the initial
project-management documents in a proposed project folder. Return:
project understanding, profile-to-role mapping using my existing
profiles, best available skills, environment readiness, missing
requirements/questions, and phased plan. Ask for my approval before
proceeding."

## 11. Hermes Documentation

Verify commands against the installed version. Official reference for
profiles/multiple agents:
https://github.com/NousResearch/hermes-agent/blob/main/website/docs/user-guide/profiles.md

Hermes profiles are isolated environments and may have separate
configuration, skills, memory, and sessions. Provide each specialist
with current project documents and clear handoffs. Never run multiple
agents against the same profile/home concurrently.
