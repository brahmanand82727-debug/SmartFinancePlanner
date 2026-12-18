# Smart Finance & Purchase Planner --- Android App Engineering Brief

**Document type:** Product Requirements & Engineering Brief (Draft
v0.1)\
**Purpose:** Give an AI development agent a complete, structured
starting point for analyzing, designing, validating, and building an
Android application.\
**Status:** Initial draft based on the user's stated problem.
Unconfirmed details are marked as decisions to clarify.\
**Important:** This app is for personal finance tracking and purchase
planning. It must not execute purchases, payments, trades, or financial
transactions on the user's behalf.

------------------------------------------------------------------------

## 1. Master Instructions for the AI Agent

Act as a senior product architect, business analyst, Android engineer,
UI/UX designer, QA engineer, and technical project manager.

Your task is to turn the problem described in this document into a
professional, reliable, user-friendly Android application.

### Rules

1.  First understand and analyze the user's real problem; do not jump
    straight into coding.
2.  Preserve every requirement, decision, question, and change in a
    Requirements Log.
3.  Do not silently invent requirements. Mark assumptions clearly and
    ask the user to confirm important decisions.
4.  Keep responses concise, but make project artifacts, specifications,
    and technical explanations complete.
5.  Show a screen-by-screen UI plan and visual preview before
    implementation. Obtain approval before treating designs as final.
6.  Validate the core budget calculation with multiple examples, edge
    cases, and test cases before building the UI around it.
7.  Recommend a practical, maintainable architecture and explain
    trade-offs in plain language.
8.  Build in stages, test each stage, and report what is complete, what
    is pending, and what needs user input.
9.  The user wants an Android application solution. Do not assume the
    user will write code manually; prefer an AI-assisted,
    low-code/no-code or agent-driven workflow where feasible. Explain
    any unavoidable technical steps.
10. Do not claim the app is production-ready until functionality,
    privacy, reliability, accessibility, and release checks have been
    completed.
11. Do not lose context or previously approved requirements when
    updating the design.
12. Before making a major change, summarize its impact and ask for
    approval if it changes the agreed scope.

------------------------------------------------------------------------

## 2. Product Vision

Create an Android app that helps a person:

-   Track their available money and financial activity.
-   Maintain a list of things they want or need to buy in the future.
-   Add each item with its name, price, category, priority, and other
    useful details.
-   Enter or update the amount of money currently available for
    purchases.
-   Automatically calculate which items can be purchased within that
    amount.
-   Show a useful purchase combination, not merely a simple price sort.
-   Explain which items are recommended to buy now, which should wait,
    and why.
-   Show total selected cost, remaining balance, and items not selected.
-   Recalculate results whenever the user changes the balance, item
    price, list, or priority.

### Main value

The app should answer:

**"Given the money I have right now and the things I need or want to
buy, what is the most useful combination I can afford, what should I buy
first, and what should I postpone?"**

------------------------------------------------------------------------

## 3. Main User Scenario

A user has ₹100 available and enters a future purchase list containing
ten items. The items have different prices---for example ₹5, ₹10, ₹20,
₹50, and ₹100---and different levels of importance.

The app should:

1.  Read the available balance.
2.  Read the saved requirement list.
3.  Consider prices and user-defined priorities.
4.  Calculate combinations that fit within ₹100.
5.  Recommend a sensible set of purchases.
6.  Display the items that can be purchased now.
7.  Display items that should be postponed.
8.  Show the total cost of the recommended items.
9.  Show the money remaining after the recommended purchase.
10. Explain the reason for its recommendation.
11. Recalculate when the user edits the balance, prices, or priorities.

The app must not assume that the most expensive items are always the
most important, or that buying the largest number of cheap items is
always the best result.

------------------------------------------------------------------------

## 4. Core Modules

### 4.1 Dashboard

The home screen should provide a quick overview:

-   Current available balance.
-   Total planned requirement value.
-   Number of saved items.
-   Number of items currently affordable.
-   Recommended purchase total.
-   Estimated remaining balance after recommended purchases.
-   Quick actions: Add Money, Add Expense, Add Requirement, Plan
    Purchases.
-   Entry points to Requirement List, Purchase Plan, Finance History,
    and Settings.

