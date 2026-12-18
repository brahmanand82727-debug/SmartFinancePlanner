# Product Requirements Document (PRD)
# Smart Finance & Purchase Planner — Android App

**Version:** 1.1
**Date:** 2026-12-17
**Status:** **READY FOR REVIEW (Rev 1.1)** — Algorithm & quantity semantics clarified per user review
**Project:** Smart Finance & Purchase Planner
**Platform:** Android (API 24+ / Android 7.0+)
**Language:** Kotlin
**UI Framework:** Jetpack Compose (Material3)

---

## 1. Executive Summary

### 1.1 Product Vision
A personal finance Android app that helps users answer: **"Given the money I have right now and the things I need or want to buy, what is the most useful combination I can afford, what should I buy first, and what should I postpone?"**

### 1.2 Core Value Proposition
- **Smart Planning:** Not a simple price sort — uses bounded knapsack optimization with priority/need weighting
- **Transparency:** Shows 3 strategy plans (Priority, Max Items, Balanced) side-by-side with explanations
- **Privacy-First:** Fully offline, no login, no cloud, no data leaves device
- **Extensible:** Modular architecture for future modules (meeting reminders, person notes, cloud sync)

### 1.3 Target User
Individual managing personal finances and future purchases — wants clarity on what they can afford now vs. later, with understandable reasoning.

---

## 2. Scope

### 2.1 In Scope (MVP)
| Area | Features |
|------|----------|
| **Finance Tracking** | Editable current balance + optional transaction log (Income/Expense/Adjustment) |
| **Requirement List** | Items with name, price, quantity, category, priority (4 levels), Need/Want type, status |
| **Purchase Planner** | 3 strategy plans: Priority-First, Max Items, Balanced — with comparison view |
| **Results & Confirmation** | Buy Now / Buy Later breakdown, total, remaining, reasons, mark purchased |
| **Data & Privacy** | Room local DB, encrypted JSON/CSV export/import, no network permissions |
| **Settings** | Currency display (INR), backup/export, privacy info |

### 2.2 Out of Scope (Post-MVP / Future)
- User-set reserve amount (roadmap)
- Cloud backup / multi-device sync
- Multi-currency support
- Payment method tracking per transaction
- Refund transaction type
- Light/Dark mode toggle
- Meeting reminders & person-specific notes (separate module)
- Login/account system
- Bank/SMS/statement auto-import

### 2.3 Future Module Slots (Architecture Ready)
- `meeting-reminders` module
- `person-notes` module
- `cloud-sync` module
- `multi-currency` module

---

## 3. User Journeys

### 3.1 Primary Journey: Plan Purchases
```
Open App → Dashboard (balance + quick stats)
  → Tap "Plan Purchases"
  → Planner Inputs: balance auto-filled, optional reserve (post-MVP), generate
  → Results: 3 plans side-by-side (Priority / Max Items / Balanced)
  → Select plan → Review Buy Now / Buy Later / Summary
  → Accept Plan → Mark items purchased → Confirm actual prices → Record transactions
  → Dashboard updates with new balance
```

### 3.2 Secondary Journeys
| Journey | Flow |
|---------|------|
| **Add Requirement** | Dashboard → Requirement List → Add → Fill fields (name, price, qty, category, priority, Need/Want, date, notes) → Save |
| **Edit Balance** | Dashboard → Tap balance → Edit current balance → Save (optionally log as adjustment) |
| **Log Transaction** | Dashboard → Finance History → Add → Income/Expense/Adjustment → Fill → Save |
| **View History/Reports** | Dashboard → Finance History → Filter by date/category → View summaries |
| **Backup/Restore** | Settings → Export Data → Save JSON/CSV → (later) Import Data → Restore |

### 3.3 Onboarding Journey (First Launch)
```
Welcome Screen → Explain app purpose → Set opening balance → Choose currency (INR default) → Privacy notice → Dashboard
```

---

## 4. Functional Requirements

