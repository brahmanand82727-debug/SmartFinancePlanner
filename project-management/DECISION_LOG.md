# Decision Log - Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Last Updated:** 2026-12-17
**Status:** Phase 1 - 10 Critical Decisions Approved

---

## Decision Template

| Field | Description |
|-------|-------------|
| **Decision ID** | Unique identifier (DEC-XXX) |
| **Issue** | What decision was needed |
| **Options Considered** | Alternatives evaluated |
| **Decision** | What was chosen |
| **Rationale** | Why this choice |
| **Approver** | Who approved |
| **Date** | YYYY-MM-DD |
| **Related Requirements** | Links to REQUIREMENTS_LOG.md IDs |

---

## Decisions Made (Phase 1 - Approved)

### DEC-001: Finance Model
- **Issue:** Opening balance vs. transaction-ledger vs. hybrid
- **Options:** A) Manual current balance only, B) Transaction ledger (income/expense) calculating balance, C) Hybrid: editable balance + optional transactions
- **Decision:** **C) Hybrid** — Editable "Current Balance" field + optional transaction log
- **Rationale:** Best of both worlds — quick balance updates for planning + optional history for reports. Future-proof for finance tracking expansion.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-002, R-013-R-018

### DEC-002: Scope
- **Issue:** Personal vs. household vs. business finance
- **Options:** A) Personal only, B) Household (shared), C) Flexible (configurable)
- **Decision:** **A) Personal Only** — Single user, local data, no sharing complexity
- **Rationale:** Build solid single-user foundation first. Architecture can support multi-user later via modular data layer.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-002

### DEC-003: Sync Strategy
- **Issue:** Offline-first vs. cloud sync
- **Options:** A) Fully offline, local only, B) Optional cloud backup, C) Multi-device sync with account
- **Decision:** **A) Offline-First, Local Only** — Room DB on device, encrypted backup/export to file
- **Rationale:** Privacy-aligned, zero infrastructure, full user control. Export/import JSON/CSV for backup. Cloud sync as post-MVP module.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-068-R-071

### DEC-004: Currency
- **Issue:** INR only vs. multi-currency
- **Options:** A) INR (₹) only for MVP, B) Multi-currency with exchange rates, C) Extensible framework
- **Decision:** **A) INR Only for MVP** — Hardcoded ₹ formatting, single currency logic, extensible formatter
- **Rationale:** Ship MVP fast. Use `Locale` + `NumberFormat` so adding currencies later is a config change, not rewrite.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-061

### DEC-005: Item Quantity Model
- **Issue:** One-time vs. repeatable purchases
- **Options:** A) Each entry = one purchase (0/1 knapsack), B) Configurable quantity per entry (bounded knapsack), C) Both: default qty=1, user can change
- **Decision:** **C) Both** — Default qty=1, user can increase; unified bounded knapsack algorithm
- **Rationale:** Default qty=1 for simplicity, user can increase for bulk items. Single algorithm (bounded knapsack) covers both cases.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-034, R-035, T-007

### DEC-006: Purchase Strategy
- **Issue:** Default optimization strategy
- **Options:** A) Priority-first, B) Maximum items, C) Balanced/Weighted, D) Manual + validation, E) Show multiple plans
- **Decision:** **E) Show Multiple Plans** — Generate 3 plans: Priority, Max Items, Balanced; user chooses
- **Rationale:** Transparency, user control. Default highlight = Balanced. Meets "transparent, understandable" requirement.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-034, R-036

### DEC-007: Reserve Amount
- **Issue:** Reserve amount feature
- **Options:** A) No reserve, B) Optional user-set reserve, C) Fixed percentage reserve
- **Decision:** **A) No Reserve** — User controls via balance input
- **Rationale:** Simpler MVP. User-set reserve kept in post-MVP roadmap.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-026, T-011