Use clear cards, readable numbers, and a clean mobile-first layout.

### 4.2 Finance & Balance Tracking

The user should be able to record financial activity manually.

Initial suggested transaction types:

-   Money added / income.
-   Expense / money spent.
-   Balance adjustment.
-   Refund or money returned (optional; confirm with user).

Suggested transaction fields:

-   Transaction ID.
-   Date and time.
-   Type.
-   Amount.
-   Category.
-   Description / note.
-   Optional linked requirement item.
-   Optional payment method (confirm whether needed).

The app should calculate the balance from recorded activity, or use a
clearly documented opening/current balance approach. The agent must
propose the safest and simplest model and explain how corrections work.

Do not connect to a bank account, read SMS messages, or import financial
statements automatically unless the user explicitly approves that
feature and its privacy implications.

### 4.3 Requirement / Wishlist List

The user can create a list of future purchases.

Suggested item fields:

-   Item ID.
-   Item name.
-   Expected price.
-   Quantity.
-   Total price (calculated).
-   Category.
-   Priority: Critical / High / Medium / Low.
-   Requirement type: Need / Want (suggested; confirm).
-   Desired purchase date (optional).
-   Notes.
-   Status: Planned / Recommended / Purchased / Deferred / Cancelled.
-   Date created and last updated.

User actions:

-   Add an item.
-   Edit an item.
-   Delete or archive an item.
-   Mark item as purchased.
-   Change priority.
-   Change price or quantity.
-   Search, filter, and sort the list.
-   Add several items without leaving the list.

The app should show both the individual item price and the total price
when quantity is greater than one.

### 4.4 Smart Purchase Planner --- Main Feature

This is the most important module.

Inputs:

-   Available balance.
-   Requirement items.
-   Item prices and quantities.
-   Priority levels.
-   Optional user preferences, such as minimum reserve, target purchase
    date, or focus on essential needs.

Outputs:

-   Recommended items to buy now.
-   Items that fit the balance but are lower priority.
-   Items to postpone.
-   Total recommended spending.
-   Remaining balance.
-   Items not selected and their total value.
-   A short explanation of why this combination was chosen.
-   Alternative plans, if useful.

#### Required calculation behavior

-   Never recommend a combination whose total cost exceeds the usable
    budget.
-   Allow the user to set aside a reserve amount, if that option is
    enabled.
-   Handle zero, negative, missing, or invalid prices safely.
-   Handle duplicate items and quantities clearly.
-   Avoid recommending already-purchased or cancelled items.
-   Respect user priorities, while showing when a priority-based choice
    costs more or buys fewer items.
-   Recalculate after any relevant change.
-   Make the recommendation understandable, not a mysterious AI
    decision.

#### Optimization approach

The agent must compare suitable approaches and recommend one:

-   **Priority-first:** maximize the importance of purchased items.
-   **Maximum item count:** buy the largest number of items within the
    budget.
-   **Maximum value / weighted benefit:** maximize a user-defined score
    or usefulness.
-   **Balanced plan:** consider priority, number of items, and remaining
    balance.
-   **Manual selection:** user chooses items and app validates
    affordability.

A mathematical optimization method such as a 0/1 knapsack or bounded
knapsack may be appropriate, depending on whether each item can be
purchased once or in multiple quantities. Explain the selected method in
simple language.

Do not use an opaque AI/LLM answer as the sole source of arithmetic. The
budget calculation must be deterministic, testable, and accurate. AI may
help explain or summarize results, but a verified calculation engine
should determine totals and affordability.

### 4.5 Purchase Plan Results Screen

Show the result in a clear format.

Suggested sections:

**Available for purchases** - Current balance. - Optional reserved
amount. - Usable budget.

**Recommended to buy now** - Item name. - Quantity. - Price. -
Priority. - Selection reason.

**Plan summary** - Recommended total. - Remaining amount. - Number of
selected items.

**Buy later** - Items not selected. - Price. - Priority. - Why they were
postponed, where possible.

Actions:

-   Accept plan.
-   Edit selection.
-   Recalculate.
-   Save plan.
-   Mark purchased after user confirms actual purchase.
-   Compare alternative plans.