### 4.1 Finance & Balance Tracking (FR-BAL)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-BAL-01 | App stores editable "Current Balance" | User can view and edit balance on Dashboard; persists across restarts |
| FR-BAL-02 | Optional transaction log | User can add Income/Expense/Adjustment entries; each has datetime, amount, category, description, linked requirement (optional) |
| FR-BAL-03 | Balance calculation | **Ledger mode (default):** balance = sum(INCOME) − sum(EXPENSE) + sum(ADJUSTMENT) over all transactions. Opening balance recorded as ADJUSTMENT "Opening Balance". Manual edit = ADJUSTMENT "Manual correction" with delta. **Simple mode:** manual currentAmount field; transactions do not affect balance. |
| FR-BAL-04 | Transaction categories | Predefined: Food, Transport, Shopping, Bills, Entertainment, Health, Education, Other |
| FR-BAL-05 | Link transaction to requirement | Optional: when marking item purchased, auto-create expense transaction |

### 4.2 Requirement List (FR-REQ)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-REQ-01 | Create requirement item | All fields: name, expected price, quantity (default 1), total price (auto), category, priority (Critical/High/Medium/Low), Need/Want, desired date (optional), notes |
| FR-REQ-02 | Edit/Delete/Archive items | Long-press or swipe actions; archive hides from active list |
| FR-REQ-03 | Mark purchased | Changes status to Purchased; prompts for actual price; creates expense transaction |
| FR-REQ-04 | Search/Filter/Sort | Search by name; filter by category, priority, Need/Want, status; sort by name, price, priority, date |
| FR-REQ-05 | Bulk add | "Add Multiple" mode — stay on form after save |
| FR-REQ-06 | Quantity handling | Total price = price × quantity; planner uses total price for optimization |

### 4.3 Purchase Planner (FR-PLAN) — **Core Feature**
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-PLAN-01 | Input: Available balance | Auto-filled from current balance; user can override for planning |
| FR-PLAN-02 | Generate 3 plans | **Plan A: Priority-First** (max importance), **Plan B: Max Items** (max count), **Plan C: Balanced** (weighted score) |
| FR-PLAN-03 | Bounded knapsack algorithm | Handles qty ≥ 1; each item can be selected 0 to qty times |
| FR-PLAN-04 | Priority weights | Critical=100, High=50, Medium=20, Low=10 |
| FR-PLAN-05 | Need/Want multiplier | Need ×1.5, Want ×1.0 — applied to priority score |
| FR-PLAN-06 | Never exceed budget | Hard constraint: sum(selected total prices) ≤ usable balance |
| FR-PLAN-07 | Exclude purchased/cancelled | Only Planned/Recommended items considered |
| FR-PLAN-08 | Invalid price handling | Items with price ≤ 0 excluded with warning |
| FR-PLAN-09 | Reactive recalculation | Any change to balance, item price, priority, qty, Need/Want → auto-regenerate plans |
| FR-PLAN-10 | Plan explanation | Each plan shows: "Selected because..." per item + summary rationale |

### 4.4 Purchase Plan Results (FR-RES)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-RES-01 | Three-plan comparison view | Side-by-side cards: Priority / Max Items / Balanced |
| FR-RES-02 | Plan sections | **Available:** balance, usable budget | **Buy Now:** items, qty, price, priority, Need/Want, reason | **Summary:** total, remaining, count | **Buy Later:** items not selected, why |
| FR-RES-03 | Select plan | Tap to select → highlights chosen plan |
| FR-RES-04 | Accept & confirm | "Accept Plan" → goes to Purchase Confirmation screen |
| FR-RES-05 | Edit selection | User can manually toggle items before accepting |
| FR-RES-06 | Save plan | Saves selected plan as "Recommended" status on items |

### 4.5 Purchase Confirmation (FR-CONF)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-CONF-01 | Review selected items | List with planned vs actual price fields; **planned quantity (PQ) editable to purchased quantity (BQ) per line** |
| FR-CONF-02 | Enter actual price & quantity | Per-item editable; defaults: actual price = planned price, BQ = PQ |
| FR-CONF-03 | Confirm purchase | Creates EXPENSE transactions for BQ units at actual price; updates `Requirement.purchasedUnits += BQ`; if `purchasedUnits == quantity` → status = PURCHASED; else status = PLANNED with `quantity` unchanged (RQ remains), remaining = RQ − purchasedUnits |
| FR-CONF-04 | Partial purchase | User can set BQ < PQ (down to 1) to buy fewer than planned; items with BQ = 0 are skipped (no transaction) |
| FR-CONF-05 | Defer items | Unchecked lines create no transactions; requirement stays PLANNED with full RQ |

