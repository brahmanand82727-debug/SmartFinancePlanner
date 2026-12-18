# Requirements Log - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Source Documents:** Engineering Brief v0.1, Playbook
**Last Updated:** 2026-12-17
**Status Legend:** ✅ Confirmed | 🟡 Proposed | ❓ Undecided | ❌ Rejected | 🔨 Implemented | ✅ Tested

---

## Requirements from Engineering Brief

| ID | Requirement / Decision | Status | Source | Notes |
|----|------------------------|--------|--------|-------|
| R-001 | Android application | ✅ Confirmed | User | Main platform |
| R-002 | Track available finance/balance | ✅ Confirmed | User | **Hybrid model: editable balance + optional transaction log** (DEC-001) |
| R-003 | Create future purchase requirement list | ✅ Confirmed | User | |
| R-004 | Add different item prices | ✅ Confirmed | User | Examples: ₹5, ₹10, ₹50, ₹100 |
| R-005 | Calculate affordable items from available balance | ✅ Confirmed | User | Core feature |
| R-006 | Recommend what to buy now and later | ✅ Confirmed | User | Smart planning |
| R-007 | Show remaining balance | ✅ Confirmed | User | |
| R-008 | Recalculate after list or balance changes | ✅ Confirmed | User | |
| R-009 | Show UI previews for each screen | ✅ Confirmed | User | Approval before implementation |
| R-010 | AI-assisted development process | 🟡 Desired | User | Tool choice TBD (DEC-015) |
| R-011 | Meeting reminders and person-specific notes | ❌ **Deferred** | User | **Separate future module** (DEC-012) — preserved in architecture |
| R-012 | Cloud sync, login, bank integrations | ❌ **Rejected for MVP** | Agent | **Offline-first, no login** (DEC-003, DEC-011) — cloud backup post-MVP |

---

## Additional Requirements (Derived from Brief Sections)

### Finance & Balance Tracking (Section 4.2)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-013 | Transaction types: Money added / Income | ✅ Confirmed | Brief §4.2 | Part of optional transaction log |
| R-014 | Transaction types: Expense / Money spent | ✅ Confirmed | Brief §4.2 | Part of optional transaction log |
| R-015 | Transaction types: Balance adjustment | ✅ Confirmed | Brief §4.2 | Part of optional transaction log |
| R-016 | Transaction types: Refund / Money returned | ❓ Undecided | Brief §4.2 | **Post-MVP** (DEC-010 pending) |
| R-017 | Transaction fields: ID, datetime, type, amount, category, description, linked requirement, payment method | 🟡 Proposed | Brief §4.2 | **Payment method post-MVP** (DEC-009 pending) |
| R-018 | Balance calculated from recorded activity OR opening/current balance approach | ✅ Confirmed | Brief §4.2 | **Hybrid: editable balance + optional ledger** (DEC-001) |
| R-019 | No auto bank/SMS/statement import without explicit approval | ✅ Confirmed | Brief §4.2 | Privacy requirement |

### Requirement / Wishlist List (Section 4.3)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-020 | Item fields: ID, name, expected price, quantity, total price (calc), category, priority (Critical/High/Medium/Low), type (Need/Want), desired date, notes, status (Planned/Recommended/Purchased/Deferred/Cancelled), created/updated dates | ✅ Confirmed | Brief §4.3 | **Need/Want explicit field** (DEC-008) |
| R-021 | User actions: Add, edit, delete/archive, mark purchased, change priority/price/qty, search/filter/sort, bulk add | ✅ Confirmed | Brief §4.3 | |
| R-022 | Show individual price AND total price when quantity > 1 | ✅ Confirmed | Brief §4.3 | |

### Smart Purchase Planner (Section 4.4)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-023 | Inputs: Available balance, requirement items, prices, quantities, priorities, optional preferences (reserve, target date, focus on needs) | ✅ Confirmed | Brief §4.4 | **Reserve post-MVP** (DEC-007) |
| R-024 | Outputs: Recommended items, lower-priority fits, postponed items, total spending, remaining balance, non-selected items, explanation, alternatives | ✅ Confirmed | Brief §4.4 | **Multiple plans shown** (DEC-006) |
| R-025 | Never exceed usable budget | ✅ Confirmed | Brief §4.4 | Hard constraint |
| R-026 | User-set reserve amount support | ⏳ **Post-MVP** | Brief §4.4 | Roadmap item (DEC-007) |
| R-027 | Handle zero/negative/missing/invalid prices safely | ✅ Confirmed | Brief §4.4 | Validation required |
| R-028 | Handle duplicate items and quantities | ✅ Confirmed | Brief §4.4 | |
| R-028.1 | Quantity semantics: Required (RQ), Planned (PQ), Purchased (BQ), Remaining tracked separately; partial purchases supported | ✅ Confirmed | PRD §7.5 | `purchasedUnits` field on Requirement |
| R-029 | Exclude purchased/cancelled items | ✅ Confirmed | Brief §4.4 | |
| R-030 | Respect priorities, show trade-offs | ✅ Confirmed | Brief §4.4 | Via weighted scoring |
| R-031 | Recalculate after any relevant change | ✅ Confirmed | Brief §4.4 | Reactive updates |
| R-032 | Transparent, understandable recommendation (not opaque AI) | ✅ Confirmed | Brief §4.4 | Deterministic engine |
| R-033 | Deterministic, testable calculation engine (not LLM-only arithmetic) | ✅ Confirmed | Brief §4.4 | Core requirement |