The user must remain in control; the app only recommends and tracks.

### 4.6 Finance History & Reports

Suggested reports:

-   Money added over time.
-   Spending over time.
-   Current balance history.
-   Spending by category.
-   Planned purchases vs completed purchases.
-   Requirement list total.
-   Purchased items and actual cost.
-   Difference between expected and actual prices.

Suggested date filters:

-   Today.
-   This week.
-   This month.
-   Custom date range.

Export options such as CSV or Excel may be added later, subject to scope
approval.

### 4.7 Notifications and Reminders (Optional Future Module)

Potential functions:

-   Reminder to review planned purchases.
-   Reminder for a desired purchase date.
-   Low balance notification.
-   Reminder to update finance records.

This module is not part of the confirmed core unless the user approves
it.

------------------------------------------------------------------------

## 5. Proposed Screen List

The agent must create a screen-by-screen wireframe and visual design for
user approval.

1.  **Welcome / Onboarding**
    -   Explain app purpose.
    -   Choose currency (initial default may be INR ₹).
    -   Set opening balance or enter first transaction.
    -   Explain data storage and privacy.
2.  **Dashboard**
    -   Balance summary.
    -   Requirement overview.
    -   Purchase planning quick action.
    -   Finance history quick action.
3.  **Requirement List**
    -   All planned items.
    -   Search, filter, sort.
    -   Add item button.
    -   Item count and total planned cost.
4.  **Add / Edit Requirement**
    -   Name, price, quantity, category, priority, need/want, optional
        date, notes.
    -   Save and cancel actions.
    -   Input validation.
5.  **Available Balance / Finance Entry**
    -   Add income, expense, adjustment.
    -   Transaction details.
    -   Updated balance preview.
6.  **Purchase Planner Inputs**
    -   Available balance.
    -   Optional reserve.
    -   Plan mode (priority-first, maximum items, balanced, etc.).
    -   Generate plan action.
7.  **Purchase Plan Results**
    -   Buy now.
    -   Buy later.
    -   Total selected cost.
    -   Remaining balance.
    -   Reasons and alternatives.
8.  **Purchase Confirmation**
    -   Confirm actual purchased items.
    -   Enter actual price if it differs.
    -   Record transaction.
    -   Update item status and balance.
9.  **Finance History / Analysis**
    -   Transactions and summaries.
    -   Date and category filters.
10. **Settings**
    -   Currency.
    -   Default purchase strategy.
    -   Reserve amount preference.
    -   Data backup/export options.
    -   Privacy and notification settings.

The final screen list may change after requirements discovery. The agent
must show a visual preview of each screen, not just describe it in text.

------------------------------------------------------------------------

## 6. UI / UX Requirements

-   Professional, modern Android design.
-   Mobile-first layout.
-   Clear hierarchy and readable text.
-   Fast item entry with minimal typing.
-   Large, clear primary actions.
-   Consistent spacing, colors, icons, and typography.
-   Use ₹ formatting for INR, while keeping currency extensible if
    needed.
-   Avoid clutter and unnecessary charts on the main screen.
-   Show empty states, loading states, validation errors, and success
    feedback.
-   Provide confirmation before destructive actions.
-   Keep all important information understandable to a non-technical
    user.
-   Accessibility: readable contrast, scalable text, touch-friendly
    controls, and labels for screen readers.
-   Support light/dark mode if practical; confirm scope.

------------------------------------------------------------------------

## 7. Data, Privacy, and Reliability

The agent must propose a storage architecture and explain it before
implementation.

Questions to resolve:

-   Is the app single-user and offline-first?
-   Should data remain on the phone only?
-   Is cloud backup or multi-device sync required?
-   Is login required, or should the app work without an account?
-   How will backup, restore, and export work?

Privacy requirements:

-   Collect only data needed for the app.
-   Clearly explain permissions.
-   Do not access bank data, contacts, SMS, or location without a
    specific approved need.
-   Protect stored data appropriately.
-   Do not send financial information to an external AI service without
    explicit user consent.
-   Provide a way to export and back up records.
-   Provide a clear data deletion process.

The app must handle crashes, interrupted edits, and invalid inputs
without silently losing user data.