### 4.6 Finance History & Reports (FR-HIST)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-HIST-01 | Transaction list | Chronological, filterable by date range, category, type |
| FR-HIST-02 | Summary cards | Total Income, Total Expense, Net, Current Balance |
| FR-HIST-03 | Category breakdown | Spending by category (pie/bar chart — post-MVP) |
| FR-HIST-04 | Planned vs Actual | Compare requirement prices vs actual purchase prices |
| FR-HIST-05 | Date filters | Today, This Week, This Month, Custom Range |

### 4.7 Data & Privacy (FR-DATA)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-DATA-01 | Local-only storage | Room database; no network permissions in manifest |
| FR-DATA-02 | Export data | JSON (full backup) + CSV (transactions, requirements) |
| FR-DATA-03 | Import data | Restore from JSON backup; merge or replace option |
| FR-DATA-04 | Encrypted export | Optional AES-256 password protection on export |
| FR-DATA-05 | Data deletion | "Delete All Data" in Settings — irreversible, with confirmation |
| FR-DATA-06 | No external AI | All calculations local; no network calls for planner |

### 4.8 Settings (FR-SET)
| ID | Requirement | Acceptance Criteria |
|----|-------------|---------------------|
| FR-SET-01 | Currency display | INR (₹) only for MVP; uses `NumberFormat.getCurrencyInstance(Locale("hi", "IN"))` |
| FR-SET-02 | Backup/Export | Export JSON, Export CSV, Import JSON |
| FR-SET-03 | Privacy info | Explains local-only, no tracking, no analytics |
| FR-SET-04 | App version / about | Shows version, build date, licenses |

---

## 5. Non-Functional Requirements

| Category | Requirement |
|----------|-------------|
| **Performance** | Planner generates 3 plans < 500ms for 100 items; UI 60fps |
| **Reliability** | Room transactions for all writes; auto-save on field blur; crash recovery |
| **Usability** | Minimal taps for common actions; large touch targets (≥48dp); Material3 accessibility |
| **Privacy** | Zero network permissions; no analytics; no crash reporting without consent |
| **Maintainability** | Modular packages: `balance`, `requirements`, `planner`, `history`, `settings`, `core` |
| **Testability** | Planner engine pure Kotlin (no Android deps) — unit testable on JVM |
| **Compatibility** | API 24+ (Android 7.0+); phone + tablet layouts |

---

## 6. Data Model (Room Entities)

### 6.1 Entity: `Balance`
```kotlin
@Entity(tableName = "balance")
data class Balance(
    @PrimaryKey val id: Int = 1,  // Singleton
    val currentAmount: Long,       // In paise (₹1 = 100)
    val lastUpdated: Long,         // Unix timestamp
    val useTransactionLedger: Boolean = false
)
```

### 6.2 Entity: `Transaction`
```kotlin
@Entity(tableName = "transactions",
    indices = [Index("date"), Index("category"), Index("linkedRequirementId")])
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,           // INCOME, EXPENSE, ADJUSTMENT
    val amount: Long,                    // In paise, positive
    val category: String,
    val description: String?,
    val date: Long,                      // Unix timestamp
    val linkedRequirementId: Long?,      // FK to Requirement
    val createdAt: Long = System.currentTimeMillis()
)
enum class TransactionType { INCOME, EXPENSE, ADJUSTMENT }
```

### 6.3 Entity: `Requirement`
```kotlin
@Entity(tableName = "requirements",
    indices = [Index("category"), Index("priority"), Index("status"), Index("needWant")])
data class Requirement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val expectedPrice: Long,             // In paise per unit
    val quantity: Int = 1,               // Required Quantity (RQ) — total needed
    val purchasedUnits: Int = 0,         // Cumulative bought across confirmations
    val category: String,
    val priority: Priority,              // CRITICAL, HIGH, MEDIUM, LOW
    val needWant: NeedWant,              // NEED, WANT
    val desiredDate: Long?,              // Unix timestamp, optional
    val notes: String?,
    val status: RequirementStatus,       // PLANNED, RECOMMENDED, PURCHASED, DEFERRED, CANCELLED
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
enum class Priority { CRITICAL, HIGH, MEDIUM, LOW }
enum class NeedWant { NEED, WANT }
enum class RequirementStatus { PLANNED, RECOMMENDED, PURCHASED, DEFERRED, CANCELLED }
```