### Optimization Approach (Section 4.4)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-034 | Compare: Priority-first, Max item count, Max value/weighted benefit, Balanced, Manual selection | ✅ Confirmed | Brief §4.4 | **Show all 3 plans** (DEC-006) |
| R-035 | Mathematical optimization (0/1 knapsack or bounded knapsack) | ✅ Confirmed | Brief §4.4 | **Bounded knapsack** (DEC-005) |

### Purchase Plan Results Screen (Section 4.5)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-036 | Sections: Available for purchases, Recommended to buy now, Plan summary, Buy later | ✅ Confirmed | Brief §4.5 | **Per-plan view** |
| R-037 | Actions: Accept, Edit selection, Recalculate, Save plan, Mark purchased, Compare alternatives | ✅ Confirmed | Brief §4.5 | User stays in control |

### Finance History & Reports (Section 4.6)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-038 | Reports: Money added, Spending, Balance history, Category spending, Planned vs completed, Purchased items, Expected vs actual price diff | 🟡 Proposed | Brief §4.6 | Enabled by optional transaction log |
| R-039 | Date filters: Today, Week, Month, Custom range | 🟡 Proposed | Brief §4.6 | |
| R-040 | Export: CSV/Excel | ❓ Undecided | Brief §4.6 | **Post-MVP** (DEC-014 pending) |

### Notifications (Section 4.7)

| ID | Requirement | Status | Source | Notes |
|----|-------------|--------|--------|-------|
| R-041 | Review planned purchases reminder | ⏳ **Future Module** | Brief §4.7 | Separate module (DEC-012) |
| R-042 | Desired purchase date reminder | ⏳ **Future Module** | Brief §4.7 | Separate module (DEC-012) |
| R-043 | Low balance notification | ⏳ **Future Module** | Brief §4.7 | Separate module (DEC-012) |
| R-044 | Update finance records reminder | ⏳ **Future Module** | Brief §4.7 | Separate module (DEC-012) |

---

## Screen Requirements (Section 5)

| ID | Screen | Status | Source | Notes |
|----|--------|--------|--------|-------|
| R-045 | Welcome/Onboarding: currency, opening balance, privacy | ✅ Confirmed | Brief §5 | INR only, no login |
| R-046 | Dashboard: balance summary, requirement overview, quick actions | ✅ Confirmed | Brief §5 | |
| R-047 | Requirement List: all items, search/filter/sort, add button | ✅ Confirmed | Brief §5 | |
| R-048 | Add/Edit Requirement: name, price, qty, category, priority, need/want, date, notes | ✅ Confirmed | Brief §5 | **Need/Want field added** |
| R-049 | Balance/Finance Entry: income, expense, adjustment, balance preview | ✅ Confirmed | Brief §5 | Optional transaction log |
| R-050 | Purchase Planner Inputs: balance, reserve, plan mode, generate | ✅ Confirmed | Brief §5 | **Reserve post-MVP; shows 3 plans** |
| R-051 | Purchase Plan Results: buy now, buy later, total, remaining, reasons | ✅ Confirmed | Brief §5 | **Per-plan comparison view** |
| R-052 | Purchase Confirmation: confirm items, actual price, record transaction | ✅ Confirmed | Brief §5 | |
| R-053 | Finance History/Analysis: transactions, summaries, filters | 🟡 Proposed | Brief §5 | Requires transaction log |
| R-054 | Settings: currency, default strategy, reserve, backup/export, privacy | ✅ Confirmed | Brief §5 | **Reserve & currency post-MVP** |

---

## UI/UX Requirements (Section 6)

| ID | Requirement | Status | Source |
|----|-------------|--------|--------|
| R-055 | Professional, modern Android design | ✅ Confirmed | Brief §6 |
| R-056 | Mobile-first layout | ✅ Confirmed | Brief §6 |
| R-057 | Clear hierarchy, readable text | ✅ Confirmed | Brief §6 |
| R-058 | Fast item entry, minimal typing | ✅ Confirmed | Brief §6 |
| R-059 | Large, clear primary actions | ✅ Confirmed | Brief §6 |
| R-060 | Consistent spacing, colors, icons, typography | ✅ Confirmed | Brief §6 |
| R-061 | ₹ formatting for INR, extensible currency | ✅ Confirmed | Brief §6 | **INR only MVP** (DEC-004) |
| R-062 | Avoid clutter, unnecessary charts | ✅ Confirmed | Brief §6 |
| R-063 | Empty/loading/error/success states | ✅ Confirmed | Brief §6 |
| R-064 | Confirmation before destructive actions | ✅ Confirmed | Brief §6 |
| R-065 | Non-technical user understandable | ✅ Confirmed | Brief §6 |
| R-066 | Accessibility: contrast, scalable text, touch-friendly, screen reader labels | ✅ Confirmed | Brief §6 |
| R-067 | Light/dark mode support | ❓ Undecided | Brief §6 | **Post-MVP** (DEC-013 pending) |