------------------------------------------------------------------------

## 8. Suggested Technical Direction

The agent should evaluate current Android development options and choose
an appropriate maintainable stack.

Potential native direction:

-   Kotlin.
-   Jetpack Compose for UI.
-   Room for local structured storage.
-   ViewModel and repository pattern.
-   Kotlin Coroutines / Flow for reactive updates.
-   WorkManager only if approved background tasks are needed.
-   Automated unit and UI testing.

These are suggestions, not mandatory choices. If an AI-assisted no-code
or low-code tool can meet the functional, data, and release
requirements, compare it honestly against native development.

Deliver a working Android app, not only a prototype or static UI mockup.

------------------------------------------------------------------------

## 9. Quality Assurance and Test Scenarios

The calculation engine must be tested independently from the UI.

### Basic budget tests

1.  Balance ₹100; items ₹10, ₹5, ₹50, and ₹100:
    -   Confirm all proposed combinations are affordable.
    -   Show the best result according to the chosen strategy.
    -   If ₹100 item is selected alone, show ₹0 remaining.
2.  Balance ₹100; items ₹60 and ₹50:
    -   Do not select both because total ₹110 exceeds budget.
3.  Balance ₹100; ten items of ₹10 each:
    -   Maximum-item strategy should be able to select all ten.
    -   Show total ₹100 and remaining ₹0.
4.  Balance ₹100; items ₹50, ₹20, ₹20, and ₹10:
    -   Confirm total ₹100 is valid.
    -   Verify selection according to priority/strategy.
5.  Balance ₹0:
    -   Do not recommend any positive-cost item.
    -   Show a useful empty plan.
6.  Item price is blank, zero, or negative:
    -   Validate input and prevent invalid recommendations.
7.  Quantity is 3 and unit price is ₹20:
    -   Total must be ₹60.
8.  User marks an item purchased:
    -   Update status and finance records correctly.
    -   Do not recommend the same item again unless the user
        deliberately adds another quantity.
9.  User changes balance from ₹100 to ₹75:
    -   Recalculate the plan and remaining amount.
10. User changes priority:
    -   Recalculate or clearly offer recalculation.
11. Reserve amount ₹20 on balance ₹100:
    -   Planner must use no more than ₹80 as purchase budget.
12. Very large lists and prices:
    -   Avoid crashes, overflow, or slow calculations.
    -   Document any practical limits.

The agent must add further tests for edge cases, data integrity, and UI
behavior.

------------------------------------------------------------------------

## 10. Development Deliverables

The AI development agent should deliver:

1.  Requirements analysis and approved scope.
2.  Product Requirements Document (PRD/PDR; clarify preferred meaning
    with user).
3.  Requirements Log and Decision Log.
4.  User journeys and navigation map.
5.  Screen-by-screen UI design and visual previews.
6.  Data model and architecture document.
7.  Calculation algorithm specification.
8.  Working Android project/source code.
9.  Installable APK for testing.
10. Automated and manual test plan.
11. Test results and known limitations.
12. Setup and build instructions.
13. User guide.
14. Privacy and backup explanation.
15. Release checklist and production-readiness assessment.

If an artifact cannot be produced in the chosen tool, explain the
limitation and provide the best usable alternative.

------------------------------------------------------------------------

## 11. Project Workflow and Approval Gates

### Phase 1 --- Discovery

-   Review this brief.
-   Identify missing requirements.
-   Ask concise questions in small batches.
-   Maintain a Requirements Log.
-   Do not start implementation.

### Phase 2 --- Product Definition

-   Confirm target user and main use cases.
-   Confirm balance model, item model, and purchase strategy.
-   Produce PRD/PDR and acceptance criteria.
-   Obtain user approval.

### Phase 3 --- Calculation Design

-   Compare optimization strategies.
-   Specify the deterministic algorithm.
-   Demonstrate examples, expected results, and edge cases.
-   Obtain approval.

### Phase 4 --- UX / UI

-   Create navigation flow.
-   Design each screen.
-   Show visual previews.
-   Revise based on feedback.
-   Obtain approval.

### Phase 5 --- Architecture

-   Select stack and data storage.
-   Define modules, data models, privacy, backup, and test approach.
-   Obtain approval.