### 6.4 Entity: `PlanResult` (for saved plans)
```kotlin
@Entity(tableName = "plan_results",
    indices = [Index("createdAt")])
data class PlanResult(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planType: PlanType,              // PRIORITY_FIRST, MAX_ITEMS, BALANCED
    val inputBalance: Long,
    val selectedItemIds: String,         // JSON array of requirement IDs with quantities
    val totalCost: Long,
    val remainingBalance: Long,
    val explanation: String,             // Human-readable rationale
    val createdAt: Long = System.currentTimeMillis()
)
enum class PlanType { PRIORITY_FIRST, MAX_ITEMS, BALANCED }
```

---

## 7. Algorithm Specification: Bounded Knapsack with Priority/Need Weighting

### 7.1 Problem Formulation
- **Items:** Each requirement i has:
  - `totalPrice_i` = expectedPrice_i × quantity_i (in paise)
  - `maxQty_i` = quantity_i
  - `priorityScore_i` = priorityWeight(priority_i) × needWantMultiplier(needWant_i)
  - `value_i` = priorityScore_i (what we maximize)
- **Capacity:** `usableBalance` = currentBalance (or overridden) — reserve (post-MVP)
- **Decision Variables:** `x_i` ∈ {0, 1, ..., maxQty_i} — how many units of item i to buy
- **Constraint:** Σ(x_i × unitPrice_i) ≤ usableBalance
- **Objective:** Maximize Σ(x_i × value_i)

### 7.2 Priority Weights
| Priority | Weight |
|----------|--------|
| CRITICAL | 100 |
| HIGH | 50 |
| MEDIUM | 20 |
| LOW | 10 |

### 7.3 Need/Want Multiplier
| NeedWant | Multiplier |
|----------|------------|
| NEED | 1.5 |
| WANT | 1.0 |

**Effective Value:** `value_i = priorityWeight × needWantMultiplier`

### 7.3 Three Strategies (Same Algorithm, Different Value Functions)

| Strategy | Value Function (integer, scaled ×10) | Description |
|----------|--------------------------------------|-------------|
| **Priority-First** | `value_i = 10 × priorityWeight_i × needWantMult_i` | Maximize importance |
| **Max Items** | `value_i = 10` (constant per unit) | Maximize count — DP packs cheapest first to fit max units |
| **Balanced** | `value_i = 10 × (W_p × priorityWeight_i × needWantMult_i + W_v × affordabilityScore_i)` | Weighted combo (§7.4) |

### 7.4 Balanced Strategy: valueWeight Definition & Calibration

**Objective (Balanced):** `Maximize Σ [ x_i × (W_p × priorityWeight_i × needWantMult_i + W_v × affordabilityScore_i) ]`

| Term | Definition | Role |
|------|-----------|------|
| `priorityWeight_i` | 100/50/20/10 (§7.2) | Importance of the item |
| `needWantMult_i` | 1.5 / 1.0 (§7.3) | Need urgency multiplier |
| `affordabilityScore_i` | `1,000,000 / unitPrice_i` (unitPrice in paise; floor at 1 to avoid div-by-zero) | Cheaper items score higher per rupee spent |
| `W_p` (priorityWeight coefficient) | **Default 1.0** | Scales importance contribution |
| `W_v` (valueWeight) | **Default 1.0** | Scales affordability contribution |

**Calibration rationale (default W_p=1.0, W_v=1.0):**
- A Critical-Need item scores 150 (importance) + up to 1,000,000/price (affordability).
- Example calibration anchor: a ₹50 (5000 paise) item gets affordability = 200. With W_p=1, W_v=1, affordability dominates for cheap items — intentional: Balanced favors packing more useful items. An ₹8 (800p) item gets 1250, matching a CRITICAL item's 150 importance... so the affordability term is **normalized**: `affordabilityScore_i = 150,000 / unitPrice_i` clipped to max 150 (same ceiling as Critical-Need). This ensures a cheap WANT never outweighs a CRITICAL NEED by affordability alone.
- **Formula (final, deterministic):** `value_i(x units) = x × (W_p × P_i × M_i + W_v × min(150, 150000 / unitPrice_i))` where P_i = priority weight, M_i = need multiplier.

**User configurability:** **Not configurable in MVP.** W_p and W_v are engine constants (v1.1: both 1.0). A "Advanced: Tune Weights" setting is a **post-MVP roadmap item** (added to DECISION_LOG as DEC-016). Rationale: exposing weights invites confusion for a non-technical user; the three pre-tuned strategies cover the practical space.