### DEC-008: Need vs Want Classification
- **Issue:** Need vs. Want field
- **Options:** A) Explicit field, B) Derive from priority, C) Omit for MVP
- **Decision:** **A) Explicit Field** — Dropdown: Need / Want (separate from priority)
- **Rationale:** Semantic difference: "Need" = must buy if possible; "Want" = nice to have. Planner weights Needs higher.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-020

### DEC-011: Login/Account
- **Issue:** Login required?
- **Options:** A) No login, fully local, B) Optional account for cloud backup, C) Required account
- **Decision:** **A) No Login** — Fully local, instant start, privacy
- **Rationale:** Aligns with offline-first, privacy. Export/import handles device migration.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-071, R-011

### DEC-012: Meeting Reminders & Person Notes
- **Issue:** Meeting reminders and person-specific notes scope
- **Options:** A) Include in this app, B) Separate future module, C) Defer entirely
- **Decision:** **B) Separate Future Module** — Different domain; keep finance app focused
- **Rationale:** Architecture supports plugins/modules. Finance planner stays clean. Meeting/person module can share data layer later.
- **Approver:** User
- **Date:** 2026-12-17
- **Related:** R-011

---

## Remaining Pending Decisions (Post-MVP / Later Phases)

| Decision ID | Issue | Options | Impact | Related Reqs |
|-------------|-------|---------|--------|--------------|
| DEC-009 | **Payment method tracking** | A) Include (cash, UPI, card, etc.)<br>B) Omit for MVP | Affects transaction model, reporting | R-017 |
| DEC-010 | **Refund transaction type** | A) Include<br>B) Handle as negative expense<br>C) Omit | Affects transaction types, balance calc | R-016 |
| DEC-013 | **Light/Dark mode support** | A) System-following (Material3 default)<br>B) Light only for MVP<br>C) Manual toggle | Affects design system, testing | R-067 |
|| DEC-014 | **Export format** | A) CSV only<br>B) CSV + Excel<br>C) JSON backup + CSV<br>D) Defer to post-MVP | Affects report implementation | R-040 ||
| DEC-015 | **AI-assisted dev tool selection** | A) Hermes agents (current)<br>B) External AI coding agent<br>C) Hybrid | Process decision, not product | R-010 ||
| **DEC-016** | **Balanced strategy valueWeight tuning** | A) Fixed defaults (W_p=1.0, W_v=1.0) — MVP<br>B) User-configurable advanced setting — post-MVP<br>C) Auto-calibrate from user behavior — future | Affects planner engine only; UI unchanged | R-034, R-036 ||

---

## Post-MVP Roadmap Items (Preserved from Approved Decisions)

| Item | Source Decision | Description |
|------|-----------------|-------------|
| User-Set Reserve Amount | DEC-007 | Optional reserve field in settings; planner uses balance - reserve |
| Meeting Reminders Module | DEC-012 | Separate module for meeting reminders & person-specific notes |
| Person-Specific Notes Module | DEC-012 | Future module for contact-linked notes & reminders |
| Cloud Backup (Optional) | DEC-003 | Opt-in encrypted backup to Google Drive / custom server |
| Multi-Currency Support | DEC-004 | Extensible currency framework with exchange rates |
| Household/Shared Budgets | DEC-002 | Multi-user support with shared data layer |
| Payment Method Tracking | DEC-009 | Cash, UPI, Card, etc. per transaction |
|| Light/Dark Mode | DEC-013 | System-following Material3 theme ||
| **Balanced Weight Tuning** | DEC-016 | Advanced setting to tune W_p / W_v; MVP uses fixed defaults |

---

## Decision Log Format for Future Entries

```markdown
### DEC-XXX: [Short Title]
- **Issue:** [What needed deciding]
- **Options:** [A, B, C...]
- **Decision:** [Chosen option]
- **Rationale:** [Why]
- **Approver:** [User/PM]
- **Date:** 2026-XX-XX
- **Related:** R-XXX, R-YYY
```