### Phase 6 --- Implementation

-   Build incrementally.
-   Keep a progress log.
-   Provide testable builds at agreed milestones.
-   Do not claim incomplete functions are finished.

### Phase 7 --- QA

-   Run calculation, data integrity, UI, and device tests.
-   Report defects and resolve critical issues.
-   Confirm acceptance criteria.

### Phase 8 --- Release

-   Produce APK and project artifacts.
-   Explain installation, backup, updates, and limitations.
-   Distinguish prototype, beta, and production-ready status honestly.

------------------------------------------------------------------------

## 12. Requirements Log Template

Maintain this table throughout the project.

  -------------------------------------------------------------------------------
  ID             Requirement /     Status         Source         Notes
                 Decision                                        
  -------------- ----------------- -------------- -------------- ----------------
  R-001          Android           Confirmed      User           Main platform
                 application                                     

  R-002          Track available   Confirmed      User           Exact finance
                 finance/balance                                 model TBD

  R-003          Create a future   Confirmed      User           
                 purchase                                        
                 requirement list                                

  R-004          Add different     Confirmed      User           Examples include
                 item prices                                     ₹5, ₹10, ₹50,
                                                                 ₹100

  R-005          Calculate         Confirmed      User           Core feature
                 affordable items                                
                 from available                                  
                 balance                                         

  R-006          Recommend what to Confirmed      User           Smart planning
                 buy now and later                               

  R-007          Show remaining    Confirmed      User           
                 balance                                         

  R-008          Recalculate after Confirmed      User           
                 list or balance                                 
                 changes                                         

  R-009          Show UI previews  Confirmed      User           Approval before
                 for each screen                                 implementation

  R-010          AI-assisted       Desired        User           Tool choice TBD
                 development                                     
                 process                                         

  R-011          Meeting reminders Mentioned      User           Separate
                 and               earlier                       scenario;
                 person-specific                                 confirm whether
                 notes                                           included in this
                                                                 app

  R-012          Cloud sync,       Undecided      Agent          Must not assume
                 login, bank                                     
                 integrations                                    
  -------------------------------------------------------------------------------

Use statuses such as Confirmed, Proposed, Undecided, Rejected,
Implemented, Tested.

------------------------------------------------------------------------

## 13. Open Questions --- Ask Before Finalizing

Ask the user these questions in a concise, organized manner. Do not
overwhelm them with a long questionnaire at once.

### Finance model

-   Is the starting amount a manually entered current balance, or should
    the app maintain income and expense transactions to calculate it?
-   Is this personal finance, household finance, business finance, or
    flexible for all?
-   Should the app work fully offline?
-   Is ₹ the only currency required initially?

### Requirement items

-   Can an item be bought multiple times, or is each list entry a
    one-time purchase?
-   Should the user set priority manually, or should the app suggest
    priority?
-   Should the user be able to split an item into partial purchases?
-   Should prices be fixed, estimated, or updated over time?

### Purchase optimization

-   What matters most: essential/high-priority items, maximum number of
    items, maximum usefulness, or a balanced recommendation?
-   Should the app always preserve a minimum amount as savings?
-   Should it show multiple plans, such as "Priority Plan," "Maximum
    Items," and "Balanced Plan"?
-   Should it explain why an item was deferred?

### Product and delivery

-   Is login needed?
-   Is cloud backup needed?
-   Does the user want an APK only, or also the full source project?
-   Which AI development platform or agent will build it?
-   Should meeting reminders and person-specific notes be part of this
    same app or a separate future module?

------------------------------------------------------------------------

## 14. Final Instruction to the Agent

Begin with Phase 1: analyze this document and return:

1.  A concise understanding of the user's problem.
2.  Confirmed requirements versus assumptions.
3.  Missing decisions that affect product design.
4.  A proposed solution and core calculation approach.
5.  A recommended screen list.
6.  A small, prioritized set of questions for the user.

Do not begin coding until the user approves the requirements,
calculation logic, and UI direction.

**Success means:** the user can enter their available money and future
purchase list, receive a correct and understandable purchase plan within
budget, track what they actually buy and spend, and trust that their
data and calculations are reliable.