**Transparency:** The Results screen shows per item: importance score, affordability score, combined score, and cost — so the user sees exactly why the plan chose each item.

### 7.5 Quantity Semantics (Explicit Definitions)

| Term | Field / Source | Meaning |
|------|----------------|---------|
| **Required Quantity (RQ)** | `Requirement.quantity` | How many units the user needs/wants in total. Upper bound for planning. |
| **Planned Quantity (PQ)** | Knapsack output `x_i ∈ {0..RQ}` | How many units the plan recommends buying now. |
| **Maximum Purchasable** | Implicit: min(RQ, floor(usableBudget / unitPrice)) | Budget-limited cap on PQ — enforced by the DP constraint. |
| **Purchased Quantity (BQ)** | Set at Purchase Confirmation | Units the user actually bought (≤ PQ, user may buy fewer). |
| **Remaining Quantity** | `RQ − cumulative(BQ)` | After any purchase, requirement stays active with reduced quantity if remaining > 0. |

**Rules:**
1. Planner optimizes over RQ (bounded knapsack: x_i up to RQ).
2. At Purchase Confirmation, user edits per-line **actual purchased quantity** (default = PQ) and actual unit price.
3. If BQ < PQ → partial purchase: status stays **PLANNED** with `quantity = RQ − BQ`; only the bought units create expense transactions.
4. If BQ = RQ → status becomes **PURCHASED**; excluded from future plans (FR-PLAN-07).
5. `purchasedUnits` is tracked on the Requirement (new field, §6.3) so partial purchases accumulate correctly across multiple plans/sessions.
6. Example: RQ=3 @ ₹20. Budget ₹50 → plan buys 2 (PQ=2, ₹40). User confirms buying 1 (BQ=1) → expense ₹20 recorded, requirement remains PLANNED with quantity 2. Next plan can recommend the remaining 2.

### 7.6 Opening Balance & Ledger Consistency

**Recording the opening balance (ledger mode):**
- On first launch, the user enters an opening amount. The app records it as an **ADJUSTMENT transaction** with category "Opening Balance" (description: "Initial balance"), dated at setup time.
- `Balance.currentAmount` is then **always a derived, cached value**: `currentAmount = Σ(INCOME) − Σ(EXPENSE) + Σ(ADJUSTMENT)` over all transactions. It is never independently editable in ledger mode.
- Manual balance edits in ledger mode are implemented as an ADJUSTMENT transaction ("Manual correction") equal to the delta between the displayed balance and the desired new balance — so the audit trail is complete and the formula stays consistent.

**Non-ledger mode (simple mode):** `currentAmount` is a manually edited field; transactions are informational only and do not affect it. Mode is chosen at onboarding (default: ledger mode) and switchable in Settings (switch performs a reconciliation adjustment so the balance does not jump).

**Double-counting safeguards:**
- Purchase confirmation creates exactly one EXPENSE per confirmed line, tagged `linkedRequirementId`. Confirming the same plan twice is blocked (plan is consumed on confirm; UI disables re-confirm).
- Balance is recomputed from the transaction table (single source of truth), never incremented in two places.
- Manual edit + transaction are never both applied: in ledger mode the manual edit IS a transaction; in simple mode transactions don't touch the balance.

**Invariant (tested):** `balance(t) = openingAdjustment + Σ income(≤t) − Σ expense(≤t) + Σ adjustments(≤t)` at every step, after any sequence of income, expense, manual correction, and purchase confirmation.

### 7.7 Tie-Breaking: Lexicographic, Deterministic

When two candidate selections have **equal total value**, the DP reconstruction applies tie-break criteria **in strict lexicographic order**:

| Order | Criterion | Direction |
|-------|-----------|-----------|
| 1 | Higher total priority score | prefer |
| 2 | More NEED units vs WANT units | prefer |
| 3 | Lower total cost (leaves more balance) | prefer |
| 4 | More items (count) | prefer |
| 5 | Lower requirement ID (created earlier) | prefer |

**Implementation:** DP state stores the full selection signature; on equal value, compare candidate selections by the ordered criteria above. Integer arithmetic only in the DP (values scaled ×10 to keep the 1.5 need-multiplier exact) — no floating-point comparison, so results are **bit-for-bit deterministic** across runs and devices.