---

## Data, Privacy, Reliability (Section 7)

| ID | Requirement | Status | Source |
|----|-------------|--------|--------|
| R-068 | Single-user, offline-first | ✅ Confirmed | Brief §7 | **Personal scope** (DEC-002) |
| R-069 | Data remains on phone only | ✅ Confirmed | Brief §7 | **Offline-first** (DEC-003) |
| R-070 | No cloud sync/multi-device unless approved | ✅ Confirmed | Brief §7 | **Local only MVP** (DEC-003) |
| R-071 | No login required unless approved | ✅ Confirmed | Brief §7 | **No login** (DEC-011) |
| R-072 | Backup/restore/export mechanism | ✅ Confirmed | Brief §7 | **File export/import** (JSON/CSV) |
| R-073 | Collect only needed data | ✅ Confirmed | Brief §7 | |
| R-074 | Clear permissions explanation | ✅ Confirmed | Brief §7 | |
| R-075 | No bank/contacts/SMS/location without approval | ✅ Confirmed | Brief §7 | |
| R-076 | Protect stored data appropriately | ✅ Confirmed | Brief §7 | **Room + encrypted export** |
| R-077 | No financial data to external AI without consent | ✅ Confirmed | Brief §7 | |
| R-078 | Export and backup records | ✅ Confirmed | Brief §7 | |
| R-079 | Clear data deletion process | ✅ Confirmed | Brief §7 | |
| R-080 | Handle crashes/interrupted edits/invalid inputs without data loss | ✅ Confirmed | Brief §7 | **Room transactions + auto-save** |

---

## Technical Direction (Section 8)

| ID | Requirement | Status | Source |
|----|-------------|--------|--------|
| R-081 | Kotlin + Jetpack Compose + Room + ViewModel/Repository + Coroutines/Flow | ✅ Confirmed | Brief §8 |
| R-082 | WorkManager only if approved background tasks | ✅ Confirmed | Brief §8 | Not needed for MVP |
| R-083 | Automated unit and UI testing | ✅ Confirmed | Brief §8 |
| R-084 | Compare AI-assisted no-code/low-code vs native | ✅ Confirmed | Brief §8 | **Native with Hermes agents** (DEC-015) |
| R-085 | Deliver working Android app, not just prototype | ✅ Confirmed | Brief §8 |

---

## Test Scenarios (Section 9)

| ID | Test Case | Status | Source |
|----|-----------|--------|--------|
| T-001 | Balance ₹100; items ₹10, ₹5, ₹50, ₹100 - verify combinations | ✅ Confirmed | Brief §9 |
| T-002 | Balance ₹100; items ₹60, ₹50 - don't select both (₹110 > ₹100) | ✅ Confirmed | Brief §9 |
| T-003 | Balance ₹100; ten items ₹10 each - max-item selects all | ✅ Confirmed | Brief §9 |
| T-004 | Balance ₹100; items ₹50, ₹20, ₹20, ₹10 - verify ₹100 total | ✅ Confirmed | Brief §9 |
| T-005 | Balance ₹0 - no positive-cost items recommended | ✅ Confirmed | Brief §9 |
| T-006 | Invalid prices (blank, zero, negative) - validate and prevent | ✅ Confirmed | Brief §9 |
| T-007 | Quantity 3 × ₹20 = ₹60 total | ✅ Confirmed | Brief §9 | **Bounded knapsack** |
| T-008 | Mark purchased → update status & finance, don't re-recommend | ✅ Confirmed | Brief §9 |
| T-009 | Balance change ₹100→₹75 → recalculate | ✅ Confirmed | Brief §9 |
| T-010 | Priority change → recalculate or offer recalculation | ✅ Confirmed | Brief §9 |
| T-011 | Reserve ₹20 on ₹100 → planner uses ≤₹80 | ⏳ **Post-MVP** | Brief §9 | Roadmap |
| T-012 | Large lists/prices - no crashes/overflow/slow | ✅ Confirmed | Brief §9 | |
| **T-013** | **Partial purchase: RQ=3, PQ=2, BQ=1 → expense 1, remaining=2** | ✅ Confirmed | PRD §11.1 UT-012 | Quantity semantics |
| **T-014** | **Full purchase: RQ=2, PQ=2, BQ=2 → status PURCHASED** | ✅ Confirmed | PRD §11.1 UT-013 | Status transition |
| **T-015** | **Opening balance as ADJUSTMENT; ledger invariant** | ✅ Confirmed | PRD §11.1 UT-014 | Ledger consistency |
| **T-016** | **Manual balance edit creates ADJUSTMENT delta** | ✅ Confirmed | PRD §11.1 UT-015 | Ledger consistency |
| **T-017** | **Tie-breaking: equal-score items & equal plan value** | ✅ Confirmed | PRD §11.1 UT-016, UT-017 | Lexicographic, deterministic |