### 7.8 Algorithm: Bounded Knapsack (Dynamic Programming)
```kotlin
// DP array: dp[budget] = max value achievable (integers, values ×10)
// Track selection signature per state for lexicographic tie-breaking (§7.7)
// Time: O(n × budget); budget in rupees (paise/100), ceiling ₹50,000 → ≤50,000 states
// Reconstruction yields PQ per item; reasons generated from DP decisions
```

### 7.9 Output per Plan
- Selected items with planned quantities (PQ)
- Total cost
- Remaining balance
- Per-item selection reason (importance + affordability scores, §7.4)
- Summary rationale text

### 7.10 Edge Cases Handled
- Budget = 0 → empty plan
- All items exceed budget → empty plan with message
- Invalid prices (≤0) → excluded, warning shown
- Duplicate items → treated as separate entries
- Large lists → DP scales to reasonable budget ceiling

---

## 8. Screen Specifications (10 Screens)

### 8.1 S1: Welcome / Onboarding
- **Purpose:** First launch setup
- **Elements:** App logo, tagline, "Get Started" → Opening Balance input (₹) → Currency info (INR) → Privacy notice → "Continue" → Dashboard
- **State:** Only shown once (SharedPreferences flag)

### 8.2 S2: Dashboard
- **Top Card:** Current Balance (large, editable tap) | Quick Actions: [Add Money] [Add Expense] [Plan Purchases]
- **Stats Row:** [Total Planned] [Affordable Items] [Recommended Total] [Remaining]
- **Requirement Preview:** Top 3 items by priority + "View All"
- **Navigation:** Bottom bar — Dashboard | Requirements | Planner | History | Settings

### 8.3 S3: Requirement List
- **App Bar:** Title "Requirements" | Search | Filter (Category, Priority, Need/Want, Status) | Sort
- **List:** Cards with: Name | Price × Qty = Total | Priority badge | Need/Want chip | Status | Edit/Delete swipe actions
- **Empty State:** "No requirements yet" + [Add First Item] button
- **FAB:** Add Requirement

### 8.4 S4: Add / Edit Requirement
- **Form Fields:** Name* | Expected Price* (₹) | Quantity* (default 1) | Category* (dropdown) | Priority* (4 chips) | Need/Want* (2 chips) | Desired Date (optional) | Notes
- **Validation:** Price > 0, Qty ≥ 1, Name required
- **Actions:** [Cancel] [Save] — Save stays open if "Add Another" checked

### 8.5 S5: Balance / Finance Entry
- **Tabs:** [Current Balance] [Transactions]
- **Balance Tab:** Large editable amount | "Log Adjustment" button → type (Income/Expense/Adjustment), amount, category, description
- **Transactions Tab:** List with filter (date, category, type) | FAB: Add Transaction
- **Add Transaction:** Type, Amount, Category, Description, Date, Link to Requirement (optional)

### 8.6 S6: Purchase Planner Inputs
- **Balance Card:** Current balance (editable for planning) | Reserve (post-MVP, disabled) | Usable Budget (calculated)
- **Strategy Info:** Shows 3 strategy icons with brief description
- **Primary Action:** [Generate Plans] — disabled if no active requirements
- **Secondary:** [View Requirements] link

### 8.7 S7: Purchase Plan Results (Comparison View)
- **Top:** Available for Purchases — Balance, Usable Budget
- **Three Plan Cards (Horizontal Scroll):**
  - **Plan A: Priority-First** — badge "Max Importance"
  - **Plan B: Max Items** — badge "Max Count"
  - **Plan C: Balanced** — badge "Recommended" (default highlight)
- **Per Plan Expandable:** Buy Now list | Plan Summary (Total, Remaining, Count) | Buy Later list
- **Actions:** [Select This Plan] per card | [Compare Side-by-Side] (table view)

### 8.8 S8: Purchase Confirmation
- **Selected Plan Header:** Strategy name, total planned
- **Item List:** Name | Qty | Planned Price | **Actual Price** (editable) | [Confirm] checkbox
- **Summary:** Total Actual | Remaining Balance
- **Actions:** [Back to Edit] [Confirm Purchases] — creates transactions, updates statuses

### 8.9 S9: Finance History / Analysis
- **Tabs:** [Transactions] [Reports]
- **Transactions:** Filter bar (date range, category, type) | List with swipe actions
- **Reports:** Summary cards (Income, Expense, Net, Balance) | Category breakdown list | Planned vs Actual table
- **Export Buttons:** [Export JSON] [Export CSV]

### 8.10 S10: Settings
- **Sections:**
  - **Display:** Currency (INR only), Number format
  - **Data:** Export JSON, Export CSV, Import JSON, Delete All Data
  - **Privacy:** Local-only notice, No analytics, Permissions list
  - **About:** Version, Build date, Licenses, Privacy Policy link

---

## 9. Technical Architecture

### 9.1 Package Structure
```
com.smartfinance.planner/
├── core/                    # Shared: constants, extensions, utils
├── data/
│   ├── local/               # Room: database, daos, entities, migrations
│   ├── repository/          # Repository implementations
│   └── model/               # Domain models, mappers
├── domain/
│   ├── planner/             # Pure Kotlin: KnapsackEngine, PlanGenerator, models
│   ├── balance/             # Balance logic, transaction logic
│   └── requirements/        # Requirement logic
├── presentation/
│   ├── dashboard/           # Dashboard screen, viewmodel, state
│   ├── requirements/        # List, add/edit, viewmodel
│   ├── planner/             # Inputs, results, confirmation, viewmodel
│   ├── history/             # Transactions, reports, viewmodel
│   ├── settings/            # Settings screen, viewmodel
│   ├── onboarding/          # Welcome flow
│   └── common/              # Shared UI components, theme, navigation
├── di/                      # Hilt/Koin modules
└── MainApplication.kt
```

### 9.2 Key Architectural Decisions
| Decision | Choice | Rationale |
|----------|--------|-----------|
| **UI** | Jetpack Compose + Material3 | Modern, declarative, less boilerplate |
| **Architecture** | MVVM + Repository + Use Cases | Separation of concerns, testability |
| **DI** | Hilt | Standard, compile-time safety |
| **Async** | Coroutines + Flow | Reactive, lifecycle-aware |
| **Database** | Room (SQLite) | Type-safe, migration support |
| **Navigation** | Navigation Compose | Type-safe routes, back stack |
| **Planner Engine** | Pure Kotlin module (no Android deps) | Unit testable on JVM, reusable |
| **Export** | Kotlinx Serialization (JSON) + custom CSV | No reflection, fast |

### 9.3 Modularity for Future Modules
- Each feature in own package under `presentation/` and `domain/`
- Shared `core/` for cross-cutting concerns
- New modules (meeting-reminders, person-notes) add packages without touching finance core
- Common `DataModule` provides Room DB; modules add their own entities/DAOs

---

## 10. Acceptance Criteria (Definition of Done)

### 10.1 Functional
- [ ] All FR-BAL, FR-REQ, FR-PLAN, FR-RES, FR-CONF, FR-HIST, FR-DATA, FR-SET requirements met
- [ ] 3 plans generate correctly for all test scenarios (T-001 to T-012)
- [ ] Balance updates correctly from transactions and manual edits
- [ ] Requirement CRUD + status transitions work
- [ ] Export/Import round-trip preserves all data
- [ ] Purchase confirmation creates transactions and updates balance

### 10.2 Non-Functional
- [ ] Planner engine: 100 items, ₹10,000 budget → 3 plans < 500ms (JVM unit test)
- [ ] UI: No jank (60fps) on test devices (Realme RMX3997)
- [ ] App cold start < 2s
- [ ] APK size < 15MB (release, minifyEnabled)
- [ ] No network permissions in manifest
- [ ] Room migrations tested (schema v1 → v2)

### 10.3 Quality
- [ ] Unit tests: Planner engine 100% coverage (T-001 to T-012 + edge cases)
- [ ] UI tests: Critical paths (add requirement, generate plan, confirm purchase)
- [ ] No crashes on monkey test (10,000 events)
- [ ] Accessibility: TalkBack navigation, contrast ratios, scalable text

### 10.4 Deliverables
- [ ] Signed release APK (test) + source project
- [ ] Build instructions (README)
- [ ] Test report with evidence
- [ ] Known limitations document
- [ ] Privacy/backup explanation for users

---

## 11. Test Plan Summary

### 11.1 Unit Tests (Planner Engine — Pure Kotlin)
| Test | Scenario | Expected |
|------|----------|----------|
| UT-001 | Balance ₹100, items ₹10,₹5,₹50,₹100 | All 3 plans valid, budget respected |
| UT-002 | Balance ₹100, items ₹60,₹50 | No plan selects both (₹110 > ₹100) |
| UT-003 | Balance ₹100, 10×₹10 | Max Items selects all 10 |
| UT-004 | Balance ₹100, items ₹50,₹20,₹20,₹10 | Valid combos, priority/need weighted |
| UT-005 | Balance ₹0 | Empty plans, helpful message |
| UT-006 | Invalid prices (0, -₹5, blank) | Excluded, warnings logged |
| UT-007 | Qty 3 × ₹20 = ₹60 | Bounded knapsack respects qty |
| UT-008 | Mark purchased → exclude | Not in subsequent plans |
| UT-009 | Balance change → recalc | Plans update reactively |
| UT-010 | Priority change → recalc | Plans update reactively |
| UT-011 | Large list (500 items) | Completes < 500ms, no OOM |
| **UT-012** | **Partial purchase: RQ=3, PQ=2, BQ=1** | Expense for 1 unit; requirement stays PLANNED with purchasedUnits=1, remaining=2 |
| **UT-013** | **Full purchase: RQ=2, PQ=2, BQ=2** | Expense for 2; status = PURCHASED; excluded from next plan |
| **UT-014** | **Opening balance ledger** | First ADJUSTMENT = opening; balance = sum(INC)−sum(EXP)+sum(ADJ) after any sequence |
| **UT-015** | **Manual adjustment in ledger mode** | Balance edit creates ADJUSTMENT delta; formula invariant holds |
| **UT-016** | **Tie-breaking: equal-score items** | Two items same value; tie-break prefers higher priority → Need → lower cost → more items → lower ID |
| **UT-017** | **Tie-breaking: equal total plan value** | Two valid selections with same total value; DP reconstruction picks by lexicographic criteria |

### 11.2 UI Tests (Compose + Espresso)
- Add requirement → appears in list
- Edit balance → dashboard updates
- Generate plans → 3 plans shown, select one
- Confirm purchase → balance deducts, item status = PURCHASED
- Export JSON → Import → data identical

### 11.3 Device Testing
- **Device 1:** Realme RMX3997 (USB) — API 34
- **Device 2:** Realme RMX3997 (WiFi ADB) — API 34
- Test: Install, cold start, all flows, rotation, background/foreground

---

## 12. Risks & Mitigations

| Risk | Likelihood | Impact | Mitigation |
|------|------------|--------|------------|
| Knapsack performance on large budgets | Low | Medium | Scale budget to rupees (not paise); ceiling at ₹50,000 |
| Room migration complexity | Low | High | Start with v1 schema; test migrations early |
| Compose UI bugs on older API | Medium | Medium | Test on API 24+; use Compose Compiler compatibility |
| Scope creep from future modules | Medium | Medium | Strict MVP gate; future modules in separate packages |
| User confusion with 3 plans | Low | Medium | Clear default (Balanced), tooltips, comparison table |

---

## 13. Timeline Estimate (Post-PRD Approval)

| Phase | Duration | Key Deliverable |
|-------|----------|-----------------|
| **Phase 2: Architecture & Data Model** | 1-2 days | Room entities, DAOs, Database, Repositories |
| **Phase 3: Planner Engine** | 2-3 days | Pure Kotlin bounded knapsack + unit tests |
| **Phase 4: UI Implementation** | 5-7 days | 10 screens, ViewModels, Navigation, Theme |
| **Phase 5: Integration & Polish** | 2-3 days | Connect all flows, export/import, settings |
| **Phase 6: QA & Testing** | 2-3 days | Unit/UI tests, device testing, bug fixes |
| **Phase 7: Release Prep** | 1 day | Signed APK, docs, test report |

**Total Estimate: ~14-21 days** (depending on iteration cycles)

---

## 14. Approval Request

**Please review this PRD and confirm:**

1. ✅ **Scope & Requirements** — All functional requirements accurate?
2. ✅ **Data Model** — Entities, fields, relationships correct?
3. ✅ **Algorithm** — Bounded knapsack with 3 strategies, weights, multipliers acceptable?
4. ✅ **Screens** — 10 screens cover all user journeys?
5. ✅ **Architecture** — Package structure, tech stack, modularity approach?
6. ✅ **Test Plan** — Unit test scenarios (T-001 to T-012) sufficient?
7. ✅ **Post-MVP Items** — Reserve, meeting reminders, cloud sync, multi-currency correctly deferred?
8. ✅ **Timeline** — Estimate reasonable?

**Reply with:** "APPROVED" to proceed to Phase 2 (Architecture & Implementation), or specify changes needed.